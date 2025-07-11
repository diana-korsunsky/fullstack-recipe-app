(() => {
    'use strict';

    const Recipe = (() => {

        const errorModalBody = document.getElementById("errorModalBody");

        const initSearch =()=> {
            const searchBox = document.getElementById('searchBox');

            if (!searchBox) return;

            searchBox.addEventListener('input', function () {
                const searchTerm = this.value.toLowerCase();
                document.querySelectorAll('#ingredientsTable tbody tr').forEach(row => {
                    const name = row.querySelector('.ingredient-name').textContent.toLowerCase();
                    row.style.display = name.includes(searchTerm) ? '' : 'none';
                });
            });
        }

        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            if (!modalEl) {
                return null;
            }
            return bootstrap.Modal.getOrCreateInstance(modalEl);
        };

        const initCheckboxToggle=()=> {
            document.querySelectorAll('.ingredient-checkbox').forEach(checkbox => {
                checkbox.addEventListener('change', function () {
                    const row = this.closest('tr');
                    const input = row.querySelector('.quantity-input');
                    input.disabled = !this.checked;
                    if (!this.checked) input.value = '';
                });
            });
        }

        const submitIngredients = async () => {
            const recipeId = document.getElementById('recipe-id')?.value;
            if (!recipeId) {
                const modal = getErrorModal();
                errorModalBody.textContent = "הרשימה ריקה";
                modal.show();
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
                const errorText = err?.enrichedMessage || err?.response?.data?.error || "יש לבחור לפחות מצרך אחד עם כמות חוקית";
                if (modal) {
                    errorModalBody.textContent = errorText;
                    modal.show();
                }
                return;
            }

            try {
                await window.apiCall(`/admin/api/recipe/${recipeId}/ingredients`, "POST", dataToSend);
                window.location.href = "/admin/recipe";
            }
            catch (error) {
                const modal = getErrorModal();
                const errorText = error?.enrichedMessage || error?.response?.data?.error || "שגיאה בעת נסיון שמירה";
                if (modal) {
                    errorModalBody.textContent = errorText;
                    modal.show();
                }

            }
        }

        function initForm() {
            initSearch();
            initCheckboxToggle();

            const saveBtn = document.getElementById('submitIngredientsBtn');
            if (saveBtn) {
                saveBtn.addEventListener('click', submitIngredients);
            }
        }

        return { initForm };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        Recipe.initForm();
    });

})();
