$ErrorActionPreference = "Stop"
$base = "http://localhost:8080/ConcreteraUX"
$root = "c:\Users\zedmo\OneDrive\Documents\SISTEMAS\ConcreteraNUEVO\ConcreteraVS"
$docsDir = Join-Path $root "docs"
$mysql = "C:\xampp\mysql\bin\mysql.exe"
$ts = Get-Date -Format "yyyyMMdd_HHmmss"

function New-Cookie([string]$tag) {
  $f = Join-Path $env:TEMP ("qa_ck_" + $tag + "_" + [guid]::NewGuid().ToString("N") + ".txt")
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
    [string]$Body = $null
  )
  $curlArgs = @("-sS", "-L", "-w", "`n__HTTP__:%{http_code}")
  if ($CookieFile) { $curlArgs += @("-b", $CookieFile) }
  if ($Method -ne "GET") { $curlArgs += @("-X", $Method) }
  $tmpJson = $null
  if ($Method -ne "GET" -and $null -ne $Body -and "$Body" -ne "") {
    $tmpJson = Join-Path $env:TEMP ("qa_body_" + [guid]::NewGuid().ToString("N") + ".json")
    Set-Content -Path $tmpJson -Value $Body -Encoding UTF8
    $curlArgs += @("-H", "Content-Type: application/json", "--data-binary", ("@" + $tmpJson))
  }
  $curlArgs += $Url
  $raw = & curl.exe @curlArgs
  $txt = ($raw -join "`n")
  $m = [regex]::Match($txt, "`n__HTTP__:(\d{3})$")
  $code = 0
  $body = $txt
  if ($m.Success) {
    $code = [int]$m.Groups[1].Value
    $body = $txt.Substring(0, $m.Index)
  }
  $json = $null
  try { $json = $body | ConvertFrom-Json -ErrorAction Stop } catch {}
  if ($tmpJson -and (Test-Path $tmpJson)) { Remove-Item $tmpJson -Force -ErrorAction SilentlyContinue }
  return [pscustomobject]@{ code = $code; body = $body; json = $json }
}

function Sql-Scalar([string]$query) {
  $out = & $mysql -N -uroot -D concretera2_db -e $query
  if ($LASTEXITCODE -ne 0) { throw "SQL error: $query" }
  return ($out | Select-Object -First 1)
}

function Sql-Exec([string]$query) {
  & $mysql -uroot -D concretera2_db -e $query | Out-Null
  if ($LASTEXITCODE -ne 0) { throw "SQL error: $query" }
}

$tests = New-Object System.Collections.Generic.List[object]
$evidence = [ordered]@{}

# 1) COMPRADOR ordenes create/delete
try {
  $ck = Login "comprador_demo" "123456" "comprador"
  $l = Curl-Json -Url ($base + "/api/comprador/ordenes") -CookieFile $ck
  if ($l.code -ne 200) { throw "HTTP $($l.code) en listado" }
  $prov = $l.json.proveedores | Select-Object -First 1
  $mat = $l.json.materiales | Select-Object -First 1
  if (-not $prov -or -not $mat) { throw "Catalogos incompletos (proveedores/materiales)" }
  $payload = @{ proveedorId = "$($prov.id)"; materialId = "$($mat.id)"; cantidad = "2"; fechaOrden = (Get-Date -Format "yyyy-MM-dd") } | ConvertTo-Json -Compress
  $c = Curl-Json -Url ($base + "/api/comprador/ordenes") -Method "POST" -CookieFile $ck -Body $payload
  $l2 = Curl-Json -Url ($base + "/api/comprador/ordenes") -CookieFile $ck
  $ord = $l2.json.ordenes | Select-Object -First 1
  if (-not $ord) { throw "No se encontro orden creada" }
  $d = Curl-Json -Url ($base + "/api/comprador/ordenes/" + $ord.id) -Method "DELETE" -CookieFile $ck
  $ok = ($c.code -eq 200 -and $d.code -eq 200)
  $tests.Add([pscustomobject]@{ area = "COMPRADOR"; test = "ordenes create/delete"; status = $(if($ok){"PASS"}else{"FAIL"}); detail = ("create=" + $c.code + ", delete=" + $d.code + ", ordenId=" + $ord.id) })
} catch {
  $tests.Add([pscustomobject]@{ area = "COMPRADOR"; test = "ordenes create/delete"; status = "FAIL"; detail = $_.Exception.Message })
}

