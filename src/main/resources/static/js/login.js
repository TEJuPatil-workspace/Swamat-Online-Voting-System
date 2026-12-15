
document.addEventListener("DOMContentLoaded", function () {

    const loginForm = document.getElementById("loginForm");
    const emailInput = document.getElementById("email");
    const roleInput = document.getElementById("role");
    const passwordInput = document.getElementById("password");
    const togglePassword = document.getElementById("togglePassword");

    // Show / Hide Password
    if (togglePassword && passwordInput) {
        togglePassword.addEventListener("click", function () {
            if (passwordInput.type === "password") {
                passwordInput.type = "text";
                togglePassword.textContent = "Hide";
            } else {
                passwordInput.type = "password";
                togglePassword.textContent = "Show";
            }
        });
    }

    // Login Form Validation
    if (loginForm) {
        loginForm.addEventListener("submit", function (event) {

            if (!emailInput.value.trim()) {
                event.preventDefault();
                alert("Please enter your email address.");
                emailInput.focus();
                return;
            }

            if (!roleInput.value) {
                event.preventDefault();
                alert("Please select your role.");
                roleInput.focus();
                return;
            }

            if (!passwordInput.value.trim()) {
                event.preventDefault();
                alert("Please enter your password.");
                passwordInput.focus();
            }

        });
    }

});
