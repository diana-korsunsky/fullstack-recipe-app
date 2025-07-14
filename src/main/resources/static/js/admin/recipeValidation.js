(() => {
    'use strict';

    /**
     * Validation rules for different fields in the recipe edit form.
     * Each rule returns an error message string if invalid, or an empty string if valid.
     * @type {Object.<string, function(string, HTMLInputElement=): string>}
     */
    const validationRules = {
        /**
         * Validates the recipe name.
         * @param {string} value - The input value to validate.
         * @returns {string} Error message if invalid, empty string if valid.
         */
        name: (value) => {
            if (!value.trim()) return "יש להזין שם למתכון";
            const pattern = /^[א-ת ]+$/;
            if (!pattern.test(value)) return "שם המתכון צריך להכיל רק אותיות בעברית";
            return '';
        },

        /**
         * Validates the recipe category.
         * @param {string} value - The selected category.
         * @returns {string} Error message if invalid, empty string if valid.
         */
        category: (value) => {
            if (!value.trim()) return "יש להזין קטגוריה";
            return '';
        },

        /**
         * Validates the recipe description.
         * @param {string} value - The description text.
         * @returns {string} Error message if invalid, empty string if valid.
         */
        description: (value) => {
            if (!value.trim()) return "יש להזין תיאור";
            if (value.length > 250) return "התיאור צריך להיות עד 250 תווים";
            return '';
        },

        /**
         * Validates the recipe instructions.
         * @param {string} value - The instructions text.
         * @returns {string} Error message if invalid, empty string if valid.
         */
        instructions: (value) => {
            if (!value.trim()) return "יש להזין את אופן ההכנה";
            return '';
        },

        /**
         * Validates the uploaded image file.
         * @param {string} _val - Placeholder for consistency (not used).
         * @param {HTMLInputElement|null} fileInput - The file input element.
         * @returns {string} Error message if invalid, empty string if valid.
         */
        imageFileUpload: (_val, fileInput) => {
            const file = fileInput?.files?.[0];
            if (!file) return "יש לבחור קובץ תמונה";
            const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];
            const maxSize = 2 * 1024 * 1024;
            if (!allowedTypes.includes(file.type)) return "רק JPEG ,PNG או JPG מותרים";
            if (file.size > maxSize) return "הקובץ חורג מהמותר (עד 2MB)";
            return '';
        }
    };

    /**
     * Validates a form field using its associated validation rule.
     * Updates the corresponding error message and adds validation classes to the input element.
     *
     * @param {string} fieldName - The name of the field to validate.
     * @param {string} value - The value of the field.
     * @param {HTMLInputElement|null} [fileInput=null] - The file input element if applicable.
     * @param {string|null} [inputId=null] - The ID of the input element (fallbacks to `recipe-${fieldName}-input`).
     * @returns {boolean} Returns true if the field is valid, false otherwise.
     */
    window.validateField = (fieldName, value, fileInput = null, inputId = null) => {
        const rule = validationRules[fieldName];
        const error = rule ? rule(value, fileInput) : '';
        const errorElement = document.getElementById(`${fieldName}-error`);
        const inputElement = document.getElementById(inputId || `recipe-${fieldName}-input`);

        if (errorElement && inputElement) {
            errorElement.textContent = error;
            inputElement.classList.remove('is-valid', 'is-invalid');
            inputElement.classList.add(error ? 'is-invalid' : 'is-valid');
        }

        return !error;
    };
})();
