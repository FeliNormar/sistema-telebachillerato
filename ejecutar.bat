@echo off
chcp 65001 > nul
title Sistema TEBA - Telebachillerato Nuevo Ixcatlan

echo ============================================================
echo  SISTEMA DE INSCRIPCIONES - TELEBACHILLERATO NUEVO IXCATLAN
echo  Clave: 30ETH0473K
echo ============================================================
echo.

REM ── Verificar Java ──────────────────────────────────────────
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java no encontrado.
    echo Descarga Java 17 desde: https://adoptium.net/
    pause
    exit /b 1
)

REM ── Verificar Maven ─────────────────────────────────────────
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Maven no encontrado.
    echo Descarga Maven desde: https://maven.apache.org/download.cgi
    echo O usa el wrapper: .\mvnw spring-boot:run
    pause
    exit /b 1
)

REM ── Crear directorio de datos ────────────────────────────────
if not exist "data" mkdir data
if not exist "C:\sistema-teba\inscripciones" mkdir "C:\sistema-teba\inscripciones"

REM ── Verificar PDF plantilla ──────────────────────────────────
if not exist "src\main\resources\solicitud_template.pdf" (
    echo [AVISO] No se encontro el archivo:
    echo   src\main\resources\solicitud_template.pdf
    echo.
    echo Copia el PDF original del formato TEBAEV a esa ruta
    echo antes de generar PDFs. El sistema puede arrancar de
    echo todas formas para probar el formulario web.
    echo.
    timeout /t 4 >nul
)

REM ── Compilar y arrancar ──────────────────────────────────────
echo Compilando... (primera vez puede tardar 2-3 min)
echo.

mvn spring-boot:run -q

echo.
echo El sistema se ha detenido.
pause
