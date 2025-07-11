(() => {
    'use strict';

    const editableFields = {
        firstName: "שם פרטי",
        lastName: "שם משפחה",
        email: "דוא\"ל",
        address: "כתובת"
    };

    const toast = bootstrap.Toast.getOrCreateInstance(document.getElementById("successToast"));
    const toastBody = document.getElementById("successToastBody");

    const modalElement = document.getElementById("genericModal");
    const modalTitle = document.getElementById("genericModalTitle");
    const modalBody = document.getElementById("genericModalBody");
    const modalFooter = document.getElementById("genericModalFooter");

    const showToast = (message) => {
        toastBody.textContent = message;
        toast.show();
    };

    const showModal = (title, inputElement, saveButton, cancelButton, feedbackDiv) => {
        modalTitle.textContent = title;

        modalBody.innerHTML = '';
        modalFooter.innerHTML = '';

        modalBody.appendChild(inputElement);
        modalBody.appendChild(feedbackDiv);

        modalFooter.appendChild(cancelButton);
        modalFooter.appendChild(saveButton);

        const modal = new bootstrap.Modal(modalElement);
        modal.show();
    };

    const validateInput = (field, value) => {
        if (!value) return `יש להזין ${editableFields[field]}`;

        switch (field) {
            case "firstName":
            case "lastName":
                if (!/^[א-ת\s]+$/.test(value)) return `יש להזין ${editableFields[field]} בעברית בלבד`;
                break;
            case "email":
                if (!/^[\w.-]+@[\w.-]+\.\w{2,}$/.test(value)) return "יש להזין כתובת מייל תקינה";
                break;
            case "address":
                if (value.length < 2) return "יש להזין כתובת תקינה";
                break;
        }

        return null;
    };

    const openEditModal = (fieldName, currentValue) => {
        const input = document.createElement("input");
        input.type = "text";
        input.id = `edit-${fieldName}`;
        input.className = "form-control";
        input.value = currentValue || "";

        const feedback = document.createElement("div");
        feedback.className = "invalid-feedback text-start mt-2";

        input.addEventListener("input", () => {
            const value = input.value.trim();
            const errorMsg = validateInput(fieldName, value);

            if (errorMsg) {
                input.classList.add("is-invalid");
                feedback.textContent = errorMsg;
            } else {
                input.classList.remove("is-invalid");
                feedback.textContent = "";
            }
        });

        const saveBtn = document.createElement("button");
        saveBtn.type = "button";
        saveBtn.className = "btn btn-primary";
        saveBtn.textContent = "שמור";

        const cancelBtn = document.createElement("button");
        cancelBtn.type = "button";
        cancelBtn.className = "btn btn-secondary";
        cancelBtn.setAttribute("data-bs-dismiss", "modal");
        cancelBtn.textContent = "ביטול";

        saveBtn.addEventListener("click", async () => {
            const value = input.value.trim();
            const errorMsg = validateInput(fieldName, value);

            if (errorMsg) {
                input.classList.add("is-invalid");
                feedback.textContent = errorMsg;
                return;
            }

            try {
                await window.apiCall("/user/api/profile", "PUT", { [fieldName]: value });
                document.getElementById(`${fieldName}-display`).textContent = value;
                bootstrap.Modal.getInstance(modalElement).hide();
                showToast(`ה${editableFields[fieldName]} עודכן בהצלחה`);
            } catch (err) {
                const msg =
                    err?.response?.data?.[fieldName] ||
                    err?.response?.data?.error ||
                    err?.enrichedMessage ||
                    "אירעה שגיאה בעדכון הנתון";

                input.classList.add("is-invalid");
                feedback.textContent = msg;
            }
        });

        showModal(`עריכת ${editableFields[fieldName]}`, input, saveBtn, cancelBtn, feedback);
    };

    const fillProfileForm = async () => {
        try {
            const user = await window.apiCall("/user/api/profile", "GET");
            for (const field in editableFields) {
                document.getElementById(`${field}-display`).textContent = user[field] || "";
            }
        } catch (err) {
            showModal("שגיאה", document.createTextNode(err.enrichedMessage || "שגיאה בטעינת נתוני המשתמש"),
                document.createElement("div"), document.createElement("div"), document.createElement("div"));
        }
    };

    const submitPasswordForm = async () => {
        const form = document.getElementById("change-password-form");
        const currentPasswordInput = form.elements["currentPassword"];
        const newPasswordInput = form.elements["newPassword"];

        const currentPassword = currentPasswordInput.value.trim();
        const newPassword = newPasswordInput.value.trim();

        let hasError = false;

        const clearValidation = (input) => {
            input.classList.remove("is-invalid");
        };

        const showValidation = (input, message) => {
            input.classList.add("is-invalid");
            const feedback = input.nextElementSibling;
            if (feedback && feedback.classList.contains("invalid-feedback")) {
                feedback.textContent = message;
            }
            hasError = true;
        };

        clearValidation(currentPasswordInput);
        clearValidation(newPasswordInput);

        if (!currentPassword) {
            showValidation(currentPasswordInput, "יש להזין את הסיסמה הנוכחית");
        }

        if (!newPassword) {
            showValidation(newPasswordInput, "יש להזין סיסמה חדשה");
        } else if (newPassword.length < 6) {
            showValidation(newPasswordInput, "הסיסמה החדשה חייבת להכיל לפחות 6 תווים");
        }

        if (hasError) return;

        try {
            await window.apiCall("/user/api/change-password", "POST", {
                currentPassword,
                newPassword
            });

            showToast("הסיסמה עודכנה בהצלחה");
            form.reset();
            form.classList.add("d-none");
        } catch (err) {
            const data = err.response?.data || {};
            if (data.currentPassword) {
                showValidation(currentPasswordInput, data.currentPassword);
            } else if (data.newPassword) {
                showValidation(newPasswordInput, data.newPassword);
            } else {
                const msg = data.error || err.enrichedMessage || "שגיאה בעדכון סיסמה";
                showModal("שגיאה", document.createTextNode(msg),
                    document.createElement("div"), document.createElement("div"), document.createElement("div"));
            }
        }
    };

    const togglePasswordForm = () => {
        document.getElementById("change-password-form").classList.toggle("d-none");
    };

    const init = () => {
        fillProfileForm();

        document.getElementById("toggle-password-form")
            .addEventListener("click", togglePasswordForm);

        document.getElementById("change-password-form")
            .addEventListener("submit", e => {
                e.preventDefault();
                submitPasswordForm();
            });

        ["currentPassword", "newPassword"].forEach(id => {
            const input = document.getElementById(id);
            input.addEventListener("input", () => {
                const value = input.value.trim();
                const feedback = input.nextElementSibling;

                // נקה קודם את כל המצבים הקודמים
                input.classList.remove("is-valid", "is-invalid");
                if (feedback && feedback.classList.contains("invalid-feedback")) {
                    feedback.textContent = "";
                }

                if (id === "currentPassword") {
                    if (value === "") {
                        input.classList.add("is-invalid");
                        if (feedback) feedback.textContent = "יש להזין את הסיסמה הנוכחית";
                    } else {
                        input.classList.add("is-valid");
                    }
                }

                if (id === "newPassword") {
                    if (value.length === 0) {
                        // לא נציג כלום אם השדה ריק (עדיין מוקדם להחליט)
                    } else if (value.length < 6) {
                        input.classList.add("is-invalid");
                        if (feedback) feedback.textContent = "הסיסמה החדשה חייבת להכיל לפחות 6 תווים";
                    } else {
                        input.classList.add("is-valid");
                    }
                }
            });
        });

        for (const field in editableFields) {
            const button = document.querySelector(`button[data-field="${field}"]`);
            button.addEventListener("click", () => {
                const current = document.getElementById(`${field}-display`).textContent.trim();
                openEditModal(field, current);
            });
        }
    };

    document.addEventListener("DOMContentLoaded", init);
})();
