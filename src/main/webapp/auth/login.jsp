
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String userMessage = (String) request.getAttribute("userNameError");
    String passwordMessage = (String) request.getAttribute("passwordError");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | E-commerce</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">

    <style>
        .field-error {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-top: 8px;
            padding: 10px 12px;
            background-color: #fff1f0;
            border: 1px solid #ffccc7;
            border-radius: 8px;
            color: #cf1322;
            font-size: 13px;
            animation: fadeIn 0.3s ease-in-out;
        }

        .field-error span {
            font-size: 16px;
        }

        @keyframes fadeIn {
            from {
                opacity: 0;
                transform: translateY(-5px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
    </style>
</head>

<body>

<main class="auth-container">
    <section class="auth-card">

        <header class="auth-header">
            <div class="auth-logo">🛒</div>
            <h1>Welcome Back!</h1>
            <p>Sign in to your account</p>
        </header>

        <form action="${pageContext.request.contextPath}/login"
              method="post">

            <div class="form-group">

                <label for="loginIdentifier">
                    User Name or Email
                </label>

                <input
                    type="text"
                    id="loginIdentifier"
                    name="userName"
                    placeholder="Enter your username or email"
                    autocomplete="username"
                    required>

                <% if (userMessage != null) { %>
                    <div class="field-error">
                        <span>⚠</span>
                        <%= userMessage %>
                    </div>
                <% } %>

            </div>

            <div class="form-group">

                <label for="password">
                    Password
                </label>

                <input
                    type="password"
                    id="password"
                    name="password"
                    placeholder="Enter your password"
                    autocomplete="current-password"
                    required>

                <% if (passwordMessage != null) { %>
                    <div class="field-error">
                        <span>⚠</span>
                        <%= passwordMessage %>
                    </div>
                <% } %>

            </div>

            <div class="auth-options">

                <label class="remember-me">
                    <input
                        type="checkbox"
                        name="rememberMe"
                        value="true">
                    Remember Me
                </label>

                <a href="${pageContext.request.contextPath}/forgot-password">
                    Forgot Password?
                </a>

            </div>

            <button class="auth-btn" type="submit">
                Login
            </button>

        </form>

        <div class="auth-divider">
            or
        </div>

        <footer class="auth-footer">
            Don't have an account?

            <a href="${pageContext.request.contextPath}/auth/register.jsp">
                Register
            </a>
        </footer>

    </section>
</main>

</body>
</html>
