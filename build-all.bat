@echo off
echo =========================================
echo Maranata Store - Build all services
echo =========================================

REM Colores para output
set RED=[91m
set GREEN=[92m
set YELLOW=[93m
set NC=[0m

REM Lista de servicios
set services=config-server eureka-server api-gateway ms-auth ms-cliente ms-producto ms-ventas

REM Construir cada servicio
for %%s in (%services%) do (
    echo %%YELLOW%%Building %%s...%%NC%%
    cd %%s
    call mvn clean package -DskipTests
    if errorlevel 1 (
        echo %%RED%%✗ Failed to build %%s%%NC%%
        exit /b 1
    ) else (
        echo %%GREEN%%✓ %%s built successfully%%NC%%
    )
    cd ..
)

echo %%GREEN%%=========================================
echo All services built successfully!
echo =========================================%%NC%%
pause