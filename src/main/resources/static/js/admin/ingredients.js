(() => {
    'use strict';

    /**
     * Module to manage ingredient operations: create, update, delete, filter and render.
     */
    const Ingredients = (() => {
        // DOM elements
        const name = document.getElementById('name');
        const category = document.querySelector('[name="category"]');
        const unit = document.querySelector('[name="unit"]');
        const idField = document.getElementById('id');
        const submitBtn = document.querySelector('button[type="submit"]');
        const resetBtn = document.getElementById("resetBtn");
        const tableBody = document.getElementById('ingredient-table-body');
        const noResultsMessage = document.getElementById("noResultsMessage");
        const categoryFilter = document.getElementById("categoryFilter");
        let ingredientsCache = [];

        /**
         * Fetches all ingredients from the server and renders the table.
         * Also builds the category dropdown for filtering.
         */
        const renderIngredientsTable = async () => {
            try {
                const ingredients = await apiCall('/admin/api/ingredients', 'GET');
                ingredientsCache = ingredients;
                buildCategoryDropdown(ingredients);
                filterTableRows();
            } catch (err) {
                showError(err);
            }
        };

        /**
         * Builds the dropdown filter for categories based on available ingredients.
         * @param {Array<Object>} ingredients - List of ingredient objects.
         */
        const buildCategoryDropdown = (ingredients) => {
            const categories = [...new Set(ingredients.map(i => i.category))].sort();
            categoryFilter.innerHTML = `<option value="">כל הקטגוריות</option>`;
            categories.forEach(cat => {
                const option = document.createElement("option");
                option.value = cat;
                option.textContent = cat;
                categoryFilter.appendChild(option);
            });
        };

        /**
         * Filters and renders the table rows based on search input and selected category.
         */
        const filterTableRows = () => {
            const searchTerm = document.getElementById("ingredientSearch").value.trim().toLowerCase();
            const selectedCategory = categoryFilter.value;
            tableBody.innerHTML = '';
            let visibleCount = 0;

            ingredientsCache.forEach(ingredient => {
                const matchesName = ingredient.name.toLowerCase().includes(searchTerm);
                const matchesCategory = !selectedCategory || ingredient.category === selectedCategory;

                if (matchesName && matchesCategory) {
                    const tr = document.createElement("tr");
                    tr.setAttribute("data-id", ingredient.id);

                    const tdName = document.createElement("td");
                    tdName.textContent = ingredient.name;

                    const tdCategory = document.createElement("td");
                    tdCategory.textContent = ingredient.category;

                    const tdUnit = document.createElement("td");
                    tdUnit.textContent = ingredient.unit;

                    const tdActions = document.createElement("td");

                    const editBtn = document.createElement("button");
                    editBtn.className = "btn btn-warning btn-sm warning-btn me-2 ";
                    editBtn.textContent = "ערוך";

                    const deleteBtn = document.createElement("button");
                    deleteBtn.className = "btn btn-danger btn-sm delete-btn";
                    deleteBtn.textContent = "מחק";

                    tdActions.appendChild(editBtn);
                    tdActions.appendChild(deleteBtn);

                    tr.appendChild(tdName);
                    tr.appendChild(tdCategory);
                    tr.appendChild(tdUnit);
                    tr.appendChild(tdActions);

                    tableBody.appendChild(tr);
                    visibleCount++;
                }
            });

            noResultsMessage.classList.toggle("d-none", visibleCount > 0);
        };

        /**
         * Deletes an ingredient by ID and refreshes the table.
         * @param {string} id - ID of the ingredient to delete.
         */
        const handleDelete = async (id) => {
            try {
                await apiCall(`/admin/api/ingredients/${id}`, 'DELETE');
                showSuccessToast("הרכיב נמחק בהצלחה");
            } catch (err) {
                showError(err);
            } finally {
                await renderIngredientsTable();
            }
        };

        /**
         * Populates the form with the selected row's data for editing.
         * @param {HTMLTableRowElement} row - The table row element to extract data from.
         */
        const handleEdit = (row) => {
            name.value = row.children[0].textContent.trim();
            category.value = row.children[1].textContent.trim();
            unit.value = row.children[2].textContent.trim();
            idField.value = row.getAttribute("data-id");
            submitBtn.textContent = "עדכן";
            resetBtn.classList.remove("d-none");
            document.getElementById("Ingredients-form")?.scrollIntoView({ behavior: "smooth" });
        };

        /**
         * Resets the form fields and button states to default.
         */
        const resetForm = () => {
            name.value = "";
            category.value = "";
            unit.value = "";
            idField.value = "";
            submitBtn.textContent = "שמור";
            resetBtn.classList.add("d-none");
        };

        /**
         * Sets up event delegation for edit/delete buttons in the table.
         */
        const setupDelegation = () => {
            tableBody.addEventListener("click", (event) => {
                const row = event.target.closest("tr");
                if (!row) return;

                if (event.target.classList.contains("delete-btn")) {
                    handleDelete(row.getAttribute("data-id"));
                } else if (event.target.classList.contains("warning-btn")) {
                    handleEdit(row);
                }
            });
        };

        /**
         * Handles the form submit, performing POST or PUT depending on whether editing or creating.
         */
        const handleSubmit = async () => {
            const payload = {
                name: name.value,
                category: category.value,
                unit: unit.value
            };

            const method = idField.value ? 'PUT' : 'POST';
            const url = idField.value ? `/admin/api/ingredients/${idField.value}` : '/admin/api/ingredients';

            try {
                await apiCall(url, method, payload);
                const action = idField.value ? "עודכן" : "התווסף";
                showSuccessToast(`הרכיב ${payload.name} ${action} בהצלחה`);
                resetForm();
            } catch (err) {
                showError(err);
            } finally {
                await renderIngredientsTable();
            }
        };

        /**
         * Validates the input of a given field using Hebrew letters only.
         * @param {string} fieldName - Field name (used to find related DOM elements).
         * @param {string} value - The value to validate.
         * @returns {boolean} - True if valid, false otherwise.
         */
        const validateField = (fieldName, value) => {
            const pattern = /^[א-ת ]+$/;
            const errorElement = document.getElementById(`${fieldName}-error`);
            const inputElement = document.getElementById(fieldName);

            let error = '';
            if (!value.trim()) {
                error = "יש להזין שם לרכיב";
            } else if (!pattern.test(value)) {
                error = "שם הרכיב צריך להכיל רק אותיות בעברית";
            }

            if (errorElement && inputElement) {
                errorElement.textContent = error;
                inputElement.classList.remove('is-valid', 'is-invalid');
                inputElement.classList.add(error ? 'is-invalid' : 'is-valid');
            }

            return !error;
        };

        /**
         * Displays an error message inside a Bootstrap modal.
         * @param {any} err - Error object or message.
         */
        const showError = (err) => {
            const modal = bootstrap.Modal.getOrCreateInstance(document.getElementById("errorModal"));
            const errorMessage = err?.response?.data?.error || err?.enrichedMessage || "שגיאה כללית";
            document.getElementById("errorModalBody").textContent = Array.isArray(errorMessage) ? errorMessage.join('\n') : errorMessage;
            modal.show();
        };

        /**
         * Displays a toast message for successful operations.
         * @param {string} msg - The message to display.
         */
        const showSuccessToast = (msg) => {
            const toastBody = document.getElementById("successToastBody");
            const toast = bootstrap.Toast.getOrCreateInstance(document.getElementById("successToast"));
            toastBody.textContent = msg;
            toast.show();
        };

        /**
         * Initializes the form and all related event listeners.
         */
        const initForm = () => {
            name.oninput = (e) => validateField('name', e.target.value);
            document.getElementById('Ingredients-form').addEventListener('submit', async (event) => {
                event.preventDefault();
                if (validateField('name', name.value)) {
                    await handleSubmit();
                }
            });

            document.getElementById("ingredientSearch").addEventListener("input", filterTableRows);
            categoryFilter.addEventListener("change", filterTableRows);
            resetBtn.addEventListener("click", resetForm);
            setupDelegation();
            renderIngredientsTable();
        };

        return { initForm };
    })();

    // Initialize after DOM is fully loaded
    document.addEventListener('DOMContentLoaded', Ingredients.initForm);
})();
