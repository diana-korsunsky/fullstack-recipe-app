(() => {
    'use strict';

    const RecipeEditPage = (() => {
        const toast = bootstrap.Toast.getOrCreateInstance(document.getElementById("successToast"));
        const toastBody = document.getElementById("successToastBody");
        const recipeId = window.location.pathname.split("/").pop();

        const showToast = (message) => {
            toastBody.textContent = message;
            toast.show();
        };

        const showModal = (title, body, footer = '') => {
            const modalElement = document.getElementById('genericModal');
            const modalTitle = document.getElementById('genericModalTitle');
            const modalBody = document.getElementById('genericModalBody');
            const modalFooter = document.getElementById('genericModalFooter');

            modalTitle.textContent = title;
            modalBody.innerHTML = body;
            modalFooter.innerHTML = footer;

            const modal = new bootstrap.Modal(modalElement);
            modal.show();
        };

        const toggleEdit = (section) => {
            const inputGroup = document.getElementById(`edit-${section}-group`);
            const display = document.getElementById(`recipe-${section}-display`);
            const button = document.getElementById(`edit-${section}-btn`);
            if (inputGroup && display && button) {
                const isVisible = !inputGroup.classList.contains("d-none");
                inputGroup.classList.toggle("d-none", isVisible);
                display.classList.toggle("d-none", !isVisible);
                button.textContent = isVisible ? "ערוך" : "סגור";
            }
        };

        const updateField = async (field, value, displayId, section) => {
            try {
                await window.apiCall(`/admin/api/recipe/${recipeId}/${field}`, "PUT", { value: value });
                if (displayId) {
                    document.getElementById(displayId).textContent = value;
                }
                toggleEdit(section);
                showToast("המידע עודכן בהצלחה");
            } catch (err) {
                console.error(err);
                showModal("שגיאה", err.enrichedMessage || "שגיאה בעדכון", `
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">סגור</button>
                `);
            }
        };

        const setupEditButton = (section, field, inputId, displayId, validationFieldName) => {
            const editBtn = document.getElementById(`edit-${section}-btn`);
            const saveBtn = document.getElementById(`update-${section}-btn`);
            const input = document.getElementById(inputId);

            editBtn?.addEventListener("click", () => toggleEdit(section));

            saveBtn?.addEventListener("click", async () => {
                const newValue = input?.value?.trim();
                if (!newValue) return;

                const isValid = window.validateField(validationFieldName, newValue, null, inputId);
                if (!isValid) return;

                await updateField(field, newValue, displayId, section);
            });

            input?.addEventListener("input", () => {
                const currentValue = input?.value?.trim();
                window.validateField(validationFieldName, currentValue, null, inputId);
            });
        };

        const setupCategoryEdit = () => {
            const editBtn = document.getElementById("edit-category-btn");
            const saveBtn = document.getElementById("update-category-btn");
            const select = document.getElementById("recipe-category-input");

            editBtn?.addEventListener("click", () => toggleEdit("category"));

            saveBtn?.addEventListener("click", async () => {
                const newCategory = select?.value;
                const isValid = window.validateField("category", newCategory, null, "recipe-category-input");
                if (!isValid) return;

                await updateField("category", newCategory, "recipe-category-display", "category");
            });

            select?.addEventListener("input", (e) => {
                window.validateField("category", e.target.value, null, "recipe-category-input");
            });
        };

        const setupImageUpload = () => {
            const form = document.getElementById("image-upload-form");
            const input = document.getElementById("image-input");
            const editBtn = document.getElementById("edit-image-btn");

            editBtn?.addEventListener("click", () => {
                form.classList.toggle("d-none");
                editBtn.textContent = form.classList.contains("d-none") ? "ערוך" : "סגור";
            });

            form?.addEventListener("submit", async (e) => {
                e.preventDefault();
                const file = input?.files?.[0];
                if (!file) return;

                const isValid = window.validateField("imageFileUpload", file.name, input, "image-input");
                if (!isValid) return;

                const formData = new FormData();
                formData.append("image", file);

                try {
                    await window.apiCall(`/admin/api/recipe/${recipeId}/image`, "POST", formData, true);
                    showToast("התמונה הועלתה בהצלחה");
                    location.reload();
                } catch (err) {
                    console.error(err);
                    showModal("שגיאה", err.enrichedMessage || "שגיאה בהעלאת התמונה", `
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">סגור</button>
                    `);
                }
            });

            input?.addEventListener("input", (e) => {
                window.validateField("imageFileUpload", e.target.value, input, "image-input");
            });
        };

        const init = () => {
            setupEditButton("name", "name", "recipe-name-input", "recipe-name-display", "name");
            setupEditButton("desc", "description", "recipe-desc-input", "recipe-desc-display", "description");
            setupEditButton("inst", "instructions", "recipe-inst-input", "recipe-inst-display", "instructions");
            setupCategoryEdit();
            setupImageUpload();
        };

        return { init };
    })();

    document.addEventListener("DOMContentLoaded", RecipeEditPage.init);
})();
