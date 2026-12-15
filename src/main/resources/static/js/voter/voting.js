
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
        navbarContent.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", function () {

                navbarContent.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");

            });

        });

    }

});


// =================================
// Confirm Vote
// =================================

function confirmVote() {

    const selected = document.querySelector(
        'input[name="candidateId"]:checked'
    );

    if (!selected) {
        alert("Please select a candidate before voting!");
        return false;
    }

    return confirm(
        "Are you sure you want to submit your vote? You cannot change it after submission."
    );

}
