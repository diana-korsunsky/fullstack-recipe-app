(() => {
    'use strict';

    const validationRules = {
        name: (value) => {
            if (!value.trim()) return "יש להזין שם למתכון";
            const pattern = /^[א-ת ]+$/;
            if (!pattern.test(value)) return "שם המתכון צריך להכיל רק אותיות בעברית";
            return '';
        },
        category: (value) => {
            if (!value.trim()) return "יש להזין קטגוריה";
            return '';
        },
        description: (value) => {
            if (!value.trim()) return "יש להזין תיאור";
            if (value.length > 250) return "התיאור צריך להיות עד 250 תווים";
            return '';
        },
        instructions: (value) => {
            if (!value.trim()) return "יש להזין את אופן ההכנה";
            return '';
        },
        imageFileUpload: (_val, fileInput) => {
            const file = fileInput?.files?.[0];
            if (!file) return "יש לבחור קובץ תמונה";
            const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];
            const maxSize = 1 * 1024 * 1024;
            if (!allowedTypes.includes(file.type)) return "רק PNG או JPG מותרים";
            if (file.size > maxSize) return "הקובץ חורג מהמותר (עד 1MB)";
            return '';
        }
    };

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
