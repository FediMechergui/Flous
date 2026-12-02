$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
# JDK 17+ (Android Studio provides one in its jbr directory).
if (-not $env:JAVA_HOME) {
    $jbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
    if (Test-Path (Join-Path $jbr 'bin\java.exe')) { $env:JAVA_HOME = $jbr }
}
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;$env:Path" }
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Installez Android Studio ou un JDK 17/21.' }
# SDK Android 35 via Android Studio > SDK Manager.
if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT -and -not (Test-Path 'local.properties')) {
    $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
    if (-not (Test-Path $sdk)) { throw 'SDK Android introuvable. Installez Android Studio et Android SDK Platform 35.' }
    $env:ANDROID_HOME = $sdk
}
# Le wrapper vérifie la distribution avant de compiler.
& .\gradlew.bat assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'La compilation a échoué.' }
Copy-Item 'app\build\outputs\apk\debug\app-debug.apk' 'Flous-debug.apk' -Force
Write-Host "APK : $PSScriptRoot\Flous-debug.apk" -ForegroundColor Green
