$ErrorActionPreference = "Stop"
$base = "http://localhost:8080/ConcreteraUX"
$root = "c:\Users\zedmo\OneDrive\Documents\SISTEMAS\ConcreteraNUEVO\ConcreteraVS"
$docsDir = Join-Path $root "docs"
$mysql = "C:\xampp\mysql\bin\mysql.exe"
$ts = Get-Date -Format "yyyyMMdd_HHmmss"

function New-Cookie([string]$tag) {
  $f = Join-Path $env:TEMP ("sim_ck_" + $tag + "_" + [guid]::NewGuid().ToString("N") + ".txt")
  if (Test-Path $f) { Remove-Item $f -Force }
  return $f
}

function Login([string]$user, [string]$pass, [string]$tag) {
  $ck = New-Cookie $tag
  & curl.exe -sS -c $ck -d ("username=" + $user + "&password=" + $pass) ($base + "/autenticar") | Out-Null
  return $ck
}

function Curl-Json {
  param(
    [string]$Url,
    [string]$Method = "GET",
    [string]$CookieFile,
    [string]$Body = $null,
    [hashtable]$Headers = $null
  )
  $curlArgs = @("-sS", "-L", "-w", "`n__HTTP__:%{http_code}")
  if ($CookieFile) { $curlArgs += @("-b", $CookieFile) }
  if ($Method -ne "GET") { $curlArgs += @("-X", $Method) }
  if ($Headers) {
    foreach ($k in $Headers.Keys) {
      $curlArgs += @("-H", ($k + ": " + $Headers[$k]))
    }
  }
  $tmpBody = $null
  if ($Method -ne "GET" -and $null -ne $Body -and "$Body" -ne "") {
    $tmpBody = Join-Path $env:TEMP ("sim_body_" + [guid]::NewGuid().ToString("N") + ".json")
    Set-Content -Path $tmpBody -Value $Body -Encoding UTF8
    $curlArgs += @("--data-binary", ("@" + $tmpBody))
  }
  $curlArgs += $Url
  $raw = & curl.exe @curlArgs
  $txt = ($raw -join "`n")
  $m = [regex]::Match($txt, "`n__HTTP__:(\d{3})$")
  $code = 0
  $bodyTxt = $txt
  if ($m.Success) {
    $code = [int]$m.Groups[1].Value
    $bodyTxt = $txt.Substring(0, $m.Index)
  }
  $json = $null
  try { $json = $bodyTxt | ConvertFrom-Json -ErrorAction Stop } catch {}
  if ($tmpBody -and (Test-Path $tmpBody)) { Remove-Item $tmpBody -Force -ErrorAction SilentlyContinue }
  return [pscustomobject]@{ code = $code; body = $bodyTxt; json = $json }
}

function Curl-Form {
  param(
    [string]$Url,
    [string]$CookieFile,
    [string]$FormData
  )
  $raw = & curl.exe -sS -L -w "`n__HTTP__:%{http_code}" -b $CookieFile -d $FormData $Url
  $txt = ($raw -join "`n")
  $m = [regex]::Match($txt, "`n__HTTP__:(\d{3})$")
  $code = 0
  $bodyTxt = $txt
  if ($m.Success) {
    $code = [int]$m.Groups[1].Value
    $bodyTxt = $txt.Substring(0, $m.Index)
  }
  $json = $null
  try { $json = $bodyTxt | ConvertFrom-Json -ErrorAction Stop } catch {}
  return [pscustomobject]@{ code = $code; body = $bodyTxt; json = $json }
}

function Curl-HttpCode {
  param(
    [string]$Url,
    [string]$CookieFile
  )
  $code = & curl.exe -sS -o NUL -w "%{http_code}" -b $CookieFile $Url
  return [int]$code
}

function Sql-Scalar([string]$query) {
  $out = & $mysql -N -uroot -D concretera2_db -e $query
  if ($LASTEXITCODE -ne 0) { throw "SQL error: $query" }
  return ($out | Select-Object -First 1)
}

$steps = New-Object System.Collections.Generic.List[object]
$evidence = [ordered]@{}

# Logins
$ckVenta = Login "venta_demo" "123456" "venta"
$ckGer = Login "gerente_demo" "123456" "gerente"
$ckLab = Login "lab_demo" "123456" "lab"
$ckConta = Login "conta_demo" "123456" "conta"

