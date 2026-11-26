param(
  [string]$Root = "c:\Users\zedmo\OneDrive\Documents\SISTEMAS\ConcreteraNUEVO\ConcreteraVS"
)

$spaFiles = @(
  "web/resources/pages/js/admin/spa.js",
  "web/resources/pages/js/comprador/spa.js",
  "web/resources/pages/js/contaduria/spa.js",
  "web/resources/pages/js/gerente/spa.js",
  "web/resources/pages/js/laboratorio/spa.js",
  "web/resources/pages/js/logistica/spa.js",
  "web/resources/pages/js/venta/spa.js"
) | ForEach-Object { Join-Path $Root $_ } | Where-Object { Test-Path $_ }

$rows = New-Object System.Collections.Generic.List[object]

foreach ($file in $spaFiles) {
  $txt = Get-Content $file -Raw

  $funcMatches = [regex]::Matches($txt, "async\s+function\s+(render[\w]+)\s*\(")
  $funcNames = @()
  foreach ($m in $funcMatches) { $funcNames += $m.Groups[1].Value }

  foreach ($fn in $funcNames) {
    $start = $txt.IndexOf("async function " + $fn + "(")
    if ($start -lt 0) { continue }

    $next = $txt.Length
    foreach ($other in $funcNames) {
      if ($other -eq $fn) { continue }
      $idx = $txt.IndexOf("async function " + $other + "(", $start + 1)
      if ($idx -gt $start -and $idx -lt $next) { $next = $idx }
    }
    $block = $txt.Substring($start, $next - $start)

    $hasCreate = ($block -match 'btnNueva|btnAdd|Nuevo|Nueva|method:\s*"POST"|method:\s*''POST''')
    $hasEdit = ($block -match 'js-edit|Editar')
    $hasDelete = ($block -match 'js-del|Eliminar|method:\s*"DELETE"|method:\s*''DELETE''')
    $hasExport = ($block -match 'bindExport|btnExp|Export|export')
    $hasPdf = ($block -match 'window\.open\(.*pdf|js-pdf|Ver factura|Ver venta|Ver cotizacion')

    $crud = if ($hasCreate -and $hasEdit -and $hasDelete) { "CRUD completo" }
            elseif ($hasCreate -and $hasDelete -and -not $hasEdit) { "Create/Delete" }
            elseif ($hasCreate -and -not $hasEdit -and -not $hasDelete) { "Solo Create" }
            elseif (-not $hasCreate -and -not $hasEdit -and -not $hasDelete) { "Solo consulta" }
            else { "Parcial" }

    $rows.Add([pscustomobject]@{
      Archivo = $file.Replace($Root + "\\", "")
      Modulo = $fn
      Crud = $crud
      Agregar = $hasCreate
      Editar = $hasEdit
      Eliminar = $hasDelete
      Exportar = $hasExport
      PDF = $hasPdf
    }) | Out-Null
  }
}

$now = Get-Date -Format "yyyyMMdd_HHmmss"
$docs = Join-Path $Root "docs"
if (!(Test-Path $docs)) { New-Item -ItemType Directory -Path $docs | Out-Null }
$out = Join-Path $docs ("auditoria_crud_ui_" + $now + ".md")

$sb = New-Object System.Text.StringBuilder
[void]$sb.AppendLine("# Auditoria UI CRUD por Modulo")
[void]$sb.AppendLine("")
[void]$sb.AppendLine("Fecha: " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss"))
[void]$sb.AppendLine("")
[void]$sb.AppendLine("Alcance: analisis estatico de SPA y sidebar (interfaz).")
[void]$sb.AppendLine("Nota: servidor local no disponible durante esta ejecucion, no se hicieron clics E2E reales.")
[void]$sb.AppendLine("")
[void]$sb.AppendLine("| Archivo | Modulo | CRUD | Agregar | Editar | Eliminar | Exportar | PDF |")
[void]$sb.AppendLine("|---|---|---|---:|---:|---:|---:|---:|")
foreach ($r in $rows | Sort-Object Archivo, Modulo) {
  [void]$sb.AppendLine("| " + $r.Archivo + " | " + $r.Modulo + " | " + $r.Crud + " | " + $(if($r.Agregar){"Si"}else{"No"}) + " | " + $(if($r.Editar){"Si"}else{"No"}) + " | " + $(if($r.Eliminar){"Si"}else{"No"}) + " | " + $(if($r.Exportar){"Si"}else{"No"}) + " | " + $(if($r.PDF){"Si"}else{"No"}) + " |")
}

$byCrud = $rows | Group-Object Crud | Sort-Object Name
[void]$sb.AppendLine("")
[void]$sb.AppendLine("## Resumen")
foreach ($g in $byCrud) {
  [void]$sb.AppendLine("- " + $g.Name + ": " + $g.Count)
}

Set-Content -Path $out -Value $sb.ToString() -Encoding UTF8
Write-Output $out
