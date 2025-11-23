-- Resume Checker Database Initialization Script

-- Drop existing tables if they exist
DROP TABLE IF EXISTS analysis_suggestions;
DROP TABLE IF EXISTS analysis_results;
DROP TABLE IF EXISTS resumes;
DROP TABLE IF EXISTS job_requirements;
DROP TABLE IF EXISTS skills;
DROP TABLE IF EXISTS users;

-- Users Table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Resumes Table
CREATE TABLE resumes (
    resume_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(20) NOT NULL,
    file_size BIGINT,
    content_text TEXT,
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'UPLOADED',
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Skills Table (Predefined skills database)
CREATE TABLE skills (
    skill_id INT AUTO_INCREMENT PRIMARY KEY,
    skill_name VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(50),
    importance_level INT DEFAULT 5,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_skill_name (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Job Requirements Table
CREATE TABLE job_requirements (
    requirement_id INT AUTO_INCREMENT PRIMARY KEY,
    job_title VARCHAR(100) NOT NULL,
    required_skills TEXT,
    preferred_skills TEXT,
    min_experience INT,
    education_level VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_job_title (job_title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Analysis Results Table
CREATE TABLE analysis_results (
    analysis_id INT AUTO_INCREMENT PRIMARY KEY,
    resume_id INT NOT NULL,
    overall_score DECIMAL(5,2),
    skills_score DECIMAL(5,2),
    experience_score DECIMAL(5,2),
    education_score DECIMAL(5,2),
    format_score DECIMAL(5,2),
    extracted_skills TEXT,
    extracted_experience TEXT,
    extracted_education TEXT,
    analysis_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (resume_id) REFERENCES resumes(resume_id) ON DELETE CASCADE,
    INDEX idx_resume_id (resume_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Analysis Suggestions Table
CREATE TABLE analysis_suggestions (
    suggestion_id INT AUTO_INCREMENT PRIMARY KEY,
    analysis_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    suggestion_type VARCHAR(50),
    suggestion_text TEXT NOT NULL,
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (analysis_id) REFERENCES analysis_results(analysis_id) ON DELETE CASCADE,
    INDEX idx_analysis_id (analysis_id),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample skills
INSERT INTO skills (skill_name, category, importance_level) VALUES
-- Programming Languages
('Java', 'Programming', 9),
('Python', 'Programming', 9),
('JavaScript', 'Programming', 8),
('C++', 'Programming', 7),
('C#', 'Programming', 7),
('PHP', 'Programming', 6),
('Ruby', 'Programming', 6),
('Go', 'Programming', 7),
('Rust', 'Programming', 6),
('TypeScript', 'Programming', 8),

-- Web Technologies
('HTML', 'Web Development', 8),
('CSS', 'Web Development', 8),
('React', 'Web Development', 9),
('Angular', 'Web Development', 8),
('Vue.js', 'Web Development', 8),
('Node.js', 'Web Development', 9),
('Spring', 'Web Development', 8),
('Django', 'Web Development', 7),
('Flask', 'Web Development', 6),
('Express.js', 'Web Development', 7),

-- Databases
('MySQL', 'Database', 9),
('PostgreSQL', 'Database', 8),
('MongoDB', 'Database', 8),
('Oracle', 'Database', 7),
('SQL Server', 'Database', 7),
('Redis', 'Database', 7),
('Cassandra', 'Database', 6),
('SQLite', 'Database', 6),

-- Cloud & DevOps
('AWS', 'Cloud', 9),
('Azure', 'Cloud', 8),
('Google Cloud', 'Cloud', 8),
('Docker', 'DevOps', 9),
('Kubernetes', 'DevOps', 8),
('Jenkins', 'DevOps', 7),
('Git', 'DevOps', 9),
('CI/CD', 'DevOps', 8),

-- Data Science & AI
('Machine Learning', 'Data Science', 9),
('Deep Learning', 'Data Science', 8),
('TensorFlow', 'Data Science', 8),
('PyTorch', 'Data Science', 8),
('Pandas', 'Data Science', 7),
('NumPy', 'Data Science', 7),
('Scikit-learn', 'Data Science', 7),
('Data Analysis', 'Data Science', 8),

-- Soft Skills
('Communication', 'Soft Skills', 9),
('Leadership', 'Soft Skills', 8),
('Problem Solving', 'Soft Skills', 9),
('Team Collaboration', 'Soft Skills', 8),
('Project Management', 'Soft Skills', 8),
('Agile', 'Soft Skills', 8),
('Scrum', 'Soft Skills', 7);

-- Insert sample job requirements
INSERT INTO job_requirements (job_title, required_skills, preferred_skills, min_experience, education_level) VALUES
('Java Developer', 'Java,Spring,MySQL,Git', 'Docker,Kubernetes,AWS,Microservices', 2, 'Bachelor'),
('Full Stack Developer', 'JavaScript,React,Node.js,MySQL', 'TypeScript,MongoDB,AWS,Docker', 3, 'Bachelor'),
('Data Scientist', 'Python,Machine Learning,Pandas,NumPy', 'TensorFlow,PyTorch,Deep Learning,AWS', 2, 'Master'),
('DevOps Engineer', 'Docker,Kubernetes,Jenkins,Git', 'AWS,Azure,Terraform,Ansible', 3, 'Bachelor'),
('Frontend Developer', 'HTML,CSS,JavaScript,React', 'TypeScript,Vue.js,Angular,Webpack', 2, 'Bachelor');

-- Create a default admin user (password: admin123)
-- Password hash generated using BCrypt
INSERT INTO users (username, email, password_hash, full_name) VALUES
('admin', 'admin@resumechecker.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator');

COMMIT;
