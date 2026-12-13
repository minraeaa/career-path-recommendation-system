<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">
    <title>Forgot Password | CPRS</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/passwordReset.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
</head>
<body class="password-reset-body">

<main class="password-reset-card">
    <div class="password-reset-symbol">✉</div>

    <h1>Forgot Password?</h1>
    <p>Enter your registered email address to receive a 6-digit verification code.</p>

    <% if (request.getAttribute("formError") != null) { %>
        <div class="password-reset-error">${formError}</div>
    <% } %>

    <% if ("1".equals(request.getParameter("sent"))) { %>
        <div class="password-reset-notice">
            If an account exists for that email, a 6-digit verification code
            will be sent shortly. Please check your inbox and spam folder.
        </div>
    <% } %>

    <form action="${pageContext.request.contextPath}/forgot-password" method="post">
        <label for="email">Email address</label>
        <input
            type="email"
            name="email"
            id="email"
            maxlength="100"
            autocomplete="email"
            placeholder="Enter your registered email"
            required
        >

        <button type="submit">Send Verification Code</button>
    </form>

    <a class="password-reset-back"
       href="${pageContext.request.contextPath}/login.jsp">
        Back to Login
    </a>
</main>

</body>
</html>
