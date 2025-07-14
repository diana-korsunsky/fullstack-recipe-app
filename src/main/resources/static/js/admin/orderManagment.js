(() => {
    'use strict';

    /**
     * Admin order management module.
     * Handles fetching, filtering, and displaying customer orders,
     * as well as updating order statuses and showing error modals.
     *
     * Runs automatically on DOMContentLoaded.
     */
    const orders = (() => {

        const searchInput = document.getElementById('orderNumberSearch');
        const ordersContainer = document.getElementById('ordersContainer');
        const customerFilter = document.getElementById('customerFilter');

        const statusMap = {
            PENDING: 'ממתינה',
            PROCESSING: 'בטיפול',
            SHIPPED: 'נשלחה',
            DELIVERED: 'סופקה',
            CANCELLED: 'בוטלה'
        };

        /**
         * Converts an internal order status enum (e.g., 'PENDING') to its Hebrew display label.
         *
         * @param {string} status - The internal status key (e.g., 'SHIPPED').
         * @returns {string} - The corresponding display label in Hebrew.
         */
        const getDisplayName = (status) => statusMap[status] || status;


        /**
         * A reverse lookup map converting Hebrew status display names back to their enum keys.
         *
         * @type {Object<string, string>}
         * @example
         * // 'נשלחה' => 'SHIPPED'
         */
        const displayToEnum = Object.fromEntries(
            Object.entries(statusMap).map(([key, val]) => [val, key])
        );

        let currentCustomer = '';

        /**
         * Formats an ISO date string to a human-readable format in Hebrew locale,
         * including both date and time (HH:mm).
         *
         * @param {string} iso - The ISO date string to format.
         * @returns {string} - A formatted date string (e.g., "12.07.2025 14:32").
         */
        const formatDate = (iso) => {
            const d = new Date(iso);
            return d.toLocaleDateString('he-IL') + ' ' + d.toLocaleTimeString('he-IL', {
                hour: '2-digit',
                minute: '2-digit'
            });
        };

        /**
         * Fetches and renders orders from the server, filtered by customer name if provided.
         * Also updates the customer filter dropdown.
         *
         * @param {string} [name=''] - Optional customer username to filter orders by.
         * @returns {Promise<void>}
         */
        const RenderingOrdersByClient = async (name = '') => {
            try {
                const allPurchases = await window.apiCall(`/admin/order/api/getOrders`, 'GET');

                if (!Array.isArray(allPurchases)) {
                    console.error("⚠️ לא הוחזר מערך מהשרת:", allPurchases);
                    throw new Error("השרת לא החזיר רשימת הזמנות תקינה");
                }

                populateCustomerFilter(allPurchases);

                const filteredPurchases = name
                    ? allPurchases.filter(p => p.userInfo?.userName === name)
                    : allPurchases;

                renderOrders(filteredPurchases);

            } catch (err) {
                showErrorModal(err.message || "שגיאה בטעינת ההזמנות.");
            }
        };

        /**
         * Sends a request to update the status of a specific order,
         * and re-renders the order list upon success.
         *
         * @param {number} purchaseId - The ID of the order to update.
         * @param {string} newStatus - The new status to assign (must match backend enum).
         * @returns {Promise<void>}
         */
        const updateOrderStatus = async (purchaseId, newStatus) => {
            try {
                await window.apiCall(`/admin/order/api/${purchaseId}/status?status=${newStatus}`, "POST");
                await RenderingOrdersByClient(currentCustomer);
            } catch (err) {
                showErrorModal(err.enrichedMessage || "שגיאה בתקשורת עם השרת");
            }
        };

        /**
         * Populates the customer dropdown filter based on the available orders.
         *
         * @param {Array<Object>} purchases - The full list of orders to extract customer names from.
         */
        const populateCustomerFilter = (purchases) => {
            const names = [...new Set(purchases.map(p => p.userInfo?.userName).filter(Boolean))];
            customerFilter.innerHTML = '';
            const defaultOption = document.createElement("option");
            defaultOption.value = "";
            defaultOption.textContent = "הצג את כל הלקוחות";
            customerFilter.appendChild(defaultOption);

            for (const name of names) {
                const option = document.createElement("option");
                option.value = name;
                option.textContent = name;
                if (name === currentCustomer) option.selected = true;
                customerFilter.appendChild(option);
            }
        };

        /**
         * Renders the provided orders into the DOM as Bootstrap cards.
         *
         * @param {Array<Object>} purchases - List of order objects to render.
         */
        const renderOrders = (purchases) => {
            ordersContainer.innerHTML = '';

            if (purchases.length === 0) {
                const emptyAlert = document.createElement("div");
                emptyAlert.className = "alert alert-info text-center";
                emptyAlert.textContent = "לא נמצאו הזמנות.";
                ordersContainer.appendChild(emptyAlert);
                return;
            }

            purchases.sort((a, b) => new Date(b.purchaseTime) - new Date(a.purchaseTime));

            for (const p of purchases) {
                const card = document.createElement("div");
                card.className = "card shadow-sm mb-4 order-card";

                const cardHeader = document.createElement("div");
                cardHeader.className = "card-header d-flex justify-content-between";

                const orderNumberDiv = document.createElement("div");
                const orderNumberStrong = document.createElement("strong");
                orderNumberStrong.textContent = "מס' הזמנה:";
                const orderNumberSpan = document.createElement("span");
                orderNumberSpan.className = "order-number";
                orderNumberSpan.textContent = ` ${p.orderNumber}`;
                orderNumberDiv.append(orderNumberStrong, orderNumberSpan);


                const dateDiv = document.createElement("div");
                const dateStrong = document.createElement("strong");
                dateStrong.textContent = "תאריך:";
                dateDiv.append(dateStrong, document.createTextNode(` ${formatDate(p.purchaseTime)}`));

                cardHeader.append(orderNumberDiv, dateDiv);

                const cardBody = document.createElement("div");
                cardBody.className = "card-body";

                const customerName = document.createElement("p");
                const nameStrong = document.createElement("strong");
                nameStrong.textContent = "שם הלקוח:";
                customerName.append(nameStrong, document.createTextNode(` ${p.userInfo?.userName || "לא ידוע"}`));

                const booksList = document.createElement("ul");
                booksList.className = "list-group mb-3";

                for (const item of p.items) {
                    const li = document.createElement("li");
                    li.className = "list-group-item d-flex justify-content-between";
                    const spanName = document.createElement("span");
                    spanName.textContent = item.bookNameSnapshot;
                    const spanQty = document.createElement("span");
                    spanQty.textContent = `× ${item.quantity ?? "-"}`;
                    li.append(spanName, spanQty);
                    booksList.appendChild(li);
                }

                const total = document.createElement("p");
                const totalStrong = document.createElement("strong");
                totalStrong.textContent = "סה\"כ:";
                total.append(totalStrong, document.createTextNode(` ${p.totalPrice} ₪`));

                const statusLabel = document.createElement("label");
                statusLabel.className = "form-label";
                statusLabel.textContent = "סטטוס הזמנה:";

                const statusDisplayText = document.createElement("p");
                statusDisplayText.className = "mb-1";
                const statusStrong = document.createElement("strong");
                statusStrong.textContent = "סטטוס נוכחי:";
                statusDisplayText.append(statusStrong, document.createTextNode(` ${p.status?.displayName || "לא ידוע"}`));

                const statusSelect = document.createElement("select");
                statusSelect.className = "form-select w-sm-auto d-inline-block fix-arrow";
                statusSelect.setAttribute("dir", "rtl");
                statusSelect.setAttribute("data-id", p.id);


                const allStatuses = ['PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED'];
                const displayName = p.status?.displayName;
                const currentStatus = displayToEnum[displayName];
                const currentIndex = allStatuses.indexOf(currentStatus);
                const filteredStatuses = currentIndex !== -1 ? allStatuses.slice(currentIndex) : allStatuses;

                for (const s of filteredStatuses) {
                    const option = document.createElement("option");
                    option.value = s;
                    option.textContent = getDisplayName(s);
                    if (s === currentStatus) option.selected = true;
                    statusSelect.appendChild(option);
                }

                statusSelect.addEventListener("change", () => {
                    updateOrderStatus(p.id, statusSelect.value);
                });

                const statusWrapper = document.createElement("div");
                statusWrapper.className = "mt-3";
                statusWrapper.append(statusLabel, statusDisplayText, statusSelect);

                cardBody.append(customerName, booksList, total, statusWrapper);
                card.append(cardHeader, cardBody);
                ordersContainer.appendChild(card);
            }
        };

        /**
         * Displays an error modal with a given message.
         *
         * @param {string} message - The error message to display in the modal.
         */
        const showErrorModal = (message) => {
            const errorModalBody = document.getElementById("errorModalBody");
            if (errorModalBody) errorModalBody.textContent = message;
            const modal = new bootstrap.Modal(document.getElementById("errorModal"));
            modal.show();
        };

        /**
         * Attaches an event listener to the customer filter dropdown,
         * triggering a re-render based on the selected customer.
         */
        const listenerForSearchByCustomer = () => {
            customerFilter.addEventListener("change", (e) => {
                currentCustomer = e.target.value;
                RenderingOrdersByClient(currentCustomer);
            });
        };

        /**
         * Displays the error modal if an error message is found in a hidden input field.
         */
        const errorModal = () => {
            const errorMessage = document.getElementById("errorMessageInput")?.value;
            if (errorMessage) {
                const errorModalBody = document.getElementById("errorModalBody");
                if (errorModalBody) errorModalBody.textContent = errorMessage;
                const modal = new bootstrap.Modal(document.getElementById("errorModal"));
                modal.show();
            }
        };


        /**
         * Initializes the search input behavior
         */
        const initOrderSearch = () => {
            if (!searchInput || !ordersContainer) return;

            searchInput.addEventListener('input', () => {
                const query = searchInput.value.trim();
                let regex;

                try {
                    regex = new RegExp(query, 'i');
                } catch (e) {
                    regex = null;
                }

                filterOrdersByNumber(regex);
            });
        };

        /**
         * Filters the displayed orders based on order number
         * @param {RegExp|null} regex
         */
        const filterOrdersByNumber = (regex) => {
            const orderCards = ordersContainer.querySelectorAll('.order-card'); // ודא שזו הקלאסה שאתה משתמש בה

            orderCards.forEach(card => {
                const numberElement = card.querySelector('.order-number'); // ודא שיש אלמנט כזה בתוך כל כרטיס

                if (!regex || !numberElement) {
                    card.style.display = searchInput.value === '' ? '' : 'none';
                    return;
                }

                const orderNumber = numberElement.textContent.trim();
                card.style.display = regex.test(orderNumber) ? '' : 'none';
            });
        };

        return {
            errorModal,
            listenerForSearchByCustomer,
            RenderingOrdersByClient,
            initOrderSearch
        };

    })();

    document.addEventListener('DOMContentLoaded', () => {
        orders.errorModal();
        orders.listenerForSearchByCustomer();
        orders.RenderingOrdersByClient();
        orders.initOrderSearch();
    });

})();