(() => {
    'use strict';

    const Recipe = (() => {

        /** @type {HTMLElement|null} */
        const errorModalBody = document.getElementById("errorModalBody");

        /**
         * Initializes the search box functionality.
         * Filters table rows based on the input value (ingredient name).
         * Shows or hides the "no results" row accordingly.
         */
        const initSearch = () => {
            const searchBox = document.getElementById('searchBox');
            const noResultsRow = document.getElementById('noResultsRow');

            if (!searchBox) return;

            searchBox.addEventListener('input', function () {
                const searchTerm = this.value.toLowerCase();
                let matchCount = 0;

                document.querySelectorAll('#ingredientsTable tbody tr').forEach(row => {
                    if (row.id === 'noResultsRow') return;

                    const nameCell = row.querySelector('.ingredient-name');
                    const name = nameCell ? nameCell.textContent.toLowerCase() : "";

                    const match = name.includes(searchTerm);
                    row.style.display = match ? '' : 'none';
                    if (match) matchCount++;
                });

                if (noResultsRow) {
                    noResultsRow.classList.toggle("d-none", matchCount > 0);
                }
            });
        };

        /**
         * Retrieves the Bootstrap Modal instance for error handling.
         * @returns {bootstrap.Modal|null} Bootstrap Modal instance or null if not found
         */
        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            return modalEl ? bootstrap.Modal.getOrCreateInstance(modalEl) : null;
        };

        /**
         * Initializes the checkbox toggle functionality for enabling/disabling
         * quantity input fields based on whether a checkbox is selected.
         */
        const initCheckboxToggle = () => {
            document.querySelectorAll('.ingredient-checkbox').forEach(checkbox => {
                checkbox.addEventListener('change', function () {
                    const row = this.closest('tr');
                    const input = row.querySelector('.quantity-input');
                    input.disabled = !this.checked;
                    if (!this.checked) input.value = '';
                });
            });
        };

        /**
         * Collects selected ingredients and their quantities, performs validation,
         * and sends the data to the server via POST.
         * Shows an error modal if validation fails or request fails.
         * On success, redirects the user to the recipe management page with a toast.
         * @returns {Promise<void>}
         */
        const submitIngredients = async () => {
            const recipeId = document.getElementById('recipe-id')?.value;
            if (!recipeId) {
                const modal = getErrorModal();
                errorModalBody.textContent = "הרשימה ריקה";
                modal?.show();
                return;
            }

            const dataToSend = [];

            document.querySelectorAll('.ingredient-checkbox').forEach(checkbox => {
                if (checkbox.checked) {
                    const row = checkbox.closest('tr');
                    const quantityInput = row.querySelector('.quantity-input');
                    const quantity = parseFloat(quantityInput.value);
                    if (isNaN(quantity) || quantity <= 0) return;

                    dataToSend.push({
                        ingredientId: checkbox.getAttribute('data-id'),
                        quantity: quantity
                    });
                }
            });

            if (dataToSend.length === 0) {
                const modal = getErrorModal();
                errorModalBody.textContent = "יש לבחור לפחות מצרך אחד עם כמות חוקית";
                modal?.show();
                return;
            }

            try {
                await window.apiCall(`/admin/api/recipe/${recipeId}/ingredients`, "POST", dataToSend);
                window.location.href = "/admin/recipe?toast=added";
            } catch (error) {
                const modal = getErrorModal();
                const errorText = error?.enrichedMessage || error?.response?.data?.error || "שגיאה בעת נסיון שמירה";
                modal?.show();
                errorModalBody.textContent = errorText;
            }
        };

        /**
         * Initializes the form: binds the search functionality,
         * checkbox logic, and submission event listener.
         */
        const initForm = () => {
            initSearch();
            initCheckboxToggle();

            const saveBtn = document.getElementById('submitIngredientsBtn');
            if (saveBtn) {
                saveBtn.addEventListener('click', submitIngredients);
            }
        };

        return { initForm };
    })();

    /**
     * Initializes the Recipe module after the DOM has fully loaded,
     * and shows a success toast if the query parameter "toast=added" is present.
     */
    document.addEventListener('DOMContentLoaded', () => {
        Recipe.initForm();

        const params = new URLSearchParams(window.location.search);
        if (params.get("toast") === "added") {
            const toastEl = document.getElementById("successToast");
            const toastBody = document.getElementById("successToastBody");

            if (toastEl && toastBody) {
                toastBody.textContent = "המתכון נוצר בהצלחה";
                const toast = new bootstrap.Toast(toastEl, { delay: 3000 });
                toast.show();
            }
        }
    });
})();
