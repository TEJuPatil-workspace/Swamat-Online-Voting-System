
// Mobile Navigation Menu
document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isExpanded = navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isExpanded);

        });

    }

});


// Print Election Results
function printResults() {
    window.print();
}
