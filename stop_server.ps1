# Stop the running Java process (Tomcat)
# WARNING: This will stop ALL Java processes started by Maven

Write-Host "Stopping Resume Checker..." -ForegroundColor Yellow

$process = Get-WmiObject Win32_Process | Where-Object { $_.CommandLine -like "*maven*" -and $_.CommandLine -like "*tomcat7:run*" }

if ($process) {
    Stop-Process -Id $process.ProcessId -Force
    Write-Host "Success: Server stopped successfully" -ForegroundColor Green
} else {
    Write-Host "Info: No running server found" -ForegroundColor Yellow
}
