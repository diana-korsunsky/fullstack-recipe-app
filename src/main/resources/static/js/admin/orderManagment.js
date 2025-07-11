(() => {
    'use strict';

    const orders = (() => {

        const ordersContainer = document.getElementById('ordersContainer');
        const customerFilter = document.getElementById('customerFilter');

        const statusMap = {
            PENDING: 'ממתינה',
            PROCESSING: 'בטיפול',
            SHIPPED: 'נשלחה',
            DELIVERED: 'סופקה',
            CANCELLED: 'בוטלה'
        };

        const getDisplayName = (status) => statusMap[status] || status;

        const displayToEnum = Object.fromEntries(
            Object.entries(statusMap).map(([key, val]) => [val, key])
        );

        let currentCustomer = '';

        const formatDate = (iso) => {
            const d = new Date(iso);
            return d.toLocaleDateString('he-IL') + ' ' + d.toLocaleTimeString('he-IL', {
                hour: '2-digit',
                minute: '2-digit'
            });
        };

        const RenderingOrdersByClient = async (name = '') => {
            try {
                const allPurchases = await window.apiCall(`/admin/order/api/getOrders`, 'GET');

                // ✔️ בדיקה שהתקבלה רשימה חוקית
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

        const updateOrderStatus = async (purchaseId, newStatus) => {
            try {
                await window.apiCall(`/admin/order/api/${purchaseId}/status?status=${newStatus}`, "POST");
                await RenderingOrdersByClient(currentCustomer);
            } catch (err) {
                showErrorModal(err.enrichedMessage || "שגיאה בתקשורת עם השרת");
            }
        };

        const populateCustomerFilter = (purchases) => {
            const names = [...new Set(purchases.map(p => p.userInfo?.userName).filter(Boolean))];
            customerFilter.innerHTML = `<option value="">הצג את כל הלקוחות</option>`;
            for (const name of names) {
                const option = document.createElement("option");
                option.value = name;
                option.textContent = name;
                if (name === currentCustomer) option.selected = true;
                customerFilter.appendChild(option);
            }
        };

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
                card.className = "card shadow-sm mb-4";

                const cardHeader = document.createElement("div");
                cardHeader.className = "card-header d-flex justify-content-between";
                cardHeader.innerHTML = `
                    <div><strong>מס' הזמנה:</strong> ${p.orderNumber}</div>
                    <div><strong>תאריך:</strong> ${formatDate(p.purchaseTime)}</div>
                `;

                const cardBody = document.createElement("div");
                cardBody.className = "card-body";

                const customerName = document.createElement("p");
                customerName.innerHTML = `<strong>שם הלקוח:</strong> ${p.userInfo?.userName || "לא ידוע"}`;

                const booksList = document.createElement("ul");
                booksList.className = "list-group mb-3";
                for (const item of p.items) {
                    const li = document.createElement("li");
                    li.className = "list-group-item d-flex justify-content-between";
                    const bookName = item.bookNameSnapshot;
                    const quantity = item.quantity ?? "-";
                    li.innerHTML = `<span>${bookName}</span><span>× ${quantity}</span>`;
                    booksList.appendChild(li);
                }

                const total = document.createElement("p");
                total.innerHTML = `<strong>סה"כ:</strong> ${p.totalPrice} ₪`;

                const statusLabel = document.createElement("label");
                statusLabel.className = "form-label";
                statusLabel.textContent = "סטטוס הזמנה:";

                const statusDisplayText = document.createElement("p");
                statusDisplayText.className = "mb-1";
                statusDisplayText.innerHTML = `<strong>סטטוס נוכחי:</strong> ${p.status?.displayName || "לא ידוע"}`;

                const statusSelect = document.createElement("select");
                statusSelect.className = "form-select w-auto d-inline fix-arrow";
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

        const showErrorModal = (message) => {
            const errorModalBody = document.getElementById("errorModalBody");
            if (errorModalBody) errorModalBody.textContent = message;
            const modal = new bootstrap.Modal(document.getElementById("errorModal"));
            modal.show();
        };

        const listenerForSearchByCustomer = () => {
            customerFilter.addEventListener("change", (e) => {
                currentCustomer = e.target.value;
                RenderingOrdersByClient(currentCustomer);
            });
        };

        const errorModal = () => {
            const errorMessage = document.getElementById("errorMessageInput")?.value;
            if (errorMessage) {
                const errorModalBody = document.getElementById("errorModalBody");
                if (errorModalBody) errorModalBody.textContent = errorMessage;
                const modal = new bootstrap.Modal(document.getElementById("errorModal"));
                modal.show();
            }
        };

        return {
            errorModal,
            listenerForSearchByCustomer,
            RenderingOrdersByClient
        };

    })();

    document.addEventListener('DOMContentLoaded', () => {
        orders.errorModal();
        orders.listenerForSearchByCustomer();
        orders.RenderingOrdersByClient();
    });

})();
