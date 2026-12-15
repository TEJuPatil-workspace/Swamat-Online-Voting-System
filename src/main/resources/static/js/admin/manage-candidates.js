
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


    // Search and Filter Candidates
    const searchInput = document.getElementById("searchCandidate");
    const statusFilter = document.getElementById("statusFilter");
    const candidateTable = document.getElementById("candidateTable");
    const noResults = document.getElementById("noResults");

    function filterCandidates() {

        const searchValue = searchInput.value.toLowerCase().trim();
        const selectedStatus = statusFilter.value;

        const rows = candidateTable.querySelectorAll("tr");

        let visibleCount = 0;

        rows.forEach(function (row) {

            const candidateName =
                row.cells[1].textContent.toLowerCase();

            const candidateId =
                row.cells[2].textContent.toLowerCase();

            const candidateStatus = row.dataset.status;

            const matchesSearch =
                candidateName.includes(searchValue) ||
                candidateId.includes(searchValue);

            const matchesStatus =
                selectedStatus === "all" ||
                candidateStatus === selectedStatus;

            if (matchesSearch && matchesStatus) {
                row.style.display = "";
                visibleCount++;
            } else {
                row.style.display = "none";
            }

        });

        noResults.hidden = visibleCount !== 0;

    }

    searchInput.addEventListener("input", filterCandidates);
    statusFilter.addEventListener("change", filterCandidates);

});


// View Candidate Demonstration
function viewCandidate(candidateName) {

    alert(
        "Candidate: " + candidateName +
        "\n\nDetailed candidate profile will be connected later."
    );

}


// Logout
function logout() {
    window.location.href = "/logout";
}
