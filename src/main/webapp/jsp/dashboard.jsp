<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.resumechecker.model.Resume" %>
            <% // Check authentication if (session==null || session.getAttribute("userId")==null) {
                response.sendRedirect(request.getContextPath() + "/login" ); return; } String username=(String)
                session.getAttribute("username"); List<Resume> resumes = (List<Resume>) request.getAttribute("resumes");
                    %>
                    <!DOCTYPE html>
                    <html lang="en">

                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Dashboard - Resume Checker</title>
                        <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
                    </head>

                    <body>
                        <div class="container">
                            <header>
                                <h1>Resume Checker Dashboard</h1>
                                <div class="user-info">
                                    <span>Welcome, <%= username %>!</span>
                                    <a href="<%= request.getContextPath() %>/logout" class="btn btn-small">Logout</a>
                                </div>
                            </header>

                            <main>
                                <div class="dashboard-actions">
                                    <a href="<%= request.getContextPath() %>/upload" class="btn btn-primary">Upload New
                                        Resume</a>
                                </div>

                                <h2>Your Resumes</h2>

                                <% if (resumes !=null && !resumes.isEmpty()) { %>
                                    <div class="resumes-grid">
                                        <% for (Resume resume : resumes) { %>
                                            <div class="resume-card">
                                                <h3>
                                                    <%= resume.getFileName() %>
                                                </h3>
                                                <p class="resume-meta">
                                                    Uploaded: <%= resume.getUploadDate() %><br>
                                                        Status: <span
                                                            class="status-<%= resume.getStatus().name().toLowerCase() %>">
                                                            <%= resume.getStatus() %>
                                                        </span>
                                                </p>
                                                <div class="resume-actions">
                                                    <% if
                                                        (resume.getStatus()==com.resumechecker.model.Resume.ResumeStatus.UPLOADED)
                                                        { %>
                                                        <button onclick="analyzeResume(<%= resume.getResumeId() %>)"
                                                            class="btn btn-primary btn-small">Analyze</button>
                                                        <% } else if
                                                            (resume.getStatus()==com.resumechecker.model.Resume.ResumeStatus.ANALYZED)
                                                            { %>
                                                            <a href="<%= request.getContextPath() %>/results?resumeId=<%= resume.getResumeId() %>"
                                                                class="btn btn-primary btn-small">View Results</a>
                                                            <% } %>
                                                </div>
                                            </div>
                                            <% } %>
                                    </div>
                                    <% } else { %>
                                        <p class="no-data">No resumes uploaded yet. Upload your first resume to get
                                            started!</p>
                                        <% } %>
                            </main>
                        </div>

                        <script>
                            function analyzeResume(resumeId) {
                                const formData = new FormData();
                                formData.append('resumeId', resumeId);

                                fetch('<%= request.getContextPath() %>/analyze', {
                                    method: 'POST',
                                    body: formData
                                })
                                    .then(response => response.json())
                                    .then(data => {
                                        if (data.success) {
                                            alert('Analysis started! Refreshing page...');
                                            location.reload();
                                        } else {
                                            alert('Error: ' + data.error);
                                        }
                                    })
                                    .catch(error => {
                                        alert('An error occurred. Please try again.');
                                    });
                            }
                        </script>
                    </body>

                    </html>