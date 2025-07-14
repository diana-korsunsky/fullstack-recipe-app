(() => {
    'use strict';

    const Updater = (() => {
        const ShoppingCart = document.getElementById("itemsInCart");
        const shoppingCartSummary = document.getElementById("shoppingCartSummary");

        /**
         * Deletes a book from the shopping cart and updates the cart display.
         * @param {Object} book - The book object to delete.
         */
        const handleDelete = async (book) => {
            try {
                await apiCall(`/user/card/api/${book.id}`, "DELETE");
            } catch (err) {
                showErrorModal(err?.enrichedMessage || err?.response?.data?.error || "שגיאה כללית במחיקה");
            } finally {
                try {
                    updateShoppingCard();
                } catch (e) {
                    showErrorModal(e?.message || "שגיאה בעדכון סל הקניות");
                }
            }
        };

        /**
         * Fetches the updated shopping cart items and re-renders the cart display.
         * If the cart is empty, displays an appropriate message.
         */
        const updateShoppingCard = async () => {
            ShoppingCart.replaceChildren();
            const data = await apiCall(`/user/card/api/items`, "GET");

            if (!data.success) throw new Error(data.error || "המחיקה נכשלה (שגיאה לוגית)");

            if (!data.items.length) {
                const emptyDiv = document.createElement("div");
                emptyDiv.className = "text-center my-5 col-12";

                const message = document.createElement("p");
                message.className = "mt-3 fs-5";
                message.textContent = "🛒 סל הקניות שלך ריק";

                const backButton = document.createElement("a");
                backButton.href = "/user/books/";
                backButton.className = "btn btn-primary btn-sm mt-3 mx-auto";
                backButton.textContent = "חזרה לחנות";

                emptyDiv.appendChild(message);
                emptyDiv.appendChild(backButton);
                ShoppingCart.appendChild(emptyDiv);

                shoppingCartSummary.replaceChildren();
                return;
            }

            addItems(data);
            addShoppingCartSummary(data);
        };

        /**
         * Renders the shopping cart summary section with total items and price.
         * @param {Object} data - The shopping cart data.
         */
        const addShoppingCartSummary = (data) => {
            shoppingCartSummary.replaceChildren();

            const wrapper = document.createElement("div");
            wrapper.className = "shoppingCart-summary";

            const heading = document.createElement("h4");
            heading.textContent = "סיכום ההזמנה";

            const itemCountDiv = document.createElement("div");
            itemCountDiv.appendChild(document.createTextNode("סה״כ פריטים: "));
            const countSpan = document.createElement("span");
            countSpan.textContent = data.count;
            itemCountDiv.appendChild(countSpan);

            const totalPriceDiv = document.createElement("div");
            totalPriceDiv.appendChild(document.createTextNode("סה״כ לתשלום: "));
            const priceSpan = document.createElement("span");
            priceSpan.textContent = data.totalPrice;
            totalPriceDiv.appendChild(priceSpan);
            totalPriceDiv.appendChild(document.createTextNode(" ₪"));

            const buttonsDiv = document.createElement("div");
            buttonsDiv.className = "shoppingCart-buttons mt-3";

            const payButton = document.createElement("a");
            payButton.href = "/user/card/order/review";
            payButton.className = "btn btn-success w-100";
            payButton.textContent = "לתשלום";

            const backButton = document.createElement("a");
            backButton.href = "/user/books/";
            backButton.className = "btn btn-secondary w-100 mt-2";
            backButton.textContent = "חזרה לחנות";

            buttonsDiv.appendChild(payButton);
            buttonsDiv.appendChild(backButton);

            wrapper.appendChild(heading);
            wrapper.appendChild(itemCountDiv);
            wrapper.appendChild(totalPriceDiv);
            wrapper.appendChild(buttonsDiv);

            shoppingCartSummary.appendChild(wrapper);
        };

        /**
         * Renders each item in the shopping cart.
         * @param {Object} data - The shopping cart data including items, prices and images.
         */
        const addItems = (data) => {
            for (const item of data.items) {
                const book = item.book;
                const quantity = item.quantity;
                const imageBase64 = data.images[book.id];

                const row = document.createElement("div");
                row.className = "row align-items-center gy-3 mb-4 text-center shoppingCart-item";

                const col1 = document.createElement("div");
                col1.className = "col-12 col-md-5 col-lg-4 d-flex align-items-center gap-3";

                const removeBtn = document.createElement("button");
                removeBtn.className = "btn btn-sm btn-danger py-0 px-2";
                removeBtn.textContent = "×";
                removeBtn.title = "הסר";
                removeBtn.onclick = () => handleDelete(book);

                const img = document.createElement("img");
                img.className = "img-fluid rounded";
                img.src = `data:image/jpeg;base64,${imageBase64}`;
                img.alt = "תמונה";
                img.style.maxWidth = "70px";
                img.style.height = "auto";

                const imageContainer = document.createElement("div");
                imageContainer.className = "flex-shrink-0";
                imageContainer.appendChild(img);

                const bookTitle = document.createElement("div");
                bookTitle.className = "fw-bold text-start";
                bookTitle.textContent = book.name;
                bookTitle.style.whiteSpace = "nowrap";
                bookTitle.style.overflow = "hidden";
                bookTitle.style.textOverflow = "ellipsis";

                col1.appendChild(removeBtn);
                col1.appendChild(imageContainer);
                col1.appendChild(bookTitle);

                const col2 = document.createElement("div");
                col2.className = "col-4 col-md-2 col-lg-2";
                const priceSpan = document.createElement("span");
                priceSpan.textContent = `${book.price} ₪`;
                col2.appendChild(priceSpan);

                const col3 = document.createElement("div");
                col3.className = "col-4 col-md-2 col-lg-2";
                const quantityInput = document.createElement("input");
                quantityInput.type = "number";
                quantityInput.min = "0";
                quantityInput.value = quantity;
                quantityInput.className = "form-control form-control-sm text-center mx-auto";
                quantityInput.style.maxWidth = "70px";
                quantityInput.onchange = async () => {
                    try {
                        const newQuantity = parseInt(quantityInput.value);
                        if (isNaN(newQuantity) || newQuantity < 0) {
                            showErrorModal("אנא הזן כמות תקנית 0 ומעלה");
                            quantityInput.value = quantity;
                            return;
                        }
                        if (newQuantity === 0) {
                            handleDelete(book);
                        } else {
                            await apiCall(`/user/card/api/update`, "POST", {
                                bookId: book.id,
                                quantity: newQuantity
                            });
                            updateShoppingCard();
                        }
                    } catch (err) {
                        showErrorModal(err?.enrichedMessage || "שגיאה בעדכון הכמות");
                        quantityInput.value = quantity;
                    }
                };
                col3.appendChild(quantityInput);

                const col4 = document.createElement("div");
                col4.className = "col-4 col-md-3 col-lg-4 text-success fw-bold";
                const totalSpan = document.createElement("span");
                totalSpan.textContent = `${item.totalPrice} ₪`;
                col4.appendChild(totalSpan);

                row.appendChild(col1);
                row.appendChild(col2);
                row.appendChild(col3);
                row.appendChild(col4);

                ShoppingCart.appendChild(row);
            }
        };

        /**
         * Displays an error modal with a given message.
         * @param {string} message - The message to show in the error modal.
         */
        const showErrorModal = (message) => {
            const modalBody = document.getElementById('errorModalBody');
            modalBody.textContent = message;

            const errorModal = new bootstrap.Modal(document.getElementById('errorModal'));
            errorModal.show();
        };

        /**
         * Initializes the cart on page load.
         */
        const init = () => {
            updateShoppingCard();
        };

        return {
            init
        };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        Updater.init();
    });
})();
