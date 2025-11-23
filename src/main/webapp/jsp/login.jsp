<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Login - Resume Checker</title>
        <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    </head>

    <body>
        <div class="container">
            <div class="auth-form">
                <h2>Login to Resume Checker</h2>

                <div id="error-message" class="error-message" style="display:none;"></div>

                <form id="loginForm">
                    <div class="form-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" required>
                    </div>

                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required>
                    </div>

                    <button type="submit" class="btn btn-primary">Login</button>
                </form>

                <p class="auth-link">
                    Don't have an account? <a href="<%= request.getContextPath() %>/register">Register here</a>
                </p>
            </div>
        </div>

        <script>
            document.getElementById('loginForm').addEventListener('submit', function (e) {
                e.preventDefault();

                const formData = new FormData(this);
                const errorDiv = document.getElementById('error-message');

                fetch('<%= request.getContextPath() %>/login', {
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