(() => {
    'use strict';

    /**
     * Module for updating the cart badge and handling cart-related interactions.
     */
    const CartBadgeUpdater = (() => {

        const badgeElement = document.querySelector('.cart-badge');

        /**
         * Attaches event listeners to all "Add to Cart" buttons and handles the click event.
         * Sends a request to add the selected book to the cart and updates the UI accordingly.
         * Handles success, out-of-stock, and error scenarios.
         */
        const addToCart = async () => {
            const addButtons = document.querySelectorAll('.btn-cart');

            addButtons.forEach(button => {
                button.addEventListener('click', async () => {
                    const bookId = button.dataset.bookId;

                    try {
                        const data = await apiCall('/user/card/api/add', 'POST', { bookId, quantity: 1 });

                        if (data.success && badgeElement) {
                            await updateCartCount(); // Always fetch the updated count from server
                            showSuccessToast('הספר נוסף לעגלת הקניות');
                        } else if (data.error?.includes("חסר במלאי")) {
                            showErrorModal(data.error);
                            button.remove();
                            const ribbon = button.closest('.book-card-wrapper')?.querySelector('.out-of-stock-ribbon');
                            if (ribbon) ribbon.classList.remove('d-none');
                        } else {
                            showErrorModal(data.error || "שגיאה לא צפויה בעת הוספת הספר לעגלה");
                        }
                    } catch (error) {
                        showErrorModal("אירעה שגיאה בשרת. אנא נסה שוב מאוחר יותר.");
                    }
                });
            });
        };

        /**
         * Displays an error message inside the error modal and shows the modal.
         *
         * @param {string} message - The error message to display.
         */
        const showErrorModal = (message) => {
            const modalBody = document.getElementById('errorModalBody');
            modalBody.textContent = message;

            const errorModal = new bootstrap.Modal(document.getElementById('errorModal'));
            errorModal.show();
        };

        /**
         * Displays a success message in a toast notification.
         *
         * @param {string} message - The message to display in the success toast.
         */
        const showSuccessToast = (message) => {
            const toastEl = document.getElementById('successToast');
            const toastBody = document.getElementById('successToastBody');

            toastBody.textContent = message;
            const toast = bootstrap.Toast.getOrCreateInstance(toastEl);
            toast.show();
        };

        /**
         * Sends a request to the server to retrieve the number of items in the cart,
         * and updates the cart badge with the result.
         */
        const updateCartCount = async () => {
            try {
                const data = await apiCall('/user/card/api/count', 'GET');

                if (data.success && badgeElement) {
                    badgeElement.textContent = data.count;
                } else {
                    showErrorModal("שגיאה לוגית בשרת: " + (data.error || data));
                }

            } catch (error) {
                showErrorModal(`שגיאה בעת עדכון כמות העגלה: ${error.message}`);
            }
        };

        /**
         * If there's an error message in the hidden input field, display it using the error modal.
         * This function is useful for showing errors passed from the server during page load.
         */
        const errorModalFromInput = () => {
            const errorMessage = document.getElementById('errorMessageInput')?.value;
            if (errorMessage) {
                showErrorModal(errorMessage);
            }
        };

        /**
         * Initializes the module by updating the cart count and setting up add-to-cart buttons.
         */
        const init = () => {
            updateCartCount();
            addToCart();
        };

        // Public API
        return {
            init,
            errorModalFromInput
        };

    })();

    // Initialize the cart updater when DOM is ready
    document.addEventListener('DOMContentLoaded', () => {
        CartBadgeUpdater.init();
        CartBadgeUpdater.errorModalFromInput();
    });

})();
