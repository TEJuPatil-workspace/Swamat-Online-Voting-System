
document.addEventListener("DOMContentLoaded", function () {

    // =====================================
    // MOBILE HAMBURGER MENU
    // =====================================

    const menuToggle = document.getElementById("menuToggle");
    const navbarMenu = document.getElementById("navbarMenu");

    if (menuToggle && navbarMenu) {
        menuToggle.addEventListener("click", function () {
            navbarMenu.classList.toggle("show");
            menuToggle.setAttribute(
                "aria-expanded",
                navbarMenu.classList.contains("show")
            );
        });

        navbarMenu.querySelectorAll("a").forEach(function (link) {
            link.addEventListener("click", function () {
                navbarMenu.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");
            });
        });
    }

    // =====================================
    // HIDE OLD WARNING AFTER PAGE REFRESH
    // =====================================

    const errorMessage = document.querySelector(".error-message");

    if (errorMessage) {
        const navigationEntries = performance.getEntriesByType("navigation");

        if (
            navigationEntries.length > 0 &&
            navigationEntries[0].type === "reload"
        ) {
            errorMessage.style.display = "none";
        }
    }

    // =====================================
    // REGISTRATION FORM ELEMENTS
    // =====================================

    const registerForm = document.querySelector("#registerForm");
    const password = document.querySelector("#password");
    const confirmPassword = document.querySelector("#confirmPassword");
    const togglePassword = document.querySelector("#togglePassword");
    const toggleConfirmPassword =
        document.querySelector("#toggleConfirmPassword");
    const mobile = document.querySelector("#mobile");
    const passwordMessage = document.querySelector("#passwordMessage");

    // Candidate photo elements
    const role = document.getElementById("role");
    const photoUploadGroup = document.getElementById("photoUploadGroup");
    const profilePhoto = document.getElementById("profilePhoto");
    const photoPreview = document.getElementById("photoPreview");
    const photoError = document.getElementById("photoError");

    // =====================================
    // SHOW / HIDE PASSWORD
    // =====================================

    function setupPasswordToggle(button, input) {
        if (!button || !input) {
            return;
        }

        button.addEventListener("click", function () {
            if (input.type === "password") {
                input.type = "text";
                button.textContent = "Hide";
            } else {
                input.type = "password";
                button.textContent = "Show";
            }
        });
    }

    setupPasswordToggle(togglePassword, password);
    setupPasswordToggle(toggleConfirmPassword, confirmPassword);

    // =====================================
    // MOBILE NUMBER VALIDATION
    // =====================================

    if (mobile) {
        mobile.addEventListener("input", function () {
            this.value = this.value.replace(/\D/g, "").slice(0, 10);
        });
    }

    // =====================================
    // CANDIDATE PHOTO FIELD
    // =====================================

    function updatePhotoField() {
        if (!role || !photoUploadGroup || !profilePhoto) {
            return;
        }

        const isCandidate = role.value === "CANDIDATE";

        photoUploadGroup.style.display = isCandidate ? "block" : "none";
        profilePhoto.required = isCandidate;

        if (!isCandidate) {
            profilePhoto.value = "";

            if (photoPreview) {
                photoPreview.src = "";
                photoPreview.style.display = "none";
            }

            if (photoError) {
                photoError.textContent = "";
            }
        }
    }

    if (role) {
        role.addEventListener("change", updatePhotoField);
        updatePhotoField();
    }

    // =====================================
    // PROFILE PHOTO PREVIEW AND VALIDATION
    // =====================================

    if (profilePhoto) {
        profilePhoto.addEventListener("change", function () {

            if (photoError) {
                photoError.textContent = "";
            }

            const file = this.files[0];

            if (!file) {
                if (photoPreview) {
                    photoPreview.style.display = "none";
                }
                return;
            }

            const allowedTypes = [
                "image/jpeg",
                "image/png",
                "image/webp"
            ];

            if (!allowedTypes.includes(file.type)) {
                this.value = "";

                if (photoPreview) {
                    photoPreview.style.display = "none";
                }

                if (photoError) {
                    photoError.textContent =
                        "Please select a JPG, PNG, or WEBP image.";
                }

                return;
            }

            const maxSize = 2 * 1024 * 1024;

            if (file.size > maxSize) {
                this.value = "";

                if (photoPreview) {
                    photoPreview.style.display = "none";
                }

                if (photoError) {
                    photoError.textContent =
                        "Photo size must not exceed 2 MB.";
                }

                return;
            }

            if (photoPreview) {
                const reader = new FileReader();

                reader.onload = function (event) {
                    photoPreview.src = event.target.result;
                    photoPreview.style.display = "block";
                };

                reader.readAsDataURL(file);
            }
        });
    }

    // =====================================
    // CONFIRM PASSWORD MATCHING
    // =====================================

    function checkPasswordMatch() {
        if (!password || !confirmPassword || !passwordMessage) {
            return;
        }

        if (confirmPassword.value === "") {
            passwordMessage.textContent = "";
            return;
        }

        if (password.value === confirmPassword.value) {
            passwordMessage.textContent = "Passwords match.";
            passwordMessage.style.color = "#218653";
        } else {
            passwordMessage.textContent = "Passwords do not match.";
            passwordMessage.style.color = "#dc3545";
        }
    }

    if (password && confirmPassword) {
        password.addEventListener("input", checkPasswordMatch);
        confirmPassword.addEventListener("input", checkPasswordMatch);
    }

    // =====================================
    // REGISTRATION FORM VALIDATION
    // =====================================

    if (registerForm) {
        registerForm.addEventListener("submit", function (event) {

            if (!mobile || !password || !confirmPassword) {
                return;
            }

            if (!/^\d{10}$/.test(mobile.value)) {
                event.preventDefault();
                alert("Please enter a valid 10-digit mobile number.");
                mobile.focus();
                return;
            }

            if (password.value.length < 8) {
                event.preventDefault();
                alert("Password must contain at least 8 characters.");
                password.focus();
                return;
            }

            if (password.value !== confirmPassword.value) {
                event.preventDefault();
                alert("Passwords do not match.");
                confirmPassword.focus();
                return;
            }

            // Candidate photo is mandatory
            if (role && role.value === "CANDIDATE") {

                if (!profilePhoto || !profilePhoto.files.length) {
                    event.preventDefault();
                    alert("Please upload your profile photo.");
                    if (profilePhoto) {
                        profilePhoto.focus();
                    }
                    return;
                }
            }
        });
    }

});
