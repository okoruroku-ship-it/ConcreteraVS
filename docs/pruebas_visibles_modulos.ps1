$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/ConcreteraUX'
$ts = Get-Date -Format 'yyyyMMdd_HHmmss'
$root = 'c:\Users\zedmo\OneDrive\Documents\SISTEMAS\ConcreteraNUEVO\ConcreteraVS'
$docsDir = Join-Path $root 'docs'

$roles = @(
  @{user='admin_demo'; pass='123456'; role='ADMIN'},
  @{user='venta_demo'; pass='123456'; role='VENTA'},
  @{user='conta_demo'; pass='123456'; role='CONTADURIA'},
  @{user='comprador_demo'; pass='123456'; role='COMPRADOR'},
  @{user='lab_demo'; pass='123456'; role='LABORATORIO'},
  @{user='gerenteprod_demo'; pass='123456'; role='GERENTE_PRODUCCION'},
  @{user='adminis_demo'; pass='123456'; role='ADMINISTRACION'},
  @{user='gerente_demo'; pass='123456'; role='GERENTE'}
)

$moduleRows = New-Object System.Collections.Generic.List[object]
$opRows = New-Object System.Collections.Generic.List[object]

function New-CookieFile([string]$tag) {
  return (Join-Path $env:TEMP ("qa_cookie_" + $tag + "_" + [guid]::NewGuid().ToString('N') + ".txt"))
}

function Curl-Call {
  param([string]$Url,[string]$Method = 'GET',[string]$CookieFile,[string]$Body,[hashtable]$Headers,[switch]$Form)
  $curlArgs = @('-sS','-L','-w',"`n__HTTP__:%{http_code}")
  if ($CookieFile) { $curlArgs += @('-b',$CookieFile) }
  if ($Method -and $Method -ne 'GET') { $curlArgs += @('-X',$Method) }
  if ($Headers) { foreach ($k in $Headers.Keys) { $curlArgs += @('-H',($k + ': ' + $Headers[$k])) } }
  if ($Body -ne $null) { if($Form){$curlArgs += @('-d',$Body)} else {$curlArgs += @('--data-raw',$Body)} }
  $curlArgs += $Url
  $raw = & curl.exe @curlArgs
  $txt = ($raw -join "`n")
  $m = [regex]::Match($txt,"`n__HTTP__:(\d{3})$")
  if(-not $m.Success){ return [pscustomobject]@{ code=0; body=$txt; json=$null } }
  $code = [int]$m.Groups[1].Value
  $bodyTxt = $txt.Substring(0,$m.Index)
  $json = $null
  try { $json = $bodyTxt | ConvertFrom-Json -ErrorAction Stop } catch {}
  [pscustomobject]@{ code=$code; body=$bodyTxt; json=$json }
}

function Login-Role {
  param([string]$User,[string]$Pass,[string]$Tag)
  $cookie = New-CookieFile $Tag
  $form = 'username=' + [uri]::EscapeDataString($User) + '&password=' + [uri]::EscapeDataString($Pass)
  $null = & curl.exe -sS -c $cookie -d $form ($base + '/autenticar')
  return $cookie
}

foreach ($r in $roles) {
  $cookie = Login-Role -User $r.user -Pass $r.pass -Tag $r.role
  $app = Curl-Call -Url ($base + '/app') -CookieFile $cookie
  if ($app.code -lt 200 -or $app.code -ge 400) {
    $moduleRows.Add([pscustomobject]@{ role=$r.role; module='(login/app)'; status='FAIL'; http=$app.code; detail='No carga /app' })
    continue
  }
  $mods = [regex]::Matches($app.body,'app\?m=([a-zA-Z0-9_]+)') | ForEach-Object { $_.Groups[1].Value } | Select-Object -Unique
  if (-not $mods -or $mods.Count -eq 0) {
    $moduleRows.Add([pscustomobject]@{ role=$r.role; module='(sidebar)'; status='FAIL'; http=200; detail='Sin modulos en sidebar' })
    continue
  }
  foreach ($m in $mods) {
    $resp = Curl-Call -Url ($base + '/app?m=' + $m) -CookieFile $cookie
    $ok = ($resp.code -ge 200 -and $resp.code -lt 400)
    $moduleRows.Add([pscustomobject]@{ role=$r.role; module=$m; status=($(if($ok){'PASS'}else{'FAIL'})); http=$resp.code; detail=($(if($ok){'Carga modulo ok'}else{'Error al cargar'})) })
  }
}

