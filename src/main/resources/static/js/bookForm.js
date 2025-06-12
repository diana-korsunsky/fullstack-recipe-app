(() => {
    'use strict';

    const newBook = (() => {

        const addBookForm = document.getElementById('addBook-form');
        const bookName = document.getElementById('name');
        const author = document.getElementById('author');
        const category = document.getElementById('category');
        const description = document.getElementById('description');
        const price = document.getElementById('price');
        const stock = document.getElementById('stock');
        const imageFileUpload = document.getElementById('imageFileUpload');

        const initAddBookForm = () => {
            // Validate on input
            bookName.oninput = (e) => {
                validateField('name', e.target.value);
            };
            author.oninput = (e) => {
                validateField('author', e.target.value);
            };
            category.oninput = (e) => {
                validateField('category', e.target.value);
            };
            description.oninput = (e) => {
                validateField('description', e.target.value);
            };
            price.oninput = (e) => {
                validateField('price', e.target.value);
            };
            stock.oninput = (e) => {
                validateField('stock', e.target.value);
            };
            imageFileUpload.oninput = (e) => {
                validateField('imageFileUpload', e.target.value);
            };


            addBookForm.addEventListener('submit', (event) => {
                event.preventDefault();
                if (!validateForm()) return;

                addBookForm.submit();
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
                name: bookName.value,
                author: author.value,
                category: category.value,
                description: description.value,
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
            description: (val) => {
                if (val.length > 100) return "התיאור צריך להיות באורך של עד 100 תווים";
            },
            price: (val) => {
                if (!val) return "יש להזין את המחיר של הספר ";
                if (isNaN(val) || Number(val) < 0) return "מחיר לא יכול להיות שלילי או טקסט";
                if (!/^\d+$/.test(val)) return "מותר להזין רק מספרים שלמים";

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
                const maxSize = 1 * 1024 * 1024;
                const formMode =addBookForm.dataset.mode === 'true' ? 'edit' : 'add';

                if (!file) {return formMode === 'add' ? "יש להעלות תמונה של הספר" : '';}


                if (!allowedTypes.includes(file.type)) {return "רק קבצי תמונה מסוג PNG או JPG מותרים";}
                if (file.size > maxSize) {return "גודל הקובץ חורג מהמותר (עד 1MB)";}

                return '';

            }
        };


        return {
            initAddBookForm
        };

    })();

    document.addEventListener('DOMContentLoaded', () => {
        newBook.initAddBookForm();
    });

})();
