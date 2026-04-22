@echo off
setlocal
title Empaquetando Sistema TEBA...

echo.
echo  Empaquetando Sistema TEBA Inscripciones...
echo  ============================================================

set "BASE=%~dp0"
set "JAR=%BASE%target\sistema-inscripciones-1.0.0.jar"
set "CSC=C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
set "JLINK=C:\Program Files\Java\jdk-25\bin\jlink.exe"
set "FINAL=%BASE%dist-final\TEBA Inscripciones"
set "ZIP=%BASE%TEBA-Inscripciones-v1.0.zip"

:: ── 1. Compilar JAR ──────────────────────────────────────────────────
echo  [1/5] Compilando JAR...
call mvn package -DskipTests -q
if %errorlevel% neq 0 ( echo  ERROR al compilar. & pause & exit /b 1 )

:: ── 2. Generar ICO desde PNG ─────────────────────────────────────────
echo  [2/5] Generando icono...
powershell -NoProfile -ExecutionPolicy Bypass -File "%BASE%launcher\generar-ico.ps1" 2>nul
if not exist "%BASE%launcher\TEBA.ico" (
    echo  AVISO: No se pudo generar el icono. Continuando sin icono personalizado.
)

:: ── 3. Compilar launcher .exe ─────────────────────────────────────────
echo  [3/5] Compilando launcher .exe...
set "ICON_OPT="
if exist "%BASE%launcher\TEBA.ico" set "ICON_OPT=/win32icon:"%BASE%launcher\TEBA.ico""
"%CSC%" /target:winexe /platform:x64 /optimize+ %ICON_OPT% ^
  /reference:"C:\Windows\Microsoft.NET\Framework64\v4.0.30319\System.Windows.Forms.dll" ^
  /out:"%BASE%launcher\TEBA-launcher.exe" ^
  "%BASE%launcher\TebaLauncher.cs"
if %errorlevel% neq 0 ( echo  ERROR al compilar launcher. & pause & exit /b 1 )

:: ── 4. Generar JRE embebido ───────────────────────────────────────────
echo  [4/5] Generando JRE embebido...
set "RUNTIME=%BASE%dist-final\TEBA Inscripciones\runtime"
if exist "%RUNTIME%" rmdir /s /q "%RUNTIME%"
"%JLINK%" --no-header-files --no-man-pages ^
  --add-modules java.base,java.desktop,java.logging,java.management,java.naming,java.net.http,java.security.jgss,java.sql,java.xml,jdk.crypto.ec,jdk.unsupported ^
  --output "%RUNTIME%"
if %errorlevel% neq 0 ( echo  ERROR en jlink. & pause & exit /b 1 )

:: ── 5. Armar carpeta final y ZIP ─────────────────────────────────────
echo  [5/5] Armando paquete final...
if exist "%BASE%dist-final" rmdir /s /q "%BASE%dist-final"
mkdir "%FINAL%\app"
mkdir "%FINAL%\data"

copy /Y "%BASE%launcher\TEBA-launcher.exe" "%FINAL%\TEBA Inscripciones.exe" >nul
copy /Y "%JAR%" "%FINAL%\app\" >nul

:: Regenerar JRE en la carpeta correcta
"%JLINK%" --no-header-files --no-man-pages ^
  --add-modules java.base,java.desktop,java.logging,java.management,java.naming,java.net.http,java.security.jgss,java.sql,java.xml,jdk.crypto.ec,jdk.unsupported ^
  --output "%FINAL%\runtime"

if exist "%BASE%data\teba_db.mv.db" (
    copy /Y "%BASE%data\teba_db.mv.db" "%FINAL%\data\" >nul
    echo  Base de datos incluida.
)

if exist "%ZIP%" del /f /q "%ZIP%"
powershell -NoProfile -Command "Compress-Archive -Path '%FINAL%' -DestinationPath '%ZIP%' -Force"

echo.
echo  ============================================================
echo   LISTO: TEBA-Inscripciones-v1.0.zip
echo.
echo   Contenido:
echo   TEBA Inscripciones\
echo     TEBA Inscripciones.exe  ^<-- doble clic para abrir
echo     app\                    ^<-- JAR de la aplicacion
echo     runtime\                ^<-- Java embebido
echo     data\                   ^<-- Base de datos
echo  ============================================================
echo.
start "" explorer "%BASE%"
endlocal
pause
