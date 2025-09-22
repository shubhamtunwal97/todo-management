# TODO Management System - Build and Deployment Script (PowerShell)
# This script builds both backend and frontend and starts the services

param(
    [int]$BackendPort = 8080,
    [int]$FrontendPort = 4200
)

# Configuration
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $ProjectRoot "backend"
$FrontendDir = Join-Path $ProjectRoot "frontend"

# Global variables for process tracking
$BackendProcess = $null
$FrontendProcess = $null

function Write-ColorOutput {
    param(
        [string]$Message,
        [string]$Color = "White"
    )
    Write-Host $Message -ForegroundColor $Color
}

function Write-Status {
    param([string]$Message)
    Write-ColorOutput "[INFO] $Message" "Cyan"
}

function Write-Success {
    param([string]$Message)
    Write-ColorOutput "[SUCCESS] $Message" "Green"
}

function Write-Warning {
    param([string]$Message)
    Write-ColorOutput "[WARNING] $Message" "Yellow"
}

function Write-Error {
    param([string]$Message)
    Write-ColorOutput "[ERROR] $Message" "Red"
}

function Test-CommandExists {
    param([string]$Command)
    $null -ne (Get-Command $Command -ErrorAction SilentlyContinue)
}

function Test-PortAvailable {
    param([int]$Port)
    $listener = [System.Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties()
    $activePorts = $listener.GetActiveTcpListeners() | ForEach-Object { $_.Port }
    return $Port -notin $activePorts
}

function Wait-ForService {
    param(
        [string]$Url,
        [string]$ServiceName,
        [int]$MaxAttempts = 30
    )

    Write-Status "Waiting for $ServiceName to be ready..."

    for ($attempt = 1; $attempt -le $MaxAttempts; $attempt++) {
        try {
            $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
            if ($response.StatusCode -eq 200) {
                Write-Success "$ServiceName is ready!"
                return $true
            }
        }
        catch {
            # Service not ready yet
        }

        if ($attempt -eq $MaxAttempts) {
            Write-Error "$ServiceName failed to start within $MaxAttempts attempts"
            return $false
        }

        Write-Host "." -NoNewline
        Start-Sleep -Seconds 2
    }
}

function Stop-Services {
    Write-Warning "Stopping services..."

    if ($BackendProcess -and !$BackendProcess.HasExited) {
        $BackendProcess.Kill()
        Write-Status "Backend process stopped"
    }

    if ($FrontendProcess -and !$FrontendProcess.HasExited) {
        $FrontendProcess.Kill()
        Write-Status "Frontend process stopped"
    }
}

# Set up cleanup on exit
Register-EngineEvent -SourceIdentifier PowerShell.Exiting -Action {
    Stop-Services
} | Out-Null

try {
    Write-ColorOutput "============================================" "Magenta"
    Write-ColorOutput "TODO Management System - Build & Deploy" "Magenta"
    Write-ColorOutput "============================================" "Magenta"

    # Pre-flight checks
    Write-Status "Performing pre-flight checks..."

    # Check required tools
    if (!(Test-CommandExists "java")) {
        Write-Error "Java is not installed. Please install Java 17 or higher."
        exit 1
    }

    if (!(Test-CommandExists "mvn")) {
        Write-Error "Maven is not installed. Please install Maven."
        exit 1
    }

    if (!(Test-CommandExists "node")) {
        Write-Error "Node.js is not installed. Please install Node.js 16 or higher."
        exit 1
    }

    if (!(Test-CommandExists "npm")) {
        Write-Error "npm is not installed. Please install npm."
        exit 1
    }

    # Check Java version
    $javaVersion = & java -version 2>&1 | Select-String "version" | ForEach-Object { $_.ToString() }
    if ($javaVersion -match '"(\d+)\.') {
        $majorVersion = [int]$matches[1]
        if ($majorVersion -lt 17) {
            Write-Error "Java 17 or higher is required. Current version: $majorVersion"
            exit 1
        }
    }

    # Check if ports are available
    if (!(Test-PortAvailable $BackendPort)) {
        Write-Error "Port $BackendPort is already in use. Please stop the service using this port."
        exit 1
    }

    if (!(Test-PortAvailable $FrontendPort)) {
        Write-Error "Port $FrontendPort is already in use. Please stop the service using this port."
        exit 1
    }

    Write-Success "Pre-flight checks passed!"

    # Build Backend
    Write-Status "Building Spring Boot backend..."
    Set-Location $BackendDir

    if (!(Test-Path "pom.xml")) {
        Write-Error "Backend pom.xml not found!"
        exit 1
    }

    Write-Status "Cleaning previous builds..."
    & mvn clean | Out-Null

    Write-Status "Compiling backend..."
    & mvn compile -q
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Backend compilation failed!"
        exit 1
    }

    Write-Status "Running backend tests..."
    & mvn test -q
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Backend tests failed!"
        exit 1
    }

    Write-Status "Building backend JAR..."
    & mvn package -DskipTests -q
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Backend packaging failed!"
        exit 1
    }

    $jarFile = Get-ChildItem -Path "target" -Filter "*.jar" | Select-Object -First 1
    if (!$jarFile) {
        Write-Error "Backend build failed - JAR file not found!"
        exit 1
    }

    Write-Success "Backend build completed successfully!"

    # Build Frontend
    Write-Status "Building Angular frontend..."
    Set-Location $FrontendDir

    if (!(Test-Path "package.json")) {
        Write-Error "Frontend package.json not found!"
        exit 1
    }

    Write-Status "Installing frontend dependencies..."
    & npm install --silent
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Frontend dependency installation failed!"
        exit 1
    }

    Write-Status "Running frontend tests..."
    & npm run test:headless --silent
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Frontend tests failed!"
        exit 1
    }

    Write-Status "Building frontend for production..."
    & npm run build:prod --silent
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Frontend build failed!"
        exit 1
    }

    if (!(Test-Path "dist")) {
        Write-Error "Frontend build failed - dist directory not found!"
        exit 1
    }

    Write-Success "Frontend build completed successfully!"

    # Start Backend Service
    Write-Status "Starting backend service on port $BackendPort..."
    Set-Location $BackendDir

    $jarPath = Join-Path "target" $jarFile.Name
    $BackendProcess = Start-Process -FilePath "java" -ArgumentList @("-jar", $jarPath, "--server.port=$BackendPort") -RedirectStandardOutput "backend.log" -RedirectStandardError "backend.log" -PassThru

    Write-Status "Backend started with PID: $($BackendProcess.Id)"

    # Wait for backend to be ready
    if (!(Wait-ForService "http://localhost:$BackendPort/api/todos" "Backend API")) {
        Write-Error "Backend failed to start properly. Check backend.log for details."
        exit 1
    }

    # Start Frontend Service
    Write-Status "Starting frontend service on port $FrontendPort..."
    Set-Location $FrontendDir

    $FrontendProcess = Start-Process -FilePath "npm" -ArgumentList @("start", "--", "--port=$FrontendPort", "--host=0.0.0.0") -RedirectStandardOutput "frontend.log" -RedirectStandardError "frontend.log" -PassThru

    Write-Status "Frontend started with PID: $($FrontendProcess.Id)"

    # Wait for frontend to be ready
    if (!(Wait-ForService "http://localhost:$FrontendPort" "Frontend")) {
        Write-Error "Frontend failed to start properly. Check frontend.log for details."
        exit 1
    }

    # Success message
    Write-Host ""
    Write-Success "============================================"
    Write-Success "TODO Management System is now running!"
    Write-Success "============================================"
    Write-Host ""
    Write-Status "Backend API: http://localhost:$BackendPort"
    Write-Status "API Endpoints: http://localhost:$BackendPort/api/todos"
    Write-Status "Frontend App: http://localhost:$FrontendPort"
    Write-Host ""
    Write-Status "Logs:"
    Write-Status "  Backend: $BackendDir\backend.log"
    Write-Status "  Frontend: $FrontendDir\frontend.log"
    Write-Host ""
    Write-Warning "Press Ctrl+C to stop all services"

    # Keep script running and monitor services
    Write-Host ""
    Write-Status "Monitoring services... (Ctrl+C to stop)"

    while ($true) {
        # Check if backend is still running
        if ($BackendProcess.HasExited) {
            Write-Error "Backend service stopped unexpectedly!"
            break
        }

        # Check if frontend is still running
        if ($FrontendProcess.HasExited) {
            Write-Error "Frontend service stopped unexpectedly!"
            break
        }

        Start-Sleep -Seconds 5
    }
}
catch {
    Write-Error "An error occurred: $($_.Exception.Message)"
}
finally {
    Stop-Services
}