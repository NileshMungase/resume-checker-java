# Resume Checker - Technical Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Core Java Concepts Used](#core-java-concepts-used)
4. [Project Structure](#project-structure)
5. [Component Details](#component-details)
6. [Database Schema](#database-schema)
7. [API Endpoints](#api-endpoints)
8. [Analysis Algorithm](#analysis-algorithm)
9. [Security Considerations](#security-considerations)
10. [Future Enhancements](#future-enhancements)

## Project Overview

Resume Checker is a comprehensive web-based application built entirely with **Core Java** technologies (no Spring/Spring Boot). It analyzes resumes and provides actionable improvement suggestions.

### Key Features
- **Multi-format Support**: PDF, DOC, DOCX, TXT
- **Intelligent Analysis**: Skills, Experience, Education, Format scoring
- **Actionable Suggestions**: Prioritized improvement recommendations
- **User Management**: Registration, authentication, session management
- **Database Persistence**: MySQL with JDBC
- **Web Interface**: Servlet-based with JSP views

### Technology Stack
- **Backend**: Core Java 8+, Servlets 4.0, JDBC
- **Frontend**: JSP, HTML5, CSS3, JavaScript (Vanilla)
- **Database**: MySQL 8.0
- **Build Tool**: Maven 3.6+
- **Server**: Apache Tomcat 9.x
- **Libraries**:
  - Apache POI (DOCX parsing)
  - Apache PDFBox (PDF parsing)
  - jBCrypt (Password hashing)
  - Gson (JSON processing)
  - Commons FileUpload (File handling)

## Architecture

### Layered Architecture

```
┌─────────────────────────────────────────┐
│         Presentation Layer              │
│  (Servlets, JSP, HTML/CSS/JS)          │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│          Service Layer                  │
│  (Business Logic, Orchestration)        │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│      Data Access Layer (DAO)            │
│     (JDBC, Database Operations)         │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│          Database Layer                 │
│         (MySQL Database)                │
└─────────────────────────────────────────┘
```

### Component Interaction Flow

```
User Request
    ↓
Servlet (Controller)
    ↓
Service Layer (Business Logic)
    ↓
DAO Layer (Data Access)
    ↓
Database
    ↓
Response (JSON/JSP)
```

## Core Java Concepts Used

### 1. Object-Oriented Programming (OOP)
- **Encapsulation**: All model classes with private fields and public getters/setters
- **Inheritance**: Exception hierarchy (ResumeCheckerException → specific exceptions)
- **Polymorphism**: ResumeParser interface with multiple implementations
- **Abstraction**: Service and DAO interfaces

### 2. Exception Handling
- Custom exception hierarchy
- Try-catch-finally blocks throughout
- Proper resource management
- Exception propagation and handling at appropriate layers

### 3. File Handling
- File I/O operations for resume uploads
- Multiple file format parsers (PDF, DOCX, TXT)
- Stream handling with try-with-resources
- File validation and sanitization

### 4. Collection Framework
- **ArrayList**: Dynamic lists for skills, suggestions, resumes
- **HashMap**: Key-value storage for analysis data
- **List**: Interface-based programming
- Stream operations for data transformation

### 5. JDBC (Java Database Connectivity)
- Connection management with singleton pattern
- PreparedStatement for SQL injection prevention
- ResultSet processing
- Transaction management
- Connection pooling configuration

### 6. Servlets
- HTTP request/response handling
- Session management
- Multipart file upload handling
- JSON response generation
- Request forwarding and redirection

### 7. Design Patterns
- **Singleton**: DatabaseConnection, ConfigUtil
- **Factory**: ResumeParserFactory
- **DAO**: Data Access Object pattern
- **MVC**: Model-View-Controller architecture

## Project Structure

```
Resume_Checker/
├── src/
│   ├── main/
│   │   ├── java/com/resumechecker/
│   │   │   ├── model/              # Data models (POJOs)
│   │   │   │   ├── User.java
│   │   │   │   ├── Resume.java
│   │   │   │   ├── AnalysisResult.java
│   │   │   │   ├── Suggestion.java
│   │   │   │   └── Skill.java
│   │   │   │
│   │   │   ├── dao/                # Data Access Objects
│   │   │   │   ├── UserDAO.java
│   │   │   │   ├── ResumeDAO.java
│   │   │   │   ├── AnalysisDAO.java
│   │   │   │   └── SkillDAO.java
│   │   │   │
│   │   │   ├── service/            # Business logic
│   │   │   │   ├── UserService.java
│   │   │   │   └── ResumeService.java
│   │   │   │
│   │   │   ├── servlet/            # Web controllers
│   │   │   │   ├── RegisterServlet.java
│   │   │   │   ├── LoginServlet.java
│   │   │   │   ├── LogoutServlet.java
│   │   │   │   ├── UploadServlet.java
│   │   │   │   ├── AnalyzeServlet.java
│   │   │   │   └── ResultsServlet.java
│   │   │   │
│   │   │   ├── parser/             # File parsers
│   │   │   │   ├── ResumeParser.java (interface)
│   │   │   │   ├── TextResumeParser.java
│   │   │   │   ├── PDFResumeParser.java
│   │   │   │   ├── WordResumeParser.java
│   │   │   │   └── ResumeParserFactory.java
│   │   │   │
│   │   │   ├── analyzer/           # Analysis engine
│   │   │   │   ├── ResumeAnalyzer.java
│   │   │   │   ├── SkillsAnalyzer.java
│   │   │   │   ├── ExperienceAnalyzer.java
│   │   │   │   ├── EducationAnalyzer.java
│   │   │   │   └── FormatAnalyzer.java
│   │   │   │
│   │   │   ├── exception/          # Custom exceptions
│   │   │   │   ├── ResumeCheckerException.java
│   │   │   │   ├── DatabaseException.java
│   │   │   │   ├── FileProcessingException.java
│   │   │   │   ├── AuthenticationException.java
│   │   │   │   └── ValidationException.java
│   │   │   │
│   │   │   └── util/               # Utility classes
│   │   │       ├── DatabaseConnection.java
│   │   │       ├── PasswordUtil.java
│   │   │       ├── ValidationUtil.java
│   │   │       └── ConfigUtil.java
│   │   │
│   │   ├── resources/
│   │   │   ├── db.properties       # Database configuration
│   │   │   └── db/
│   │   │       └── init.sql        # Database schema
│   │   │
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── web.xml         # Deployment descriptor
│   │       ├── css/
│   │       │   └── style.css       # Stylesheets
│   │       ├── jsp/
│   │       │   ├── login.jsp
│   │       │   ├── register.jsp
│   │       │   ├── dashboard.jsp
│   │       │   ├── upload.jsp
│   │       │   └── results.jsp
│   │       └── index.jsp           # Landing page
│
├── pom.xml                         # Maven configuration
├── README.md                       # Project overview
├── SETUP.md                        # Setup instructions
├── DOCUMENTATION.md                # This file
├── .gitignore                      # Git ignore rules
├── quickstart.ps1                  # Windows setup script
└── quickstart.sh                   # Linux/Mac setup script
```

## Component Details

### Model Layer

#### User
- Represents a registered user
- Fields: userId, username, email, passwordHash, fullName, timestamps
- Used for authentication and authorization

#### Resume
- Represents an uploaded resume file
- Fields: resumeId, userId, fileName, filePath, fileType, fileSize, contentText, status
- Status enum: UPLOADED, PROCESSING, ANALYZED, ERROR

#### AnalysisResult
- Stores resume analysis results
- Fields: analysisId, resumeId, scores (overall, skills, experience, education, format)
- Contains extracted information and suggestions list
- Includes score calculation logic

#### Suggestion
- Represents an improvement suggestion
- Fields: suggestionId, analysisId, category, type, text, priority
- Priority enum: HIGH, MEDIUM, LOW

#### Skill
- Represents a skill from the skills database
- Fields: skillId, skillName, category, importanceLevel
- Used for skill matching and scoring

### DAO Layer

All DAOs follow the same pattern:
- Connection management using DatabaseConnection singleton
- PreparedStatement for SQL queries
- Proper resource cleanup in finally blocks
- Exception handling with custom DatabaseException

#### UserDAO
- CRUD operations for users
- Authentication method
- Duplicate checking for username/email

#### ResumeDAO
- CRUD operations for resumes
- Status updates
- User-specific resume retrieval

#### AnalysisDAO
- Analysis result persistence
- Transaction management for analysis + suggestions
- Batch insertion for suggestions

#### SkillDAO
- Skill database queries
- Category-based filtering
- Search functionality

### Service Layer

#### UserService
- User registration with validation
- Login/authentication
- Password hashing
- Duplicate prevention

#### ResumeService
- File upload handling
- Resume parsing orchestration
- Analysis triggering
- File management (save/delete)

### Parser Layer

#### ResumeParser (Interface)
- Defines contract for resume parsers
- Methods: parseResume(), supports()

#### Implementations
- **TextResumeParser**: Plain text files
- **PDFResumeParser**: PDF files using PDFBox
- **WordResumeParser**: DOC/DOCX files using Apache POI

#### ResumeParserFactory
- Factory pattern for parser selection
- Automatic parser detection based on file extension

### Analyzer Layer

#### ResumeAnalyzer
- Main orchestrator for analysis
- Coordinates all sub-analyzers
- Generates comprehensive results
- Creates suggestions based on scores

#### SkillsAnalyzer
- Extracts skills from resume text
- Matches against skills database
- Calculates weighted skill score
- Identifies missing important skills

#### ExperienceAnalyzer
- Extracts years of experience
- Identifies job positions
- Detects achievements
- Scores based on experience depth

#### EducationAnalyzer
- Determines education level
- Extracts degree information
- Identifies institutions
- Scores based on education quality

#### FormatAnalyzer
- Analyzes resume structure
- Checks for standard sections
- Evaluates readability
- Assesses formatting quality

### Servlet Layer

All servlets follow RESTful principles and return JSON for API calls:

#### RegisterServlet
- GET: Display registration form
- POST: Process registration, create user, start session

#### LoginServlet
- GET: Display login form
- POST: Authenticate user, create session

#### UploadServlet
- GET: Display upload form
- POST: Handle file upload, parse resume, save to database

#### AnalyzeServlet
- POST: Trigger resume analysis, return analysis ID

#### ResultsServlet
- GET: Display results page or dashboard
- POST: Return analysis results as JSON

## Database Schema

### Tables

#### users
```sql
user_id INT PRIMARY KEY AUTO_INCREMENT
username VARCHAR(50) UNIQUE NOT NULL
email VARCHAR(100) UNIQUE NOT NULL
password_hash VARCHAR(255) NOT NULL
full_name VARCHAR(100)
created_at TIMESTAMP
updated_at TIMESTAMP
```

#### resumes
```sql
resume_id INT PRIMARY KEY AUTO_INCREMENT
user_id INT FOREIGN KEY
file_name VARCHAR(255) NOT NULL
file_path VARCHAR(500) NOT NULL
file_type VARCHAR(20) NOT NULL
file_size BIGINT
content_text TEXT
upload_date TIMESTAMP
status VARCHAR(20)
```

#### skills
```sql
skill_id INT PRIMARY KEY AUTO_INCREMENT
skill_name VARCHAR(100) UNIQUE NOT NULL
category VARCHAR(50)
importance_level INT
created_at TIMESTAMP
```

#### analysis_results
```sql
analysis_id INT PRIMARY KEY AUTO_INCREMENT
resume_id INT FOREIGN KEY
overall_score DECIMAL(5,2)
skills_score DECIMAL(5,2)
experience_score DECIMAL(5,2)
education_score DECIMAL(5,2)
format_score DECIMAL(5,2)
extracted_skills TEXT
extracted_experience TEXT
extracted_education TEXT
analysis_date TIMESTAMP
```

#### analysis_suggestions
```sql
suggestion_id INT PRIMARY KEY AUTO_INCREMENT
analysis_id INT FOREIGN KEY
category VARCHAR(50)
suggestion_type VARCHAR(50)
suggestion_text TEXT
priority VARCHAR(20)
created_at TIMESTAMP
```

## API Endpoints

### Authentication
- `POST /register` - Register new user
- `POST /login` - Authenticate user
- `GET /logout` - Logout user

### Resume Management
- `POST /upload` - Upload resume file
- `POST /analyze` - Trigger analysis
- `GET /results` - View dashboard or specific results
- `POST /results` - Get results as JSON

## Analysis Algorithm

### Overall Score Calculation
```
Overall Score = (Skills × 0.35) + (Experience × 0.30) + 
                (Education × 0.20) + (Format × 0.15)
```

### Skills Score (0-100)
- Base: Weighted importance of found skills
- Bonus: Skill diversity across categories (+20 max)
- Factors: Skill importance level, category coverage

### Experience Score (0-100)
- Years of experience: 8 points per year (max 40)
- Job positions mentioned: 5 points each (max 20)
- Experience section present: 20 points
- Achievements mentioned: 20 points

### Education Score (0-100)
- Doctorate: 40 points
- Master's: 35 points
- Bachelor's: 30 points
- Diploma: 20 points
- Education section: 20 points
- Institution mentioned: 20 points
- Graduation year: 10 points
- GPA mentioned: 10 points

### Format Score (0-100)
- Standard sections: 6 points each (max 30)
- Word count (200-800): 25 points
- Contact information: 20 points
- Bullet points: 15 points
- Readability: 10 points

## Security Considerations

### Implemented
1. **Password Security**: BCrypt hashing with salt
2. **SQL Injection Prevention**: PreparedStatements
3. **Session Management**: HTTP-only cookies
4. **File Validation**: Extension and size checks
5. **Filename Sanitization**: Path traversal prevention
6. **Input Validation**: Server-side validation for all inputs

### Recommended for Production
1. HTTPS/SSL encryption
2. CSRF token protection
3. Rate limiting
4. File type verification (magic numbers)
5. Content Security Policy headers
6. Regular security audits

## Future Enhancements

### Technical
1. Connection pooling (HikariCP, Apache DBCP)
2. Caching layer (Redis, Ehcache)
3. Asynchronous analysis processing
4. RESTful API with proper versioning
5. Logging framework (Log4j, SLF4J)
6. Unit and integration tests

### Features
1. Resume comparison
2. Job matching
3. ATS (Applicant Tracking System) compatibility check
4. Resume templates
5. Export analysis reports (PDF)
6. Email notifications
7. Multi-language support
8. AI-powered suggestions

### Infrastructure
1. Docker containerization
2. CI/CD pipeline
3. Cloud deployment (AWS, Azure)
4. Load balancing
5. Database replication
6. Monitoring and alerting

## Performance Considerations

### Current Optimizations
- Singleton pattern for database connections
- Batch insertion for suggestions
- Efficient regex patterns
- Resource cleanup

### Scalability Recommendations
- Implement connection pooling
- Add caching for skills database
- Use async processing for analysis
- Implement pagination for large result sets
- Add database indexing
- Consider microservices architecture for high load

## Conclusion

This Resume Checker application demonstrates comprehensive use of core Java concepts without relying on modern frameworks like Spring. It showcases:
- Clean architecture and separation of concerns
- Proper use of OOP principles
- Robust exception handling
- Secure coding practices
- Database interaction with JDBC
- Web development with Servlets and JSP

The project serves as an excellent example of building enterprise-grade applications using fundamental Java technologies.
