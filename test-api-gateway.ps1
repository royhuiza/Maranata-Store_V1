# test-api-gateway.ps1
$baseUrl = "http://localhost:8080"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "   Maranata Store - API Gateway Test" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# 1. Verificar Gateway
Write-Host "`n[1] Verificando API Gateway..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -ErrorAction Stop
    Write-Host "✓ Gateway está corriendo" -ForegroundColor Green
} catch {
    Write-Host "✗ Gateway no responde. Asegúrate de que esté corriendo." -ForegroundColor Red
    exit 1
}

# 2. Login
Write-Host "`n[2] Autenticando usuario..." -ForegroundColor Yellow
$loginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

try {
    $authResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" `
        -Method POST `
        -Body $loginBody `
        -ContentType "application/json" `
        -ErrorAction Stop

    $token = $authResponse.token
    Write-Host "✓ Login exitoso. Token: $($token.Substring(0, 50))..." -ForegroundColor Green
    Write-Host "  Usuario: $($authResponse.username)" -ForegroundColor Green
    Write-Host "  Roles: $($authResponse.roles -join ', ')" -ForegroundColor Green
} catch {
    Write-Host "✗ Error en login: $_" -ForegroundColor Red
    exit 1
}

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 3. Probar Clientes
Write-Host "`n[3] Probando endpoint de Clientes..." -ForegroundColor Yellow
try {
    $clientes = Invoke-RestMethod -Uri "$baseUrl/api/clientes" -Headers $headers -ErrorAction Stop
    Write-Host "✓ Clientes encontrados: $($clientes.Count)" -ForegroundColor Green
    $clientes | ForEach-Object {
        Write-Host "   - $($_.nombre) $($_.apellido) ($($_.email))" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ Error al listar clientes: $_" -ForegroundColor Red
}

# 4. Probar Productos
Write-Host "`n[4] Probando endpoint de Productos..." -ForegroundColor Yellow
try {
    $productos = Invoke-RestMethod -Uri "$baseUrl/api/productos" -Headers $headers -ErrorAction Stop
    Write-Host "✓ Productos encontrados: $($productos.Count)" -ForegroundColor Green
    $productos | ForEach-Object {
        Write-Host "   - $($_.nombre) - Stock: $($_.stock) - Precio: $$($_.precio)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ Error al listar productos: $_" -ForegroundColor Red
}

# 5. Probar Ventas
Write-Host "`n[5] Probando endpoint de Ventas..." -ForegroundColor Yellow
try {
    $ventas = Invoke-RestMethod -Uri "$baseUrl/api/ventas" -Headers $headers -ErrorAction Stop
    Write-Host "✓ Ventas encontradas: $($ventas.Count)" -ForegroundColor Green
    $ventas | ForEach-Object {
        Write-Host "   - Venta: $($_.codigoVenta) - Total: $$($_.total) - Estado: $($_.estado)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ Error al listar ventas: $_" -ForegroundColor Red
}

# 6. Crear una venta de prueba
Write-Host "`n[6] Creando venta de prueba..." -ForegroundColor Yellow
$ventaBody = @{
    clienteId = 1
    metodoPago = "EFECTIVO"
    observaciones = "Venta de prueba desde PowerShell"
    detalles = @(
        @{
            productoId = 1
            cantidad = 1
        }
    )
} | ConvertTo-Json -Depth 3

try {
    $nuevaVenta = Invoke-RestMethod -Uri "$baseUrl/api/ventas" `
        -Method POST `
        -Headers $headers `
        -Body $ventaBody `
        -ErrorAction Stop

    Write-Host "✓ Venta creada exitosamente!" -ForegroundColor Green
    Write-Host "   Código: $($nuevaVenta.codigoVenta)" -ForegroundColor Green
    Write-Host "   Total: $$($nuevaVenta.total)" -ForegroundColor Green
} catch {
    Write-Host "✗ Error al crear venta: $_" -ForegroundColor Red
}

Write-Host "`n======================================" -ForegroundColor Cyan
Write-Host "   Pruebas completadas!" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan