$mod = Get-Content "docs\_tmp_module_audit.json" -Raw | ConvertFrom-Json
$ops = Get-Content "docs\_tmp_crud_smoke.json" -Raw | ConvertFrom-Json
$ts = Get-Date -Format "yyyyMMdd_HHmmss"

$sumMod = ($mod | Measure-Object -Property modules -Sum).Sum
$sumOk = ($mod | Measure-Object -Property ok -Sum).Sum
$sumFail = ($mod | Measure-Object -Property fail -Sum).Sum
$opsOk = ($ops | Where-Object { $_.status -eq "OK" }).Count
$opsFail = ($ops | Where-Object { $_.status -ne "OK" }).Count

$rowsMod = ($mod | ForEach-Object {
  $failColor = if ([int]$_.fail -gt 0) { "#d93025" } else { "#0f9d58" }
  "<tr><td>$($_.rol)</td><td>$($_.login)</td><td>$($_.modules)</td><td style='color:#0f9d58;font-weight:700'>$($_.ok)</td><td style='color:$failColor;font-weight:700'>$($_.fail)</td><td>$($_.failed)</td></tr>"
}) -join "`n"

$rowsOps = ($ops | ForEach-Object {
  $color = if ($_.status -eq "OK") { "#0f9d58" } else { "#d93025" }
  $detail = [System.Web.HttpUtility]::HtmlEncode($_.detail)
  "<tr><td>$($_.test)</td><td style='color:$color;font-weight:700'>$($_.status)</td><td>$detail</td></tr>"
}) -join "`n"

$html = @"
<!doctype html>
<html lang='es'>
<head>
  <meta charset='utf-8'>
  <title>Reporte pruebas modulos</title>
  <style>
    body { font-family: Segoe UI, Arial, sans-serif; background: #f5f7fb; color: #1f2937; padding: 20px; }
    .card { background: #fff; border: 1px solid #d9e2ef; border-radius: 12px; padding: 14px 16px; margin-bottom: 16px; }
    table { width: 100%; border-collapse: collapse; background: #fff; }
    th, td { border: 1px solid #e5eaf3; padding: 8px 10px; text-align: left; font-size: 13px; }
    th { background: #edf3ff; }
    .small { color: #6b7280; font-size: 12px; }
  </style>
</head>
<body>
  <div class='card'>
    <h2>Reporte Visible de Pruebas por Modulo/Sesion</h2>
    <div class='small'>Fecha: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') | Base URL: http://localhost:8080/ConcreteraUX</div>
    <p><b>Navegacion de modulos:</b> $sumOk / $sumMod OK, $sumFail FAIL</p>
    <p><b>Pruebas CRUD/Export:</b> $opsOk OK, $opsFail FAIL</p>
  </div>
  <div class='card'>
    <h3>1) Sesiones y modulos</h3>
    <table>
      <thead><tr><th>Sesion</th><th>Login</th><th>Modulos</th><th>OK</th><th>FAIL</th><th>Detalle FAIL</th></tr></thead>
      <tbody>
$rowsMod
      </tbody>
    </table>
  </div>
  <div class='card'>
    <h3>2) CRUD/Export (visible en BD)</h3>
    <table>
      <thead><tr><th>Prueba</th><th>Status</th><th>Detalle</th></tr></thead>
      <tbody>
$rowsOps
      </tbody>
    </table>
  </div>
</body>
</html>
"@

$htmlPath = "docs\reporte_pruebas_modulos_$ts.html"
$jsonPath = "docs\reporte_pruebas_modulos_$ts.json"

@{ module = $mod; ops = $ops } | ConvertTo-Json -Depth 8 | Set-Content -Encoding UTF8 $jsonPath
$html | Set-Content -Encoding UTF8 $htmlPath

$webDir = "C:\xampp\tomcat\webapps\ConcreteraUX\resources\reports"
if (!(Test-Path $webDir)) { New-Item -ItemType Directory -Path $webDir | Out-Null }
Copy-Item $htmlPath "$webDir\reporte_pruebas_modulos_latest.html" -Force
Copy-Item $jsonPath "$webDir\reporte_pruebas_modulos_latest.json" -Force

Write-Output ("HTML=" + (Resolve-Path $htmlPath))
Write-Output "WEB=http://localhost:8080/ConcreteraUX/resources/reports/reporte_pruebas_modulos_latest.html"
