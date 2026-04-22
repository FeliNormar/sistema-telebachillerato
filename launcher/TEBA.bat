@echo off
setlocal

:: ── Directorio donde está este .bat ──────────────────────────────────
set "BASE=%~dp0"
set "JAR=%BASE%app\sistema-inscripciones-1.0.0.jar"
set "DATA=%BASE%data"
set "JAVA=%BASE%runtime\bin\java.exe"
set "URL=http://localhost:8080"

:: ── Usar Java embebido si existe, si no el del sistema ───────────────
if not exist "%JAVA%" (
    set "JAVA=java"
)

:: ── Crear carpeta de datos si no existe ──────────────────────────────
if not exist "%DATA%" mkdir "%DATA%"

:: ── Verificar si ya hay una instancia corriendo ──────────────────────
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>&1
if %errorlevel%==0 (
    echo El sistema ya esta corriendo. Abriendo ventana...
    goto :abrir_ventana
)

:: ── Arrancar Spring Boot en segundo plano ────────────────────────────
echo Iniciando Sistema TEBA...
start "" /B "%JAVA%" -jar "%JAR%" --spring.datasource.url=jdbc:h2:file:"%DATA%/teba_db" --server.port=8080 >"%BASE%teba.log" 2>&1

:: ── Esperar a que el servidor esté listo (máx 30 seg) ────────────────
echo Esperando que el servidor inicie...
set /a intentos=0
:esperar
timeout /t 2 /nobreak >nul
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>&1
if %errorlevel%==0 goto :abrir_ventana
set /a intentos+=1
if %intentos% lss 15 goto :esperar
echo ERROR: El servidor no respondio. Revisa teba.log
pause
exit /b 1

:abrir_ventana
:: ── Abrir en Edge modo App (ventana sin pestañas ni barra URL) ───────
set "EDGE=%ProgramFiles(x86)%\Microsoft\Edge\Application\msedge.exe"
if not exist "%EDGE%" set "EDGE=%ProgramFiles%\Microsoft\Edge\Application\msedge.exe"

if exist "%EDGE%" (
    start "" "%EDGE%" --app="%URL%" --window-size=1280,800 --window-position=100,50 --no-first-run --disable-extensions
) else (
    :: Fallback: Chrome modo app
    set "CHROME=%ProgramFiles%\Google\Chrome\Application\chrome.exe"
    if not exist "%CHROME%" set "CHROME=%ProgramFiles(x86)%\Google\Chrome\Application\chrome.exe"
    if exist "%CHROME%" (
        start "" "%CHROME%" --app="%URL%" --window-size=1280,800
    ) else (
        :: Último recurso: navegador por defecto
        start "" "%URL%"
    )
)

endlocal
