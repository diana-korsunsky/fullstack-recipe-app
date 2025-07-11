(() => {
    'use strict';

    const RecipeMenu = (() => {
        const loader = document.getElementById("loading-text");

        /**
         * Retrieves the Bootstrap modal instance for displaying error messages.
         * @returns {bootstrap.Modal|null} The Bootstrap Modal instance or null if not found.
         */
        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            return modalEl ? bootstrap.Modal.getOrCreateInstance(modalEl) : null;
        };

        /**
         * Displays an error message in the error modal.
         * @param {string} message - The message to display in the modal.
         */
        const showError = (message) => {
            const modal = getErrorModal();
            const body = document.getElementById("errorModalBody");
            if (modal && body) {
                body.textContent = message;
                modal.show();
            }
        };

        /**
         * Handles soft-deletion of a recipe by its ID using a DELETE API call.
         * Reloads the page upon successful deletion.
         * @param {string|number} id - The recipe ID to delete.
         * @returns {Promise<void>}
         */
        const handleDelete = async (id) => {
            try {
                if (loader) loader.classList.remove("d-none");

                await apiCall(`/admin/api/recipe/${id}`, "DELETE");
                location.reload();
            } catch (err) {
                showError(err?.enrichedMessage || err?.response?.data?.error || "שגיאה כללית במחיקה");
            } finally {
                if (loader) loader.classList.add("d-none");
            }
        };

        /**
         * Loads ingredients of a specific recipe and displays them in the DOM.
         * If already loaded, toggles the visibility.
         * @param {string|number} recipeId - The recipe ID for which to load ingredients.
         * @returns {Promise<void>}
         */
        const loadIngredients = async (recipeId) => {
            const container = document.getElementById('ingredients-' + recipeId);
            const btn = document.querySelector(`[data-load-ingredients][data-recipe-id="${recipeId}"]`);
            if (!container || !btn) return;

            if (container.childElementCount > 0) {
                container.classList.toggle('d-none');
                btn.textContent = container.classList.contains('d-none') ? 'הצג רכיבים' : 'הסתר רכיבים';
                return;
            }

            try {
                if (loader) loader.classList.remove("d-none");

                const response = await fetch(`/admin/api/recipe/${recipeId}/ingredients`);
                if (!response.ok) throw new Error('בעיה בשליפת נתונים');
                const ingredients = await response.json();

                const wrapperDiv = document.createElement('div');
                wrapperDiv.className = 'overflow-auto border rounded bg-white p-2';
                wrapperDiv.style.maxHeight = '280px';

                const topActionRow = document.createElement('div');
                topActionRow.className = 'd-flex justify-content-end mb-2';

                const editButton = document.createElement('a');
                editButton.href = `/admin/recipe/${recipeId}/ingredients`;
                editButton.className = 'btn btn-outline-secondary btn-sm';
                editButton.innerHTML = '<i class="bi bi-pencil"></i> ערוך רכיבים';

                topActionRow.appendChild(editButton);
                wrapperDiv.appendChild(topActionRow);

                const ul = document.createElement('ul');
                ul.className = 'list-group';

                ingredients.forEach(item => {
                    const li = document.createElement('li');
                    li.className = 'list-group-item';

                    const nameSpan = document.createElement('span');
                    nameSpan.textContent = item.ingredientName;

                    const quantitySpan = document.createElement('span');
                    quantitySpan.textContent = ` – ${item.quantity} ${item.unit}`;

                    li.appendChild(nameSpan);
                    li.appendChild(quantitySpan);
                    ul.appendChild(li);
                });

                wrapperDiv.appendChild(ul);
                container.appendChild(wrapperDiv);
                container.classList.remove('d-none');
                btn.textContent = 'הסתר רכיבים';

            } catch (err) {
                showError(err?.message || "שגיאה בטעינת רכיבים");
            } finally {
                if (loader) loader.classList.add("d-none");
            }
        };

        /**
         * Sets up event listeners for all delete buttons in recipe cards.
         * Replaces existing buttons to avoid duplicate listeners.
         */
        const setupDeleteButtons = () => {
            const cards = document.querySelectorAll('.book-card');
            cards.forEach(card => {
                const deleteBtn = card.querySelector('.delete-btn');
                const recipeId = card.querySelector('[data-load-ingredients]')?.getAttribute('data-recipe-id');

                if (deleteBtn && recipeId) {
                    const newBtn = deleteBtn.cloneNode(true);
                    deleteBtn.replaceWith(newBtn);

                    newBtn.addEventListener('click', async () => {
                        newBtn.disabled = true;
                        await handleDelete(recipeId);
                        newBtn.disabled = false;
                    });
                }
            });
        };

        /**
         * Sets up event listeners on all ingredient toggle buttons.
         * Loads ingredients when clicked for the first time.
         */
        const setupButtons = () => {
            document.querySelectorAll('[data-load-ingredients]').forEach(btn => {
                const recipeId = btn.getAttribute('data-recipe-id');
                if (recipeId) {
                    btn.addEventListener('click', () => loadIngredients(recipeId));
                }
            });
        };

        /**
         * Initializes the RecipeMenu module by attaching necessary event handlers.
         */
        const init = () => {
            setupButtons();
            setupDeleteButtons();
        };

        return { loadIngredients, init };
    })();

    /**
     * Executes the RecipeMenu init function after DOM is fully loaded.
     */
    document.addEventListener('DOMContentLoaded', () => {
        RecipeMenu.init();
    });
})();
