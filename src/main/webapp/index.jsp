
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Career Path | Discover Your Potential</title>

    <meta name="description"
          content="Discover your strengths, explore IT careers and develop the competencies needed to become career-ready.">

    <link rel="stylesheet"
          href="<%= ctx %>/landing.css">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>

<body>

<!-- Floating Career Decorations -->
<div class="career-float-layer" aria-hidden="true">
    <span class="ambient-float float-1">💻</span>
    <span class="ambient-float float-2">🎓</span>
    <span class="ambient-float float-3">📊</span>
    <span class="ambient-float float-4">☁️</span>
    <span class="ambient-float float-5">🔐</span>
    <span class="ambient-float float-6">🧩</span>
    <span class="ambient-float float-7">🛠️</span>
    <span class="ambient-float float-8">🚀</span>
    <span class="ambient-float float-9">✨</span>
    <span class="ambient-float float-10">📚</span>
</div>

<!-- NAVIGATION -->
<nav class="navbar">
    <a href="#home" class="brand">
        <span class="brand-logo-wrap">
            <img src="<%= ctx %>/image/logo.png" alt="Career Path logo" class="brand-logo">
        </span>
        <span>Career Path</span>
    </a>

    <div class="nav-links" id="navLinks">
        <a href="#home">Home</a>
        <a href="#features">Features</a>
        <a href="#careers">Explore Careers</a>
        <a href="#how-it-works">How It Works</a>
    </div>

    <div class="nav-actions">
        <a href="<%= ctx %>/login.jsp" class="nav-login">Log In</a>
        <a href="<%= ctx %>/register.jsp" class="btn-primary nav-cta">
            Get Started <i class="bi bi-arrow-up-right"></i>
        </a>
    </div>

    <button class="mobile-toggle" id="mobileToggle"
            aria-label="Toggle navigation" aria-expanded="false">
        <i class="bi bi-list"></i>
    </button>
</nav>


