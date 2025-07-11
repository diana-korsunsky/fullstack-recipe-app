(() => {
    'use strict';

    const CartBadgeUpdater = (() => {

        const badgeElement = document.querySelector('.cart-badge');


        const addToCart = async() => {
            const addButtons = document.querySelectorAll('.btn-cart');

            addButtons.forEach(button => {
                button.addEventListener('click', async () => {
                    const bookId = button.dataset.bookId;
                try {
                    const data = await apiCall('/card/api/add','POST', { bookId, quantity: 1 });
                    if (data.success && badgeElement) {
                        await updateCartCount(); // תמיד תביא את המספר המעודכן מהשרת
                        showSuccessToast('הספר נוסף לעגלת הקניות');
                    }
                    else if (data.error?.includes("חסר במלאי")) {
                        showErrorModal(data.error);
                        button.remove();
                        const ribbon = button.closest('.book-card-wrapper')?.querySelector('.out-of-stock-ribbon');
                        if (ribbon) ribbon.classList.remove('d-none');
                    }
                    else {
                        showErrorModal(data.error || "שגיאה לא צפויה בעת הוספת הספר לעגלה");
                    }
                } catch (error) {
                    showErrorModal("אירעה שגיאה בשרת. אנא נסה שוב מאוחר יותר.");
                }
                });
            });
        };
        const showErrorModal=(message)=> {
            const modalBody = document.getElementById('errorModalBody');
            modalBody.textContent = message;

            const errorModal = new bootstrap.Modal(document.getElementById('errorModal'));
            errorModal.show();
        }

        const showSuccessToast = (message) => {
            const toastEl = document.getElementById('successToast');
            const toastBody = document.getElementById('successToastBody');
            // if (!toastEl || !toastBody) return;

            toastBody.textContent = message;
            const toast = bootstrap.Toast.getOrCreateInstance(toastEl);
            toast.show();
        }

        const updateCartCount = async () => {
            try {
                const data = await apiCall('/card/api/count','GET');
                // const data = await response.json();

                if (data.success && badgeElement) {
                    badgeElement.textContent = data.count;
                }
               else {
                    showErrorModal("שגיאה לוגית בשרת: " + (data.error || data));
               }

            }
            catch (error) {
                showErrorModal(`שגיאה בעת עדכון כמות העגלה: ${error.message}`);
            }
        };

        const init = () => {
            updateCartCount();
            addToCart();
        };

        return {
            init
        };

    })();

    document.addEventListener('DOMContentLoaded', () => {
        CartBadgeUpdater.init();
    });

})();

