$ErrorActionPreference = "Stop"
$base = "http://localhost:8080/ConcreteraUX"

function Login([string]$user, [string]$pass, [string]$tag) {
  $ck = Join-Path $PSScriptRoot ("_ck_" + $tag + ".txt")
  if (Test-Path $ck) { Remove-Item $ck -Force }
  & curl.exe -sS -c $ck -d ("username=" + $user + "&password=" + $pass) ($base + "/autenticar") | Out-Null
  return $ck
}

function HttpCode([string]$url, [string]$cookieFile) {
  return [int](& curl.exe -sS -o NUL -w "%{http_code}" -b $cookieFile $url)
}

$notaId = 41
$formulaId = 37
$entradaId = 7
$mantId = 7

$ckVenta = Login "venta_demo" "123456" "venta"
$ckGer = Login "gerente_demo" "123456" "gerente"
$ckConta = Login "conta_demo" "123456" "conta"

# crear pago de prueba para tener recibo PDF
$tmpBody = Join-Path $PSScriptRoot "_tmp_pago.json"
@{
  notaVentaId = $notaId
  monto = 100
  metodoPago = "Transferencia"
  referencia = "VALIDA-PDF"
} | ConvertTo-Json -Compress | Set-Content -Path $tmpBody -Encoding UTF8
& curl.exe -sS -b $ckVenta -H "Content-Type: application/json" --data-binary ("@" + $tmpBody) ($base + "/api/venta/pagos") | Out-Null
Remove-Item $tmpBody -Force -ErrorAction SilentlyContinue

$mysql = "C:\xampp\mysql\bin\mysql.exe"
$pagoId = [int](& $mysql -N -uroot -D concretera2_db -e ("SELECT id FROM pagos WHERE nota_venta_id = " + $notaId + " ORDER BY id DESC LIMIT 1;"))

$out = [ordered]@{
  nota_pdf = HttpCode ($base + "/api/venta/notas/" + $notaId + "/pdf") $ckVenta
  venta_pdf = HttpCode ($base + "/api/venta/ventas/" + $notaId + "/pdf") $ckVenta
  recibo_pdf = HttpCode ($base + "/api/venta/pagos/recibo/" + $pagoId + "/pdf") $ckVenta
  surtido_pdf = HttpCode ($base + "/api/gerente/produccion/surtido/ficha?notaVentaId=" + $notaId + "&formulaId=" + $formulaId + "&volumenM3=1.25&destino=Obra+QA&firmaGerente=FG&firmaContador=FC") $ckGer
  entrada_pdf = HttpCode ($base + "/api/gerente/entradas/" + $entradaId + "/pdf") $ckGer
  mantenimiento_pdf = HttpCode ($base + "/api/mantenimiento/solicitudes/" + $mantId + "/ficha") $ckConta
}

$json = $out | ConvertTo-Json -Compress
Write-Output $json
