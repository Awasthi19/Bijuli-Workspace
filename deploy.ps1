# ===== Settings =====
$ProjectDir = "D:\PSI-Confidential\Bijuli-Workspace"
$Jar        = Join-Path $ProjectDir "target\Bijuli-Workspace-0.0.1-SNAPSHOT.jar"
$HostAddr   = "root@91.99.108.136"
$Port       = 2222
$RemoteDir  = "/root/Bijuli-Workspace/"
$Service    = "bijuli-workspace.service"
$SkipTests  = $false   # set to $true to run: mvn clean package -DskipTests

# ===== 1. Build with Maven (waits until finished) =====
Write-Host "[1/3] Building with 'mvn clean package'..." -ForegroundColor Cyan
Push-Location $ProjectDir
try {
    if ($SkipTests) {
        mvn clean package -DskipTests
    } else {
        mvn clean package
    }
    $BuildExit = $LASTEXITCODE
} finally {
    Pop-Location
}
if ($BuildExit -ne 0) {
    Write-Host "Build FAILED. Nothing was uploaded and the service was not touched." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host "Build complete." -ForegroundColor Green

# ===== 2. Check the JAR exists =====
if (-not (Test-Path $Jar)) {
    Write-Host "JAR not found after build: $Jar" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# ===== 3. Upload the JAR (waits until finished) =====
Write-Host "[2/3] Uploading JAR to $HostAddr..." -ForegroundColor Cyan
scp -P $Port "$Jar" "${HostAddr}:$RemoteDir"
if ($LASTEXITCODE -ne 0) {
    Write-Host "Upload FAILED. Service was not touched." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host "Upload complete." -ForegroundColor Green

# ===== 4. Stop, enable, start the service on the server =====
Write-Host "[3/3] Restarting $Service on the server..." -ForegroundColor Cyan
$RemoteCmd = "sudo systemctl stop $Service && sudo systemctl enable $Service && sudo systemctl start $Service && sudo systemctl status $Service --no-pager -l"
ssh -p $Port $HostAddr $RemoteCmd
if ($LASTEXITCODE -ne 0) {
    Write-Host "Something went wrong restarting the service." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "Deploy done." -ForegroundColor Green
Read-Host "Press Enter to exit"