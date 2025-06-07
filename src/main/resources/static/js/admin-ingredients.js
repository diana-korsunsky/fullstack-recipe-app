(() => {
    'use strict';

    const Ingredients = (() => {
        const ingredientsForm = document.getElementById('Ingredients-form');
        const name = document.getElementById('name');
        const category = document.querySelector('[name="category"]');
        const unit = document.querySelector('[name="unit"]');
        const idField = document.getElementById('id');
        const submitBtn = ingredientsForm.querySelector('button[type="submit"]');
        const resetBtn = document.getElementById("resetBtn");
        const tableBody = document.getElementById('ingredient-table-body');
        const errorModal = new bootstrap.Modal(document.getElementById("errorModal"));
        const errorModalBody = document.getElementById("errorModalBody");

        const handleDelete = async (id) => {
            try {
                await apiCall(`/admin/ingredients/${id}`, "DELETE");

            } catch (err) {
                errorModalBody.textContent = err.response?.data || "שגיאה במחיקה – ייתכן שהרכיב כבר נמחק.";
                errorModal.show();
            }
            finally {
                const updatedHtml = await apiCall("/admin/ingredients/fragment", "GET");
                tableBody.innerHTML = updatedHtml;
            }
        };

        const handleEdit = (row) => {
            const itemId = row.getAttribute("data-id");
            if (!itemId) {
                errorModalBody.textContent = "לא ניתן לערוך פריט ללא מזהה.";
                errorModal.show();
                return;
            }

            const itemName = row.querySelector("td:nth-child(1)").textContent.trim();
            const itemCategory = row.querySelector("td:nth-child(2)").textContent.trim();
            const itemUnit = row.querySelector("td:nth-child(3)").textContent.trim();

            name.value = itemName;
            category.value = itemCategory;
            unit.value = itemUnit;
            idField.value = itemId;

            ingredientsForm.setAttribute("action", `/admin/ingredients/edit/${itemId}`);
            submitBtn.textContent = "עדכן";
            resetBtn.classList.remove("d-none");
        };

        const resetForm = () => {
            ingredientsForm.setAttribute("action", "/admin/ingredients/add");
            ingredientsForm.reset();
            idField.value = "";
            submitBtn.textContent = "שמור";
            resetBtn.classList.add("d-none");
        };

        const setupDelegation = () => {
            tableBody.addEventListener("click", (event) => {
                const deleteBtn = event.target.closest(".delete-btn");
                if (deleteBtn) {
                    const itemId = deleteBtn.closest("tr")?.getAttribute("data-id");
                    if (itemId) handleDelete(itemId);
                    return;
                }

                const editBtn = event.target.closest(".warning-btn");
                if (editBtn) {
                    const row = editBtn.closest("tr");
                    if (row) handleEdit(row);
                }
            });
        };

        const validateField = (fieldName, value) => {
            const rule = validationRules[fieldName];
            const error = rule ? rule(value) : '';
            const errorElement = document.getElementById(`${fieldName}-error`);
            const inputElement = document.getElementById(fieldName);

            if (errorElement && inputElement) {
                errorElement.textContent = error;
                inputElement.classList.remove('is-valid', 'is-invalid');
                inputElement.classList.add(error ? 'is-invalid' : 'is-valid');
            }

            return !error;
        };

        const validateForm = () => {
            const fields = { name: name.value };
            return Object.entries(fields).every(([fieldName, value]) => validateField(fieldName, value));
        };

        const validationRules = {
            name: (value) => {
                if (!value.trim()) return "יש להזין שם לרכיב";
                const pattern = /^[א-ת ]+$/;
                if (!pattern.test(value)) return "שם הרכיב צריך להכיל רק אותיות בעברית";
                return '';
            },
        };

        const initForm = () => {
            name.oninput = (e) => validateField('name', e.target.value);

            ingredientsForm.addEventListener('submit', (event) => {
                event.preventDefault();
                if (!validateForm()) return;
                ingredientsForm.submit();
                resetForm(); // מאתחל את הטופס אחרי שליחה
            });

            resetBtn.addEventListener("click", resetForm);
            setupDelegation();
        };

        return { initForm };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        Ingredients.initForm();
    });
})();
