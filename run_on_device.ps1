# Mindful Momentum — Install, Test & Launch Script (Windows PowerShell)
param(
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$Adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
$Apk = Join-Path $ProjectRoot "app\build\outputs\apk\debug\app-debug.apk"

if (-not (Test-Path $Adb)) {
    Write-Error "adb.exe not found at $Adb. Install Android SDK Platform-Tools first."
}

if (-not $SkipBuild) {
    Write-Host "Building debug APK..." -ForegroundColor Cyan
    Push-Location $ProjectRoot
    & .\gradlew.bat :app:assembleDebug
    Pop-Location
}

Write-Host "Checking connected devices..." -ForegroundColor Cyan
& $Adb devices
Write-Host "Installing $Apk ..." -ForegroundColor Cyan
& $Adb install -r $Apk

Write-Host "Launching Mindful Momentum..." -ForegroundColor Green
& $Adb shell am start -n "com.mindfulmomentum.app.debug/com.mindfulmomentum.app.MainActivity"