<!-- HERO SECTION -->
<section class="hero" id="home">

    <div class="hero-background-circle circle-one"></div>
    <div class="hero-background-circle circle-two"></div>

    <div class="hero-content">

        <div class="hero-text reveal">

            <div class="eyebrow">
                <span class="eyebrow-dot"></span>
                YOUR CAREER JOURNEY STARTS HERE
            </div>

            <h1>
                Discover Your
                <span class="gradient-text">Potential.</span>
                <br>
                Build Your
                <span class="gradient-text">Future.</span>
            </h1>

            <p class="hero-description">
                Your academic performance and personal skills
                tell a story. Discover where you stand, explore
                IT career opportunities and develop the competencies
                to become career-ready.
            </p>

            <div class="hero-buttons">
                <a href="<%= ctx %>/register.jsp" class="btn-primary btn-large">
                    Start Your Journey
                    <i class="bi bi-arrow-right"></i>
                </a>

                <a href="#how-it-works" class="btn-secondary btn-large">
                    <i class="bi bi-play-circle"></i>
                    Discover How It Works
                </a>
            </div>

            <div class="hero-trust">
                <div class="trust-icon">
                    <i class="bi bi-mortarboard"></i>
                </div>
                <div>
                    <strong>Designed for Students & Graduates</strong>
                    <span>Make informed decisions about your career future.</span>
                </div>
            </div>

        </div>


        <!-- FLOATING VISUAL -->
        <div class="hero-visual reveal">

            <!-- Subtle animated career-themed icons around the existing hero visual -->
            <div class="career-floaties" aria-hidden="true">
                <span class="career-float-icon career-float-code"><i class="bi bi-code-slash"></i></span>
                <span class="career-float-icon career-float-database"><i class="bi bi-database"></i></span>
                <span class="career-float-icon career-float-shield"><i class="bi bi-shield-lock"></i></span>
                <span class="career-float-icon career-float-cloud"><i class="bi bi-cloud"></i></span>
                <span class="career-float-icon career-float-chart"><i class="bi bi-bar-chart-line"></i></span>
                <span class="career-float-icon career-float-laptop"><i class="bi bi-laptop"></i></span>
            </div>

            <div class="visual-glow"></div>

            <!-- Floating skill card -->
            <div class="float-card skill-float">
                <div class="mini-card-icon pink">
                    <i class="bi bi-code-slash"></i>
                </div>
                <div>
                    <strong>Technical Skills</strong>
                    <span>Discover what you can improve</span>
                </div>
            </div>

            <!-- Main visual -->
            <div class="main-visual-card">

                <div class="visual-top">
                    <span class="visual-label">
                        <i class="bi bi-stars"></i>
                        YOUR FUTURE PROFILE
                    </span>
                    <span class="visual-status">
                        <span></span> Explore
                    </span>
                </div>

                <div class="visual-center">

                    <div class="orbit orbit-one"></div>
                    <div class="orbit orbit-two"></div>

                    <div class="graduation-icon">
                        <i class="bi bi-mortarboard-fill"></i>
                    </div>

                    <div class="orbit-dot dot-one"></div>
                    <div class="orbit-dot dot-two"></div>
                    <div class="orbit-dot dot-three"></div>

                </div>

                <div class="visual-caption">
                    <h3>Your Potential Has No Limits.</h3>
                    <p>Explore. Learn. Grow. Become career-ready.</p>
                </div>

                <div class="visual-progress">
                    <div class="progress-label">
                        <span>Your development journey</span>
                        <i class="bi bi-stars"></i>
                    </div>
                    <div class="progress-track">
                        <span></span>
                    </div>
                </div>

            </div>


            <!-- Floating career card -->
            <div class="float-card career-float">
                <div class="mini-card-icon mint">
                    <i class="bi bi-briefcase-fill"></i>
                </div>
                <div>
                    <strong>Career Discovery</strong>
                    <span>Find your direction</span>
                </div>
                <i class="bi bi-arrow-up-right float-arrow"></i>
            </div>


            <!-- Floating learning card -->
            <div class="float-card learning-float">
                <div class="mini-card-icon purple">
                    <i class="bi bi-book-half"></i>
                </div>
                <div>
                    <strong>Learning Suggestions</strong>
                    <span>Grow your competencies</span>
                </div>
            </div>

            <div class="sparkle sparkle-one">✦</div>
            <div class="sparkle sparkle-two">✧</div>
            <div class="sparkle sparkle-three">✦</div>

        </div>

    </div>

    <div class="hero-bottom">
        <span>DISCOVER YOUR STRENGTHS</span>
        <span class="bottom-line"></span>
        <span>SHAPE YOUR FUTURE</span>
    </div>

</section>


<!-- FEATURES SECTION -->
<section class="features section-padding" id="features">

    <div class="section-heading reveal">
        <span class="section-eyebrow">WHAT YOU CAN DO</span>
        <h2>Everything You Need to<br>
            <span class="gradient-text">Move Forward.</span>
        </h2>
        <p>
            A more meaningful way to understand your abilities,
            explore career opportunities and work towards your goals.
        </p>
    </div>

    <div class="feature-grid">

        <article class="feature-card feature-lavender reveal">
            <div class="feature-icon">
                <i class="bi bi-clipboard2-check"></i>
            </div>
            <span class="feature-number">01 / ASSESS</span>
            <h3>Skills Assessment</h3>
            <p>
                Reflect on your personal skills and identify
                your strengths through a structured assessment.
            </p>
            <a href="<%= ctx %>/login.jsp" class="feature-link">
                Explore feature <i class="bi bi-arrow-up-right"></i>
            </a>
            <div class="feature-decoration decoration-lavender"></div>
        </article>


        <article class="feature-card feature-pink reveal">
            <div class="feature-icon">
                <i class="bi bi-bar-chart-line"></i>
            </div>
            <span class="feature-number">02 / ANALYSE</span>
            <h3>Profile Analysis</h3>
            <p>
                Understand how your academic performance,
                technical skills and personal competencies
                align with your selected career.
            </p>
            <a href="<%= ctx %>/login.jsp" class="feature-link">
                Explore feature <i class="bi bi-arrow-up-right"></i>
            </a>
            <div class="feature-decoration decoration-pink"></div>
        </article>


        <article class="feature-card feature-blue reveal">
            <div class="feature-icon">
                <i class="bi bi-bullseye"></i>
            </div>
            <span class="feature-number">03 / DISCOVER</span>
            <h3>Career Recommendations</h3>
            <p>
                Explore IT career opportunities based on
                your academic results and personal skills competency.
            </p>
            <a href="<%= ctx %>/login.jsp" class="feature-link">
                Explore feature <i class="bi bi-arrow-up-right"></i>
            </a>
            <div class="feature-decoration decoration-blue"></div>
        </article>


        <article class="feature-card feature-mint reveal">
            <div class="feature-icon">
                <i class="bi bi-book-half"></i>
            </div>
            <span class="feature-number">04 / DEVELOP</span>
            <h3>Learning Suggestions</h3>
            <p>
                Discover curated learning resources that
                help you explore and develop the competencies
                required for your desired career.
            </p>
            <a href="<%= ctx %>/login.jsp" class="feature-link">
                Explore feature <i class="bi bi-arrow-up-right"></i>
            </a>
            <div class="feature-decoration decoration-mint"></div>
        </article>

    </div>

