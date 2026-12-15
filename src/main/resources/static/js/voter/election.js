
document.addEventListener("DOMContentLoaded", function () {

    // =================================
    // Hamburger Navigation
    // =================================

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isExpanded = navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isExpanded);

        });

        // Close menu after selecting a navigation link
        const navLinks = navbarContent.querySelectorAll("a");

        navLinks.forEach(function (link) {

            link.addEventListener("click", function () {

                navbarContent.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");

            });

        });

    }


    // =================================
    // Profile Image Interaction
    // =================================

    const profilePic = document.getElementById("profilePic");

    if (profilePic) {

        profilePic.addEventListener("click", function () {

            this.src = this.src.includes("profile.jpg")
                ? "/images/profile2.jpg"
                : "/images/profile.jpg";

        });

    }


    // =================================
    // Sidebar Toggle Using M Key
    // =================================

    const sidebar = document.getElementById("sidebar");

    document.addEventListener("keydown", function (e) {

        // Avoid triggering while typing in form fields
        const tagName = e.target.tagName;

        if (
            e.key.toLowerCase() === "m" &&
            sidebar &&
            tagName !== "INPUT" &&
            tagName !== "TEXTAREA" &&
            !e.target.isContentEditable
        ) {

            sidebar.classList.toggle("hide");

        }

    });

});
