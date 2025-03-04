document.addEventListener("DOMContentLoaded", function () {
    let sidebar = document.querySelector(".sidebar");

    sidebar.addEventListener("mouseenter", function () {
        this.style.width = "150px";
    });

    sidebar.addEventListener("mouseleave", function () {
        this.style.width = "80px";
    });
});