</section>


<!-- CAREER EXPLORATION -->
<section class="career-section section-padding" id="careers">

    <div class="career-heading reveal">
        <div>
            <span class="section-eyebrow">FIND YOUR DIRECTION</span>
            <h2>Which IT Career<br>
                <span class="gradient-text">Could Be Yours?</span>
            </h2>
        </div>

        <p>
            Explore different career paths and discover
            the competencies employers look for.
        </p>
    </div>


    <div class="career-grid">

        <div class="career-card career-card-one reveal">
            <div class="career-card-top">
                <span class="career-icon"><i class="bi bi-code-square"></i></span>
                <span class="career-tag">01</span>
            </div>
            <h3>Software Developer</h3>
            <p>Design and develop software applications and solutions.</p>
            <span class="career-bottom">SOFTWARE DEVELOPMENT</span>
        </div>


        <div class="career-card career-card-two reveal">
            <div class="career-card-top">
                <span class="career-icon"><i class="bi bi-window-stack"></i></span>
                <span class="career-tag">02</span>
            </div>
            <h3>Full Stack Developer</h3>
            <p>Build both the frontend and backend of web applications.</p>
            <span class="career-bottom">WEB DEVELOPMENT</span>
        </div>


        <div class="career-card career-card-three reveal">
            <div class="career-card-top">
                <span class="career-icon"><i class="bi bi-database"></i></span>
                <span class="career-tag">03</span>
            </div>
            <h3>Database Administrator</h3>
            <p>Manage, maintain and secure organizational databases.</p>
            <span class="career-bottom">DATA MANAGEMENT</span>
        </div>


        <div class="career-card career-card-four reveal">
            <div class="career-card-top">
                <span class="career-icon"><i class="bi bi-phone"></i></span>
                <span class="career-tag">04</span>
            </div>
            <h3>Mobile Application Developer</h3>
            <p>Create applications for mobile platforms and devices.</p>
            <span class="career-bottom">MOBILE DEVELOPMENT</span>
        </div>

    </div>

    <p class="career-note">
        <i class="bi bi-info-circle"></i>
        These are examples of IT career paths. Available careers
        depend on the careers configured in the system.
    </p>

</section>


