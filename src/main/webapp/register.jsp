<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/image/logo.png">
    <title>Register - Career Path Recommendation System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/passwordReset.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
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

<div class="register-wrapper auth-wrapper register-page-wrapper">
    <div class="register-card auth-card register-auth-card">

        <!-- LOGO -->
        <div class="auth-logo">
            <img src="${pageContext.request.contextPath}/image/logo.png" class="logo-img" alt="Career Path logo">
        </div>

        <!-- TITLE -->
        <h1 class="title">Register Account</h1>
        <p class="subtitle">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login.jsp">Login</a>
        </p>

        <!-- ERROR MESSAGE -->
        <% String errorMessage = (String) request.getAttribute("errorMessage"); %>
        <% if (errorMessage != null) { %>
            <div class="error-message"><%= errorMessage %></div>
        <% } %>

        <!-- REGISTER FORM -->
        <form action="${pageContext.request.contextPath}/register" method="post" id="registerForm">

            <!-- ACCOUNT TYPE -->
            <div class="form-group">
                <label>I am a</label>
                <div class="register-role-options">
                    <label class="role-option">
                        <input type="radio" name="status" value="student" onchange="updateAccountFields()" required>
                        <span class="role-icon student-role-icon"><i class="bi bi-mortarboard-fill"></i></span>
                        <span class="role-text">Student</span>
                    </label>

                    <label class="role-option">
                        <input type="radio" name="status" value="graduate" onchange="updateAccountFields()">
                        <span class="role-icon graduate-role-icon"><i class="bi bi-mortarboard"></i></span>
                        <span class="role-text">Graduate</span>
                    </label>
                </div>
            </div>

            <!-- FULL NAME -->
            <div class="form-group">
                <label for="fullName">Full Name</label>
                <div class="auth-input-wrapper">
                    <i class="bi bi-person auth-input-icon"></i>
                    <input type="text" id="fullName" name="fullName" placeholder="Enter your full name" required>
                </div>
            </div>

            <!-- MATRIC NO + SEMESTER -->
            <div class="form-row">
                <div class="form-group">
                    <label for="matricNo">Matric Number</label>
                    <div class="auth-input-wrapper">
                        <i class="bi bi-person-badge auth-input-icon"></i>
                        <input type="text" id="matricNo" name="matricNo" placeholder="Enter matric number">
                    </div>
                </div>

                <div class="form-group" id="semesterGroup">
                    <label for="semester">Semester</label>
                    <select id="semester" name="semester">
                        <option value="">Select Semester</option>
                        <option value="1">Semester 1</option>
                        <option value="2">Semester 2</option>
                        <option value="3">Semester 3</option>
                        <option value="4">Semester 4</option>
                        <option value="5">Semester 5</option>
                        <option value="6">Semester 6</option>
                        <option value="7">Semester 7</option>
                        <option value="8">Semester 8</option>
                    </select>
                </div>
            </div>

            <!-- GRADUATION YEAR (GRADUATES ONLY) -->
            <div class="form-group" id="graduateYearGroup" style="display: none;">
                <label for="graduateYear">Graduation Year</label>
                <div class="auth-input-wrapper">
                    <i class="bi bi-calendar-event auth-input-icon"></i>
                    <input
                        type="number"
                        id="graduateYear"
                        name="graduateYear"
                        placeholder="e.g. 2025"
                        min="1900"
                        max="<%= java.time.Year.now().getValue() %>"
                        step="1">
                </div>
            </div>

            <!-- EMAIL -->
            <div class="form-group">
                <label for="email">Email Address</label>
                <div class="auth-input-wrapper">
                    <i class="bi bi-envelope auth-input-icon"></i>
                    <input type="email" id="email" name="email" placeholder="Enter your email" autocomplete="email" required>
                </div>
            </div>

            <!-- PROGRAMME -->
            <div class="form-group">
                <label for="programme">Programme</label>
                <select id="programme" name="programme" required>
                    <option value="">Select Programme</option>
                    <option value="CS230">CS230 - Bachelor of Computer Science (Hons.)</option>
                    <option value="CS251">CS251 - Bachelor of Computer Science (Hons.) Netcentric Computing</option>
                    <option value="CS253">CS253 - Bachelor of Computer Science (Hons.) Multimedia Computing</option>
                    <option value="CS255">CS255 - Bachelor of Computer Science (Hons.) Computer Networks</option>
                    <option value="CS266">CS266 - Bachelor of Information Technology (Hons.) Information Systems Engineering</option>
                </select>
            </div>

            <!-- PASSWORD ROW -->
            <div class="form-row">

                <!-- PASSWORD -->
                <div class="form-group">
                    <label for="password">Password</label>
                    <div class="auth-input-wrapper password-wrapper">
                        <i class="bi bi-lock-fill auth-input-icon"></i>
                        <input type="password" id="password" name="password" placeholder="Enter password" autocomplete="new-password" required>
                        <button type="button" class="password-toggle" onclick="togglePassword('password', this)">
                            <i class="bi bi-eye-slash"></i>
                        </button>
                    </div>
                </div>

                <!-- CONFIRM PASSWORD -->
                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <div class="auth-input-wrapper password-wrapper">
                        <i class="bi bi-lock-fill auth-input-icon"></i>
                        <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Confirm password" autocomplete="new-password" required>
                        <button type="button" class="password-toggle" onclick="togglePassword('confirmPassword', this)">
                            <i class="bi bi-eye-slash"></i>
                        </button>
                    </div>
                    <div id="passwordMatchMessage" class="password-match-status"></div>
                </div>

            </div>

            <!-- REGISTER BUTTON -->
            <div class="auth-button-wrapper">
                <button type="submit" class="primary-btn auth-primary-btn">
                    Register <i class="bi bi-arrow-right"></i>
                </button>
            </div>

        </form>
    </div>
</div>

<script>
    function updateAccountFields() {
        const selectedRole = document.querySelector('input[name="status"]:checked');
        const semesterGroup = document.getElementById("semesterGroup");
        const semester = document.getElementById("semester");
        const matricNo = document.getElementById("matricNo");
        const graduateYearGroup = document.getElementById("graduateYearGroup");
        const graduateYear = document.getElementById("graduateYear");

        if (!selectedRole) {
            semesterGroup.style.display = "none";
            semester.required = false;
            matricNo.required = false;
            matricNo.closest(".form-group").style.display = "none";
            graduateYearGroup.style.display = "none";
            graduateYear.required = false;
            return;
        }

        if (selectedRole.value === "student") {
            semesterGroup.style.display = "block";
            semester.required = true;
            matricNo.closest(".form-group").style.display = "block";
            matricNo.required = true;

            graduateYearGroup.style.display = "none";
            graduateYear.required = false;
            graduateYear.value = "";
        } else {
            semesterGroup.style.display = "none";
            semester.required = false;
            semester.value = "";
            matricNo.closest(".form-group").style.display = "none";
            matricNo.required = false;
            matricNo.value = "";

            graduateYearGroup.style.display = "block";
            graduateYear.required = true;
        }
    }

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

    // Live Password Matching Validation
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
        updateAccountFields();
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