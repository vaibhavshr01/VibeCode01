# ================================
# Docker Build Script (PowerShell)
# ================================
# Builds the Docker image for Inventory Management System
# Usage: .\docker-build.ps1
# ================================

param(
    [string]$Tag = "latest",
    [switch]$NoCache = $false,
    [switch]$Verbose = $false
)

Write-Host "================================" -ForegroundColor Cyan
Write-Host "Docker Build Script" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$ImageName = "inventory-management"
$FullTag = "${ImageName}:${Tag}"

# Check if Docker is running
Write-Host "Checking Docker..." -ForegroundColor Yellow
try {
    docker version | Out-Null
    Write-Host "✓ Docker is running" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker is not running or not installed" -ForegroundColor Red
    Write-Host "Please start Docker Desktop and try again" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Check if Dockerfile exists
if (-Not (Test-Path "Dockerfile")) {
    Write-Host "✗ Dockerfile not found in current directory" -ForegroundColor Red
    Write-Host "Please run this script from the project root" -ForegroundColor Red
    exit 1
}

Write-Host "✓ Dockerfile found" -ForegroundColor Green
Write-Host ""

# Build command
Write-Host "Building Docker image: $FullTag" -ForegroundColor Yellow
Write-Host "================================" -ForegroundColor Cyan

$BuildArgs = @("build", "-t", $FullTag)

if ($NoCache) {
    Write-Host "Building with --no-cache flag" -ForegroundColor Yellow
    $BuildArgs += "--no-cache"
}

if ($Verbose) {
    $BuildArgs += "--progress=plain"
}

$BuildArgs += "."

# Execute build
Write-Host "Command: docker $($BuildArgs -join ' ')" -ForegroundColor Gray
Write-Host ""

$StartTime = Get-Date

try {
    & docker $BuildArgs

    if ($LASTEXITCODE -eq 0) {
        $Duration = (Get-Date) - $StartTime
        Write-Host ""
        Write-Host "================================" -ForegroundColor Green
        Write-Host "✓ Build successful!" -ForegroundColor Green
        Write-Host "================================" -ForegroundColor Green
        Write-Host "Image: $FullTag" -ForegroundColor Cyan
        Write-Host "Build time: $($Duration.ToString('mm\:ss'))" -ForegroundColor Cyan
        Write-Host ""

        # Get image size
        $ImageInfo = docker images $ImageName --format "{{.Size}}" | Select-Object -First 1
        Write-Host "Image size: $ImageInfo" -ForegroundColor Cyan
        Write-Host ""

        Write-Host "Next steps:" -ForegroundColor Yellow
        Write-Host "  Run:    docker run -p 8080:8080 --name inventory-app $FullTag" -ForegroundColor White
        Write-Host "  Logs:   docker logs -f inventory-app" -ForegroundColor White
        Write-Host "  Access: http://localhost:8080" -ForegroundColor White
    } else {
        Write-Host ""
        Write-Host "✗ Build failed with exit code $LASTEXITCODE" -ForegroundColor Red
        exit $LASTEXITCODE
    }
} catch {
    Write-Host ""
    Write-Host "✗ Build failed: $_" -ForegroundColor Red
    exit 1
}
