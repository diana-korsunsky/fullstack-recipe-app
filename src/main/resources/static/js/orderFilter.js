(() => {
    'use strict';

    const OrderFilter = (() => {
        const searchInput = document.getElementById("orderSearchInput");
        const orderCards = document.querySelectorAll(".card.shadow-sm");

        /**
         * Initializes the filter functionality by listening to input events
         */
        const initOrderSearch = () => {
            if (!searchInput) return;

            searchInput.addEventListener("input", () => {
                const query = searchInput.value.trim();
                let regex;

                try {
                    regex = new RegExp(query, "i");
                } catch (e) {
                    regex = null;
                }

                filterOrders(regex);
            });
        };

        /**
         * Filters the order cards based on a regular expression
         * @param {RegExp|null} regex - The regular expression to match order numbers
         */
        const filterOrders = (regex) => {
            orderCards.forEach(card => {
                const orderNumberElement = card.querySelector(".card-header span"); // מניח שזה האלמנט עם מספר ההזמנה

                if (!regex || !orderNumberElement) {
                    card.style.display = searchInput.value === "" ? "" : "none";
                    return;
                }

                const orderNumber = orderNumberElement.textContent.trim();
                card.style.display = regex.test(orderNumber) ? "" : "none";
            });
        };

        return {
            initOrderSearch
        };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        OrderFilter.initOrderSearch();
    });
})();