# 1) Simular una venta a un cliente
$seedCli = "ZZ_SIM_CLI_" + (Get-Date -Format "yyyyMMddHHmmss")
$cliBody = @{ nombre = $seedCli; telefono = "5512345678"; correo = ($seedCli + "@mail.test"); direccion = "Obra QA Integral" } | ConvertTo-Json -Compress
$cliCreate = Curl-Json -Url ($base + "/api/venta/clientes") -Method "POST" -CookieFile $ckVenta -Body $cliBody -Headers @{ "Content-Type" = "application/json" }
$cliList = Curl-Json -Url ($base + "/api/venta/clientes") -CookieFile $ckVenta
$cliente = $cliList.json.clientes | Where-Object { $_.nombre -eq $seedCli } | Select-Object -First 1
if (-not $cliente) { throw "No se pudo crear cliente de simulacion" }

$fList = Curl-Json -Url ($base + "/api/laboratorio/formulas") -CookieFile $ckLab
$formulaBase = $fList.json.formulas | Select-Object -First 1
if (-not $formulaBase) {
  $fSeed = "ZZ_SIM_FORM_BASE_" + (Get-Date -Format "HHmmss")
  $fBody = @{ nombreFormula = $fSeed; arena = 2; grava = 2; cemento = 1; agua = 1; aditivo1 = 0.2; aditivo2 = 0; aditivo3 = 0; precio = 250 } | ConvertTo-Json -Compress
  $null = Curl-Json -Url ($base + "/api/laboratorio/formulas") -Method "POST" -CookieFile $ckLab -Body $fBody -Headers @{ "Content-Type" = "application/json" }
  $fList = Curl-Json -Url ($base + "/api/laboratorio/formulas") -CookieFile $ckLab
  $formulaBase = $fList.json.formulas | Where-Object { $_.nombreFormula -eq $fSeed } | Select-Object -First 1
}
if (-not $formulaBase) { throw "No existe formula para surtido" }

$notaBody = @{
  cliente = "$($cliente.id)"
  fecha = (Get-Date -Format "yyyy-MM-dd")
  total = "4850.00"
  tipoPago = "Contado"
  formulaId = "$($formulaBase.id)"
  detalles = @()
} | ConvertTo-Json -Compress
$notaResp = Curl-Json -Url ($base + "/api/venta/notas") -Method "POST" -CookieFile $ckVenta -Body $notaBody -Headers @{ "Content-Type" = "application/json" }
$notaId = [int]$notaResp.json.id
if ($notaId -le 0) { throw "No se pudo crear nota de venta" }
$steps.Add([pscustomobject]@{ paso = "Venta a cliente"; ok = ($notaResp.code -eq 200); detalle = ("notaId=" + $notaId + ", clienteId=" + $cliente.id + ", formulaId=" + $formulaBase.id) })

# 2) Laboratorio aprueba consistencia slump para surtido
$aprBody = @{
  notaVentaId = "$notaId"
  formulaId = "$($formulaBase.id)"
  slump = "10.50"
  slumpMin = "8.00"
  slumpMax = "12.00"
  observaciones = "Aprobado para surtido integral"
} | ConvertTo-Json -Compress
$apr = Curl-Json -Url ($base + "/api/laboratorio/aprobaciones") -Method "POST" -CookieFile $ckLab -Body $aprBody -Headers @{ "Content-Type" = "application/json" }
$steps.Add([pscustomobject]@{ paso = "Laboratorio aprueba slump"; ok = ($apr.code -eq 200 -and $apr.json.estado -eq "APROBADO"); detalle = ("estado=" + $apr.json.estado) })

# 3) Gerente surte segun formula y valida descuento real
$arenaBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='ARENA';")
$gravaBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='GRAVA';")
$cementoBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='CEMENTO';")
$surtBody = @{ notaVentaId = "$notaId"; formulaId = "$($formulaBase.id)"; volumenM3 = "1.25"; destino = "Obra QA Integral"; observaciones = "Surtido simulado integral" } | ConvertTo-Json -Compress
$surt = Curl-Json -Url ($base + "/api/gerente/produccion/surtir") -Method "POST" -CookieFile $ckGer -Body $surtBody -Headers @{ "Content-Type" = "application/json" }
$arenaAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='ARENA';")
$gravaAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='GRAVA';")
$cementoAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='CEMENTO';")
$movsSurt = [int](Sql-Scalar "SELECT COUNT(*) FROM movimientos_inventario_agregados WHERE nota_venta_id=$notaId AND tipo_movimiento='SALIDA_PRODUCCION';")
$descuentoOk = ($arenaAfter -lt $arenaBefore -and $gravaAfter -lt $gravaBefore -and $cementoAfter -lt $cementoBefore -and $movsSurt -gt 0)
$steps.Add([pscustomobject]@{ paso = "Gerente surte y descuenta agregados"; ok = ($surt.code -eq 200 -and $surt.json.success -eq $true -and $descuentoOk); detalle = ("movs=" + $movsSurt + ", arena " + $arenaBefore + "->" + $arenaAfter + ", grava " + $gravaBefore + "->" + $gravaAfter + ", cemento " + $cementoBefore + "->" + $cementoAfter) })

