(() => {
    'use strict';
    /**
     * Module for managing the Add Recipe form logic, including validation,
     * navigation between form steps, and modal error handling.
     */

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


                /**
                 * Retrieves the Bootstrap modal instance for the error modal.
                 * @returns {bootstrap.Modal|null} The modal instance or null if not found.
                 */
                const getErrorModal = () => {
                    const modalEl = document.getElementById("errorModal");
                    if (!modalEl) {
                        return null;
                    }
                    return bootstrap.Modal.getOrCreateInstance(modalEl);
                };

                /**
                 * Displays an error message inside the error modal.
                 * @param {string} message - The error message to display.
                 */
                const showError = (message) => {
                    const modal = getErrorModal();
                    if (modal && body) {
                        body.textContent = message;
                        modal.show();
                    }
                };

                /**
                 * Validates a single form field based on its name and value.
                 * Adds Bootstrap validation classes accordingly.
                 * @param {string} fieldName - The name of the field.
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
                 * Validates all required form fields in step 1.
                 * @returns {boolean} Whether all fields are valid.
                 */
                const validateForm = () => {
                    const fields = {
                        name: name.value,
                        category: category.value,
                        description: description.value,
                        imageFileUpload: imageFileUpload.value
                    };
                    let isValid = true;
                    for (const [fieldName, value] of Object.entries(fields)) {
                        if (!validateField(fieldName, value)) isValid = false;
                    }
                    return isValid;
                };

                /**
                 * Validation rules for each form field in step 1.
                 * @type {Object<string, function(string): string>}
                 */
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
                        if (val.trim().length > 250) return "התיאור צריך להיות באורך של עד 250 תווים";
                        return '';
                    },

                    imageFileUpload: (val) => {
                        const file = imageFileUpload.files?.[0];
                        const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];
                        const maxSize = 2 * 1024 * 1024;
                        if (!allowedTypes.includes(file.type)) {
                            return "רק קבצי תמונה מסוג JPEG, PNG או JPG מותרים";
                        }
                        if (file.size > maxSize) {
                            return "גודל הקובץ חורג מהמותר (עד 2MB)";
                        }
                        return '';
                    }
                };

                /**
                 * Initializes event listeners and form logic for step 1 and step 2.
                 */
                const initForm = () => {
                    // Real-time validation on input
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

                    // Submit handler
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

                    // Next button click: validate and show step 2
                    nextBtn.addEventListener('click', () => {
                        if (!validateForm()) {
                            showError("יש למלא את כל השדות בשלב 1 בצורה תקינה לפני המעבר לשלב הבא");
                        } else {
                            step1.classList.toggle('d-none');
                            step2.classList.toggle('d-none');
                        }
                    });
                };

                // Back button click: return to step 1
                backBtn.addEventListener('click', () => {
                    step1.classList.toggle('d-none');
                    step2.classList.toggle('d-none');
                });

                return { initForm };
            })();

            // Initialize the AddRecipe module when DOM is ready
            document.addEventListener('DOMContentLoaded', () => {
                AddRecipe.initForm();
            });
        })();
