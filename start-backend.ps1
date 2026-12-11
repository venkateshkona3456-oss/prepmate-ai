# PrepMate AI — Interactive Backend Startup Script
$ErrorActionPreference = "Stop"

$envFile = Join-Path $PSScriptRoot ".env"
$javaExe = "C:\Program Files\Java\jdk-25.0.2\bin\java.exe"
$jarPath = Join-Path $PSScriptRoot "backend\target\prepmate-backend-1.0.0.jar"

if (-not (Test-Path $envFile)) {
    Write-Host "No .env file found. Let's configure MySQL & Gemini API once:" -ForegroundColor Cyan
    $dbUser = Read-Host "MySQL Username (press Enter for 'root')"
    if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = "root" }

    $secPass = Read-Host "MySQL Password for '$dbUser'" -AsSecureString
    $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secPass)
    $dbPass = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)

    $geminiKey = Read-Host "Google Gemini API Key (optional now, press Enter to skip)"

    @"
DB_URL=jdbc:mysql://localhost:3306/prepmate_ai?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=$dbUser
DB_PASSWORD=$dbPass
JWT_SECRET=PrepMateAISuperSecretKeyForJWTSigningMustBeAtLeast32BytesLong!
GEMINI_API_KEY=$geminiKey
GEMINI_MODEL=gemini-2.5-flash
ADMIN_EMAIL=admin@prepmate.ai
ADMIN_PASSWORD=Admin@123
"@ | Set-Content -Path $envFile -Encoding UTF8

    Write-Host "Saved configuration to .env" -ForegroundColor Green
}

if (-not (Test-Path $javaExe)) {
    $javaExe = "java"
}

Write-Host "Starting PrepMate AI Spring Boot Backend on http://localhost:8080 ..." -ForegroundColor Cyan
& $javaExe -jar $jarPath