try {
  $ck = Login-Role 'venta_demo' '123456' 'venta_crud'
  $seed = 'ZZ_QA_CLI_' + (Get-Date -Format 'yyyyMMddHHmmss')
  $cr = Curl-Call -Url ($base + '/api/venta/clientes') -Method 'POST' -CookieFile $ck -Body (@{ nombre=$seed; telefono='5511111111'; correo=($seed + '@mail.test'); direccion='QA' } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $ls = Curl-Call -Url ($base + '/api/venta/clientes') -CookieFile $ck
  $cli = $null; if($ls.json -and $ls.json.clientes){ $cli = $ls.json.clientes | Where-Object { $_.nombre -eq $seed } | Select-Object -First 1 }
  if(-not $cli){ throw 'No se encontro cliente creado en la lista' }
  $up = Curl-Call -Url ($base + '/api/venta/clientes') -Method 'POST' -CookieFile $ck -Body (@{ id=$cli.id; nombre=($seed + '_UPD'); telefono='5522222222'; correo=($seed + 'u@mail.test'); direccion='QA2' } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $del = Curl-Call -Url ($base + '/api/venta/clientes/' + $cli.id) -Method 'DELETE' -CookieFile $ck
  $opRows.Add([pscustomobject]@{ area='VENTA'; test='Clientes CRUD'; status=($(if($cr.code -eq 200 -and $up.code -eq 200 -and $del.code -eq 200){'PASS'}else{'FAIL'})); detail=('create=' + $cr.code + ', update=' + $up.code + ', delete=' + $del.code + ', id=' + $cli.id) })
} catch { $opRows.Add([pscustomobject]@{ area='VENTA'; test='Clientes CRUD'; status='FAIL'; detail=$_.Exception.Message }) }

try {
  $ck = Login-Role 'lab_demo' '123456' 'lab_crud'
  $seed = 'ZZ_QA_FORM_' + (Get-Date -Format 'yyyyMMddHHmmss')
  $cr = Curl-Call -Url ($base + '/api/laboratorio/formulas') -Method 'POST' -CookieFile $ck -Body (@{ id=0; nombreFormula=$seed; arena=1; grava=1; cemento=1; agua=1; aditivo1=0; aditivo2=0; aditivo3=0; precio=123 } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $ls = Curl-Call -Url ($base + '/api/laboratorio/formulas') -CookieFile $ck
  $f = $null; if($ls.json -and $ls.json.formulas){ $f = $ls.json.formulas | Where-Object { $_.nombreFormula -eq $seed } | Select-Object -First 1 }
  if(-not $f){ throw 'No se encontro formula creada en la lista' }
  $up = Curl-Call -Url ($base + '/api/laboratorio/formulas') -Method 'POST' -CookieFile $ck -Body (@{ id=$f.id; nombreFormula=($seed + '_UPD'); arena=1; grava=1; cemento=1; agua=1; aditivo1=0; aditivo2=0; aditivo3=0; precio=150 } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $del = Curl-Call -Url ($base + '/api/laboratorio/formulas/' + $f.id) -Method 'DELETE' -CookieFile $ck
  $opRows.Add([pscustomobject]@{ area='LABORATORIO'; test='Formulas CRUD'; status=($(if($cr.code -eq 200 -and $up.code -eq 200 -and $del.code -eq 200){'PASS'}else{'FAIL'})); detail=('create=' + $cr.code + ', update=' + $up.code + ', delete=' + $del.code + ', id=' + $f.id) })
} catch { $opRows.Add([pscustomobject]@{ area='LABORATORIO'; test='Formulas CRUD'; status='FAIL'; detail=$_.Exception.Message }) }

try {
  $ck = Login-Role 'gerente_demo' '123456' 'gerente_crud'
  $seed = 'ZZ_QA_PER_' + (Get-Date -Format 'yyyyMMddHHmmss')
  $cr = Curl-Call -Url ($base + '/gerente/personal/agregar') -Method 'POST' -CookieFile $ck -Body (@{ nombreCompleto=$seed; puesto='QA'; telefono='5533333333'; seguroSocial='QA-SS'; planta='1'; estado='ACTIVO'; edad=30; rfc='XAXX010101000'; curp='XEXX010101HDFXXX09' } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $ls = Curl-Call -Url ($base + '/api/gerente/personal') -CookieFile $ck
  $p = $null; if($ls.json -and $ls.json.personal){ $p = $ls.json.personal | Where-Object { $_.nombreCompleto -eq $seed } | Select-Object -First 1 }
  if(-not $p){ throw 'No se encontro personal creado en la lista' }
  $up = Curl-Call -Url ($base + '/gerente/personal/actualizar') -Method 'POST' -CookieFile $ck -Body (@{ id=$p.id; nombreCompleto=($seed + '_UPD'); puesto='QA2'; telefono='5544444444'; seguroSocial='QA-SS2'; planta='1'; estado='ACTIVO'; edad=31; rfc='XAXX010101000'; curp='XEXX010101HDFXXX09' } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $del = Curl-Call -Url ($base + '/gerente/personal/eliminar') -Method 'POST' -CookieFile $ck -Body (@{ id=$p.id } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
  $opRows.Add([pscustomobject]@{ area='GERENTE'; test='Personal CRUD'; status=($(if($cr.code -eq 200 -and $up.code -eq 200 -and $del.code -eq 200){'PASS'}else{'FAIL'})); detail=('create=' + $cr.code + ', update=' + $up.code + ', delete=' + $del.code + ', id=' + $p.id) })
} catch { $opRows.Add([pscustomobject]@{ area='GERENTE'; test='Personal CRUD'; status='FAIL'; detail=$_.Exception.Message }) }

try {
  $ck = Login-Role 'comprador_demo' '123456' 'comprador_crud'
  $cat = Curl-Call -Url ($base + '/api/erp/modulos/catalogos/operacion') -CookieFile $ck
  $prov = $null; $mat = $null
  if($cat.json){ if($cat.json.proveedores){$prov=$cat.json.proveedores|Select-Object -First 1}; if($cat.json.materiales){$mat=$cat.json.materiales|Select-Object -First 1} }
  if(-not $prov -or -not $mat){
    $opRows.Add([pscustomobject]@{ area='COMPRADOR'; test='Ordenes create/delete'; status='FAIL'; detail='Catalogos incompletos (proveedores/materiales vacios)' })
  } else {
    $cr = Curl-Call -Url ($base + '/api/comprador/ordenes') -Method 'POST' -CookieFile $ck -Body (@{ proveedorId=$prov.id; materialId=$mat.id; cantidad=1; fechaOrden=(Get-Date -Format 'yyyy-MM-dd') } | ConvertTo-Json -Compress) -Headers @{ 'Content-Type'='application/json' }
    $ls = Curl-Call -Url ($base + '/api/comprador/ordenes') -CookieFile $ck
    $ord = $null; if($ls.json -and $ls.json.ordenes){ $ord = $ls.json.ordenes | Sort-Object id -Descending | Select-Object -First 1 }
    if(-not $ord){ throw 'No se encontro orden creada en la lista' }
    $del = Curl-Call -Url ($base + '/api/comprador/ordenes/' + $ord.id) -Method 'DELETE' -CookieFile $ck
    $opRows.Add([pscustomobject]@{ area='COMPRADOR'; test='Ordenes create/delete'; status=($(if($cr.code -eq 200 -and $del.code -eq 200){'PASS'}else{'FAIL'})); detail=('create=' + $cr.code + ', delete=' + $del.code + ', id=' + $ord.id) })
  }
} catch { $opRows.Add([pscustomobject]@{ area='COMPRADOR'; test='Ordenes create/delete'; status='FAIL'; detail=$_.Exception.Message }) }

try {
  $ck = Login-Role 'admin_demo' '123456' 'admin_exp'
  $pdf = Curl-Call -Url ($base + '/admin/exportarPedidos?formato=pdf') -CookieFile $ck
  $xls = Curl-Call -Url ($base + '/admin/exportarPedidos?formato=excel') -CookieFile $ck
  $opRows.Add([pscustomobject]@{ area='ADMIN'; test='Exportar pedidos (PDF/EXCEL)'; status=($(if($pdf.code -eq 200 -and $xls.code -eq 200){'PASS'}else{'FAIL'})); detail=('pdf=' + $pdf.code + ', excel=' + $xls.code) })
} catch { $opRows.Add([pscustomobject]@{ area='ADMIN'; test='Exportar pedidos (PDF/EXCEL)'; status='FAIL'; detail=$_.Exception.Message }) }

try {
  $ck = Login-Role 'conta_demo' '123456' 'conta_exp'
  $pdf = Curl-Call -Url ($base + '/contaduria/notaVenta/exportar/pdf') -CookieFile $ck
  $xls = Curl-Call -Url ($base + '/contaduria/notaVenta/exportar/excel') -CookieFile $ck
  $opRows.Add([pscustomobject]@{ area='CONTADURIA'; test='Exportar notas (PDF/EXCEL)'; status=($(if($pdf.code -eq 200 -and $xls.code -eq 200){'PASS'}else{'FAIL'})); detail=('pdf=' + $pdf.code + ', excel=' + $xls.code) })
} catch { $opRows.Add([pscustomobject]@{ area='CONTADURIA'; test='Exportar notas (PDF/EXCEL)'; status='FAIL'; detail=$_.Exception.Message }) }

$summary = [pscustomobject]@{
  timestamp=(Get-Date).ToString('yyyy-MM-dd HH:mm:ss'); baseUrl=$base
  totalModules=$moduleRows.Count; modulesPass=($moduleRows|Where-Object{$_.status -eq 'PASS'}).Count; modulesFail=($moduleRows|Where-Object{$_.status -eq 'FAIL'}).Count
  totalOps=$opRows.Count; opsPass=($opRows|Where-Object{$_.status -eq 'PASS'}).Count; opsFail=($opRows|Where-Object{$_.status -eq 'FAIL'}).Count
}
$out = [pscustomobject]@{ summary=$summary; moduleChecks=$moduleRows; operationChecks=$opRows }

$jsonPath = Join-Path $docsDir ('reporte_pruebas_modulos_' + $ts + '.json')
$htmlPath = Join-Path $docsDir ('reporte_pruebas_modulos_' + $ts + '.html')
$out | ConvertTo-Json -Depth 8 | Set-Content -Encoding UTF8 $jsonPath

function C([string]$s){ if($s -eq 'PASS'){'#0f9d58'}else{'#d93025'} }
$moduleTr = ($moduleRows | ForEach-Object { '<tr><td>'+$_.role+'</td><td>'+$_.module+'</td><td style="color:'+ (C $_.status) +';font-weight:700">'+$_.status+'</td><td>'+$_.http+'</td><td>'+[System.Web.HttpUtility]::HtmlEncode($_.detail)+'</td></tr>' }) -join "`n"
$opsTr = ($opRows | ForEach-Object { '<tr><td>'+$_.area+'</td><td>'+$_.test+'</td><td style="color:'+ (C $_.status) +';font-weight:700">'+$_.status+'</td><td>'+[System.Web.HttpUtility]::HtmlEncode($_.detail)+'</td></tr>' }) -join "`n"

@"
<!doctype html><html lang='es'><head><meta charset='utf-8'><title>Reporte pruebas modulos $ts</title>
<style>body{font-family:Segoe UI,Arial,sans-serif;background:#f5f7fb;color:#1f2937;padding:20px}.card{background:#fff;border:1px solid #d9e2ef;border-radius:12px;padding:14px 16px;margin-bottom:16px}table{width:100%;border-collapse:collapse;background:#fff}th,td{border:1px solid #e5eaf3;padding:8px 10px;text-align:left;font-size:13px}th{background:#edf3ff}.small{color:#6b7280;font-size:12px}</style>
</head><body>
<div class='card'><h2>Reporte de Pruebas por Modulo/Sesion</h2><div class='small'>Fecha: $($summary.timestamp) | Base URL: $($summary.baseUrl)</div><p><b>Modulos:</b> PASS $($summary.modulesPass) / $($summary.totalModules) | FAIL $($summary.modulesFail)</p><p><b>Operaciones (CRUD/Export):</b> PASS $($summary.opsPass) / $($summary.totalOps) | FAIL $($summary.opsFail)</p></div>
<div class='card'><h3>1) Navegacion por modulo</h3><table><thead><tr><th>Sesion</th><th>Modulo</th><th>Status</th><th>HTTP</th><th>Detalle</th></tr></thead><tbody>
$moduleTr
</tbody></table></div>
<div class='card'><h3>2) Operaciones visibles en BD</h3><table><thead><tr><th>Area</th><th>Prueba</th><th>Status</th><th>Detalle</th></tr></thead><tbody>
$opsTr
</tbody></table></div>
</body></html>
"@ | Set-Content -Encoding UTF8 $htmlPath

$reportDirWeb = 'C:\xampp\tomcat\webapps\ConcreteraUX\resources\reports'
if (!(Test-Path $reportDirWeb)) { New-Item -ItemType Directory -Path $reportDirWeb | Out-Null }
Copy-Item $htmlPath (Join-Path $reportDirWeb ('reporte_pruebas_modulos_' + $ts + '.html')) -Force
Copy-Item $jsonPath (Join-Path $reportDirWeb ('reporte_pruebas_modulos_' + $ts + '.json')) -Force
Copy-Item $htmlPath (Join-Path $reportDirWeb 'reporte_pruebas_modulos_latest.html') -Force
Copy-Item $jsonPath (Join-Path $reportDirWeb 'reporte_pruebas_modulos_latest.json') -Force

Write-Output ('HTML=' + $htmlPath)
Write-Output ('JSON=' + $jsonPath)
Write-Output ('WEB_HTML=http://localhost:8080/ConcreteraUX/resources/reports/reporte_pruebas_modulos_latest.html')
Write-Output ('WEB_JSON=http://localhost:8080/ConcreteraUX/resources/reports/reporte_pruebas_modulos_latest.json')
