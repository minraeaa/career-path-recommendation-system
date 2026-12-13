<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">
    <title>Reset Password | CPRS</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/passwordReset.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
</head>
<body class="password-reset-body">

<main class="password-reset-card">
    <div class="password-reset-symbol">
        <i class="bi bi-lock-fill"></i>
    </div>

    <h1>Reset Password</h1>
    <p>Enter the 6-digit verification code sent to your email and choose your new password.</p>

    <% if ("1".equals(request.getParameter("sent"))) { %>
        <div class="password-reset-notice">
            If an account exists for that email, a verification code has been sent.
            Please check your inbox and spam folder.
        </div>
    <% } %>

    <% if (request.getAttribute("formError") != null) { %>
        <div class="password-reset-error">${formError}</div>
    <% } %>

    <form action="${pageContext.request.contextPath}/reset-password"
          method="post"
          id="resetPasswordForm">

        <label for="code">6-Digit Code</label>
        <div class="auth-input-wrapper">
            <input
                type="text"
                name="code"
                id="code"
                maxlength="6"
                pattern="[0-9]{6}"
                inputmode="numeric"
                autocomplete="one-time-code"
                placeholder="e.g. 123456"
                required
            >
        </div>

        <label for="password">New password</label>
        <div class="auth-input-wrapper password-wrapper">
            <input
                type="password"
                name="password"
                id="password"
                minlength="8"
                maxlength="72"
                autocomplete="new-password"
                placeholder="Enter new password"
                required
            >
            <button type="button" class="password-toggle"
                    onclick="togglePassword('password', this)">
                <i class="bi bi-eye-slash"></i>
            </button>
        </div>

        <label for="confirmPassword">Confirm new password</label>
        <div class="auth-input-wrapper password-wrapper">
            <input
                type="password"
                name="confirmPassword"
                id="confirmPassword"
                minlength="8"
                maxlength="72"
                autocomplete="new-password"
                placeholder="Confirm new password"
                required
            >
            <button type="button" class="password-toggle"
                    onclick="togglePassword('confirmPassword', this)">
                <i class="bi bi-eye-slash"></i>
            </button>
        </div>

        <div id="passwordMatchMessage" class="password-match-status"></div>

        <button type="submit">Update Password</button>
    </form>

    <a class="password-reset-back"
       href="${pageContext.request.contextPath}/login.jsp">
        Back to Login
    </a>
</main>

<script>
    function togglePassword(inputId, button) {
        const input = document.getElementById(inputId);
        const icon = button.querySelector("i");

        if (input.type === "password") {
            input.type = "text";
            icon.classList.remove("bi-eye-slash");
            icon.classList.add("bi-eye");
        } else {
            input.type = "password";
            icon.classList.remove("bi-eye");
            icon.classList.add("bi-eye-slash");
        }
    }

    function checkPasswordMatch() {
        const password = document.getElementById("password");
        const confirmPassword = document.getElementById("confirmPassword");
        const matchMessage = document.getElementById("passwordMatchMessage");

        if (!confirmPassword.value) {
            matchMessage.style.display = "none";
            confirmPassword.setCustomValidity("");
            return;
        }

        if (password.value === confirmPassword.value) {
            matchMessage.textContent = "✓ Passwords match";
            matchMessage.className = "password-match-status match-success";
            matchMessage.style.display = "block";
            confirmPassword.setCustomValidity("");
        } else {
            matchMessage.textContent = "✕ Passwords do not match";
            matchMessage.className = "password-match-status match-error";
            matchMessage.style.display = "block";
            confirmPassword.setCustomValidity("Passwords do not match.");
        }
    }

    document.addEventListener("DOMContentLoaded", function() {
        const pwdInput = document.getElementById("password");
        const confirmInput = document.getElementById("confirmPassword");

        if (pwdInput && confirmInput) {
            pwdInput.addEventListener("input", checkPasswordMatch);
            confirmInput.addEventListener("input", checkPasswordMatch);
        }
    });
</script>

</body>
</html>
