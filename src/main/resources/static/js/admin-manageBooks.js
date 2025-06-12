(() => {
    'use strict';

    const BookManager = (() => {
        const loader = document.getElementById("loading-text");
        const errorModalBody = document.getElementById("errorModalBody");

        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            return modalEl ? bootstrap.Modal.getOrCreateInstance(modalEl) : null;
        };

        const handleDelete = async (id) => {
            try {
                if (loader) loader.classList.remove("d-none");

                await apiCall(`/admin/book/${id}`, "DELETE");

            } catch (err) {
                const modal = getErrorModal();
                const errorText = err?.enrichedMessage || err?.response?.data?.error || "שגיאה כללית במחיקה";
                if (modal) {
                    errorModalBody.textContent = errorText;
                    modal.show();
                }
            } finally {
                try {
                    const updatedHtml = await apiCall(`/admin/book/fragment`, "GET");
                    const container = document.getElementById("books-container");
                    if (container) {
                        container.outerHTML = updatedHtml; // מחליף גם את עצמו
                        setupDeleteButtons(); // מאזינים מחדש
                    }
                } catch (e) {
                    console.error("שגיאה בעת רענון הספרים:", e);
                } finally {
                    if (loader) loader.classList.add("d-none");
                }
            }
        };

        const setupDeleteButtons = () => {
            const cards = document.querySelectorAll('.book-card');
            cards.forEach(card => {
                const deleteBtn = card.querySelector('.delete-btn');
                const bookId = card.id?.replace('book-card-', '');

                if (deleteBtn && bookId) {
                    const newBtn = deleteBtn.cloneNode(true);
                    deleteBtn.replaceWith(newBtn);

                    newBtn.addEventListener('click', async () => {
                        newBtn.disabled = true;
                        await handleDelete(bookId);
                        newBtn.disabled = false;
                    });
                }
            });
        };

        const init = () => {
            setupDeleteButtons();
        };

        return { init };
    })();

    document.addEventListener('DOMContentLoaded', BookManager.init);
})();