# 2) LAB formulas CRUD
try {
  $ck = Login "lab_demo" "123456" "lab"
  $seed = "ZZ_QA_FORM_" + (Get-Date -Format "yyyyMMddHHmmss")
  $cBody = @{ nombreFormula = $seed; arena = 1; grava = 1; cemento = 1; agua = 1; aditivo1 = 0; aditivo2 = 0; aditivo3 = 0; precio = 111 } | ConvertTo-Json -Compress
  $c = Curl-Json -Url ($base + "/api/laboratorio/formulas") -Method "POST" -CookieFile $ck -Body $cBody
  $l = Curl-Json -Url ($base + "/api/laboratorio/formulas") -CookieFile $ck
  $f = $l.json.formulas | Where-Object { $_.nombreFormula -eq $seed } | Select-Object -First 1
  if (-not $f) { throw "No se encontro formula creada" }
  $uBody = @{ id = $f.id; nombreFormula = ($seed + "_UPD"); arena = 1; grava = 1; cemento = 1; agua = 1; aditivo1 = 0; aditivo2 = 0; aditivo3 = 0; precio = 123 } | ConvertTo-Json -Compress
  $u = Curl-Json -Url ($base + "/api/laboratorio/formulas") -Method "POST" -CookieFile $ck -Body $uBody
  $d = Curl-Json -Url ($base + "/api/laboratorio/formulas/" + $f.id) -Method "DELETE" -CookieFile $ck
  $ok = ($c.code -eq 200 -and $u.code -eq 200 -and $d.code -eq 200)
  $tests.Add([pscustomobject]@{ area = "LABORATORIO"; test = "formulas CRUD"; status = $(if($ok){"PASS"}else{"FAIL"}); detail = ("create=" + $c.code + ", update=" + $u.code + ", delete=" + $d.code + ", formulaId=" + $f.id) })
} catch {
  $tests.Add([pscustomobject]@{ area = "LABORATORIO"; test = "formulas CRUD"; status = "FAIL"; detail = $_.Exception.Message })
}

# 3) Relacion venta -> cronograma
try {
  $ckVenta = Login "venta_demo" "123456" "venta_rel"
  $cliId = [int](Sql-Scalar "SELECT id FROM clientes ORDER BY id DESC LIMIT 1;")
  if ($cliId -le 0) { throw "No existe cliente para crear nota" }
  $notaBody = @{
    cliente = "$cliId"
    fecha = (Get-Date -Format "yyyy-MM-dd")
    total = "2500"
    tipoPago = "Contado"
    detalles = @()
  } | ConvertTo-Json -Compress
  $notaResp = Curl-Json -Url ($base + "/api/venta/notas") -Method "POST" -CookieFile $ckVenta -Body $notaBody
  if ($notaResp.code -ne 200 -or -not $notaResp.json.id) { throw "No se creo nota de venta" }
  $notaId = [int]$notaResp.json.id
  $agendaCount = [int](Sql-Scalar "SELECT COUNT(*) FROM agenda_pedidos WHERE nota_venta_id = $notaId;")
  $ckGer = Login "gerente_demo" "123456" "ger_crono"
  $cron = Curl-Json -Url ($base + "/api/gerente/cronograma") -CookieFile $ckGer
  $cronRow = $null
  if ($cron.json -and $cron.json.cronograma) {
    $cronRow = $cron.json.cronograma | Where-Object { [int]$_.notaVentaId -eq $notaId } | Select-Object -First 1
  }
  $ok = ($agendaCount -gt 0 -and $cronRow -ne $null)
  $tests.Add([pscustomobject]@{ area = "RELACION"; test = "venta -> cronograma"; status = $(if($ok){"PASS"}else{"FAIL"}); detail = ("notaId=" + $notaId + ", agendaRows=" + $agendaCount + ", visibleGerente=" + [bool]($cronRow -ne $null)) })
  $evidence["notaCronograma"] = @{ notaId = $notaId; agendaRows = $agendaCount; cronograma = $cronRow }
} catch {
  $tests.Add([pscustomobject]@{ area = "RELACION"; test = "venta -> cronograma"; status = "FAIL"; detail = $_.Exception.Message })
}

