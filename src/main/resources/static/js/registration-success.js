
document.addEventListener("DOMContentLoaded", function () {

    // =================================
    // Hamburger Navigation
    // =================================

    const menuToggle = document.getElementById("menuToggle");
    const navbarMenu = document.getElementById("navbarMenu");

    if (menuToggle && navbarMenu) {

        menuToggle.addEventListener("click", function () {

            navbarMenu.classList.toggle("show");

            const isExpanded = navbarMenu.classList.contains("show");

            menuToggle.setAttribute("aria-expanded", isExpanded);

        });

        // Close menu after clicking a navigation link
        const navLinks = navbarMenu.querySelectorAll("a");

        navLinks.forEach(function (link) {

            link.addEventListener("click", function () {

                navbarMenu.classList.remove("show");
                menuToggle.setAttribute("aria-expanded", "false");

            });

        });

    }


    // =================================
    // PDF Download
    // =================================

    const downloadBtn = document.getElementById("downloadBtn");
    const registrationSlip = document.getElementById("registrationSlip");

    if (!downloadBtn || !registrationSlip) {
        return;
    }

    downloadBtn.addEventListener("click", async function () {

        if (typeof html2pdf === "undefined") {

            alert("PDF library could not load. Please check your internet connection.");
            return;

        }

        // Prevent multiple clicks
        downloadBtn.disabled = true;
        downloadBtn.textContent = "Preparing PDF...";

        try {

            // Wait for fonts to load
            await document.fonts.ready;

            const images = Array.from(
                registrationSlip.querySelectorAll("img")
            );

            // Wait for images to load
            await Promise.all(

                images.map(function (img) {

                    if (img.complete) {
                        return Promise.resolve();
                    }

                    return new Promise(function (resolve) {

                        img.onload = resolve;
                        img.onerror = resolve;

                    });

                })

            );

            const options = {

                margin: 10,

                filename: "Swamat_Registration_Confirmation.pdf",

                image: {
                    type: "jpeg",
                    quality: 1
                },

                html2canvas: {
                    scale: 3,
                    useCORS: true,
                    backgroundColor: "#ffffff",
                    logging: false
                },

                jsPDF: {
                    unit: "mm",
                    format: "a4",
                    orientation: "portrait"
                },

                pagebreak: {
                    mode: ["avoid-all", "css", "legacy"]
                }

            };

            await html2pdf()
                .set(options)
                .from(registrationSlip)
                .save();

        } catch (error) {

            console.error("PDF Download Error:", error);

            alert("Unable to generate PDF. Please try again.");

        } finally {

            downloadBtn.disabled = false;
            downloadBtn.textContent = "Download Registration Slip (PDF)";

        }

    });

});
