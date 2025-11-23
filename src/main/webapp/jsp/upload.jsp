<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <% if (session==null || session.getAttribute("userId")==null) { response.sendRedirect(request.getContextPath()
        + "/login" ); return; } %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Upload Resume - Resume Checker</title>
            <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
        </head>

        <body>
            <div class="container">
                <header>
                    <h1>Upload Your Resume</h1>
                    <a href="<%= request.getContextPath() %>/results" class="btn btn-secondary">Back to Dashboard</a>
                </header>

                <main>
                    <div class="upload-form">
                        <div id="message" class="message" style="display:none;"></div>

                        <form id="uploadForm" enctype="multipart/form-data">
                            <div class="form-group">
                                <label for="resume">Select Resume File</label>
                                <input type="file" id="resume" name="resume" accept=".pdf,.doc,.docx,.txt" required>
                                <p class="help-text">Supported formats: PDF, DOC, DOCX, TXT (Max 10MB)</p>
                            </div>

                            <button type="submit" class="btn btn-primary">Upload and Analyze</button>
                        </form>

                        <div id="uploadProgress" class="progress-bar" style="display:none;">
                            <div class="progress-fill"></div>
                            <p class="progress-text">Uploading...</p>
                        </div>
                    </div>
                </main>
            </div>

            <script>
                document.getElementById('uploadForm').addEventListener('submit', function (e) {
                    e.preventDefault();

                    const formData = new FormData(this);
                    const messageDiv = document.getElementById('message');
                    const progressDiv = document.getElementById('uploadProgress');
                    const form = this;

                    // Show progress
                    progressDiv.style.display = 'block';
                    messageDiv.style.display = 'none';

                    fetch('<%= request.getContextPath() %>/upload', {
                        method: 'POST',
                        body: formData
                    })
                        .then(response => response.json())
                        .then(data => {
                            progressDiv.style.display = 'none';

                            if (data.success) {
                                messageDiv.className = 'message success-message';
                                messageDiv.textContent = 'Resume uploaded successfully! Redirecting...';
                                messageDiv.style.display = 'block';

                                // Redirect to dashboard after 2 seconds
                                setTimeout(() => {
                                    window.location.href = '<%= request.getContextPath() %>/results';
                                }, 2000);
                            } else {
                                messageDiv.className = 'message error-message';
                                messageDiv.textContent = data.error;
                                messageDiv.style.display = 'block';
                            }
                        })
                        .catch(error => {
                            progressDiv.style.display = 'none';
                            messageDiv.className = 'message error-message';
                            messageDiv.textContent = 'An error occurred. Please try again.';
                            messageDiv.style.display = 'block';
                        });
                });
            </script>
        </body>

        </html>