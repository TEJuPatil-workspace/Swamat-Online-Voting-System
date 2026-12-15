
document.addEventListener("DOMContentLoaded", function () {

    /* =====================================
       HAMBURGER MENU
    ===================================== */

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


    /* =====================================
       SEARCH AND FILTER ELECTIONS
    ===================================== */

    const searchInput = document.getElementById("searchElection");
    const statusFilter = document.getElementById("statusFilter");
    const table = document.getElementById("electionTable");
    const noResults = document.getElementById("noResults");

    function filterElections() {

        if (!searchInput || !statusFilter || !table) {
            return;
        }

        const searchValue =
            searchInput.value.toLowerCase().trim();

        const selectedStatus =
            statusFilter.value.toLowerCase();

        const rows = table.querySelectorAll("tr");

        let visibleCount = 0;

        rows.forEach(function (row) {

            // Skip rows without election data
            if (!row.cells || row.cells.length < 6) {
                return;
            }

            const electionName =
                row.cells[1].textContent.toLowerCase().trim();

            const electionStatus =
                row.dataset.status || "";

            const matchesSearch =
                electionName.includes(searchValue);

            const matchesStatus =
                selectedStatus === "all" ||
                electionStatus === selectedStatus;

            if (matchesSearch && matchesStatus) {

                row.style.display = "";
                visibleCount++;

            } else {

                row.style.display = "none";

            }

        });

        // Display message when no matching elections exist
        if (noResults) {
            noResults.hidden = visibleCount !== 0;
        }

    }

    if (searchInput) {
        searchInput.addEventListener("input", filterElections);
    }

    if (statusFilter) {
        statusFilter.addEventListener("change", filterElections);
    }

});
