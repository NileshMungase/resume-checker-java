# Resume Checker - Run Script
# This script builds and runs the application using embedded Tomcat

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Resume Checker - Build & Run" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check for database credentials update
$dbProps = Get-Content "src/main/resources/db.properties"
if ($dbProps -match "db.password=root") {
    Write-Host "Note: Using default database password 'root'." -ForegroundColor Yellow
    Write-Host "If your MySQL password is different, please update src/main/resources/db.properties" -ForegroundColor Yellow
    Write-Host ""
}

# Step 1: Build
Write-Host "[1/2] Building project..." -ForegroundColor Cyan
cmd /c mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "Success: Build successful" -ForegroundColor Green
} else {
    Write-Host "Error: Build failed" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 2: Run
Write-Host "[2/2] Starting embedded Tomcat server..." -ForegroundColor Cyan
Write-Host "The application will be available at: http://localhost:8080/Resume_Checker" -ForegroundColor Green
Write-Host "Press Ctrl+C to stop the server" -ForegroundColor Yellow
Write-Host ""

cmd /c mvn tomcat7:run
