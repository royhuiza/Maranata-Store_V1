# compilar-todo.ps1 - Copia y pega TODO esto en PowerShell
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   COMPILANDO TODOS LOS SERVICIOS" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan

# Lista de servicios en orden
$services = @(
    "config-server",
    "eureka-server",
    "api-gateway",
    "ms-auth",
    "ms-cliente",
    "ms-producto",
    "ms-ventas"
)

$rootPath = "D:\ALEXS\Maranata-Store_V1\Maranata-Store_V1"

foreach ($service in $services) {
    Write-Host "`n[COMPILANDO] $service..." -ForegroundColor Yellow
    $servicePath = Join-Path $rootPath $service

    if (Test-Path $servicePath) {
        Set-Location $servicePath

        # Intentar con mvnw.cmd primero
        if (Test-Path "mvnw.cmd") {
            Write-Host "  Usando mvnw.cmd..." -ForegroundColor Gray
            $result = cmd /c "mvnw.cmd clean package -DskipTests 2>&1"
        } else {
            Write-Host "  Usando mvn..." -ForegroundColor Gray
            $result = cmd /c "mvn clean package -DskipTests 2>&1"
        }

        # Verificar si se creó el JAR
        $jarFile = Get-ChildItem -Path "target" -Filter "*.jar" -ErrorAction SilentlyContinue | Where-Object { $_.Name -notlike "*sources*" -and $_.Name -notlike "*original*" } | Select-Object -First 1

        if ($jarFile) {
            Write-Host "  ✓ $service compilado: $($jarFile.Name)" -ForegroundColor Green
        } else {
            Write-Host "  ✗ ERROR: No se pudo compilar $service" -ForegroundColor Red
            Write-Host "  Verifica que tienes Maven instalado o internet conectado" -ForegroundColor Red
        }
    } else {
        Write-Host "  ✗ No se encuentra la carpeta: $servicePath" -ForegroundColor Red
    }
}

Write-Host "`n=====================================" -ForegroundColor Cyan
Write-Host "   VERIFICANDO JARS CREADOS" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan

foreach ($service in $services) {
    $jarPath = Join-Path $rootPath "$service\target\*.jar"
    $jars = Get-ChildItem -Path (Join-Path $rootPath "$service\target") -Filter "*.jar" -ErrorAction SilentlyContinue | Where-Object { $_.Name -notlike "*sources*" -and $_.Name -notlike "*original*" }
    if ($jars) {
        Write-Host "  ✓ $service" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $service - JAR NO ENCONTRADO" -ForegroundColor Red
    }
}

Set-Location $rootPath
Write-Host "`nPresiona Enter para continuar con Docker..." -ForegroundColor Yellow
Read-Host

# Ahora levantar Docker
Write-Host "`n[LEVANTANDO DOCKER]" -ForegroundColor Cyan
Set-Location (Join-Path $rootPath "docker")
docker-compose build --no-cache
docker-compose up -d

Write-Host "`n=====================================" -ForegroundColor Green
Write-Host "   PROCESO COMPLETADO" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green