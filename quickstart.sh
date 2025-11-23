#!/bin/bash

# Resume Checker - Quick Start Script (Linux/Mac)
# This script helps you quickly set up and run the Resume Checker application

echo "========================================"
echo "Resume Checker - Quick Start"
echo "========================================"
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Check Java installation
echo -e "${YELLOW}Checking Java installation...${NC}"
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    echo -e "${GREEN}✓ Java is installed: $JAVA_VERSION${NC}"
else
    echo -e "${RED}✗ Java is not installed. Please install JDK 8 or higher.${NC}"
    exit 1
fi

# Check Maven installation
echo -e "${YELLOW}Checking Maven installation...${NC}"
if command -v mvn &> /dev/null; then
    MAVEN_VERSION=$(mvn -version 2>&1 | head -n 1)
    echo -e "${GREEN}✓ Maven is installed: $MAVEN_VERSION${NC}"
else
    echo -e "${RED}✗ Maven is not installed. Please install Maven 3.6 or higher.${NC}"
    exit 1
fi

# Check MySQL installation
echo -e "${YELLOW}Checking MySQL installation...${NC}"
if command -v mysql &> /dev/null; then
    MYSQL_VERSION=$(mysql --version)
    echo -e "${GREEN}✓ MySQL is installed: $MYSQL_VERSION${NC}"
else
    echo -e "${YELLOW}⚠ MySQL command not found. Make sure MySQL is installed and in PATH.${NC}"
fi

echo ""
echo "========================================"
echo "Setup Options"
echo "========================================"
echo "1. Initialize Database"
echo "2. Build Project (Maven)"
echo "3. Create Upload Directory"
echo "4. Run All Setup Steps"
echo "5. Exit"
echo ""

read -p "Enter your choice (1-5): " choice

case $choice in
    1)
        echo -e "${YELLOW}Initializing database...${NC}"
        read -p "Enter MySQL username (default: root): " dbUser
        dbUser=${dbUser:-root}
        
        echo -e "${YELLOW}Creating database...${NC}"
        mysql -u $dbUser -p -e "CREATE DATABASE IF NOT EXISTS resume_checker;"
        
        echo -e "${YELLOW}Initializing schema...${NC}"
        mysql -u $dbUser -p resume_checker < src/main/resources/db/init.sql
        
        echo -e "${GREEN}✓ Database initialized successfully!${NC}"
        ;;
    2)
        echo -e "${YELLOW}Building project with Maven...${NC}"
        mvn clean install
        
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✓ Project built successfully!${NC}"
            echo -e "${CYAN}WAR file location: target/Resume_Checker.war${NC}"
        else
            echo -e "${RED}✗ Build failed. Check the error messages above.${NC}"
        fi
        ;;
    3)
        echo -e "${YELLOW}Creating upload directory...${NC}"
        mkdir -p uploads/resumes
        echo -e "${GREEN}✓ Upload directory created: uploads/resumes${NC}"
        ;;
    4)
        echo -e "${YELLOW}Running all setup steps...${NC}"
        echo ""
        
        # Step 1: Database
        echo -e "${CYAN}Step 1/3: Database Setup${NC}"
        read -p "Enter MySQL username (default: root): " dbUser
        dbUser=${dbUser:-root}
        
        mysql -u $dbUser -p -e "CREATE DATABASE IF NOT EXISTS resume_checker;"
        mysql -u $dbUser -p resume_checker < src/main/resources/db/init.sql
        echo -e "${GREEN}✓ Database setup complete${NC}"
        echo ""
        
        # Step 2: Build
        echo -e "${CYAN}Step 2/3: Building Project${NC}"
        mvn clean install
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✓ Build complete${NC}"
        else
            echo -e "${RED}✗ Build failed${NC}"
            exit 1
        fi
        echo ""
        
        # Step 3: Upload Directory
        echo -e "${CYAN}Step 3/3: Creating Upload Directory${NC}"
        mkdir -p uploads/resumes
        echo -e "${GREEN}✓ Upload directory created${NC}"
        echo ""
        
        echo "========================================"
        echo -e "${GREEN}Setup Complete!${NC}"
        echo "========================================"
        echo ""
        echo -e "${YELLOW}Next Steps:${NC}"
        echo "1. Update database credentials in src/main/resources/db.properties"
        echo "2. Deploy target/Resume_Checker.war to Tomcat"
        echo "3. Access the application at http://localhost:8080/Resume_Checker/"
        echo ""
        ;;
    5)
        echo -e "${YELLOW}Exiting...${NC}"
        exit 0
        ;;
    *)
        echo -e "${RED}Invalid choice. Exiting...${NC}"
        exit 1
        ;;
esac

echo ""
read -p "Press Enter to exit..."
