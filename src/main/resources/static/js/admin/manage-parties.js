
document.addEventListener("DOMContentLoaded", function () {

    // =====================================
    // RESPONSIVE NAVIGATION
    // =====================================

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isOpen = navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isOpen);
        });
    }


    // =====================================
    // PARTY SEARCH AND STATUS FILTER
    // =====================================

    const searchParty = document.getElementById("searchParty");
    const statusFilter = document.getElementById("statusFilter");
    const partyTable = document.getElementById("partyTable");
    const noResults = document.getElementById("noResults");

    function filterParties() {

        if (!partyTable) {
            return;
        }

        const searchValue = searchParty
            ? searchParty.value.trim().toLowerCase()
            : "";

        const selectedStatus = statusFilter
            ? statusFilter.value.toLowerCase()
            : "all";

        const rows = partyTable.querySelectorAll("tr[data-status]");

        let visibleCount = 0;

        rows.forEach(function (row) {

            const partyName = row.cells[2]
                ? row.cells[2].textContent.toLowerCase()
                : "";

            const partyStatus = row.getAttribute("data-status");

            const matchesSearch = partyName.includes(searchValue);

            const matchesStatus =
                selectedStatus === "all" ||
                partyStatus === selectedStatus;

            if (matchesSearch && matchesStatus) {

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

    if (searchParty) {
        searchParty.addEventListener("input", filterParties);
    }

    if (statusFilter) {
        statusFilter.addEventListener("change", filterParties);
    }


    // =====================================
    // PARTY FORM VALIDATION
    // =====================================

    const partyForm = document.querySelector(
        'form[action*="/admin/add-party"]'
    );

    const partyName = document.getElementById("partyName");
    const partySymbol = document.getElementById("partySymbol");

    const MAX_FILE_SIZE = 2 * 1024 * 1024;

    const ALLOWED_TYPES = [
        "image/jpeg",
        "image/png",
        "image/webp"
    ];

    if (partyForm) {

        partyForm.addEventListener("submit", function (event) {

            if (partyName && partyName.value.trim() === "") {

                event.preventDefault();

                alert("Please enter a party name.");

                partyName.focus();

                return;
            }

            if (!partySymbol || !partySymbol.files.length) {

                event.preventDefault();

                alert("Please upload a party symbol.");

                return;
            }

            const file = partySymbol.files[0];

            if (!ALLOWED_TYPES.includes(file.type)) {

                event.preventDefault();

                alert("Only JPG, PNG and WEBP images are allowed.");

                partySymbol.value = "";

                return;
            }

            if (file.size > MAX_FILE_SIZE) {

                event.preventDefault();

                alert("Party symbol size must not exceed 2 MB.");

                partySymbol.value = "";

                return;
            }
        });
    }


    // =====================================
    // CLEAR FORM
    // =====================================

    const resetButton = document.querySelector(
        ".reset-btn"
    );

    if (resetButton) {

        resetButton.addEventListener("click", function () {

            if (partyForm) {
                partyForm.reset();
            }
        });
    }

});
