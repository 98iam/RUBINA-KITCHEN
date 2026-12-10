$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$customerApk = Join-Path $repoRoot "android\app-customer\build\outputs\apk\debug\app-customer-debug.apk"
$kitchenApk  = Join-Path $repoRoot "android\app-kitchen\build\outputs\apk\debug\app-kitchen-debug.apk"

$outDir = Join-Path $repoRoot "dist-apks"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

if (Test-Path $customerApk) {
    $dest = Join-Path $outDir "RUBINA-KITCHEN-Customer.apk"
    Copy-Item $customerApk $dest -Force
    Write-Host "Uploading Customer APK: $dest"
    gdrive mutate upload $dest
} else {
    Write-Warning "Customer APK not found at $customerApk"
}

if (Test-Path $kitchenApk) {
    $dest = Join-Path $outDir "RUBINA-KITCHEN-Partner.apk"
    Copy-Item $kitchenApk $dest -Force
    Write-Host "Uploading Partner (Kitchen & Driver) APK: $dest"
    gdrive mutate upload $dest
} else {
    Write-Warning "Kitchen APK not found at $kitchenApk"
}
