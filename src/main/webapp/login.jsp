<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">
    <title>
        Login - Career Path Recommendation System
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/style.css">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

</head>


<body class="auth-body">


<div class="auth-floating-scene" aria-hidden="true">
    <span class="auth-float">💻</span>
    <span class="auth-float">🎓</span>
    <span class="auth-float">📊</span>
    <span class="auth-float">🧩</span>
    <span class="auth-float">🛠️</span>
    <span class="auth-float">📚</span>
</div>


<div class="auth-decoration auth-decoration-one"></div>
<div class="auth-decoration auth-decoration-two"></div>
<div class="auth-decoration auth-decoration-three"></div>


<div class="register-wrapper auth-wrapper">

    <div class="register-card auth-card">


        <!-- LOGO -->
        <div class="auth-logo">
             <img src="${pageContext.request.contextPath}/image/logo.png" class="logo-img" alt="Career Path logo">

            <div class="auth-logo-dot"></div>

        </div>


        <!-- TITLE -->
        <h1 class="title">
            Welcome Back
        </h1>


        <p class="subtitle">

            Don't have an account?

            <a href="${pageContext.request.contextPath}/register.jsp">
                Register
            </a>

        </p>


        <!-- REGISTRATION SUCCESS -->
        <%
            String registered =
                    request.getParameter(
                            "registered"
                    );
        %>

        <% if ("true".equals(registered)) { %>

            <div class="success-message">

                <i class="bi bi-check-circle-fill"></i>

                Account created successfully.
                You can now log in.

            </div>

        <% } %>


        <!-- LOGIN ERROR -->
        <%
            String errorMessage =
                    (String) request.getAttribute(
                            "errorMessage"
                    );
        %>

        <% if (errorMessage != null) { %>

            <div class="error-message">

                <%= errorMessage %>

            </div>

        <% } %>

        
<% if ("success".equals(request.getParameter("logout"))) { %>

    <div class="logout-success-message">
        <i class="bi bi-check-circle-fill"></i>
        You have successfully logged out.
    </div>

<% } %>



        <!-- LOGIN FORM -->
        <form
            action="${pageContext.request.contextPath}/login"
            method="post">


            <!-- ROLE -->
            <div class="form-group">

                <label>
                    Login As
                </label>


                <div class="role-options">


                    <!-- STUDENT -->
                    <label class="role-option">

                        <input
                            type="radio"
                            name="role"
                            value="student"
                            required>

                        <span class="role-icon student-role-icon">

                            <i class="bi bi-mortarboard-fill"></i>

                        </span>

                        <span class="role-text">
                            Student
                        </span>

                    </label>


                    <!-- GRADUATE -->
                    <label class="role-option">

                        <input
                            type="radio"
                            name="role"
                            value="graduate">

                        <span class="role-icon graduate-role-icon">

                            <i class="bi bi-mortarboard"></i>

                        </span>

                        <span class="role-text">
                            Graduate
                        </span>

                    </label>


                    <!-- ADMIN -->
                    <label class="role-option">

                        <input
                            type="radio"
                            name="role"
                            value="admin">

                        <span class="role-icon admin-role-icon">

                            <i class="bi bi-shield-fill-check"></i>

                        </span>

                        <span class="role-text">
                            Admin
                        </span>

                    </label>

                </div>

            </div>


            <!-- EMAIL -->
            <div class="form-group">

                <label for="email">
                    Email Address
                </label>

                <div class="auth-input-wrapper">

                    <i class="bi bi-envelope auth-input-icon"></i>

                    <input
                        type="email"
                        id="email"
                        name="email"
                        placeholder="Enter your email"
                        autocomplete="email"
                        required>

                </div>

            </div>


            <!-- PASSWORD -->
            <div class="form-group">

                <label for="password">
                    Password
                </label>

                <div class="auth-input-wrapper password-wrapper">

                    <i class="bi bi-lock-fill auth-input-icon"></i>

                    <input
                        type="password"
                        id="password"
                        name="password"
                        placeholder="Enter your password"
                        autocomplete="current-password"
                        required>

                    <button
                        type="button"
                        class="password-toggle"
                        onclick="togglePassword(
                            'password',
                            this
                        )">

                        <i class="bi bi-eye-slash"></i>

                    </button>

                </div>

                <a href="${pageContext.request.contextPath}/forgot-password"
   class="forgot-password">
    Forgot Password?
</a>

            </div>


            <!-- LOGIN BUTTON -->
            <div class="auth-button-wrapper">

                <button
                    type="submit"
                    class="primary-btn auth-primary-btn">

                    Login

                    <i class="bi bi-arrow-right"></i>

                </button>

            </div>

        </form>

    </div>

</div>


<script>

    function togglePassword(
            inputId,
            button) {

        const input =
            document.getElementById(
                inputId
            );

        const icon =
            button.querySelector("i");


        if (input.type === "password") {

            input.type =
                "text";

            icon.classList.remove(
                "bi-eye-slash"
            );

            icon.classList.add(
                "bi-eye"
            );

        } else {

            input.type =
                "password";

            icon.classList.remove(
                "bi-eye"
            );

            icon.classList.add(
                "bi-eye-slash"
            );
        }
    }

</script>

</body>
</html>