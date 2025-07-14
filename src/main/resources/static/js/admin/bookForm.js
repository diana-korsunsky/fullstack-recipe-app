(() => {
    'use strict';

    /**
     * Module responsible for handling the "Add Book" form logic,
     * including client-side validation and error modal handling.
     */
    const newBook = (() => {

        /** @type {HTMLFormElement} */
        const addBookForm = document.getElementById('addBook-form');

        // Input fields
        /** @type {HTMLInputElement} */ const bookName = document.getElementById('name');
        /** @type {HTMLInputElement} */ const author = document.getElementById('author');
        /** @type {HTMLSelectElement} */ const category = document.getElementById('category');
        /** @type {HTMLTextAreaElement} */ const shortDescription = document.getElementById('shortDescription');
        /** @type {HTMLTextAreaElement} */ const fullDescription = document.getElementById('fullDescription');
        /** @type {HTMLInputElement} */ const price = document.getElementById('price');
        /** @type {HTMLInputElement} */ const stock = document.getElementById('stock');
        /** @type {HTMLInputElement} */ const imageFileUpload = document.getElementById('imageFileUpload');

        /**
         * Initializes input validation and form submission handler.
         * Attaches input listeners for real-time field validation.
         */
        const initAddBookForm = () => {
            // Attach input listeners
            bookName.oninput = (e) => validateField('name', e.target.value);
            author.oninput = (e) => validateField('author', e.target.value);
            category.oninput = (e) => validateField('category', e.target.value);
            shortDescription.oninput = (e) => validateField('shortDescription', e.target.value);
            fullDescription.oninput = (e) => validateField('fullDescription', e.target.value);
            price.oninput = (e) => validateField('price', e.target.value);
            stock.oninput = (e) => validateField('stock', e.target.value);
            imageFileUpload.oninput = (e) => validateField('imageFileUpload', e.target.value);

            // Handle form submission
            addBookForm.addEventListener('submit', (event) => {
                event.preventDefault();
                if (!validateForm()) return;
                addBookForm.submit(); // only submit if valid
            });
        };

        /**
         * Validates a specific form field and updates the error message and CSS classes.
         * @param {string} fieldName - The name of the field (key in validationRules).
         * @param {string} value - The current value of the field.
         * @returns {boolean} Whether the field is valid.
         */
        const validateField = (fieldName, value) => {
            const rule = validationRules[fieldName];
            const error = rule ? rule(value) : '';

            const errorElement = document.getElementById(`${fieldName}-error`);
            const inputElement = document.getElementById(fieldName);

            if (errorElement && inputElement) {
                errorElement.textContent = error;

                inputElement.classList.remove('is-valid', 'is-invalid');
                inputElement.classList.add(error ? 'is-invalid' : 'is-valid');
            }

            return !error;
        };

        /**
         * Validates the entire form based on all fields.
         * @returns {boolean} True if the form is valid; false otherwise.
         */
        const validateForm = () => {
            const fields = {
                name: bookName.value,
                author: author.value,
                category: category.value,
                shortDescription: shortDescription.value,
                fullDescription: fullDescription.value,
                price: price.value,
                stock: stock.value,
                imageFileUpload: imageFileUpload.value
            };
            let isValid = true;
            for (const [fieldName, value] of Object.entries(fields)) {
                if (!validateField(fieldName, value)) isValid = false;
            }
            return isValid;
        };

        /**
         * Validation rules per field name.
         * Each function returns an error message (string) or empty string if valid.
         */
        const validationRules = {
            name: (val) => {
                if (!val.trim()) return "יש להזין שם של ספר";
                return '';
            },
            author: (val) => {
                if (!val.trim()) return "יש להזין את שם הסופר";
                return '';
            },
            category: (val) => {
                if (!val.trim()) return "יש להזין את הקטגוריה של הספר";
                return '';
            },
            shortDescription: (val) => {
                if (!val.trim()) return "נא להזין תיאור קצר של הספר";
                if (val.length > 200) return "התיאור הקצר של הספר לא יכול לעלות על 200 תווים";
                return '';
            },
            fullDescription: (val) => {
                if (!val.trim()) return "נא להזין תיאור מלא של הספר";
                if (val.length > 2000) return "התיאור המלא של הספר לא יכול לעלות על 2000 תווים";
                return '';
            },
            price: (val) => {
                if (!val) return "יש להזין את המחיר של הספר ";
                if (isNaN(val) || Number(val) < 0) return "מחיר לא יכול להיות שלילי או טקסט";
                return '';
            },
            stock: (val) => {
                if (!val) return "יש להזין כמות רצוייה של ספרים";
                if (!/^\d+$/.test(val)) return "מותר להזין רק מספרים שלמים";
                if (Number(val) < 0) return "הכמות במלאי לא יכולה להיות שלילית";
                return '';
            },
            imageFileUpload: (val) => {
                const file = imageFileUpload.files?.[0];
                const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];
                const maxSize = 2 * 1024 * 1024; // 2MB
                const formMode = addBookForm.dataset.mode === 'true' ? 'edit' : 'add';

                if (!file) return formMode === 'add' ? "יש להעלות תמונה של הספר" : '';
                if (!allowedTypes.includes(file.type)) return "רק קבצי תמונה מסוג PNG או JPG מותרים";
                if (file.size > maxSize) return "גודל הקובץ חורג מהמותר (עד 2MB)";

                return '';
            }
        };

        /**
         * Displays a Bootstrap modal with a given error message.
         * @param {string} message - The message to display.
         */
        const showErrorModal = (message) => {
            const errorModalBody = document.getElementById("errorModalBody");
            if (errorModalBody) errorModalBody.textContent = message;
            const modal = new bootstrap.Modal(document.getElementById("errorModal"));
            modal.show();
        };

        /**
         * Checks if there is a server-side error message in a hidden input
         * and displays it in a modal if present.
         */
        const checkServerError = () => {
            const errorMessageInput = document.getElementById("errorMessageInput");
            if (errorMessageInput && errorMessageInput.value) {
                showErrorModal(errorMessageInput.value);
            }
        };

        return {
            initAddBookForm,
            checkServerError
        };

    })();

    /**
     * Initializes the form once the DOM is fully loaded.
     * Runs client-side validation setup and checks for server errors.
     */
    document.addEventListener('DOMContentLoaded', () => {
        newBook.initAddBookForm();
        newBook.checkServerError();
    });

})();
