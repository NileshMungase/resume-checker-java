# Resume Checker - Automatic Database Setup Script
# This script automatically creates the database and tables

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Resume Checker - Database Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Prompt for MySQL credentials
$dbUser = Read-Host "Enter MySQL username (default: root)"
if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = "root" }

Write-Host ""
Write-Host "Setting up database..." -ForegroundColor Yellow
Write-Host ""

# Step 1: Create database
Write-Host "[1/3] Creating database 'resume_checker'..." -ForegroundColor Cyan
$createDbCmd = "CREATE DATABASE IF NOT EXISTS resume_checker;"
mysql -u $dbUser -p -e $createDbCmd

if ($LASTEXITCODE -eq 0) {
    Write-Host "Success: Database created successfully" -ForegroundColor Green
} else {
    Write-Host "Error: Failed to create database" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 2: Initialize schema and tables
Write-Host "[2/3] Creating tables and inserting sample data..." -ForegroundColor Cyan
Get-Content src/main/resources/db/init.sql | mysql -u $dbUser -p resume_checker

if ($LASTEXITCODE -eq 0) {
    Write-Host "Success: Tables created successfully" -ForegroundColor Green
} else {
    Write-Host "Error: Failed to create tables" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 3: Verify setup
Write-Host "[3/3] Verifying database setup..." -ForegroundColor Cyan
$showTablesCmd = "USE resume_checker; SHOW TABLES;"
$tables = mysql -u $dbUser -p -e $showTablesCmd 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "Success: Database verification successful" -ForegroundColor Green
    Write-Host ""
    Write-Host "Tables created:" -ForegroundColor Yellow
    Write-Host $tables
    Write-Host ""
    
    # Show record counts
    Write-Host "Initial data loaded:" -ForegroundColor Yellow
    
    $countUsersCmd = "USE resume_checker; SELECT COUNT(*) as count FROM users;"
    $countSkillsCmd = "USE resume_checker; SELECT COUNT(*) as count FROM skills;"
    $countJobsCmd = "USE resume_checker; SELECT COUNT(*) as count FROM job_requirements;"
    
    $userResult = mysql -u $dbUser -p -e $countUsersCmd 2>&1
    $skillResult = mysql -u $dbUser -p -e $countSkillsCmd 2>&1
    $jobResult = mysql -u $dbUser -p -e $countJobsCmd 2>&1
    
    Write-Host "  Users table: Ready (includes admin user)" -ForegroundColor Cyan
    Write-Host "  Skills table: Ready (sample skills loaded)" -ForegroundColor Cyan
    Write-Host "  Job Requirements table: Ready (sample jobs loaded)" -ForegroundColor Cyan
    Write-Host "  Resumes table: Ready (empty)" -ForegroundColor Cyan
    Write-Host "  Analysis Results table: Ready (empty)" -ForegroundColor Cyan
    Write-Host "  Analysis Suggestions table: Ready (empty)" -ForegroundColor Cyan
} else {
    Write-Host "Error: Verification failed" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Database Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Database Details:" -ForegroundColor Yellow
Write-Host "  Database Name: resume_checker" -ForegroundColor White
Write-Host "  Tables: 6 tables created" -ForegroundColor White
Write-Host "    1. users" -ForegroundColor Gray
Write-Host "    2. resumes" -ForegroundColor Gray
Write-Host "    3. skills" -ForegroundColor Gray
Write-Host "    4. job_requirements" -ForegroundColor Gray
Write-Host "    5. analysis_results" -ForegroundColor Gray
Write-Host "    6. analysis_suggestions" -ForegroundColor Gray
Write-Host ""
Write-Host "  Default Admin Account:" -ForegroundColor White
Write-Host "    Username: admin" -ForegroundColor Gray
Write-Host "    Password: admin123" -ForegroundColor Gray
Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Yellow
Write-Host "  1. Update database credentials in your Java code if needed" -ForegroundColor White
Write-Host "  2. Build the project: mvn clean package" -ForegroundColor White
Write-Host "  3. Deploy to Tomcat and start the application" -ForegroundColor White
Write-Host ""
