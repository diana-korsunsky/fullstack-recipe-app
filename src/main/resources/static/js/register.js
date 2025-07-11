const Register = (() => {
    const registerForm = document.getElementById('register-form');
    const fields = ['email', 'userName', 'password', 'firstName', 'lastName', 'address'];
    const elements = Object.fromEntries(fields.map(id => [id, document.getElementById(id)]));

    const initRegisterForm = () => {
        for (const id of fields) {
            elements[id].oninput = (e) => validateField(id, e.target.value);
        }

        registerForm.addEventListener('submit', (event) => {
            event.preventDefault();
            elements['email'].value = elements['email'].value.toLowerCase();
            if (!validateForm()) return;
            registerForm.submit();
        });
    };

    const validateField = (fieldName, value) => {
        const rule = validationRules[fieldName];
        const error = rule ? rule(value) : '';

        const errorElement = document.getElementById(`${fieldName}-error`);
        const inputElement = elements[fieldName];

        if (errorElement && inputElement) {
            errorElement.textContent = error;
            inputElement.classList.remove('is-valid', 'is-invalid');
            inputElement.classList.add(error ? 'is-invalid' : 'is-valid');
        }

        return !error;
    };

    const validateForm = () => {
        return fields.every(field => validateField(field, elements[field].value));
    };

    const hebrewPattern = /^[א-ת ]+$/;

    const validationRules = {
        email: value => !value.trim() ? "יש להזין כתובת מייל" :
            !/.+@.+\..+/.test(value) ? "יש להזין מייל תקין" : '',

        userName: value => !value.trim() ? "יש להזין שם משתמש" :
            !/^[A-Za-z1-9א-ת]+$/.test(value) ? "שם משתמש רק באותיות או ספרות" :
                (value.length < 5 || value.length > 10) ? "אורך 5-10 תווים" : '',

        password: value => !value.trim() ? "יש להזין סיסמה" :
            value.length < 6 ? "סיסמה באורך 6 תווים לפחות" : '',

        firstName: value => !value.trim() ? "יש להזין שם פרטי" :
            !hebrewPattern.test(value) ? "רק בעברית" : '',

        lastName: value => !value.trim() ? "יש להזין שם משפחה" :
            !hebrewPattern.test(value) ? "רק בעברית" : '',

        address: value => !value.trim() ? "יש להזין כתובת מגורים" : ''
    };

    return { initRegisterForm };
})();
document.addEventListener('DOMContentLoaded', Register.initRegisterForm);
