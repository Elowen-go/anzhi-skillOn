# Start NATAPP, read its public URL, and launch the backend with Alipay sandbox callback env vars.
#
# Usage:
#   1. Download natapp.exe to this directory.
#   2. Copy natapp-config.example.ini to natapp-config.ini and fill authtoken.
#      Or set NATAPP_AUTHTOKEN in your environment.
#   3. Run: .\update-natapp.ps1
#
# Make sure the NATAPP tunnel points to local port 8080 in the NATAPP dashboard.

param(
    [int]$BackendPort = 8080,
    [int]$FrontendPort = 5173,
    [string]$NatappExe = ".\natapp.exe",
    [string]$ConfigPath = ".\natapp-config.ini",
    [string]$Authtoken = $env:NATAPP_AUTHTOKEN,
    [switch]$SkipBackend
)

$ErrorActionPreference = "Stop"

function Write-Step($Message) {
    Write-Host $Message -ForegroundColor Cyan
}

function Ensure-NatappConfig {
    if (Test-Path $ConfigPath) {
        return
    }

    if ([string]::IsNullOrWhiteSpace($Authtoken)) {
        throw "Missing NATAPP config. Copy natapp-config.example.ini to natapp-config.ini and fill authtoken, or set NATAPP_AUTHTOKEN."
    }

    @"
[default]
authtoken=$Authtoken
log=none
loglevel=ERROR
"@ | Set-Content -Path $ConfigPath -Encoding UTF8 -NoNewline
}

function Get-NatappPublicUrl {
    $apiUrl = "http://127.0.0.1:4040/api/tunnels"
    $homeUrl = "http://127.0.0.1:4040/"

    for ($attempt = 1; $attempt -le 20; $attempt++) {
        try {
            $info = Invoke-RestMethod -Uri $apiUrl -TimeoutSec 2
            $urls = @($info.tunnels | ForEach-Object { $_.public_url } | Where-Object { $_ })
            $httpsUrl = $urls | Where-Object { $_ -like "https://*" } | Select-Object -First 1
            if ($httpsUrl) {
                return $httpsUrl.TrimEnd("/")
            }
            if ($urls.Count -gt 0) {
                return ($urls[0]).TrimEnd("/")
            }
        } catch {
            # Some NATAPP builds expose the web UI without the local tunnel JSON API.
        }

        try {
            $response = Invoke-WebRequest -Uri $homeUrl -TimeoutSec 2 -UseBasicParsing
            $matches = [regex]::Matches($response.Content, "https?://[^\s'""<>]+")
            $urls = @($matches | ForEach-Object { $_.Value.TrimEnd("/") } | Where-Object {
                $_ -notmatch "127\.0\.0\.1|localhost|natapp\.cn|bootstrap|jquery|favicon|css|js"
            })
            $httpsUrl = $urls | Where-Object { $_ -like "https://*" } | Select-Object -First 1
            if ($httpsUrl) {
                return $httpsUrl
            }
            if ($urls.Count -gt 0) {
                return $urls[0]
            }
        } catch {
            # NATAPP is probably still starting.
        }

        Start-Sleep -Seconds 1
    }

    throw "Could not read NATAPP public URL from 127.0.0.1:4040. Check whether NATAPP started and web_addr is enabled."
}

Write-Host "=== Start NATAPP and prepare Alipay sandbox callback ===" -ForegroundColor Green

if (-not (Test-Path $NatappExe)) {
    throw "natapp.exe was not found at $NatappExe. Download it from NATAPP and put it in this project root."
}

Ensure-NatappConfig

Write-Step "Starting NATAPP..."
Start-Process -FilePath $NatappExe -ArgumentList "-config=$ConfigPath" -WindowStyle Hidden | Out-Null

Write-Step "Waiting for NATAPP public URL..."
$publicUrl = Get-NatappPublicUrl
$notifyUrl = "$publicUrl/alipay/notify"
$returnUrl = "http://localhost:$FrontendPort/user/payment-result"

Write-Host ""
Write-Host "NATAPP public URL: $publicUrl" -ForegroundColor Green
Write-Host "Alipay notify_url: $notifyUrl" -ForegroundColor Yellow
Write-Host "Alipay return_url: $returnUrl" -ForegroundColor Yellow
Write-Host ""
Write-Host "Paste notify_url into the Alipay sandbox callback config if the tunnel domain changed." -ForegroundColor Gray

if ($SkipBackend) {
    return
}

Write-Step "Starting backend with Alipay callback environment variables..."
$env:SERVER_PORT = "$BackendPort"
$env:ALIPAY_NOTIFY_URL = $notifyUrl
$env:ALIPAY_RETURN_URL = $returnUrl

Push-Location ".\Skillon-backend"
try {
    Start-Process -FilePath "mvn.cmd" -ArgumentList "spring-boot:run" -WindowStyle Hidden | Out-Null
} finally {
    Pop-Location
}

Write-Host "Backend is starting on port $BackendPort." -ForegroundColor Green