# 4) Aislamiento por planta en notas venta
try {
  $cliId = [int](Sql-Scalar "SELECT id FROM clientes ORDER BY id DESC LIMIT 1;")
  if ($cliId -le 0) { throw "No hay cliente para planta 2" }
  Sql-Exec "INSERT INTO notas_ventas (cliente,fecha,tipo_pago,total,estatus,estado_venta,planta_id) VALUES ($cliId, CURDATE(), 'Contado', 999.99, 'QA_P2', 'Pendiente para venta', 2);"
  $notaP2 = [int](Sql-Scalar "SELECT MAX(id) FROM notas_ventas WHERE planta_id = 2;")
  $ckVenta = Login "venta_demo" "123456" "venta_p1_iso"
  $n = Curl-Json -Url ($base + "/api/venta/notas") -CookieFile $ckVenta
  $found = $false
  if ($n.json -and $n.json.notas) {
    $found = ($n.json.notas | Where-Object { [int]$_.id -eq $notaP2 } | Measure-Object).Count -gt 0
  }
  $ok = -not $found
  $tests.Add([pscustomobject]@{ area = "RELACION"; test = "aislamiento por planta (venta)"; status = $(if($ok){"PASS"}else{"FAIL"}); detail = ("notaPlanta2=" + $notaP2 + ", visibleEnVentaP1=" + $found) })
} catch {
  $tests.Add([pscustomobject]@{ area = "RELACION"; test = "aislamiento por planta (venta)"; status = "FAIL"; detail = $_.Exception.Message })
}

# 5) Surtido descuenta agregados + mov inventario
try {
  $ckLab = Login "lab_demo" "123456" "lab_surt"
  $formSeed = "ZZ_QA_SURT_" + (Get-Date -Format "yyyyMMddHHmmss")
  $fBody = @{ nombreFormula = $formSeed; arena = 2; grava = 2; cemento = 1; agua = 1; aditivo1 = 0.2; aditivo2 = 0; aditivo3 = 0; precio = 180 } | ConvertTo-Json -Compress
  $fCreate = Curl-Json -Url ($base + "/api/laboratorio/formulas") -Method "POST" -CookieFile $ckLab -Body $fBody
  $fList = Curl-Json -Url ($base + "/api/laboratorio/formulas") -CookieFile $ckLab
  $f = $fList.json.formulas | Where-Object { $_.nombreFormula -eq $formSeed } | Select-Object -First 1
  if (-not $f) { throw "No se creo formula para surtido" }
  $formulaId = [int]$f.id

  $ckVenta = Login "venta_demo" "123456" "venta_surt"
  $cliId = [int](Sql-Scalar "SELECT id FROM clientes ORDER BY id DESC LIMIT 1;")
  $notaBody = @{ cliente = "$cliId"; fecha = (Get-Date -Format "yyyy-MM-dd"); total = "3000"; tipoPago = "Contado"; formulaId = "$formulaId"; detalles = @() } | ConvertTo-Json -Compress
  $notaResp = Curl-Json -Url ($base + "/api/venta/notas") -Method "POST" -CookieFile $ckVenta -Body $notaBody
  if ($notaResp.code -ne 200 -or -not $notaResp.json.id) { throw "No se creo nota para surtido" }
  $notaId = [int]$notaResp.json.id

  $uidLab = [int](Sql-Scalar "SELECT id FROM usuarios WHERE username='lab_demo' LIMIT 1;")
  Sql-Exec "INSERT INTO laboratorio_aprobaciones (nota_venta_id, formula_id, slump, slump_min, slump_max, estado, observaciones, aprobado_por, fecha_aprobacion) VALUES ($notaId, $formulaId, 10.0, 8.0, 12.0, 'APROBADO', 'QA', $uidLab, NOW()) ON DUPLICATE KEY UPDATE formula_id=VALUES(formula_id), estado='APROBADO', fecha_aprobacion=NOW();"

  $aBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND material_tipo='ARENA';")
  $gBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND material_tipo='GRAVA';")
  $cBefore = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND material_tipo='CEMENTO';")

  $ckGer = Login "gerente_demo" "123456" "ger_surt"
  $sBody = @{ notaVentaId = "$notaId"; formulaId = "$formulaId"; volumenM3 = "1"; destino = "Obra QA"; observaciones = "Prueba automatizada" } | ConvertTo-Json -Compress
  $s = Curl-Json -Url ($base + "/api/gerente/produccion/surtir") -Method "POST" -CookieFile $ckGer -Body $sBody

  $aAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND material_tipo='ARENA';")
  $gAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND material_tipo='GRAVA';")
  $cAfter = [decimal](Sql-Scalar "SELECT IFNULL(SUM(cantidad),0) FROM inventario_agregados WHERE planta_id=1 AND material_tipo='CEMENTO';")
  $movs = [int](Sql-Scalar "SELECT COUNT(*) FROM movimientos_inventario_agregados WHERE nota_venta_id = $notaId AND tipo_movimiento='SALIDA_PRODUCCION';")

  $discountOk = ($aAfter -lt $aBefore -and $gAfter -lt $gBefore -and $cAfter -lt $cBefore)
  $ok = ($s.code -eq 200 -and $s.json -and $s.json.success -eq $true -and $movs -gt 0 -and $discountOk)
  $apiMsg = ""
  if ($s.json -and $s.json.message) { $apiMsg = [string]$s.json.message } elseif ($s.body) { $apiMsg = ([string]$s.body).Substring(0, [Math]::Min(140, ([string]$s.body).Length)) }
  $tests.Add([pscustomobject]@{
    area = "RELACION"
    test = "surtido descuenta agregados"
    status = $(if($ok){"PASS"}else{"FAIL"})
    detail = ("http=" + $s.code + ", notaId=" + $notaId + ", formulaId=" + $formulaId + ", movs=" + $movs + ", arena " + $aBefore + "->" + $aAfter + ", grava " + $gBefore + "->" + $gAfter + ", cemento " + $cBefore + "->" + $cAfter + ", apiMsg=" + $apiMsg)
  })
  $evidence["surtido"] = @{
    notaId = $notaId
    formulaId = $formulaId
    movs = $movs
    before = @{ arena = $aBefore; grava = $gBefore; cemento = $cBefore }
    after = @{ arena = $aAfter; grava = $gAfter; cemento = $cAfter }
    api = $s.json
  }
} catch {
  $tests.Add([pscustomobject]@{ area = "RELACION"; test = "surtido descuenta agregados"; status = "FAIL"; detail = $_.Exception.Message })
}

