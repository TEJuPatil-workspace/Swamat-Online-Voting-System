
document.addEventListener("DOMContentLoaded", function () {

    // Mobile navigation
    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {
        menuToggle.addEventListener("click", function () {
            navbarContent.classList.toggle("show");

            const isOpen = navbarContent.classList.contains("show");
            menuToggle.setAttribute("aria-expanded", isOpen);
        });
    }


    // Party symbol preview and validation
    const partySymbol = document.getElementById("partySymbol");
    const previewContainer = document.getElementById("symbolPreviewContainer");
    const previewImage = document.getElementById("symbolPreview");

    if (partySymbol) {
        partySymbol.addEventListener("change", function () {

            const file = this.files[0];

            if (!file) {
                previewContainer.style.display = "none";
                previewImage.removeAttribute("src");
                return;
            }

            const allowedTypes = [
                "image/jpeg",
                "image/png",
                "image/webp"
            ];

            if (!allowedTypes.includes(file.type)) {
                alert("Please select a JPG, PNG or WEBP image.");
                this.value = "";
                previewContainer.style.display = "none";
                return;
            }

            if (file.size > 2 * 1024 * 1024) {
                alert("Party symbol size must not exceed 2 MB.");
                this.value = "";
                previewContainer.style.display = "none";
                return;
            }

            const reader = new FileReader();

            reader.onload = function (event) {
                previewImage.src = event.target.result;
                previewContainer.style.display = "block";
            };

            reader.readAsDataURL(file);
        });
    }


    // Form validation
    const editPartyForm = document.getElementById("editPartyForm");

    if (editPartyForm) {
        editPartyForm.addEventListener("submit", function (event) {

            const partyName = document.getElementById("partyName").value.trim();

            if (partyName === "") {
                event.preventDefault();
                alert("Please enter the party name.");
                return;
            }

            if (partyName.length > 100) {
                event.preventDefault();
                alert("Party name cannot exceed 100 characters.");
            }
        });
    }

});
