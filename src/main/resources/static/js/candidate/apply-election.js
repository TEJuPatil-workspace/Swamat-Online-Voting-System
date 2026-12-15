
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

    // Application form validation
    const applicationForm = document.getElementById("applicationForm");

    if (applicationForm) {
        applicationForm.addEventListener("submit", function (event) {

            const election = document.getElementById("electionId");
            const department = document.getElementById("department");

            if (!election.value) {
                event.preventDefault();
                alert("Please select an election.");
                election.focus();
                return;
            }

            if (!department.value.trim()) {
                event.preventDefault();
                alert("Please enter your department.");
                department.focus();
                return;
            }

            if (department.value.trim().length > 100) {
                event.preventDefault();
                alert("Department name cannot exceed 100 characters.");
                department.focus();
            }
        });
    }

});

