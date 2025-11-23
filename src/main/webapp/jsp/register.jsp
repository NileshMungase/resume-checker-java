<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Register - Resume Checker</title>
        <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    </head>

    <body>
        <div class="container">
            <div class="auth-form">
                <h2>Create Your Account</h2>

                <div id="error-message" class="error-message" style="display:none;"></div>

                <form id="registerForm">
                    <div class="form-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" required pattern="[a-zA-Z0-9_]{3,20}"
                            title="3-20 characters, letters, numbers, and underscores only">
                    </div>

                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" required>
                    </div>

                    <div class="form-group">
                        <label for="fullName">Full Name</label>
                        <input type="text" id="fullName" name="fullName" required>
                    </div>

                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required minlength="8"
                            title="At least 8 characters with uppercase, lowercase, and numbers">
                    </div>

                    <button type="submit" class="btn btn-primary">Register</button>
                </form>

                <p class="auth-link">
                    Already have an account? <a href="<%= request.getContextPath() %>/login">Login here</a>
                </p>
            </div>
        </div>

        <script>
            document.getElementById('registerForm').addEventListener('submit', function (e) {
                e.preventDefault();

                const formData = new FormData(this);
                const errorDiv = document.getElementById('error-message');

                fetch('<%= request.getContextPath() %>/register', {
                    method: 'POST',
                    body: formData
                })
                    .then(response => response.json())
                    .then(data => {
                        if (data.success) {
                            window.location.href = '<%= request.getContextPath() %>/results';
                        } else {
                            errorDiv.textContent = data.error;
                            errorDiv.style.display = 'block';
                        }
                    })
                    .catch(error => {
                        errorDiv.textContent = 'An error occurred. Please try again.';
                        errorDiv.style.display = 'block';
                    });
            });
        </script>
    </body>

    </html>