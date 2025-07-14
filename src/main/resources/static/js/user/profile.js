(() => {
    'use strict';

    /**
     * Mapping of editable fields to their display names in Hebrew.
     * @type {Object.<string, string>}
     */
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

    /**
     * Displays a toast message to the user.
     * @param {string} message - Message to display in the toast.
     */
    const showToast = (message) => {
        toastBody.textContent = message;
        toast.show();
    };

    /**
     * Displays a Bootstrap modal with custom content and buttons.
     * @param {string} title - Title of the modal.
     * @param {HTMLElement} inputElement - Main content/input element.
     * @param {HTMLElement} saveButton - Button to save changes.
     * @param {HTMLElement} cancelButton - Button to cancel and close modal.
     * @param {HTMLElement} feedbackDiv - Element to display validation or error messages.
     */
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

    /**
     * Validates user input based on the field being edited.
     * @param {string} field - Field name (e.g., "firstName").
     * @param {string} value - Input value to validate.
     * @returns {string|null} - Error message if invalid, otherwise null.
     */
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

    /**
     * Opens a modal to allow editing of a specific profile field.
     * @param {string} fieldName - Field to edit (e.g., "email").
     * @param {string} currentValue - Current value to prefill in the input.
     */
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

    /**
     * Fills the user profile fields on page load using API data.
     */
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

    /**
     * Validates and submits the password change form.
     */
    const submitPasswordForm = async () => {
        const form = document.getElementById("change-password-form");
        const currentPasswordInput = form.elements["currentPassword"];
        const newPasswordInput = form.elements["newPassword"];

        const currentPassword = currentPasswordInput.value.trim();
        const newPassword = newPasswordInput.value.trim();

        let hasError = false;

        /**
         * Clears validation styles for the given input.
         * @param {HTMLElement} input
         */
        const clearValidation = (input) => {
            input.classList.remove("is-invalid");
        };

        /**
         * Displays validation error for a given input.
         * @param {HTMLElement} input
         * @param {string} message
         */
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

    /**
     * Toggles visibility of the password change form.
     */
    const togglePasswordForm = () => {
        document.getElementById("change-password-form").classList.toggle("d-none");
    };

    /**
     * Initializes event listeners and loads initial profile data.
     */
    const init = () => {
        fillProfileForm();

        document.getElementById("toggle-password-form")
            .addEventListener("click", togglePasswordForm);

        document.getElementById("change-password-form")
            .addEventListener("submit", e => {
                e.preventDefault();
                submitPasswordForm();
            });

        // Input field validation for live feedback
        ["currentPassword", "newPassword"].forEach(id => {
            const input = document.getElementById(id);
            input.addEventListener("input", () => {
                const value = input.value.trim();
                const feedback = input.nextElementSibling;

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
                        // no feedback yet
                    } else if (value.length < 6) {
                        input.classList.add("is-invalid");
                        if (feedback) feedback.textContent = "הסיסמה החדשה חייבת להכיל לפחות 6 תווים";
                    } else {
                        input.classList.add("is-valid");
                    }
                }
            });
        });

        // Bind edit buttons for each field
        for (const field in editableFields) {
            const button = document.querySelector(`button[data-field="${field}"]`);
            button.addEventListener("click", () => {
                const current = document.getElementById(`${field}-display`).textContent.trim();
                openEditModal(field, current);
            });
        }
    };

    // Initialize once DOM is loaded
    document.addEventListener("DOMContentLoaded", init);
})();
