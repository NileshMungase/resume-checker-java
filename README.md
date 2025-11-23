
# Resume Checker - Core Java Project

## Overview
A comprehensive resume analysis system built with core Java technologies including OOP, Servlets, JDBC, and SQL database.

## Features
- Resume upload and parsing (PDF, DOCX, TXT)
- Intelligent resume analysis
- Skills gap identification
- Improvement suggestions
- Database storage for resumes and analysis results
- Servlet-based web interface

## Technology Stack
- **Core Java**: OOP, Collections, Exception Handling, File I/O
- **Web Layer**: Java Servlets, JSP
- **Database**: MySQL with JDBC
- **Server**: Apache Tomcat

## Project Structure
```
Resume_Checker/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── com/resumechecker/
│   │   │   │   ├── model/          # Data models
│   │   │   │   ├── dao/            # Database access layer
│   │   │   │   ├── service/        # Business logic
│   │   │   │   ├── servlet/        # Web servlets
│   │   │   │   ├── parser/         # Resume parsers
│   │   │   │   ├── analyzer/       # Analysis engine
│   │   │   │   ├── exception/      # Custom exceptions
│   │   │   │   └── util/           # Utilities
│   │   ├── resources/
│   │   │   └── db/                 # SQL scripts
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── web.xml
│   │       ├── css/
│   │       ├── js/
│   │       └── jsp/
├── lib/                            # External libraries
└── build/

```

## Database Schema
- **users**: User accounts
- **resumes**: Uploaded resume data
- **analysis_results**: Analysis and suggestions
- **skills**: Predefined skills database
- **job_requirements**: Job requirement templates

## Setup Instructions

### Prerequisites
- JDK 8 or higher
- Apache Tomcat 9.x
- MySQL 8.x
- Maven (optional, for dependency management)

### Database Setup
1. Create MySQL database:
```sql
CREATE DATABASE resume_checker;
```

2. Run the initialization script:
```bash
mysql -u root -p resume_checker < src/main/resources/db/init.sql
```

### Application Setup
1. Update database configuration in `src/main/resources/db.properties`
2. Copy required JAR files to `lib/` directory:
   - MySQL Connector/J
   - Apache Commons FileUpload
   - Apache POI (for DOCX parsing)
   - PDFBox (for PDF parsing)
3. Build the project:
```bash
javac -d build/classes -cp "lib/*" src/main/java/com/resumechecker/**/*.java
```

4. Deploy to Tomcat:
   - Copy the project to Tomcat's webapps directory
   - Start Tomcat server
   - Access at: http://localhost:8080/Resume_Checker

## Usage
1. Register/Login to the system
2. Upload your resume (PDF, DOCX, or TXT)
3. View analysis results and suggestions
4. Download improvement report

## API Endpoints
- `/register` - User registration
- `/login` - User authentication
- `/upload` - Resume upload
- `/analyze` - Trigger resume analysis
- `/results` - View analysis results
- `/suggestions` - Get improvement suggestions

## Testing

### Sample Resume for Testing
Create a test resume file with the following content to test the application:

**File: test_resume.txt**
```
John Doe - Software Developer
Email: john.doe@email.com | Phone: (555) 123-4567

SKILLS
Java, Python, JavaScript, React, Node.js, MySQL, PostgreSQL, Docker, AWS, Git

EXPERIENCE
Senior Software Developer at Tech Solutions Inc. (2021-Present)
- Led development of microservices architecture
- Improved performance by 40%
- Mentored 5 junior developers

Software Developer at Digital Innovations LLC (2019-2020)
- Developed RESTful APIs using Spring Boot
- Built responsive web applications with React

EDUCATION
Bachelor of Science in Computer Science
University of California, Berkeley (2018)
GPA: 3.7/4.0
```

Save this as a `.txt` file and upload it through the application to test the analysis features.

## Author
Built with Core Java - No Spring/Spring Boot dependencies
