(() => {
    'use strict';

    const Login = (() => {

        const loginForm = document.getElementById('login-form');
        const userName = document.getElementById('userName');
        const password = document.getElementById('password');

        const initLoginForm = () => {
            // Validate on input
            userName.oninput = (e) => {
                validateField('userName', e.target.value);
            };
            password.oninput = (e) => {
                validateField('password', e.target.value);
            };

            // Validate on submit
            loginForm.addEventListener('submit', (event) => {
                event.preventDefault();

                if (!validateForm()) return;

                loginForm.submit();
            });
        };

        const validateField = (fieldName, value) => {
            const rule = validationRules[fieldName];
            const error = rule ? rule(value) : '';

            const errorElement = document.getElementById(`${fieldName}-error`);
            const inputElement = document.getElementById(fieldName);

            if (errorElement && inputElement) {
                errorElement.textContent = error;

                // Reset visual styles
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
            userName: (value) => {
                if (!value.trim()) return "יש להזין שם משתמש";
                const pattern = /^[A-Za-z1-9א-ת ]+$/;
                if (!pattern.test(value)) return "שם משתמש צריך להכיל רק אותיות בעברית או באנגלית ומספרים";
                if (value.length < 3 || value.length > 10) return "שם משתמש חייב להיות באורך 3-10 תווים";
                return '';
            },
            password: (value) => {
                if (!value.trim()) return "יש להזין סיסמה";
                if (value.length < 6) return "הסיסמה חייבת להכיל לפחות 6 תווים";
                return '';
            }
        };

        return {
            initLoginForm
        };

    })();

    document.addEventListener('DOMContentLoaded', () => {
        Login.initLoginForm();
    });

})();
