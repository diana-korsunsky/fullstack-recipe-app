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

            } catch (err) {
                showError(err?.enrichedMessage || err?.response?.data?.error || "שגיאה כללית במחיקה");
            } finally {
                try {
                    const updatedHtml = await apiCall(`/admin/recipe/fragment`, "GET");
                    const container = document.getElementById("container-recipes");
                    if (container) {
                        container.outerHTML = updatedHtml; // מרנדר הכל מחדש
                        setupDeleteButtons();
                        setupButtons(); // חשוב לטעינת רכיבים
                    }
                } catch (e) {
                    console.error("שגיאה בעת רענון המתכונים:", e);
                } finally {
                    if (loader) loader.classList.add("d-none");
                }
            }
        };

        const load = async (recipeId) => {
            const section = document.getElementById('ingredients-' + recipeId);
            const btn = document.querySelector(`[data-load-ingredients][data-recipe-id="${recipeId}"]`);
            if (!section || !btn) return;

            if (section.innerHTML.trim() !== '') {
                section.classList.toggle('d-none');
                btn.textContent = section.classList.contains('d-none') ? 'הצג רכיבים' : 'הסתר רכיבים';
                return;
            }

            try {
                if (loader) loader.classList.remove("d-none");

                const html = await apiCall(`/admin/recipe/${recipeId}/ingredients/fragment`, "GET");
                section.innerHTML = html;
                section.classList.remove('d-none');
                btn.textContent = 'הסתר רכיבים';

            } catch (err) {
                showError(err?.enrichedMessage || "שגיאה בטעינת רכיבים");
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
                    btn.addEventListener('click', () => load(recipeId));
                }
            });
        };

        const init = () => {
            setupButtons();
            setupDeleteButtons();
        };

        return { load, init };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        RecipeMenu.init();
    });
})();
