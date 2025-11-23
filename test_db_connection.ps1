# Test Database Connection
# This script tests the MySQL connection with the credentials from db.properties

$username = "root"
$password = "root"
$database = "resume_checker"

Write-Host "Testing MySQL connection..." -ForegroundColor Yellow
Write-Host "Username: $username"
Write-Host "Password: $password"
Write-Host "Database: $database"
Write-Host ""

# Try to connect using mysql command line tool
# Note: -p$password sends password directly (no space)
$cmd = "mysql -u $username -p$password -e 'USE $database; SELECT 1;'"
Invoke-Expression $cmd 2>&1 | Out-String -Stream | ForEach-Object {
    if ($_ -match "Access denied") {
        Write-Host "✗ Connection FAILED: Access denied (Wrong password?)" -ForegroundColor Red
        exit 1
    } elseif ($_ -match "Unknown database") {
        Write-Host "✗ Connection FAILED: Unknown database (Database not created?)" -ForegroundColor Red
        exit 1
    } elseif ($_ -match "Can't connect") {
        Write-Host "✗ Connection FAILED: Cannot connect to server (MySQL not running?)" -ForegroundColor Red
        exit 1
    }
}

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Connection SUCCESSFUL!" -ForegroundColor Green
    Write-Host "The credentials in db.properties are correct." -ForegroundColor Green
} else {
    Write-Host "✗ Connection FAILED with exit code $LASTEXITCODE" -ForegroundColor Red
}
