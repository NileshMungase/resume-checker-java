<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Resume Checker - Home</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <div class="container">
        <header>
            <h1>Resume Checker</h1>
            <p class="tagline">Analyze and Improve Your Resume with AI-Powered Insights</p>
        </header>

        <main class="hero">
            <div class="hero-content">
                <h2>Welcome to Resume Checker</h2>
                <p>Upload your resume and get instant feedback on how to improve it</p>
                
                <div class="features">
                    <div class="feature">
                        <h3>📄 Smart Analysis</h3>
                        <p>Advanced parsing for PDF, DOCX, and TXT files</p>
                    </div>
                    <div class="feature">
                        <h3>💡 Actionable Insights</h3>
                        <p>Get specific suggestions to improve your resume</p>
                    </div>
                    <div class="feature">
                        <h3>📊 Detailed Scoring</h3>
                        <p>Comprehensive scoring across multiple dimensions</p>
                    </div>
                </div>

                <div class="cta-buttons">
                    <a href="<%= request.getContextPath() %>/register" class="btn btn-primary">Get Started</a>
                    <a href="<%= request.getContextPath() %>/login" class="btn btn-secondary">Login</a>
                </div>
            </div>
        </main>

        <footer>
            <p>&copy; 2024 Resume Checker. Built with Core Java.</p>
        </footer>
    </div>
</body>
</html>