# 4) Entrada de suministros
$metaEntradas = Curl-Json -Url ($base + "/api/gerente/entradas/meta") -CookieFile $ckGer
$provId = 1
if ($metaEntradas.json.proveedores -and $metaEntradas.json.proveedores.Count -gt 0) { $provId = [int]$metaEntradas.json.proveedores[0].id }
$arenaEntryBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='ARENA';")
$entradaBody = @{
  proveedorId = $provId
  firmaProveedor = "FIRMA_PROV_SIM"
  firmaGerente = "FIRMA_GER_SIM"
  observaciones = "Entrada simulada integral"
  items = @(
    @{ materialTipo = "ARENA"; nombreEspecifico = "ARENA_SIM_" + $ts; cantidad = "2.500"; precioUnitario = "110.00"; unidadMedida = "kg" },
    @{ materialTipo = "CEMENTO"; nombreEspecifico = "CEM_SIM_" + $ts; cantidad = "1.000"; precioUnitario = "220.00"; unidadMedida = "kg" }
  )
} | ConvertTo-Json -Depth 5 -Compress
$entrada = Curl-Json -Url ($base + "/api/gerente/inventario/entrada") -Method "POST" -CookieFile $ckGer -Body $entradaBody -Headers @{ "Content-Type" = "application/json" }
$arenaEntryAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND UPPER(material_tipo)='ARENA';")
$steps.Add([pscustomobject]@{ paso = "Entrada de suministros"; ok = ($entrada.code -eq 200 -and $entrada.json.success -eq $true -and $arenaEntryAfter -gt $arenaEntryBefore); detalle = ("ids=" + ($entrada.json.ids -join ",") + ", arena " + $arenaEntryBefore + "->" + $arenaEntryAfter) })

# 5) Laboratorio sube pruebas de consistencia de esa venta
$fechaColado = Get-Date -Format "yyyy-MM-dd"
$p1 = @{ notaVentaId = $notaId; fechaColado = $fechaColado; resistenciaObjetivo = 250; revenimiento = 10.4; temperatura = 23.8 } | ConvertTo-Json -Compress
$p2 = @{ notaVentaId = $notaId; fechaColado = $fechaColado; resistenciaObjetivo = 250; revenimiento = 10.7; temperatura = 24.1 } | ConvertTo-Json -Compress
$rp1 = Curl-Json -Url ($base + "/laboratorio/pruebas/agregar") -Method "POST" -CookieFile $ckLab -Body $p1 -Headers @{ "Content-Type" = "application/json" }
$rp2 = Curl-Json -Url ($base + "/laboratorio/pruebas/agregar") -Method "POST" -CookieFile $ckLab -Body $p2 -Headers @{ "Content-Type" = "application/json" }
$pruebasNota = [int](Sql-Scalar "SELECT COUNT(*) FROM pruebas_calidad WHERE nota_venta_id = $notaId;")
$steps.Add([pscustomobject]@{ paso = "Laboratorio sube pruebas de consistencia"; ok = ($rp1.json.success -eq $true -and $rp2.json.success -eq $true -and $pruebasNota -ge 2); detalle = ("pruebasNota=" + $pruebasNota) })

# 6) Contaduria factura (fallback SAT local con UUID/serie/folio)
$factBody = @{ idsVentas = @($notaId); metodoPago = "PUE"; formaPago = "03"; usoCFDI = "G03" } | ConvertTo-Json -Compress
$factResp = Curl-Json -Url ($base + "/api/venta/facturar") -Method "POST" -CookieFile $ckConta -Body $factBody -Headers @{ "Content-Type" = "application/json" }
$cfdiRow = & $mysql -N -uroot -D concretera2_db -e "SELECT tipo_evento, uuid, estatus FROM cfdi_eventos WHERE nota_venta_id=$notaId ORDER BY id DESC LIMIT 1;"
$frRow = & $mysql -N -uroot -D concretera2_db -e "SELECT numero_factura, fc_validado FROM facturacion_remision WHERE nota_venta_id=$notaId ORDER BY id DESC LIMIT 1;"
$notaEstado = [string](Sql-Scalar "SELECT estado_venta FROM notas_ventas WHERE id=$notaId;")
$factOk = ($factResp.code -eq 200 -and $notaEstado -eq "Facturada" -and $cfdiRow -ne $null -and $frRow -ne $null)
$steps.Add([pscustomobject]@{ paso = "Contaduria factura"; ok = $factOk; detalle = ("estadoNota=" + $notaEstado + ", cfdi=[" + ($cfdiRow -join " ") + "], facturacion_remision=[" + ($frRow -join " ") + "]") })

