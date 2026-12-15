
// Navigation Hamburger Menu
document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isExpanded =
                navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isExpanded);
            menuToggle.textContent = isExpanded ? "✕" : "☰";

        });

        // Close menu after selecting a navigation link
        const navLinks = navbarContent.querySelectorAll("a");

        navLinks.forEach(function (link) {

            link.addEventListener("click", function () {

                navbarContent.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");
                menuToggle.textContent = "☰";

            });

        });

    }


    // Search Voters
    const searchInput = document.getElementById("searchVoter");
    const voterTable = document.getElementById("voterTable");
    const noResults = document.getElementById("noResults");

    if (searchInput && voterTable) {

        function searchVoters() {

            const searchValue =
                searchInput.value.toLowerCase().trim();

            const rows = voterTable.querySelectorAll("tr");

            let visibleCount = 0;

            rows.forEach(function (row) {

                const voterDetails =
                    row.textContent.toLowerCase();

                if (voterDetails.includes(searchValue)) {

                    row.style.display = "";
                    visibleCount++;

                } else {

                    row.style.display = "none";

                }

            });

            if (noResults) {
                noResults.hidden = visibleCount !== 0;
            }

        }

        searchInput.addEventListener("input", searchVoters);

    }

});