<!-- HOW IT WORKS -->
<section class="workflow-section section-padding" id="how-it-works">

    <div class="section-heading reveal">
        <span class="section-eyebrow">YOUR JOURNEY, SIMPLIFIED</span>
        <h2>Four Steps Towards<br>
            <span class="gradient-text">Career Readiness.</span>
        </h2>
        <p>
            Understand where you are today and identify
            opportunities to develop for tomorrow.
        </p>
    </div>


    <div class="workflow-grid">

        <div class="workflow-step reveal">
            <div class="workflow-number">01</div>
            <div class="workflow-icon workflow-purple">
                <i class="bi bi-person-check"></i>
            </div>
            <h3>Know Yourself</h3>
            <p>
                Provide your academic information,
                technical skills and personal skills assessment.
            </p>
        </div>


        <div class="workflow-step reveal">
            <div class="workflow-number">02</div>
            <div class="workflow-icon workflow-pink">
                <i class="bi bi-graph-up-arrow"></i>
            </div>
            <h3>Understand Your Profile</h3>
            <p>
                Review your strengths and areas that
                require further development.
            </p>
        </div>


        <div class="workflow-step reveal">
            <div class="workflow-number">03</div>
            <div class="workflow-icon workflow-blue">
                <i class="bi bi-compass"></i>
            </div>
            <h3>Explore Your Career</h3>
            <p>
                Discover suitable IT career opportunities
                based on your profile.
            </p>
        </div>


        <div class="workflow-step reveal">
            <div class="workflow-number">04</div>
            <div class="workflow-icon workflow-mint">
                <i class="bi bi-mortarboard"></i>
            </div>
            <h3>Develop Your Skills</h3>
            <p>
                Explore relevant learning resources
                to strengthen your competencies.
            </p>
        </div>

    </div>

</section>


<!-- FINAL CALL TO ACTION -->
<section class="cta-section">

    <div class="cta-decoration cta-circle-one"></div>
    <div class="cta-decoration cta-circle-two"></div>

    <div class="cta-content reveal">

        <span class="cta-eyebrow">
            <i class="bi bi-stars"></i>
            YOUR NEXT CHAPTER STARTS HERE
        </span>

        <h2>
            Your Future Is Not<br>
            <span>Just a Possibility.</span>
        </h2>

        <p>
            Take the first step towards understanding your
            potential and building a career that fits you.
        </p>

        <a href="<%= ctx %>/register.jsp" class="btn-white btn-large">
            Begin Your Journey
            <i class="bi bi-arrow-right"></i>
        </a>

    </div>

    <div class="cta-decoration-icon">
        <i class="bi bi-stars"></i>
    </div>

</section>


<!-- FOOTER -->
<footer class="footer">

    <div class="footer-main">

        <div class="footer-brand">
            <a href="#home" class="brand">
                <span class="brand-icon">
                    <i class="bi bi-stars"></i>
                </span>
                <span>Career Path</span>
            </a>

            <p>
                Helping students and graduates understand
                their competencies and explore their IT career potential.
            </p>
        </div>

        <div class="footer-links">
            <strong>Explore</strong>
            <a href="#features">Features</a>
            <a href="#careers">IT Careers</a>
            <a href="#how-it-works">How It Works</a>
        </div>

        <div class="footer-links">
            <strong>Get Started</strong>
            <a href="<%= ctx %>/login.jsp">Log In</a>
            <a href="<%= ctx %>/register.jsp">Create Account</a>
        </div>

    </div>

    <div class="footer-bottom">
        <span>© <%= java.time.Year.now() %> Career Path Recommendation System.</span>
        <span>Explore. Analyse. Develop. Grow.</span>
    </div>

</footer>


<script>
    // Mobile navigation
    const mobileToggle = document.getElementById("mobileToggle");
    const navLinks = document.getElementById("navLinks");

    mobileToggle.addEventListener("click", function () {
        const isOpen = navLinks.classList.toggle("active");

        mobileToggle.setAttribute("aria-expanded", isOpen);
        mobileToggle.innerHTML = isOpen
            ? '<i class="bi bi-x-lg"></i>'
            : '<i class="bi bi-list"></i>';
    });

    document.querySelectorAll(".nav-links a").forEach(link => {
        link.addEventListener("click", () => {
            navLinks.classList.remove("active");
            mobileToggle.setAttribute("aria-expanded", "false");
            mobileToggle.innerHTML = '<i class="bi bi-list"></i>';
        });
    });

    // Scroll reveal animation
    const observer = new IntersectionObserver(entries => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add("visible");
                observer.unobserve(entry.target);
            }
        });
    }, {
        threshold: 0.12
    });

    document.querySelectorAll(".reveal").forEach(element => {
        observer.observe(element);
    });
</script>

</body>
</html>