# 7) Laboratorio sube 3 formulas
$formulaIds = New-Object System.Collections.Generic.List[int]
for ($i = 1; $i -le 3; $i++) {
  $fName = "ZZ_SIM_F" + $i + "_" + (Get-Date -Format "HHmmss")
  $fb = @{
    nombreFormula = $fName
    arena = (1 + $i)
    grava = (2 + $i)
    cemento = 1
    agua = 1
    aditivo1 = 0.1
    aditivo2 = 0.0
    aditivo3 = 0.0
    precio = (190 + ($i * 10))
  } | ConvertTo-Json -Compress
  $null = Curl-Json -Url ($base + "/api/laboratorio/formulas") -Method "POST" -CookieFile $ckLab -Body $fb -Headers @{ "Content-Type" = "application/json" }
  $check = Curl-Json -Url ($base + "/api/laboratorio/formulas") -CookieFile $ckLab
  $ff = $check.json.formulas | Where-Object { $_.nombreFormula -eq $fName } | Select-Object -First 1
  if ($ff) { [void]$formulaIds.Add([int]$ff.id) }
}
$steps.Add([pscustomobject]@{ paso = "Laboratorio sube 3 formulas"; ok = ($formulaIds.Count -eq 3); detalle = ("formulaIds=" + ($formulaIds -join ",")) })

# 8) Contaduria integra inventario normal (productos de trabajo)
$invBefore = [int](Sql-Scalar "SELECT COUNT(*) FROM inventario WHERE planta=1;")
$prodName = "ProductoTrabajo_" + $ts
$formData = "producto=$([uri]::EscapeDataString($prodName))&cantidad=7&precio=356.50&ubicacion=Patio+Norte&planta=1&descripcion=$([uri]::EscapeDataString('Producto de trabajo integrado por contaduria'))"
$invIns = Curl-Form -Url ($base + "/contaduria/inventarios/insertar") -CookieFile $ckConta -FormData $formData
$invAfter = [int](Sql-Scalar "SELECT COUNT(*) FROM inventario WHERE planta=1;")
$steps.Add([pscustomobject]@{ paso = "Contaduria integra inventario normal"; ok = ($invIns.json.success -eq $true -and $invAfter -gt $invBefore); detalle = ("producto=" + $prodName + ", inv " + $invBefore + "->" + $invAfter) })

# 9) Gerente solicita mantenimiento a unidad movil
$unitTag = "SIM-" + (Get-Date -Format "HHmmss")
$uForm = "tipo=Camion+Revolvedor&marca=Kenworth&modelo=T800&placas=$([uri]::EscapeDataString($unitTag))&motor=MX13&kilometraje=123456&consumoDiesel=2.4&consumoGasolina=0"
$uResp = Curl-Form -Url ($base + "/gerente/unidades") -CookieFile $ckGer -FormData $uForm
$uList = Curl-Json -Url ($base + "/api/gerente/unidades") -CookieFile $ckGer
$unidad = $uList.json.unidades | Sort-Object id -Descending | Select-Object -First 1
$unidadId = 0
if ($unidad -and $unidad.id) {
  $unidadId = [int]$unidad.id
} else {
  $unidadId = [int](Sql-Scalar "SELECT MAX(id) FROM unidades_moviles WHERE planta=1;")
}
$solBody = @{ unidadId = $unidadId; descripcionProblema = "Falla en sistema hidraulico de descarga" } | ConvertTo-Json -Compress
$solResp = Curl-Json -Url ($base + "/api/gerente/mantenimiento/solicitar") -Method "POST" -CookieFile $ckGer -Body $solBody -Headers @{ "Content-Type" = "application/json" }
$mantId = [int](Sql-Scalar "SELECT id FROM mantenimientos ORDER BY id DESC LIMIT 1;")
$steps.Add([pscustomobject]@{ paso = "Gerente solicita mantenimiento"; ok = ($solResp.code -eq 200 -and $solResp.json.success -eq $true -and $mantId -gt 0 -and $unidadId -gt 0); detalle = ("unidadId=" + $unidadId + ", mantId=" + $mantId) })

