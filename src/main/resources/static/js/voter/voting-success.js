
/* Hamburger Menu */
document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const navbarContent = document.getElementById("navbarContent");

    if (menuToggle && navbarContent) {

        menuToggle.addEventListener("click", function () {

            navbarContent.classList.toggle("show");

            const isExpanded = navbarContent.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isExpanded);

        });

        navbarContent.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", function () {

                navbarContent.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");

            });

        });
    }

});

/* Logout */
function logout() {
    window.location.href = "/logout";
}

/* Print Confirmation Slip */
function printReceipt() {
    window.print();
}

/* Download Confirmation Slip as PDF */
function downloadPDF() {

    const receipt = document.getElementById("receipt");

    if (!receipt) {
        alert("Confirmation slip not found.");
        return;
    }

    if (typeof html2pdf === "undefined") {
        alert("PDF library could not be loaded. Please check your internet connection.");
        return;
    }

    const options = {
        margin: 10,
        filename: "SWAMAT-Voting-Confirmation.pdf",

        image: {
            type: "jpeg",
            quality: 0.98
        },

        html2canvas: {
            scale: 2,
            useCORS: true
        },

        jsPDF: {
            unit: "mm",
            format: "a4",
            orientation: "portrait"
        },

        pagebreak: {
            mode: ["avoid-all", "css"]
        }
    };

    html2pdf()
        .set(options)
        .from(receipt)
        .save();
}
