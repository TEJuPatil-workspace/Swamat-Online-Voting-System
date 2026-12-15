
/* =====================================
   LOGOUT FUNCTION
===================================== */

function logout() {
    window.location.href = "/logout";
}

/* =====================================
   HAMBURGER MENU
===================================== */

document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const adminNav = document.getElementById("adminNav");

    if (menuToggle && adminNav) {

        // Open and close navigation menu
        menuToggle.addEventListener("click", function () {

            adminNav.classList.toggle("show");

            const isOpen = adminNav.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isOpen);

        });

        // Close menu after clicking a navigation link
        adminNav.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", function () {

                adminNav.classList.remove("show");

                menuToggle.setAttribute("aria-expanded", "false");

            });

        });

    }

    console.log("SWAMAT Admin Dashboard loaded successfully.");

});
