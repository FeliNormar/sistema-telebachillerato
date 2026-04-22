# Launcher TEBA — arranca Spring Boot y abre ventana Edge modo app
$AppDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$Java   = Join-Path $AppDir "runtime\bin\javaw.exe"
$Jar    = Join-Path $AppDir "app\sistema-inscripciones-1.0.0.jar"
$Data   = Join-Path $AppDir "data"
$Log    = Join-Path $AppDir "teba.log"
$Port   = 8080
$URL    = "http://localhost:$Port"

# Crear carpeta data si no existe
if (-not (Test-Path $Data)) { New-Item -ItemType Directory -Path $Data | Out-Null }

# Verificar si ya está corriendo
$corriendo = $false
try {
    $resp = Invoke-WebRequest -Uri $URL -TimeoutSec 1 -UseBasicParsing -ErrorAction Stop
    $corriendo = $true
} catch {}

if (-not $corriendo) {
    # Arrancar Spring Boot en segundo plano (sin ventana de consola)
    $args = @(
        "-jar", $Jar,
        "--spring.datasource.url=jdbc:h2:file:$Data/teba_db",
        "--server.port=$Port",
        "--teba.pdf.output-dir=$AppDir/inscripciones"
    )
    Start-Process -FilePath $Java -ArgumentList $args `
        -WorkingDirectory $AppDir `
        -RedirectStandardOutput $Log `
        -RedirectStandardError "$Log.err" `
        -WindowStyle Hidden

    # Esperar hasta que el servidor responda (máx 40 seg)
    $intentos = 0
    do {
        Start-Sleep -Seconds 2
        $intentos++
        try {
            Invoke-WebRequest -Uri $URL -TimeoutSec 1 -UseBasicParsing -ErrorAction Stop | Out-Null
            $corriendo = $true
        } catch {}
    } while (-not $corriendo -and $intentos -lt 20)

    if (-not $corriendo) {
        [System.Windows.Forms.MessageBox]::Show(
            "El sistema no pudo iniciar.`nRevisa el archivo teba.log para más detalles.",
            "TEBA - Error", "OK", "Error")
        exit 1
    }
}

# Abrir en Edge modo App (ventana sin pestañas ni barra URL)
$Edge = "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe"
if (-not (Test-Path $Edge)) { $Edge = "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe" }

if (Test-Path $Edge) {
    Start-Process $Edge "--app=$URL --window-size=1280,800 --window-position=80,40 --no-first-run --disable-extensions"
} else {
    # Fallback Chrome
    $Chrome = "$env:ProgramFiles\Google\Chrome\Application\chrome.exe"
    if (-not (Test-Path $Chrome)) { $Chrome = "${env:ProgramFiles(x86)}\Google\Chrome\Application\chrome.exe" }
    if (Test-Path $Chrome) {
        Start-Process $Chrome "--app=$URL --window-size=1280,800"
    } else {
        Start-Process $URL
    }
}
