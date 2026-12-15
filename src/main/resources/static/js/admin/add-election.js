document.addEventListener("DOMContentLoaded", function () {

    // ==========================================
    // 1. HAMBURGER MENU
    // ==========================================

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


    // ==========================================
    // 2. ELECTION FORM ELEMENTS
    // ==========================================

    const electionForm = document.getElementById("electionForm");

    const electionType = document.getElementById("electionType");
    const electionTypeValue = document.getElementById("electionTypeValue");

    const customElectionGroup = document.getElementById("customElectionGroup");
    const customElectionType = document.getElementById("customElectionType");

    const eligibleGroup = document.getElementById("eligibleGroup");

    const customEligibleGroup = document.getElementById("customEligibleGroup");
    const customEligibleValue = document.getElementById("customEligibleValue");

    const startDate = document.getElementById("startDate");
    const endDate = document.getElementById("endDate");


    // ==========================================
    // 3. ELIGIBLE VOTER GROUPS
    // ==========================================

    const eligibleGroups = {

        "Student Elections": [
            "All Registered Students",
            "First Year Students",
            "Second Year Students",
            "Final Year Students",
            "Department-wise Students",
            "Class-wise Students"
        ],

        "College and University Elections": [
            "All College Students",
            "All University Students",
            "Teaching Staff",
            "Non-Teaching Staff",
            "Department-wise Members",
            "College Committee Members"
        ],

        "Government and Public Elections": [
            "Registered Eligible Voters",
            "Constituency-wise Voters",
            "Ward-wise Voters",
            "Gram Panchayat Voters",
            "Municipal Ward Voters"
        ],

        "Government Employee Elections": [
            "All Eligible Government Employees",
            "Permanent Employees",
            "Contract Employees",
            "Department-wise Employees",
            "Employee Association Members"
        ],

        "Corporate and Company Elections": [
            "All Company Employees",
            "Permanent Employees",
            "Contract Employees",
            "Department-wise Employees",
            "Board Members",
            "Shareholders"
        ],

        "Organization and Association Elections": [
            "All Registered Members",
            "Active Members",
            "Committee Members",
            "Department-wise Members",
            "Lifetime Members"
        ],

        "Housing Society Elections": [
            "All Eligible Society Members",
            "Flat Owners",
            "Joint Property Owners",
            "Committee Members",
            "Active Voting Members"
        ],

        "Political Party Elections": [
            "All Registered Party Members",
            "Active Party Members",
            "District Committee Members",
            "State Committee Members",
            "National Committee Members"
        ],

        "Sports Elections": [
            "All Registered Sports Members",
            "Players",
            "Team Captains",
            "Coaches",
            "Sports Association Members",
            "Club Members"
        ],

        "Other Elections": [
            "All Registered Members",
            "Active Members",
            "Committee Members",
            "Department-wise Members",
            "Custom Eligible Group"
        ]

    };


    // ==========================================
    // 4. POPULATE ELIGIBLE GROUPS
    // ==========================================

    function updateEligibleGroups(category, existingGroup = "") {

        if (!eligibleGroup) {
            return;
        }

        eligibleGroup.innerHTML = "";

        const defaultOption = document.createElement("option");

        defaultOption.value = "";
        defaultOption.textContent = "Select eligible voter group";

        eligibleGroup.appendChild(defaultOption);

        const groups = eligibleGroups[category] || [];

        groups.forEach(function (group) {

            const option = document.createElement("option");

            option.value = group;
            option.textContent = group;

            eligibleGroup.appendChild(option);

        });

        eligibleGroup.disabled = false;

        if (customEligibleGroup) {
            customEligibleGroup.hidden = true;
        }

        if (customEligibleValue) {
            customEligibleValue.required = false;
        }

        if (category === "Other Elections") {

            eligibleGroup.value = "Custom Eligible Group";

            if (customEligibleGroup) {
                customEligibleGroup.hidden = false;
            }

            if (customEligibleValue) {
                customEligibleValue.required = true;
                customEligibleValue.value = existingGroup || "";
            }

        } else if (groups.includes(existingGroup)) {

            eligibleGroup.value = existingGroup;

            if (customEligibleValue) {
                customEligibleValue.value = "";
            }

        } else if (existingGroup) {

            // Preserve a previously saved custom eligible group.

            const customOption = document.createElement("option");

            customOption.value = existingGroup;
            customOption.textContent = existingGroup;

            eligibleGroup.appendChild(customOption);
            eligibleGroup.value = existingGroup;

            if (customEligibleValue) {
                customEligibleValue.value = "";
            }

        } else {

            if (customEligibleValue) {
                customEligibleValue.value = "";
            }

        }

    }


    // ==========================================
    // 5. ELECTION CATEGORY CHANGE
    // ==========================================

    function handleElectionCategory(category, existingGroup = "") {

        if (!electionTypeValue || !customElectionGroup || !customElectionType) {
            return;
        }

        const isOther = category === "Other Elections";

        customElectionGroup.hidden = !isOther;
        customElectionType.required = isOther;

        if (!isOther) {
            customElectionType.value = "";
        }

        electionTypeValue.value = category;

        updateEligibleGroups(category, existingGroup);

    }


    // ==========================================
    // 6. INITIALIZE ADD / EDIT PAGE
    // ==========================================

    if (electionType && eligibleGroup) {

        const existingType = electionType.dataset.existingType || "";
        const existingGroup = eligibleGroup.dataset.existingGroup || "";

        const knownCategories = Object.keys(eligibleGroups);

        if (existingType) {

            if (knownCategories.includes(existingType)) {

                electionType.value = existingType;

                handleElectionCategory(existingType, existingGroup);

            } else {

                // Previously saved custom election type.

                electionType.value = "Other Elections";

                customElectionGroup.hidden = false;
                customElectionType.required = true;
                customElectionType.value = existingType;

                electionTypeValue.value = existingType;

                updateEligibleGroups("Other Elections", existingGroup);

            }

        } else {

            // New Add Election page.

            eligibleGroup.innerHTML =
                '<option value="">First select an election category</option>';

            eligibleGroup.disabled = true;

        }

        electionType.addEventListener("change", function () {

            const selectedCategory = electionType.value;

            handleElectionCategory(selectedCategory);

        });

    }


    // ==========================================
    // 7. VOTING DATE VALIDATION
    // ==========================================

    if (startDate && endDate) {

        if (startDate.value) {
            endDate.min = startDate.value;
        }

        startDate.addEventListener("change", function () {

            endDate.min = startDate.value;

            if (endDate.value && endDate.value < startDate.value) {
                endDate.value = "";
            }

        });

    }


    // ==========================================
    // 8. FORM SUBMISSION VALIDATION
    // ==========================================

    if (electionForm) {

        electionForm.addEventListener("submit", function (event) {

            // Date validation

            if (startDate && endDate && endDate.value < startDate.value) {

                event.preventDefault();

                alert("Voting end date cannot be earlier than the start date.");

                endDate.focus();

                return;

            }


            // Election category validation

            if (electionType && !electionType.value) {

                event.preventDefault();

                alert("Please select an election category.");

                electionType.focus();

                return;

            }


            // Custom election type validation

            if (electionType && electionType.value === "Other Elections") {

                if (!customElectionType.value.trim()) {

                    event.preventDefault();

                    alert("Please enter a custom election type.");

                    customElectionType.focus();

                    return;

                }

                electionTypeValue.value = customElectionType.value.trim();

            } else if (electionType && electionTypeValue) {

                electionTypeValue.value = electionType.value;

            }


            // Custom eligible group validation and submission

            if (eligibleGroup && eligibleGroup.value === "Custom Eligible Group") {

                if (!customEligibleValue.value.trim()) {

                    event.preventDefault();

                    alert("Please enter a custom eligible voter group.");

                    customEligibleValue.focus();

                    return;

                }

                const customValue = customEligibleValue.value.trim();

                const existingOption = Array.from(eligibleGroup.options)
                    .find(option => option.value === customValue);

                if (!existingOption) {

                    const newOption = document.createElement("option");

                    newOption.value = customValue;
                    newOption.textContent = customValue;

                    eligibleGroup.appendChild(newOption);

                }

                eligibleGroup.value = customValue;

            }


            // Eligible group validation

            if (eligibleGroup && !eligibleGroup.value) {

                event.preventDefault();

                alert("Please select an eligible voter group.");

                eligibleGroup.focus();

                return;

            }


            // ==========================================
            // 9. POLITICAL PARTY VALIDATION
            // ==========================================

            const selectedParties = document.querySelectorAll(
                'input[name="partyIds"]:checked'
            );

            if (selectedParties.length === 0) {

                event.preventDefault();

                alert("Please select at least one political party for this election.");

                const firstParty = document.querySelector(
                    'input[name="partyIds"]'
                );

                if (firstParty) {
                    firstParty.focus();
                }

                return;

            }

        });

    }

});