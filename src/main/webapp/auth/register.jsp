
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Create Account | E-commerce</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">
</head>

<body>

    <main class="auth-container">

        <section class="auth-card">

            <header class="auth-header">
                <div class="auth-logo">🛒</div>
                <h1>Create Account</h1>
                <p>Join us and get started today</p>
            </header>

            <%-- General registration error --%>
            <% if (request.getAttribute("registerError") != null) { %>
                <div class="error-message" role="alert">
                    <%= request.getAttribute("registerError") %>
                </div>
            <% } %>

            <form action="${pageContext.request.contextPath}/register"
                  method="post">

                <div class="form-group">

                    <label for="name">Full Name</label>

                    <input
                        type="text"
                        id="name"
                        name="name"
                        placeholder="Enter your full name"
                        autocomplete="name"
                        required>

                </div>

                <div class="form-group">

                    <label for="userName">User Name</label>

                    <input
                        type="text"
                        id="userName"
                        name="userName"
                        placeholder="Choose a username"
                        autocomplete="username"
                        required>

                    <% if (request.getAttribute("userNameError") != null) { %>
                        <div class="error-message" role="alert">
                            <%= request.getAttribute("userNameError") %>
                        </div>
                    <% } %>

                </div>

                <div class="form-group">

                    <label for="email">Email</label>

                    <input
                        type="email"
                        id="email"
                        name="email"
                        placeholder="Enter your email address"
                        autocomplete="email"
                        required>

                    <% if (request.getAttribute("userEmailError") != null) { %>
                        <div class="error-message" role="alert">
                            <%= request.getAttribute("userEmailError") %>
                        </div>
                    <% } %>

                </div>

                <div class="form-group">

                    <label for="password">Password</label>

                    <input
                        type="password"
                        id="password"
                        name="password"
                        placeholder="Create a password"
                        autocomplete="new-password"
                        required>

                </div>

                <button class="auth-btn" type="submit">
                    Create Account
                </button>

            </form>

            <div class="auth-divider">
                or
            </div>

            <footer class="auth-footer">

                Already have an account?

                <a href="${pageContext.request.contextPath}/auth/login.jsp">
                    Login
                </a>

            </footer>

        </section>

    </main>

</body>
</html>
