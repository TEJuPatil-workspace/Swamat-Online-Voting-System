
document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    const navLinks = document.querySelectorAll(".menu a");

    const sections = document.querySelectorAll(
        "#home, #how-it-works, #privacy-policy"
    );

    // Hamburger Menu
    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isOpen = navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isOpen);

        });

    }

    // Navigation Link Click
    navLinks.forEach(function (link) {

        link.addEventListener("click", function (event) {

            const targetId = this.getAttribute("href");

            if (targetId && targetId.startsWith("#")) {

                const targetSection = document.querySelector(targetId);

                if (targetSection) {

                    event.preventDefault();

                    targetSection.scrollIntoView({
                        behavior: "smooth"
                    });

                }

            }

            // Close mobile menu after clicking a link
            if (navbarContent && menuToggle) {

                navbarContent.classList.remove("show");

                menuToggle.setAttribute("aria-expanded", "false");

            }

        });

    });

    // Highlight Active Navigation Link While Scrolling
    function updateActiveLink() {

        let currentSection = "";

        sections.forEach(function (section) {

            const sectionTop = section.offsetTop - 150;

            if (window.scrollY >= sectionTop) {

                currentSection = section.getAttribute("id");

            }

        });

        navLinks.forEach(function (link) {

            link.classList.remove("active");

            if (link.getAttribute("href") === "#" + currentSection) {

                link.classList.add("active");

            }

        });

    }

    window.addEventListener("scroll", updateActiveLink);

    updateActiveLink();

});
