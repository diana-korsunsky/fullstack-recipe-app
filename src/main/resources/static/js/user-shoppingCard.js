(() => {
    'use strict';

    const Updater = (() => {
        const loader = document.getElementById("loading-text");
        const ShoppingCart = document.getElementById("itemsInCart");
        const shoppingCartSummary = document.getElementById("shoppingCartSummary");


        const handleDelete = async (book) => {
            try {
                if (loader) loader.classList.remove("d-none");
                await apiCall(`/card/api/${book.id}`, "DELETE");

            } catch (err) {
                const modal = getErrorModal();
                const errorText = err?.enrichedMessage || err?.response?.data?.error || "שגיאה כללית במחיקה";
                if (modal) {
                    errorModalBody.textContent = errorText;
                    modal.show();
                }
            } finally {
                try {
                    updateShoppingCard();
                } catch (e) {
                    console.error("שגיאה בעת רענון הפריטים בעגלה:", e);
                } finally {
                    if (loader) loader.classList.add("d-none");
                }
            }
        };
        const updateShoppingCard = async() => {
            ShoppingCart.innerHTML ="";
            const data = await apiCall(`/card/api/items`, "GET");

            if (!data.success || !data.items.length) {
                const emptyDiv = document.createElement("div");
                emptyDiv.className = "text-center my-5";

                const message = document.createElement("p");
                message.className = "mt-3 fs-5";
                message.textContent = "🛒 סל הקניות שלך ריק";

                const backButton = document.createElement("a");
                backButton.href = "/user/books/";
                backButton.className = "btn btn-primary mt-3";
                backButton.textContent = "חזרה לחנות";

                emptyDiv.appendChild(message);
                emptyDiv.appendChild(backButton);
                ShoppingCart.appendChild(emptyDiv);

                shoppingCartSummary.innerHTML = ""; // מנקה את סיכום ההזמנה
                return;
            }

            addItems(data);
            addShoppingCartSummary(data);


        };
        const addShoppingCartSummary = (data) => {
            shoppingCartSummary.innerHTML = "";


            const wrapper = document.createElement("div");
            wrapper.className = "shoppingCart-summary";

            const heading = document.createElement("h4");
            heading.textContent = "סיכום ההזמנה";

            const itemCountDiv = document.createElement("div");
            itemCountDiv.innerHTML = `סה״כ פריטים: <span>${data.count}</span>`;

            const totalPriceDiv = document.createElement("div");
            totalPriceDiv.innerHTML = `סה״כ לתשלום: <span>${data.totalPrice}</span> ₪`;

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

        const addItems=(data)=>{

            for (const item of data.items) {
                const book = item.book;
                const quantity = item.quantity;
                const imageBase64 = data.images[book.id];

                const row = document.createElement("div");
                row.className = "row align-items-center mb-3 text-center shoppingCart-item";

                const col1 = document.createElement("div");
                col1.className = "col-4 d-flex align-items-center justify-content-start gap-3";

                const imageContainer = document.createElement("div");
                imageContainer.className = "position-relative flex-shrink-0";

                const img = document.createElement("img");
                img.className = "img-fluid";
                img.src = `data:image/jpeg;base64,${imageBase64}`;
                img.alt = "תמונה";

                const removeBtn = document.createElement("button");///////////////
                removeBtn.className = "btn btn-sm btn-danger py-0 px-2 remove-btn";
                removeBtn.textContent = "×";
                removeBtn.title = "הסר";
                removeBtn.onclick = () => handleDelete(book);

                imageContainer.appendChild(removeBtn);
                imageContainer.appendChild(img);

                const bookTitle = document.createElement("span");
                bookTitle.className = "book-title text-start";
                bookTitle.textContent = book.name;

                col1.appendChild(imageContainer);
                col1.appendChild(bookTitle);

                const col2 = document.createElement("div");
                col2.className = "col-2";
                const priceSpan = document.createElement("span");
                priceSpan.textContent = `${book.price} ₪`;
                col2.appendChild(priceSpan);

                // עמודה - כמות
                const col3 = document.createElement("div");
                col3.className = "col-2";
                const quantitySpan = document.createElement("span");
                quantitySpan.textContent = quantity;
                col3.appendChild(quantitySpan);

                // עמודה - סכום ביניים
                const col4 = document.createElement("div");
                col4.className = "col-4 text-success fw-bold";
                const totalSpan = document.createElement("span");
                totalSpan.textContent = `${item.totalPrice} ₪`;
                col4.appendChild(totalSpan);

                // הוספת כל העמודות לשורה
                row.appendChild(col1);
                row.appendChild(col2);
                row.appendChild(col3);
                row.appendChild(col4);

                // הוספה לעגלת הקניות
                ShoppingCart.appendChild(row);

            }
        };

        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            return modalEl ? bootstrap.Modal.getOrCreateInstance(modalEl) : null;
        };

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
