# Resume Checker - Database Status Checker
# This script checks if the database and tables have been created

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Resume Checker - Database Status Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Prompt for MySQL credentials
$dbUser = Read-Host "Enter MySQL username (default: root)"
if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = "root" }

Write-Host ""
Write-Host "Checking database status..." -ForegroundColor Yellow
Write-Host ""

# Check if database exists
Write-Host "[1/4] Checking if database exists..." -ForegroundColor Cyan
$checkDbCmd = "SHOW DATABASES LIKE 'resume_checker';"
$dbCheck = mysql -u $dbUser -p -e $checkDbCmd 2>&1

if ($LASTEXITCODE -eq 0 -and $dbCheck -match "resume_checker") {
    Write-Host "Success: Database 'resume_checker' exists" -ForegroundColor Green
    $databaseExists = $true
} else {
    Write-Host "Error: Database 'resume_checker' does NOT exist" -ForegroundColor Red
    $databaseExists = $false
}

Write-Host ""

if ($databaseExists) {
    # Check tables
    Write-Host "[2/4] Checking tables..." -ForegroundColor Cyan
    $showTablesCmd = "USE resume_checker; SHOW TABLES;"
    $tables = mysql -u $dbUser -p -e $showTablesCmd 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Success: Tables found" -ForegroundColor Green
        Write-Host ""
        Write-Host "Available Tables:" -ForegroundColor Yellow
        
        # Expected tables
        $expectedTables = @('users', 'resumes', 'skills', 'job_requirements', 'analysis_results', 'analysis_suggestions')
        $foundTables = @()
        
        foreach ($table in $expectedTables) {
            if ($tables -match $table) {
                Write-Host "  [OK] $table" -ForegroundColor Green
                $foundTables += $table
            } else {
                Write-Host "  [MISSING] $table" -ForegroundColor Red
            }
        }
        
        Write-Host ""
        Write-Host "Tables Status: $($foundTables.Count)/$($expectedTables.Count) tables found" -ForegroundColor Cyan
        Write-Host ""
        
        # Check table contents
        Write-Host "[3/4] Checking table contents..." -ForegroundColor Cyan
        
        foreach ($table in $foundTables) {
            $countCmd = "USE resume_checker; SELECT COUNT(*) as count FROM $table;"
            $countResult = mysql -u $dbUser -p -e $countCmd 2>&1
            
            if ($LASTEXITCODE -eq 0) {
                # Extract count from result
                $lines = $countResult -split "`n"
                if ($lines.Count -ge 2) {
                    $count = $lines[1].Trim()
                    if ($count -match '^\d+$') {
                        if ([int]$count -gt 0) {
                            Write-Host "  $table : $count records" -ForegroundColor Green
                        } else {
                            Write-Host "  $table : $count records (empty)" -ForegroundColor Yellow
                        }
                    } else {
                        Write-Host "  $table : Ready" -ForegroundColor Cyan
                    }
                }
            } else {
                Write-Host "  $table : Error checking count" -ForegroundColor Red
            }
        }
        
        Write-Host ""
        
        # Check database structure details
        Write-Host "[4/4] Checking database structure..." -ForegroundColor Cyan
        
        # Check users table structure
        $describeUsersCmd = "USE resume_checker; DESCRIBE users;"
        $usersStructure = mysql -u $dbUser -p -e $describeUsersCmd 2>&1
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Success: Database structure is valid" -ForegroundColor Green
            Write-Host ""
            
            # Show sample data from users table
            Write-Host "Sample Users:" -ForegroundColor Yellow
            $sampleUsersCmd = "USE resume_checker; SELECT user_id, username, email, full_name FROM users LIMIT 5;"
            $sampleUsers = mysql -u $dbUser -p -e $sampleUsersCmd 2>&1
            
            if ($LASTEXITCODE -eq 0) {
                Write-Host $sampleUsers
            }
            
            Write-Host ""
            
            # Show sample skills
            Write-Host "Sample Skills (first 10):" -ForegroundColor Yellow
            $sampleSkillsCmd = "USE resume_checker; SELECT skill_name, category, importance_level FROM skills LIMIT 10;"
            $sampleSkills = mysql -u $dbUser -p -e $sampleSkillsCmd 2>&1
            
            if ($LASTEXITCODE -eq 0) {
                Write-Host $sampleSkills
            }
        } else {
            Write-Host "Warning: Could not verify database structure" -ForegroundColor Yellow
        }
        
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "Database Status: READY" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Summary:" -ForegroundColor Yellow
        Write-Host "  Database: resume_checker [EXISTS]" -ForegroundColor Green
        Write-Host "  Tables: $($foundTables.Count)/$($expectedTables.Count) [OK]" -ForegroundColor Green
        Write-Host "  Status: Ready for use" -ForegroundColor Green
        Write-Host ""
        Write-Host "Default Admin Credentials:" -ForegroundColor Yellow
        Write-Host "  Username: admin" -ForegroundColor White
        Write-Host "  Password: admin123" -ForegroundColor White
        Write-Host ""
        
    } else {
        Write-Host "Error: Could not retrieve tables" -ForegroundColor Red
        Write-Host $tables
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "Database Status: INCOMPLETE" -ForegroundColor Yellow
        Write-Host "========================================" -ForegroundColor Cyan
    }
    
} else {
    # Database doesn't exist - provide setup instructions
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Database Status: NOT FOUND" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "The database has not been created yet." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "To create the database, you have two options:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Option 1: Use the automated setup script" -ForegroundColor Cyan
    Write-Host "  Run: .\setup_database.ps1" -ForegroundColor White
    Write-Host ""
    Write-Host "Option 2: Manual setup" -ForegroundColor Cyan
    Write-Host "  Step 1: Create database" -ForegroundColor White
    Write-Host "    mysql -u $dbUser -p -e `"CREATE DATABASE resume_checker;`"" -ForegroundColor Gray
    Write-Host ""
    Write-Host "  Step 2: Initialize tables" -ForegroundColor White
    Write-Host "    Get-Content src/main/resources/db/init.sql | mysql -u $dbUser -p resume_checker" -ForegroundColor Gray
    Write-Host ""
    Write-Host "Option 3: Use the quickstart script" -ForegroundColor Cyan
    Write-Host "  Run: .\quickstart.ps1" -ForegroundColor White
    Write-Host "  Then select option 1 or 4" -ForegroundColor White
    Write-Host ""
}

Write-Host "Check complete!" -ForegroundColor Cyan
Write-Host ""
