
document.addEventListener("DOMContentLoaded", function () {

    // Responsive navigation menu
    const menuToggle = document.getElementById("menuToggle");
    const navLinks = document.getElementById("navLinks");

    if (menuToggle && navLinks) {

        menuToggle.addEventListener("click", function () {

            navLinks.classList.toggle("active");

            const isOpen = navLinks.classList.contains("active");

            menuToggle.setAttribute("aria-expanded", isOpen);
        });
    }

    // Confirmation before approving or rejecting
    const approveForms = document.querySelectorAll(
        'form[action*="/approve/"]'
    );

    const rejectForms = document.querySelectorAll(
        'form[action*="/reject/"]'
    );

    approveForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = confirm(
                "Are you sure you want to approve this candidate application?"
            );

            if (!confirmed) {
                event.preventDefault();
            }
        });
    });

    rejectForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            const confirmed = confirm(
                "Are you sure you want to reject this candidate application?"
            );

            if (!confirmed) {
                event.preventDefault();
            }
        });
    });

});
