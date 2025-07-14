(() => {
    'use strict';

    /**
     * BookManager handles the UI logic for managing books,
     * including delete functionality, toast messages, and error modals.
     */
    const BookManager = (() => {

        /**
         * Sends a DELETE request to remove a book by ID and redirects with a toast.
         * @async
         * @param {string} id - The ID of the book to delete.
         * @returns {Promise<void>}
         */
        const handleDelete = async (id) => {
            try {
                await apiCall(`/admin/book/${id}`, "DELETE");
                window.location.href = window.location.pathname + "?toast=deleted";
            } catch (err) {
                showErrorModal(
                    err?.enrichedMessage ||
                    err?.response?.data?.error ||
                    "General error while deleting"
                );
            }
        };

        /**
         * Finds all delete buttons inside book cards, attaches click listeners,
         * and binds them to delete the respective book.
         * @returns {void}
         */
        const setupDeleteButtons = () => {
            const cards = document.querySelectorAll('.book-card');
            cards.forEach(card => {
                const deleteBtn = card.querySelector('.delete-btn');
                const bookId = card.id?.replace('book-card-', '');

                if (deleteBtn && bookId) {
                    // Clone to remove old listeners if any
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

        /**
         * Displays a Bootstrap toast message.
         * @param {string} message - The message to show in the toast.
         * @returns {void}
         */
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
         * Displays a Bootstrap modal with an error message.
         * @param {string} message - The error message to show.
         * @returns {void}
         */
        const showErrorModal = (message) => {
            const errorModalBody = document.getElementById("errorModalBody");
            if (errorModalBody) errorModalBody.textContent = message;
            const modal = new bootstrap.Modal(document.getElementById("errorModal"));
            modal.show();
        };

        /**
         * Initializes the BookManager module: sets up delete buttons.
         * @returns {void}
         */
        const init = () => {
            setupDeleteButtons();
        };

        return { init, showToast };
    })();

    /**
     * DOMContentLoaded event handler to initialize BookManager
     * and show a toast if a toast query param is found in URL.
     */
    document.addEventListener('DOMContentLoaded', () => {
        BookManager.init();

        const params = new URLSearchParams(window.location.search);
        const toastType = params.get("toast");

        /** @type {Record<string, string>} */
        const toastMessages = {
            "deleted": "הספר נמחק בהצלחה",
        };

        if (toastMessages[toastType]) {
            BookManager.showToast(toastMessages[toastType]);
        }
    });
})();
