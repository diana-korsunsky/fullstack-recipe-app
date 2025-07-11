(() => {
    'use strict';

    const Payment = (() => {

        const cardName = document.getElementById('cardName');
        const cardNumber = document.getElementById('cardNumber');
        const expiry = document.getElementById('expiry');
        const cvv = document.getElementById('cvv');
        const makePayment = document.getElementById('makePayment');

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

        const errorModal = () => {
            const errorMessage = document.getElementById("errorMessageInput")?.value;
            if (errorMessage) {
                const errorModalBody = document.getElementById("errorModalBody");
                if (errorModalBody) errorModalBody.textContent = errorMessage;

                const modal = new bootstrap.Modal(document.getElementById("errorModal"));
                modal.show();
            }
        };

        const validationRules = {
            cardName: (val) => {
                if (!val.trim()) return "יש להזין שם של בעל הכרטיס";
                if (!/^[A-Za-z\s]+$/.test(val)) return "יש להזין שם של בעל הכרטיס באותיות באנגלית בלבד";
                return '';
            },

            cardNumber: (val) => {
                const clean = val.replace(/\s+/g, '');
                if (!clean) return "יש להזין מספר כרטיס";
                if (!/^\d{13,19}$/.test(clean)) return "מספר כרטיס צריך להכיל בין 13 ל־19 ספרות";
                return '';
            },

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

    document.addEventListener('DOMContentLoaded', () => {
        Payment.initForm();
        Payment.errorModal();
    });

})();
