// Department pages: small progressive enhancements. Every page still works without JavaScript.
document.addEventListener("DOMContentLoaded", () => {

    // ---- Add / Update form: live character counter for the department name ----
    const nameInput = document.querySelector("input[data-counter]");
    const counter = document.getElementById("name-count");
    if (nameInput && counter) {
        const max = parseInt(nameInput.getAttribute("maxlength"), 10) || 30;
        const show = () => {
            const left = max - nameInput.value.length;
            counter.textContent = left + " characters left";
            counter.classList.toggle("is-limit", left <= 5);
        };
        nameInput.addEventListener("input", show);
        show();
    }

    // ---- Save button: show "Saving..." and block double clicks ----
    document.querySelectorAll("form.form-card").forEach((form) => {
        form.addEventListener("submit", () => {
            const save = form.querySelector('button[type="submit"]');
            if (save) {
                save.disabled = true;
                save.textContent = "Saving...";
            }
        });
    });
});
