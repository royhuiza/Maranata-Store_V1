# diagnostico.ps1 - Versión corregida
Write-Host "=== DIAGNOSTICO DE MARANATA STORE ===" -ForegroundColor Cyan

# 1. Verificar Docker
Write-Host "`n[1] Verificando Docker..." -ForegroundColor Yellow
try {
    $dockerVersion = docker --version 2>&1
    Write-Host "OK - Docker instalado" -ForegroundColor Green
} catch {
    Write-Host "ERROR - Docker no esta instalado" -ForegroundColor Red
}

# 2. Verificar contenedores
Write-Host "`n[2] Contenedores Docker..." -ForegroundColor Yellow
docker ps -a

# 3. Verificar puertos
Write-Host "`n[3] Verificando puertos importantes..." -ForegroundColor Yellow
$ports = @(8080, 8081, 8082, 8083, 8084, 8761, 8888)

foreach ($port in $ports) {
    $connection = Test-NetConnection -ComputerName localhost -Port $port -WarningAction SilentlyContinue -ErrorAction SilentlyContinue
    if ($connection.TcpTestSucceeded) {
        Write-Host "  Puerto $port - ABIERTO" -ForegroundColor Green
    } else {
        Write-Host "  Puerto $port - CERRADO" -ForegroundColor Red
    }
}

# 4. Verificar servicios HTTP
Write-Host "`n[4] Verificando servicios..." -ForegroundColor Yellow

# Probar Eureka
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8761/actuator/health" -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  OK - Eureka Server: ONLINE" -ForegroundColor Green
} catch {
    Write-Host "  ERROR - Eureka Server: OFFLINE" -ForegroundColor Red
}

# Probar Config Server
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8888/actuator/health" -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  OK - Config Server: ONLINE" -ForegroundColor Green
} catch {
    Write-Host "  ERROR - Config Server: OFFLINE" -ForegroundColor Red
}

# Probar API Gateway
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  OK - API Gateway: ONLINE" -ForegroundColor Green
} catch {
    Write-Host "  ERROR - API Gateway: OFFLINE" -ForegroundColor Red
}

# Probar ms-auth
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8084/actuator/health" -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  OK - ms-auth: ONLINE" -ForegroundColor Green
} catch {
    Write-Host "  ERROR - ms-auth: OFFLINE" -ForegroundColor Red
}

Write-Host "`n=== Diagnostico completado ===" -ForegroundColor Cyan