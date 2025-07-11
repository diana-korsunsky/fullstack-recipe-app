(() => {
    'use strict';

    const AddRecipe = (() => {
        const addRecipeForm = document.getElementById('addRecipe-form');
        const name = document.getElementById('name');
        const category = document.getElementById('category');
        const description = document.getElementById('description');
        const imageFileUpload = document.getElementById('imageFileUpload');
        const nextBtn = document.getElementById("next");
        const backBtn = document.getElementById("back");
        const instructions = document.getElementById('instructions');
        const step1 = document.getElementById('step1');
        const step2 = document.getElementById('step2');
        const body = document.getElementById("errorModalBody");


        const getErrorModal = () => {
            const modalEl = document.getElementById("errorModal");
            if (!modalEl) {
                return null;
            }
            return bootstrap.Modal.getOrCreateInstance(modalEl);
        };

        const showError = (message) => {
            const modal = getErrorModal();
            if (modal && body) {
                body.textContent = message;
                modal.show();
            }
        };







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

        const validateForm = () => {
            const fields = {
                name: name.value,
                category: category.value,
                description: description.value,
                // price: price.value,
                imageFileUpload: imageFileUpload.value
            };
            let isValid = true;
            for (const [fieldName, value] of Object.entries(fields)) {
                if (!validateField(fieldName, value)) isValid = false;
            }
            return isValid;

        };

        const validationRules = {
            name: (value) => {
                if (!value.trim()) return "יש להזין שם למתכון";
                const pattern = /^[א-ת ]+$/;
                if (!pattern.test(value)) return "שם המתכון צריך להכיל רק אותיות בעברית";
                return '';
            },

            category: (val) => {
                if (!val.trim()) return "יש להזין את הקטגוריה של המתכון";
                return '';
            },
            description: (val) => {
                if (val.trim().length > 250) return "התיאור צריך להיות באורך של עד 250 תווים";                return '';
            },




            imageFileUpload: (val) => {
                const file = imageFileUpload.files?.[0];
                const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];
                const maxSize = 1 * 1024 * 1024;
                // const formMode =addBookForm.dataset.mode === 'true' ? 'edit' : 'add';
              //  if (!file) {return formMode === 'add' ? "יש להעלות תמונה של הספר" : '';}

                if (!allowedTypes.includes(file.type)) {return "רק קבצי תמונה מסוג PNG או JPG מותרים";}
                if (file.size > maxSize) {return "גודל הקובץ חורג מהמותר (עד 1MB)";}

                return '';

            }


        };





        const initForm = () => {

            name.oninput = (e) => {
                validateField('name', e.target.value);
            };

            category.oninput = (e) => {
                validateField('category', e.target.value);
            };
            description.oninput = (e) => {
                validateField('description', e.target.value);
            };


            imageFileUpload.oninput = (e) => {
                validateField('imageFileUpload', e.target.value);
            };

            addRecipeForm.addEventListener('submit', (event) => {
                event.preventDefault();

                const instructionsValue = instructions.value.trim();

                if (!validateForm()) return;

                if (instructionsValue === '') {
                    const errorElement = document.getElementById('instructions-error');
                    errorElement.textContent = "יש למלא את שדה אופן ההכנה לפני שליחת המתכון";
                    instructions.classList.add('is-invalid');
                    return;
                }

                instructions.classList.remove('is-invalid');
                instructions.classList.add('is-valid');

                addRecipeForm.submit();
            });

            nextBtn.addEventListener('click', () => {

                if (!validateForm())
                    showError("יש למלא את כל השדות בשלב 1 בצורה תקינה לפני המעבר לשלב הבא");
                else{
            step1.classList.toggle('d-none');
            step2.classList.toggle('d-none') }
            });

        };

      backBtn.addEventListener('click', () => {

            step1.classList.toggle('d-none');
            step2.classList.toggle('d-none') });


        return { initForm };
    })();

    document.addEventListener('DOMContentLoaded', () => {
        AddRecipe.initForm();
    });
})();
