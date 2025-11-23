# Resume Checker - Quick Start Script
# This script helps you quickly set up and run the Resume Checker application

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Resume Checker - Quick Start" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Java installation
Write-Host "Checking Java installation..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "✓ Java is installed: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Java is not installed. Please install JDK 8 or higher." -ForegroundColor Red
    exit 1
}

# Check Maven installation
Write-Host "Checking Maven installation..." -ForegroundColor Yellow
try {
    $mavenVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    Write-Host "✓ Maven is installed: $mavenVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Maven is not installed. Please install Maven 3.6 or higher." -ForegroundColor Red
    exit 1
}

# Check MySQL installation
Write-Host "Checking MySQL installation..." -ForegroundColor Yellow
try {
    $mysqlVersion = mysql --version 2>&1
    Write-Host "✓ MySQL is installed: $mysqlVersion" -ForegroundColor Green
} catch {
    Write-Host "⚠ MySQL command not found. Make sure MySQL is installed and in PATH." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Setup Options" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "1. Initialize Database"
Write-Host "2. Build Project (Maven)"
Write-Host "3. Create Upload Directory"
Write-Host "4. Run All Setup Steps"
Write-Host "5. Exit"
Write-Host ""

$choice = Read-Host "Enter your choice (1-5)"

switch ($choice) {
    "1" {
        Write-Host "Initializing database..." -ForegroundColor Yellow
        $dbUser = Read-Host "Enter MySQL username (default: root)"
        if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = "root" }
        
        Write-Host "Creating database..." -ForegroundColor Yellow
        mysql -u $dbUser -p -e "CREATE DATABASE IF NOT EXISTS resume_checker;"
        
        Write-Host "Initializing schema..." -ForegroundColor Yellow
        mysql -u $dbUser -p resume_checker < src/main/resources/db/init.sql
        
        Write-Host "✓ Database initialized successfully!" -ForegroundColor Green
    }
    "2" {
        Write-Host "Building project with Maven..." -ForegroundColor Yellow
        mvn clean install
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✓ Project built successfully!" -ForegroundColor Green
            Write-Host "WAR file location: target/Resume_Checker.war" -ForegroundColor Cyan
        } else {
            Write-Host "✗ Build failed. Check the error messages above." -ForegroundColor Red
        }
    }
    "3" {
        Write-Host "Creating upload directory..." -ForegroundColor Yellow
        New-Item -ItemType Directory -Force -Path "uploads/resumes" | Out-Null
        Write-Host "✓ Upload directory created: uploads/resumes" -ForegroundColor Green
    }
    "4" {
        Write-Host "Running all setup steps..." -ForegroundColor Yellow
        Write-Host ""
        
        # Step 1: Database
        Write-Host "Step 1/3: Database Setup" -ForegroundColor Cyan
        $dbUser = Read-Host "Enter MySQL username (default: root)"
        if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = "root" }
        
        mysql -u $dbUser -p -e "CREATE DATABASE IF NOT EXISTS resume_checker;"
        mysql -u $dbUser -p resume_checker < src/main/resources/db/init.sql
        Write-Host "✓ Database setup complete" -ForegroundColor Green
        Write-Host ""
        
        # Step 2: Build
        Write-Host "Step 2/3: Building Project" -ForegroundColor Cyan
        mvn clean install
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✓ Build complete" -ForegroundColor Green
        } else {
            Write-Host "✗ Build failed" -ForegroundColor Red
            exit 1
        }
        Write-Host ""
        
        # Step 3: Upload Directory
        Write-Host "Step 3/3: Creating Upload Directory" -ForegroundColor Cyan
        New-Item -ItemType Directory -Force -Path "uploads/resumes" | Out-Null
        Write-Host "✓ Upload directory created" -ForegroundColor Green
        Write-Host ""
        
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "Setup Complete!" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Next Steps:" -ForegroundColor Yellow
        Write-Host "1. Update database credentials in src/main/resources/db.properties"
        Write-Host "2. Deploy target/Resume_Checker.war to Tomcat"
        Write-Host "3. Access the application at http://localhost:8080/Resume_Checker/"
        Write-Host ""
    }
    "5" {
        Write-Host "Exiting..." -ForegroundColor Yellow
        exit 0
    }
    default {
        Write-Host "Invalid choice. Exiting..." -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
