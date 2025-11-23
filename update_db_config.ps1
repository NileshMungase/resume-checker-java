# Update Database Configuration
# This script helps you update the database password in db.properties

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Update Database Configuration" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$currentProps = Get-Content "src/main/resources/db.properties"
Write-Host "Current Configuration:" -ForegroundColor Yellow
$currentProps | Select-String "db.username"
$currentProps | Select-String "db.password"
Write-Host ""

$newPassword = Read-Host "Enter your correct MySQL password (leave empty for no password)"

# Update the file
$content = Get-Content "src/main/resources/db.properties"
$newContent = @()

foreach ($line in $content) {
    if ($line -match "^db.password=") {
        $newContent += "db.password=$newPassword"
    } else {
        $newContent += $line
    }
}

$newContent | Set-Content "src/main/resources/db.properties"

Write-Host ""
Write-Host "Success: Configuration updated successfully!" -ForegroundColor Green
Write-Host "New password set." -ForegroundColor Gray
Write-Host ""
Write-Host "Now restarting the server..." -ForegroundColor Cyan
Write-Host ""

# Restart server
powershell -ExecutionPolicy Bypass -File stop_server.ps1
powershell -ExecutionPolicy Bypass -File run_project.ps1
