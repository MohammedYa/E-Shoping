
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Reset Password</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: 'Segoe UI', sans-serif;
}

body {
    min-height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    background: linear-gradient(135deg, #17243a, #304b70);
    padding: 20px;
}

.reset-container {
    width: 100%;
    max-width: 430px;
    background: white;
    padding: 40px;
    border-radius: 16px;
    box-shadow: 0 15px 40px rgba(0, 0, 0, 0.25);
}

.icon {
    width: 65px;
    height: 65px;
    margin: 0 auto 20px;
    display: flex;
    justify-content: center;
    align-items: center;
    background: #edf2ff;
    color: #4169e1;
    border-radius: 50%;
    font-size: 28px;
}

h1 {
    text-align: center;
    color: #202b46;
    font-size: 25px;
    margin-bottom: 10px;
}

.description {
    text-align: center;
    color: #888;
    font-size: 14px;
    line-height: 1.6;
    margin-bottom: 30px;
}

/* Error message styling */
.error-message {
    background: #fff0f0;
    color: #d93025;
    border: 1px solid #ffcaca;
    border-radius: 8px;
    padding: 12px 15px;
    margin-bottom: 20px;
    font-size: 13px;
    text-align: center;
    line-height: 1.5;
}

.form-group {
    margin-bottom: 20px;
}

label {
    display: block;
    color: #202b46;
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 8px;
}

input {
    width: 100%;
    padding: 13px 15px;
    border: 1px solid #dce1eb;
    border-radius: 8px;
    outline: none;
    font-size: 14px;
    transition: 0.3s;
}

input:focus {
    border-color: #4169e1;
    box-shadow: 0 0 0 3px rgba(65, 105, 225, 0.12);
}

input::placeholder {
    color: #aaa;
}

.reset-btn {
    width: 100%;
    padding: 14px;
    margin-top: 8px;
    border: none;
    border-radius: 8px;
    background: #4169e1;
    color: white;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: 0.3s;
}

.reset-btn:hover {
    background: #3154c5;
    transform: translateY(-2px);
}

.back-link {
    display: block;
    text-align: center;
    margin-top: 22px;
    color: #4169e1;
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
}

.back-link:hover {
    text-decoration: underline;
}

@media(max-width: 480px) {
    .reset-container {
        padding: 30px 22px;
    }
}
</style>

</head>

<body>

<div class="reset-container">

    <div class="icon">🔐</div>

    <h1>Reset Password</h1>

    <p class="description">
        Enter your account information and choose a new password.
    </p>

    <% 
        String errorMessage = (String) request.getAttribute("errorMessage");

        if (errorMessage != null) {
    %>
        <div class="error-message">
            <%= errorMessage %>
        </div>
    <%
        }
    %>

    <form action="${pageContext.request.contextPath}/forgotPassword"
          method="post">

        <div class="form-group">
            <label for="userName">Username</label>
            <input type="text"
                   id="userName"
                   name="userName"
                   placeholder="Enter your username"
                   required>
        </div>

        <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email"
                   id="email"
                   name="email"
                   placeholder="Enter your email address"
                   required>
        </div>

        <div class="form-group">
            <label for="newPassword">New Password</label>
            <input type="password"
                   id="newPassword"
                   name="newPassword"
                   placeholder="Enter your new password"
                   minlength="8"
                   required>
        </div>

        <button type="submit" class="reset-btn">
            Update Password
        </button>

    </form>

    <a class="back-link"
       href="${pageContext.request.contextPath}/login">
        ← Back to Login
    </a>

</div>

</body>
</html>
