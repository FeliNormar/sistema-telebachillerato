@echo off
setlocal
title Instalador - Sistema TEBA Inscripciones

echo.
echo  ============================================================
echo   Sistema de Inscripciones - Telebachillerato Nuevo Ixcatlan
echo   Clave: 30ETH0473K  ^|  Playa Vicente, Veracruz
echo  ============================================================
echo.

:: ── Verificar permisos de administrador ──────────────────────────────
net session >nul 2>&1
if %errorlevel% neq 0 (
    echo  Se necesitan permisos de administrador.
    echo  Haz clic derecho en instalar.bat y elige "Ejecutar como administrador"
    pause
    exit /b 1
)

:: ── Directorio de instalación ─────────────────────────────────────────
set "INSTALL_DIR=C:\TEBA-Inscripciones"
echo  Instalando en: %INSTALL_DIR%
echo.

:: ── Crear estructura de carpetas ─────────────────────────────────────
if not exist "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"
if not exist "%INSTALL_DIR%\app" mkdir "%INSTALL_DIR%\app"
if not exist "%INSTALL_DIR%\data" mkdir "%INSTALL_DIR%\data"

:: ── Copiar archivos ───────────────────────────────────────────────────
set "SRC=%~dp0"
echo  Copiando archivos de la aplicacion...
copy /Y "%SRC%app\sistema-inscripciones-1.0.0.jar" "%INSTALL_DIR%\app\" >nul
copy /Y "%SRC%TEBA.bat" "%INSTALL_DIR%\" >nul
copy /Y "%SRC%TEBA.ico" "%INSTALL_DIR%\" >nul 2>&1

:: ── Copiar JRE embebido si existe ────────────────────────────────────
if exist "%SRC%runtime" (
    echo  Copiando Java embebido...
    xcopy /E /I /Y "%SRC%runtime" "%INSTALL_DIR%\runtime" >nul
)

:: ── Copiar BD existente si hay ────────────────────────────────────────
if exist "%SRC%data\teba_db.mv.db" (
    echo  Copiando base de datos existente...
    copy /Y "%SRC%data\teba_db.mv.db" "%INSTALL_DIR%\data\" >nul
)

:: ── Crear acceso directo en Escritorio ───────────────────────────────
echo  Creando acceso directo en el Escritorio...
set "SHORTCUT=%PUBLIC%\Desktop\TEBA Inscripciones.lnk"
set "ICO=%INSTALL_DIR%\TEBA.ico"
if not exist "%ICO%" set "ICO=%INSTALL_DIR%\TEBA.bat"

powershell -NoProfile -Command ^
  "$ws = New-Object -ComObject WScript.Shell; ^
   $s = $ws.CreateShortcut('%SHORTCUT%'); ^
   $s.TargetPath = '%INSTALL_DIR%\TEBA.bat'; ^
   $s.WorkingDirectory = '%INSTALL_DIR%'; ^
   $s.IconLocation = '%ICO%'; ^
   $s.Description = 'Sistema de Inscripciones TEBA'; ^
   $s.WindowStyle = 7; ^
   $s.Save()"

:: ── Crear acceso directo en Menú Inicio ──────────────────────────────
set "STARTMENU=%ProgramData%\Microsoft\Windows\Start Menu\Programs\TEBA Inscripciones.lnk"
powershell -NoProfile -Command ^
  "$ws = New-Object -ComObject WScript.Shell; ^
   $s = $ws.CreateShortcut('%STARTMENU%'); ^
   $s.TargetPath = '%INSTALL_DIR%\TEBA.bat'; ^
   $s.WorkingDirectory = '%INSTALL_DIR%'; ^
   $s.IconLocation = '%ICO%'; ^
   $s.Description = 'Sistema de Inscripciones TEBA'; ^
   $s.WindowStyle = 7; ^
   $s.Save()"

echo.
echo  ============================================================
echo   Instalacion completada exitosamente.
echo.
echo   Acceso directo creado en el Escritorio:
echo   "TEBA Inscripciones"
echo.
echo   Para desinstalar: elimina la carpeta %INSTALL_DIR%
echo   y los accesos directos del Escritorio y Menu Inicio.
echo  ============================================================
echo.

set /p ABRIR="  Deseas abrir el sistema ahora? (S/N): "
if /i "%ABRIR%"=="S" (
    start "" "%INSTALL_DIR%\TEBA.bat"
)

endlocal
pause
