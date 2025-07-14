(() => {
    'use strict';

    /**
     * Payment module handles form validation and error modal logic
     * for credit card payment processing.
     */
    const Payment = (() => {
        const cardName = document.getElementById('cardName');
        const cardNumber = document.getElementById('cardNumber');
        const expiry = document.getElementById('expiry');
        const cvv = document.getElementById('cvv');
        const makePayment = document.getElementById('makePayment');

        /**
         * Initializes the form validation behavior.
         * Adds input event listeners for real-time field validation,
         * and prevents form submission if validation fails.
         */
        const initForm = () => {
            cardName.oninput = (e) => validateField('cardName', e.target.value);
            cardNumber.oninput = (e) => validateField('cardNumber', e.target.value);
            expiry.oninput = (e) => validateField('expiry', e.target.value);
            cvv.oninput = (e) => validateField('cvv', e.target.value);

            makePayment.addEventListener('submit', (event) => {
                event.preventDefault();
                if (!validateForm()) return;
                makePayment.submit();
            });
        };

        /**
         * Validates a single input field based on its associated rule.
         *
         * @param {string} fieldName - The name of the field to validate (e.g., 'cardName').
         * @param {string} value - The current value of the input field.
         * @returns {boolean} True if the field is valid, false otherwise.
         */
        const validateField = (fieldName, value) => {
            const rule = validationRules[fieldName];
            const error = rule ? rule(value) : '';

            const errorElement = document.getElementById(`${fieldName}-error`);
            const inputElement = document.getElementById(fieldName);

            if (errorElement && inputElement) {
                errorElement.textContent = error;

                inputElement.classList.remove('is-valid', 'is-invalid');
                if (error) {
                    inputElement.classList.add('is-invalid');
                } else {
                    inputElement.classList.add('is-valid');
                }
            }

            return !error;
        };

        /**
         * Validates the entire form by checking each field.
         *
         * @returns {boolean} True if all fields are valid, false otherwise.
         */
        const validateForm = () => {
            const fields = {
                cardName: cardName.value,
                cardNumber: cardNumber.value,
                expiry: expiry.value,
                cvv: cvv.value,
            };
            let isValid = true;
            for (const [fieldName, value] of Object.entries(fields)) {
                if (!validateField(fieldName, value)) isValid = false;
            }
            return isValid;
        };

        /**
         * Checks for a server-side error message passed via hidden input
         * and displays it in a Bootstrap modal if present.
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
         * Object containing validation rules for each form field.
         * Each rule is a function that takes the field value and returns an error message (or '' if valid).
         */
        const validationRules = {
            /**
             * Validates the cardholder's name.
             * @param {string} val
             * @returns {string} Error message if invalid, or empty string.
             */
            cardName: (val) => {
                if (!val.trim()) return "יש להזין שם של בעל הכרטיס";
                if (!/^[A-Za-z\s]+$/.test(val)) return "יש להזין שם של בעל הכרטיס באותיות באנגלית בלבד";
                return '';
            },

            /**
             * Validates the card number.
             * @param {string} val
             * @returns {string} Error message if invalid, or empty string.
             */
            cardNumber: (val) => {
                const clean = val.replace(/\s+/g, '');
                if (!clean) return "יש להזין מספר כרטיס";
                if (!/^\d{13,19}$/.test(clean)) return "מספר כרטיס צריך להכיל בין 13 ל־19 ספרות";
                return '';
            },

            /**
             * Validates the card's expiration date.
             * @param {string} val
             * @returns {string} Error message if invalid, or empty string.
             */
            expiry: (val) => {
                if (!val.trim()) return "יש להזין תוקף הכרטיס";
                if (!/^(0[1-9]|1[0-2])\/\d{2}$/.test(val)) return "פורמט תוקף צריך להיות MM/YY עם חודש חוקי";

                const [month, year] = val.split('/');
                const inputMonth = parseInt(month, 10);
                const inputYear = parseInt('20' + year, 10);

                const now = new Date();
                const currentMonth = now.getMonth() + 1;
                const currentYear = now.getFullYear();

                if (inputYear < currentYear || (inputYear === currentYear && inputMonth < currentMonth)) {
                    return "הכרטיס פג תוקף";
                }
                return '';
            },

            /**
             * Validates the CVV code.
             * @param {string} val
             * @returns {string} Error message if invalid, or empty string.
             */
            cvv: (val) => {
                if (!val.trim()) return "יש להזין CVV";
                if (!/^\d{3}$/.test(val.trim())) return "CVV חייב להכיל בדיוק 3 ספרות";
                return '';
            }
        };

        return {
            initForm,
            errorModal
        };

    })();

    // Initialize validation and modal logic on page load
    document.addEventListener('DOMContentLoaded', () => {
        Payment.initForm();
        Payment.errorModal();
    });

})();
