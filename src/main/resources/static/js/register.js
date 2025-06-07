(() => {
    'use strict';

    const Register = (() => {

        const registerForm = document.getElementById('register-form');
        const email = document.getElementById('email');
        const userName = document.getElementById('userName');
        const password = document.getElementById('password');

        const initRegisterForm = () => {
            // Validate on input
            email.oninput = (e) => {
                validateField('email', e.target.value);
            };
            userName.oninput = (e) => {
                validateField('userName', e.target.value);
            };
            password.oninput = (e) => {
                validateField('password', e.target.value);
            };

            // Validate on submit
            registerForm.addEventListener('submit', (event) => {
                event.preventDefault();

                // Normalize email
                email.value = email.value.toLowerCase();

                if (!validateForm()) return;

                registerForm.submit();
            });
        };

        const validateField = (fieldName, value) => {
            const rule = validationRules[fieldName];
            const error = rule ? rule(value) : '';

            const errorElement = document.getElementById(`${fieldName}-error`);
            const inputElement = document.getElementById(fieldName === 'emailRegister' ? 'email' : fieldName);

            if (errorElement && inputElement) {
                errorElement.textContent = error;

                // נקה קלאסים קודמים
                inputElement.classList.remove('is-valid', 'is-invalid');

                if (error) {
                    inputElement.classList.add('is-invalid'); // אדום
                } else {
                    inputElement.classList.add('is-valid');   // ירוק
                }
            }

            return !error;
        };

        const validateForm = () => {
            const fields = {
                emailRegister: email.value,
                userName: userName.value,
                password: password.value
            };
            let isValid = true;
            for (const [fieldName, value] of Object.entries(fields)) {
                if (!validateField(fieldName, value)) isValid = false;
            }
            return isValid;
        };

        const validationRules = {
            email: (value) => {
                if (!value.trim()) return "יש להזין כתובת מייל";
                const pattern = /.+@.+\..+/;
                if (!pattern.test(value)) return "יש להזין מייל תקין";
                return '';
            },
            userName: (value) => {
                if (!value.trim()) return "יש להזין שם משתמש";
                const pattern = /^[A-Za-z1-9א-ת ]+$/;
                if (!pattern.test(value)) return "שם משתמש צריך להכיל רק אותיות בעברית או באנגלית ומספרים";
                if (value.length < 3 || value.length > 10) return "שם משתמש חייב להיות באורך 3-10 תווים";
                return '';
            },
            password: (value) => {
                if (!value.trim()) return "יש להזין סיסמה";
                if (value.length < 3) return "הסיסמה חייבת להכיל לפחות 6 תווים";
                return '';
            }
        };

        return {
            initRegisterForm
        };

    })();

    document.addEventListener('DOMContentLoaded', () => {
        Register.initRegisterForm();
    });

})();