$summary = [pscustomobject]@{
  timestamp = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
  total = $tests.Count
  pass = @($tests | Where-Object { $_.status -eq "PASS" }).Count
  fail = @($tests | Where-Object { $_.status -eq "FAIL" }).Count
}

$out = [pscustomobject]@{
  summary = $summary
  tests = $tests
  evidence = $evidence
}

$jsonPath = Join-Path $docsDir ("reporte_integral_modulos_" + $ts + ".json")
$htmlPath = Join-Path $docsDir ("reporte_integral_modulos_" + $ts + ".html")
$out | ConvertTo-Json -Depth 10 | Set-Content -Encoding UTF8 $jsonPath

function C([string]$s) { if ($s -eq "PASS") { "#0f9d58" } else { "#d93025" } }
$rows = ($tests | ForEach-Object { "<tr><td>$($_.area)</td><td>$($_.test)</td><td style='color:$(C $_.status);font-weight:700'>$($_.status)</td><td>$([System.Web.HttpUtility]::HtmlEncode($_.detail))</td></tr>" }) -join "`n"

@"
<!doctype html><html lang='es'><head><meta charset='utf-8'><title>Reporte integral modulos $ts</title>
<style>
body{font-family:Segoe UI,Arial,sans-serif;background:#f5f7fb;color:#1f2937;padding:20px}
.card{background:#fff;border:1px solid #d9e2ef;border-radius:12px;padding:14px 16px;margin-bottom:16px}
table{width:100%;border-collapse:collapse;background:#fff}th,td{border:1px solid #e5eaf3;padding:8px 10px;text-align:left;font-size:13px}
th{background:#edf3ff}.small{color:#6b7280;font-size:12px}
</style></head><body>
<div class='card'><h2>Reporte Integral por Modulo/Sesion</h2><div class='small'>Fecha: $($summary.timestamp)</div>
<p><b>Resultado:</b> PASS $($summary.pass) / $($summary.total) | FAIL $($summary.fail)</p></div>
<div class='card'><table><thead><tr><th>Area</th><th>Prueba</th><th>Status</th><th>Detalle</th></tr></thead><tbody>
$rows
</tbody></table></div>
</body></html>
"@ | Set-Content -Encoding UTF8 $htmlPath

$reportDirWeb = "C:\xampp\tomcat\webapps\ConcreteraUX\resources\reports"
if (!(Test-Path $reportDirWeb)) { New-Item -ItemType Directory -Path $reportDirWeb | Out-Null }
Copy-Item $htmlPath (Join-Path $reportDirWeb ("reporte_integral_modulos_" + $ts + ".html")) -Force
Copy-Item $jsonPath (Join-Path $reportDirWeb ("reporte_integral_modulos_" + $ts + ".json")) -Force
Copy-Item $htmlPath (Join-Path $reportDirWeb "reporte_integral_modulos_latest.html") -Force
Copy-Item $jsonPath (Join-Path $reportDirWeb "reporte_integral_modulos_latest.json") -Force

Write-Output ("HTML=" + $htmlPath)
Write-Output ("JSON=" + $jsonPath)
Write-Output ("WEB_HTML=http://localhost:8080/ConcreteraUX/resources/reports/reporte_integral_modulos_latest.html")
Write-Output ("WEB_JSON=http://localhost:8080/ConcreteraUX/resources/reports/reporte_integral_modulos_latest.json")
