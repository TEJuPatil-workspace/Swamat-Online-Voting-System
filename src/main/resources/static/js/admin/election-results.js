
document.addEventListener("DOMContentLoaded", function () {

    // Hamburger Menu

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isOpen = navbarContent.classList.contains("show");

            menuToggle.textContent = isOpen ? "✕" : "☰";
            menuToggle.setAttribute("aria-expanded", isOpen);

        });

        navbarContent.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", function () {

                navbarContent.classList.remove("show");

                menuToggle.textContent = "☰";
                menuToggle.setAttribute("aria-expanded", "false");

            });

        });

    }

});


// Print Election Results

function printResults() {

    const resultsTable = document.getElementById("resultsTable");

    if (!resultsTable || resultsTable.children.length === 0) {
        alert("No election results are available to print.");
        return;
    }

    window.print();

}
