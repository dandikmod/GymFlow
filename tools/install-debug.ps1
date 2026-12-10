# Builds the debug APK, installs it on the connected device and launches it.
# Usage:  powershell -ExecutionPolicy Bypass -File tools\install-debug.ps1
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
if (-not (Test-Path $adb)) {
    $adb = "adb"
}

$devices = & $adb devices
$online = $devices | Select-String -Pattern "\sdevice$"
if (-not $online) {
    Write-Host "Cihaz bulunamadi. Telefonda USB hata ayiklamayi acin veya emulatoru baslatin." -ForegroundColor Red
    Write-Host "Bagli cihazlar:"
    $devices | ForEach-Object { Write-Host "  $_" }
    exit 1
}

Write-Host "Debug APK derleniyor..." -ForegroundColor Cyan
& .\gradlew.bat :app:assembleDebug --console=plain
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$apk = Join-Path $root "app\build\outputs\apk\debug\app-debug.apk"
Write-Host "Kuruluyor: $apk" -ForegroundColor Cyan
& $adb install -r $apk
if ($LASTEXITCODE -ne 0) {
    Write-Host "Kurulum basarisiz. Imza cakismasi varsa once eski paketi kaldirin:" -ForegroundColor Yellow
    Write-Host "  adb uninstall com.gymflow.app.debug"
    exit $LASTEXITCODE
}

& $adb shell am start -n com.gymflow.app.debug/com.gymflow.app.MainActivity | Out-Null
Write-Host "Hazir. Telefonda 'GymFlow Debug' simgesi acildi." -ForegroundColor Green
Write-Host "Gercek uygulama paketi: com.gymflow.app / test paketi: com.gymflow.app.debug"