# 10) Contabilidad acepta mantenimiento y genera ficha PDF
$aceptBody = @{ presupuesto = 18500.75 } | ConvertTo-Json -Compress
$aceptResp = Curl-Json -Url ($base + "/api/mantenimiento/solicitudes/" + $mantId + "/aceptar") -Method "POST" -CookieFile $ckConta -Body $aceptBody -Headers @{ "Content-Type" = "application/json" }
$fichaCode = Curl-HttpCode -Url ($base + "/api/mantenimiento/solicitudes/" + $mantId + "/ficha") -CookieFile $ckConta
$estadoMant = [string](Sql-Scalar "SELECT estado FROM mantenimientos WHERE id=$mantId;")
$steps.Add([pscustomobject]@{ paso = "Contabilidad acepta y genera ficha"; ok = ($aceptResp.code -eq 200 -and $aceptResp.json.success -eq $true -and $fichaCode -eq 200 -and $estadoMant -eq "APROBADO"); detalle = ("estado=" + $estadoMant + ", fichaHttp=" + $fichaCode) })

$summary = [pscustomobject]@{
  timestamp = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
  total = $steps.Count
  pass = @($steps | Where-Object { $_.ok -eq $true }).Count
  fail = @($steps | Where-Object { $_.ok -ne $true }).Count
}

$out = [pscustomobject]@{
  summary = $summary
  steps = $steps
  keyIds = @{
    clienteId = $cliente.id
    notaId = $notaId
    formulaBaseId = $formulaBase.id
    formulasCreadas = $formulaIds
    mantenimientoId = $mantId
  }
}

$jsonPath = Join-Path $docsDir ("simulacion_flujo_integral_" + $ts + ".json")
$out | ConvertTo-Json -Depth 8 | Set-Content -Encoding UTF8 $jsonPath

$rows = ($steps | ForEach-Object {
  $color = if ($_.ok) { "#0f9d58" } else { "#d93025" }
  "<tr><td>$($_.paso)</td><td style='color:$color;font-weight:700'>" + ($(if($_.ok){"PASS"}else{"FAIL"})) + "</td><td>$([System.Web.HttpUtility]::HtmlEncode($_.detalle))</td></tr>"
}) -join "`n"

$htmlPath = Join-Path $docsDir ("simulacion_flujo_integral_" + $ts + ".html")
@"
<!doctype html><html lang='es'><head><meta charset='utf-8'><title>Simulacion flujo integral $ts</title>
<style>body{font-family:Segoe UI,Arial,sans-serif;background:#f5f7fb;color:#1f2937;padding:20px}.card{background:#fff;border:1px solid #d9e2ef;border-radius:12px;padding:14px 16px;margin-bottom:16px}table{width:100%;border-collapse:collapse;background:#fff}th,td{border:1px solid #e5eaf3;padding:8px 10px;text-align:left;font-size:13px}th{background:#edf3ff}.small{color:#6b7280;font-size:12px}</style>
</head><body>
<div class='card'><h2>Simulacion Integral de Flujo de Usuario</h2><div class='small'>Fecha: $($summary.timestamp)</div>
<p><b>Resultado:</b> PASS $($summary.pass) / $($summary.total) | FAIL $($summary.fail)</p></div>
<div class='card'><table><thead><tr><th>Paso</th><th>Status</th><th>Detalle</th></tr></thead><tbody>
$rows
</tbody></table></div>
</body></html>
"@ | Set-Content -Encoding UTF8 $htmlPath

$reportDirWeb = "C:\xampp\tomcat\webapps\ConcreteraUX\resources\reports"
if (!(Test-Path $reportDirWeb)) { New-Item -ItemType Directory -Path $reportDirWeb | Out-Null }
Copy-Item $htmlPath (Join-Path $reportDirWeb ("simulacion_flujo_integral_" + $ts + ".html")) -Force
Copy-Item $jsonPath (Join-Path $reportDirWeb ("simulacion_flujo_integral_" + $ts + ".json")) -Force
Copy-Item $htmlPath (Join-Path $reportDirWeb "simulacion_flujo_integral_latest.html") -Force
Copy-Item $jsonPath (Join-Path $reportDirWeb "simulacion_flujo_integral_latest.json") -Force

Write-Output ("HTML=" + $htmlPath)
Write-Output ("JSON=" + $jsonPath)
Write-Output ("WEB_HTML=http://localhost:8080/ConcreteraUX/resources/reports/simulacion_flujo_integral_latest.html")
Write-Output ("WEB_JSON=http://localhost:8080/ConcreteraUX/resources/reports/simulacion_flujo_integral_latest.json")
