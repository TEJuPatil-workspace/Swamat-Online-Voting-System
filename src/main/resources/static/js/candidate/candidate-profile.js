
// Hamburger Menu
document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isExpanded = navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isExpanded);

        });

        // Close menu after selecting a link
        const navLinks = navbarContent.querySelectorAll("a");

        navLinks.forEach(function (link) {

            link.addEventListener("click", function () {

                navbarContent.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");

            });

        });

    }


    // Profile Image Toggle
    const profilePic = document.getElementById("profilePic");

    if (profilePic) {

        profilePic.addEventListener("click", function () {

            if (this.src.includes("profile.jpg")) {
                this.src = "/images/profile2.jpg";
            } else {
                this.src = "/images/profile.jpg";
            }

        });

    }

});


// Logout Function
function logout() {
    window.location.href = "/logout";
}


// Print Candidate Profile
function printProfile() {
    window.print();
}
