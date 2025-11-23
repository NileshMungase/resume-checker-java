# Resume Checker - Setup and Deployment Guide

## Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 8 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`

2. **Apache Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **MySQL 8.0+**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Verify installation: `mysql --version`

4. **Apache Tomcat 9.x**
   - Download from: https://tomcat.apache.org/download-90.cgi
   - Extract to a directory (e.g., `C:\tomcat` or `/opt/tomcat`)

## Step 1: Database Setup

### 1.1 Create Database

Open MySQL command line or MySQL Workbench and run:

```sql
CREATE DATABASE resume_checker;
```

### 1.2 Create Database User (Optional but Recommended)

```sql
CREATE USER 'resumechecker'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON resume_checker.* TO 'resumechecker'@'localhost';
FLUSH PRIVILEGES;
```

### 1.3 Initialize Database Schema

Navigate to the project directory and run:

```bash
mysql -u root -p resume_checker < src/main/resources/db/init.sql
```

Or if using the custom user:

```bash
mysql -u resumechecker -p resume_checker < src/main/resources/db/init.sql
```

### 1.4 Update Database Configuration

Edit `src/main/resources/db.properties`:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/resume_checker?useSSL=false&serverTimezone=UTC
db.username=root
db.password=your_mysql_password
```

## Step 2: Build the Project

### 2.1 Using Maven

Navigate to the project root directory and run:

```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile the Java source code
- Run tests (if any)
- Package the application as a WAR file

The WAR file will be created at: `target/Resume_Checker.war`

### 2.2 Manual Build (Without Maven)

If you prefer not to use Maven:

1. Download all required JAR files manually:
   - MySQL Connector/J 8.0.33
   - Apache Commons FileUpload 1.5
   - Apache Commons IO 2.11.0
   - Apache POI 5.2.3 (poi and poi-ooxml)
   - Apache PDFBox 2.0.29
   - Gson 2.10.1
   - jBCrypt 0.4

2. Place all JARs in `WEB-INF/lib/` directory

3. Compile Java files:
```bash
javac -d build/classes -cp "WEB-INF/lib/*" src/main/java/com/resumechecker/**/*.java
```

4. Create WAR file manually or deploy directly to Tomcat

## Step 3: Deploy to Tomcat

### Method 1: Using Tomcat Manager (Recommended)

1. Start Tomcat:
   - Windows: `<TOMCAT_HOME>\bin\startup.bat`
   - Linux/Mac: `<TOMCAT_HOME>/bin/startup.sh`

2. Access Tomcat Manager: `http://localhost:8080/manager`

3. Upload the WAR file (`target/Resume_Checker.war`)

4. Click "Deploy"

### Method 2: Manual Deployment

1. Copy the WAR file to Tomcat's webapps directory:
   ```bash
   cp target/Resume_Checker.war <TOMCAT_HOME>/webapps/
   ```

2. Start Tomcat (if not already running)

3. Tomcat will automatically extract and deploy the WAR file

### Method 3: Development Deployment

For development, you can deploy the exploded WAR:

1. Copy the entire `src/main/webapp` directory to `<TOMCAT_HOME>/webapps/Resume_Checker/`

2. Copy compiled classes to `<TOMCAT_HOME>/webapps/Resume_Checker/WEB-INF/classes/`

3. Copy all dependency JARs to `<TOMCAT_HOME>/webapps/Resume_Checker/WEB-INF/lib/`

## Step 4: Create Upload Directory

Create a directory for resume uploads:

```bash
# Windows
mkdir uploads\resumes

# Linux/Mac
mkdir -p uploads/resumes
```

Ensure the directory has write permissions for the Tomcat user.

## Step 5: Access the Application

1. Open your web browser

2. Navigate to: `http://localhost:8080/Resume_Checker/`

3. You should see the Resume Checker home page

## Step 6: Test the Application

### 6.1 Register a New User

1. Click "Get Started" or navigate to `/register`
2. Fill in the registration form
3. Submit the form

### 6.2 Login

1. Use your registered credentials
2. Navigate to `/login`
3. Submit the login form

### 6.3 Upload a Resume

1. After logging in, click "Upload New Resume"
2. Select a resume file (PDF, DOC, DOCX, or TXT)
3. Click "Upload and Analyze"

### 6.4 View Results

1. From the dashboard, click "Analyze" on an uploaded resume
2. Wait for analysis to complete
3. Click "View Results" to see the analysis

## Troubleshooting

### Database Connection Issues

**Problem**: Cannot connect to database

**Solutions**:
- Verify MySQL is running: `systemctl status mysql` (Linux) or check Services (Windows)
- Check database credentials in `db.properties`
- Ensure database `resume_checker` exists
- Check MySQL port (default: 3306)

### File Upload Issues

**Problem**: File upload fails

**Solutions**:
- Check upload directory exists and has write permissions
- Verify file size is under 10MB
- Ensure file type is supported (PDF, DOC, DOCX, TXT)
- Check Tomcat logs for detailed error messages

### Tomcat Deployment Issues

**Problem**: Application doesn't deploy

**Solutions**:
- Check Tomcat logs: `<TOMCAT_HOME>/logs/catalina.out`
- Verify all dependencies are in `WEB-INF/lib/`
- Ensure Java version compatibility
- Check for port conflicts (default: 8080)

### Memory Issues

**Problem**: OutOfMemoryError

**Solutions**:
- Increase Tomcat heap size in `catalina.sh` or `catalina.bat`:
  ```bash
  export JAVA_OPTS="-Xms512m -Xmx1024m"
  ```

## Production Deployment Checklist

Before deploying to production:

- [ ] Change default database password
- [ ] Update `db.properties` with production database credentials
- [ ] Enable HTTPS/SSL
- [ ] Configure proper file upload limits
- [ ] Set up database backups
- [ ] Configure logging
- [ ] Enable security constraints in `web.xml`
- [ ] Set up monitoring and alerts
- [ ] Review and harden security settings
- [ ] Test all functionality thoroughly

## Configuration Options

### Database Pool Settings

Edit `db.properties` to adjust connection pool:

```properties
db.pool.initialSize=5
db.pool.maxActive=20
db.pool.maxIdle=10
db.pool.minIdle=5
```

### File Upload Settings

```properties
upload.directory=uploads/resumes
upload.maxFileSize=10485760  # 10MB in bytes
upload.allowedExtensions=pdf,doc,docx,txt
```

## Logs and Monitoring

### Application Logs

- Tomcat logs: `<TOMCAT_HOME>/logs/`
- Application logs: Check console output or configure log4j

### Database Logs

- MySQL logs: `/var/log/mysql/` (Linux) or MySQL data directory (Windows)

## Support and Documentation

For more information:
- Java Servlets: https://docs.oracle.com/javaee/7/tutorial/servlets.htm
- Apache Tomcat: https://tomcat.apache.org/tomcat-9.0-doc/
- MySQL: https://dev.mysql.com/doc/

## License

This project is built for educational purposes using core Java technologies.
