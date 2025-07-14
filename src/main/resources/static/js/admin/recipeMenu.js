(() => {
    'use strict';

    const RecipeMenu = (() => {
        const loader = document.getElementById("loading-text");

        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            return modalEl ? bootstrap.Modal.getOrCreateInstance(modalEl) : null;
        };

        const showError = (message) => {
            const modal = getErrorModal();
            const body = document.getElementById("errorModalBody");
            if (modal && body) {
                body.textContent = message;
                modal.show();
            }
        };

        const handleDelete = async (id) => {
            try {
                if (loader) loader.classList.remove("d-none");
                await apiCall(`/admin/api/recipe/${id}`, "DELETE");
                window.location.href = window.location.pathname + "?toast=deleted";
            } catch (err) {
                showError(err?.enrichedMessage || err?.response?.data?.error || "שגיאה כללית במחיקה");
            } finally {
                if (loader) loader.classList.add("d-none");
            }
        };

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

        const setupButtons = () => {
            document.querySelectorAll('[data-load-ingredients]').forEach(btn => {
                const recipeId = btn.getAttribute('data-recipe-id');
                if (recipeId) {
                    btn.addEventListener('click', () => loadIngredients(recipeId));
                }
            });
        };

        const showToast = (message) => {
            const toastEl = document.getElementById("successToast");
            const toastBody = document.getElementById("successToastBody");

            if (toastEl && toastBody) {
                toastBody.textContent = message;
                const toast = new bootstrap.Toast(toastEl, { delay: 3000 });
                toast.show();
            }
        };

        /**
         * Filters recipes in the DOM dynamically based on name and category.
         */
        const setupDynamicSearch = () => {
            const nameInput = document.getElementById("recipeNameSearch");
            const categorySelect = document.getElementById("recipeCategoryFilter");
            const cards = document.querySelectorAll(".book-card");
            const noResultDiv = createNoResultDiv();

            const filterRecipes = () => {
                const nameQuery = nameInput?.value.trim().toLowerCase() || "";
                const selectedCategory = categorySelect?.value || "";
                let anyVisible = false;

                cards.forEach(card => {
                    const name = card.querySelector(".card-title")?.textContent.trim().toLowerCase() || "";
                    const category = card.getAttribute("data-category") || "";

                    const matchesName = name.includes(nameQuery);
                    const matchesCategory = !selectedCategory || category === selectedCategory;

                    const show = matchesName && matchesCategory;
                    card.parentElement.style.display = show ? "" : "none";
                    if (show) anyVisible = true;
                });

                noResultDiv.style.display = anyVisible ? "none" : "";
            };

            nameInput?.addEventListener("input", filterRecipes);
            categorySelect?.addEventListener("change", filterRecipes);

            function createNoResultDiv() {
                let alert = document.querySelector(".container-recipes + .alert");
                if (!alert) {
                    const container = document.querySelector(".container.container-recipes");
                    alert = document.createElement("div");
                    alert.className = "alert text-center alert-light p-2 mt-3";
                    alert.textContent = "לא נמצאו מתכונים.";
                    alert.style.display = "none";
                    container.parentNode.insertBefore(alert, container.nextSibling);
                }
                return alert;
            }
        };

        const init = () => {
            setupButtons();
            setupDeleteButtons();
            setupDynamicSearch();
        };

        return { loadIngredients, init, showToast };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        RecipeMenu.init();

        const params = new URLSearchParams(window.location.search);
        const toastType = params.get("toast");

        const toastMessages = {
            "added": "הרכיבים נוספו למתכון בהצלחה",
            "deleted": "המתכון נמחק בהצלחה",
        };

        if (toastMessages[toastType]) {
            RecipeMenu.showToast(toastMessages[toastType]);
        }
    });
})();
