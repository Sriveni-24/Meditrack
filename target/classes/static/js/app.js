document.addEventListener("DOMContentLoaded", function () {
    // Confirm before deleting a medicine
    const deleteForms = document.querySelectorAll(".delete-form");
    deleteForms.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!confirm("Are you sure you want to delete this medicine?")) {
                event.preventDefault();
            }
        });
    });
});