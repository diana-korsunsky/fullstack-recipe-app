(() => {
    'use strict';
    /**
     * Module handling recipe page logic, including ratings, comments, and favorites.
     */

    const RecipePage = (() => {
        const recipeId = document.getElementById('recipeId');
        const commentList = document.getElementById("comment-list");
        const addCommentForm = document.getElementById('add-comment');
        const description = document.getElementById('description');

        // Toast
        const toastEl = document.getElementById('successToast');
        const toastBody = document.getElementById('successToastBody');
        const toast = bootstrap.Toast.getOrCreateInstance(toastEl);

        // Modal
        const modalEl = document.getElementById("genericModal");
        const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        const modalTitle = document.getElementById("genericModalTitle");
        const modalBody = document.getElementById("genericModalBody");
        const modalFooter = document.getElementById("genericModalFooter");

        /**
         * Displays a custom modal with provided title, body and footer.
         * @param {string} title - Title of the modal.
         * @param {HTMLElement} bodyElement - DOM element to be displayed in the modal body.
         * @param {HTMLElement} footerElement - DOM element to be displayed in the modal footer.
         */
        const showModal = (title, bodyElement, footerElement) => {
            modalTitle.textContent = title;
            modalBody.innerHTML = "";
            modalBody.appendChild(bodyElement);
            modalFooter.innerHTML = "";
            modalFooter.appendChild(footerElement);
            modal.show();
        };

        /**
         * Displays an error modal with a message and close button.
         * @param {string} title - Title of the error modal.
         * @param {string} message - Error message to display.
         */
        const showErrorModal = (title, message) => {
            const msg = document.createElement("div");
            msg.textContent = message;
            msg.className = "text-danger";

            const closeBtn = document.createElement("button");
            closeBtn.className = "btn btn-secondary";
            closeBtn.setAttribute("data-bs-dismiss", "modal");
            closeBtn.textContent = "סגור";

            showModal(title, msg, closeBtn);
        };

        /**
         * Initializes the interactive star rating system, sets up user rating and submission logic.
         */
        const initRatingStars = () => {
            const stars = document.querySelectorAll("#star-rating i");
            const ratingInput = document.getElementById("rating-value");
            const submitBtn = document.getElementById("rating-submit-btn");
            const recipeId = document.getElementById("recipeId")?.value;
            const userRating = parseInt(document.getElementById("user-rating")?.value);

            if (userRating >= 1 && userRating <= 5) {
                ratingInput.value = userRating;
                submitBtn.textContent = "עדכן דירוג";

                stars.forEach(s => {
                    const sVal = parseInt(s.getAttribute("data-value"));
                    s.classList.remove("bi-star-fill", "bi-star");
                    s.classList.add(sVal <= userRating ? "bi-star-fill" : "bi-star");
                });
            }


            stars.forEach(star => {
                star.addEventListener("click", () => {
                    const val = parseInt(star.getAttribute("data-value"));
                    ratingInput.value = val;

                    stars.forEach(s => {
                        const sVal = parseInt(s.getAttribute("data-value"));
                        s.classList.remove("bi-star-fill", "bi-star");
                        s.classList.add(sVal <= val ? "bi-star-fill" : "bi-star");
                    });

                    submitBtn.textContent = userRating ? "עדכן דירוג" : "שלח דירוג";
                });
            });

            submitBtn.addEventListener("click", async () => {
                const rating = parseInt(ratingInput.value);
                if (!rating || rating < 1 || rating > 5) return;

                try {
                    // Send the rating to the server
                    const res = await window.apiCall(`/user/recipes/${recipeId}/rate`, "POST", { rating });

                    // Update the average rating display
                    document.getElementById("average-rating").textContent = res.averageRating.toFixed(1);

                    // Show success toast
                    toastBody.textContent = "הדירוג נשמר בהצלחה!";
                    toast.show();

                    // Reference to the parent of the average rating element
                    const averageSpan = document.getElementById("average-rating");
                    const parent = averageSpan.parentNode;

                    // Remove existing personal rating element if present
                    // Update the "your rating" container content safely
                    const ratingContainer = document.getElementById("user-rating-container");
                    if (ratingContainer) {
                        ratingContainer.innerHTML = ` | הדירוג שלך: <strong id="user-rating-number">${rating}</strong> כוכבים`;
                    } else {
                        const newContainer = document.createElement("span");
                        newContainer.id = "user-rating-container";
                        newContainer.innerHTML = ` | הדירוג שלך: <strong id="user-rating-number">${rating}</strong> כוכבים`;
                        parent.appendChild(newContainer);
                    }
                } catch (err) {
                    // Show error modal if the rating submission fails
                    showErrorModal("שגיאה בשליחת דירוג", err.enrichedMessage || "שגיאה כללית");
                }
            });


        };


        /**
         * Converts a date string to a readable Hebrew date and time format.
         * @param {string} str - ISO date string.
         * @returns {string} - Formatted date string.
         */
        const formatDate = (str) => {
            const d = new Date(str);
            return d.toLocaleDateString("he-IL") + " " + d.toLocaleTimeString("he-IL", { hour: '2-digit', minute: '2-digit' });
        };

        /**
         * Validates that an input field is not empty.
         * @param {HTMLInputElement|HTMLTextAreaElement} inputEl - Input element to validate.
         * @returns {boolean} - Whether the input is valid.
         */
        const validateInput = (inputEl) => {
            const errorEl = document.getElementById(`${inputEl.id}-error`);
            const valid = inputEl.value.trim() !== "";

            inputEl.classList.remove("is-valid", "is-invalid");
            inputEl.classList.add(valid ? "is-valid" : "is-invalid");

            if (errorEl) {
                errorEl.textContent = valid ? "" : "אין לשלוח תגובה ריקה";
            }

            return valid;
        };


        /**
         * Loads all comments related to the current recipe and displays them.
         */
        const loadComments = async () => {
            commentList.innerHTML = "";
            try {
                const comments = await window.apiCall(`/user/api/comment/all/${recipeId.value}`, "GET");

                if (!comments.length) {
                    const noCommentsMsg = document.createElement("p");
                    noCommentsMsg.textContent = "עוד אין תגובות למתכון הזה.";
                    commentList.appendChild(noCommentsMsg);
                    return;
                }

                for (const c of comments) {
                    const card = document.createElement("div");
                    card.className = "card mb-3 shadow-sm";

                    const cardBody = document.createElement("div");
                    cardBody.className = "card-body";

                    const topRow = document.createElement("div");
                    topRow.className = "d-flex justify-content-between align-items-center mb-2";

                    const userInfo = document.createElement("div");
                    const userNameSpan = document.createElement("span");
                    userNameSpan.className = "fw-bold";
                    userNameSpan.textContent = c.userName;

                    const dateSmall = document.createElement("small");
                    dateSmall.className = "text-muted ms-2";
                    dateSmall.textContent = formatDate(c.createdAt);

                    userInfo.appendChild(userNameSpan);
                    userInfo.appendChild(dateSmall);
                    if (c.favorite) {
                        const favBadge = document.createElement("span");
                        favBadge.className = "badge bg-warning text-dark ms-2";
                        favBadge.textContent = "★ מועדף";
                        userInfo.appendChild(favBadge);
                    }
                    topRow.appendChild(userInfo);

                    if (c.mine) {
                        const btns = document.createElement("div");

                        const editBtn = document.createElement("button");
                        editBtn.className = "btn btn-sm btn-outline-secondary me-1";
                        editBtn.textContent = "ערוך";
                        editBtn.onclick = () => openEditModal(c);

                        const delBtn = document.createElement("button");
                        delBtn.className = "btn btn-sm btn-outline-danger";
                        delBtn.textContent = "מחק";
                        delBtn.onclick = () => deleteComment(c.commentId);

                        btns.append(editBtn, delBtn);
                        topRow.appendChild(btns);
                    }

                    const text = document.createElement("p");
                    text.className = "card-text";
                    text.textContent = c.description;

                    cardBody.append(topRow, text);

                    if (c.adminReply) {
                        const replyBox = document.createElement("div");
                        replyBox.className = "border-start border-3 border-primary ps-3 mt-3 bg-light rounded";

                        const adminTitle = document.createElement("p");
                        adminTitle.className = "fw-bold mb-1 text-primary";
                        adminTitle.textContent = "מנהל האתר הגיב:";

                        const adminText = document.createElement("p");
                        adminText.className = "mb-1";
                        adminText.textContent = c.adminReply.description;

                        const adminDate = document.createElement("p");
                        adminDate.className = "text-muted small";
                        adminDate.textContent = `נענה ב־${formatDate(c.adminReply.createdAt)}`;

                        replyBox.append(adminTitle, adminText, adminDate);
                        cardBody.appendChild(replyBox);
                    }

                    card.appendChild(cardBody);
                    commentList.appendChild(card);
                }
            } catch (e) {
                const errorMsg = document.createElement("p");
                errorMsg.className = "text-danger";
                errorMsg.textContent = "שגיאה בטעינת תגובות";
                commentList.appendChild(errorMsg);
            }
        };

        /**
         * Deletes a comment by its ID.
         * @param {number} commentId - The ID of the comment to delete.
         */
        const deleteComment = async (commentId) => {
            try {
                await window.apiCall(`/user/api/comment/${commentId}`, "DELETE");
                await loadComments();
                toastBody.textContent = "התגובה נמחקה בהצלחה";
                toast.show();
            } catch (err) {
                showErrorModal("שגיאה במחיקה", err.enrichedMessage || "שגיאה במחיקת תגובה");
            }
        };

        /**
         * Opens a modal window allowing the user to edit a comment.
         * @param {Object} comment - Comment object to edit.
         */
        const openEditModal = (comment) => {
            const textarea = document.createElement("textarea");
            textarea.className = "form-control";
            textarea.id = "editTextarea";
            textarea.rows = 4;
            textarea.value = comment.description;
            textarea.oninput = () => validateInput(textarea);

            const errorDiv = document.createElement("div");
            errorDiv.id = "editTextarea-error";
            errorDiv.className = "invalid-feedback";

            const wrapper = document.createElement("div");
            wrapper.appendChild(textarea);
            wrapper.appendChild(errorDiv);

            const saveBtn = document.createElement("button");
            saveBtn.className = "btn btn-primary";
            saveBtn.textContent = "שמור";
            saveBtn.onclick = async () => {
                if (!validateInput(textarea)) return;

                try {
                    await window.apiCall(`/user/api/comment`, "PUT", {
                        commentId: comment.commentId,
                        description: textarea.value.trim()
                    });
                    modal.hide();
                    await loadComments();
                    toastBody.textContent = "התגובה הערוכה נשלחה ומחכה לאישור";
                    toast.show();
                } catch (err) {
                    showErrorModal("שגיאה בעריכה", err.enrichedMessage || "שגיאה בעריכת תגובה");
                }
            };

            const cancelBtn = document.createElement("button");
            cancelBtn.className = "btn btn-secondary";
            cancelBtn.setAttribute("data-bs-dismiss", "modal");
            cancelBtn.textContent = "ביטול";

            const footer = document.createElement("div");
            footer.append(cancelBtn, saveBtn);

            showModal("עריכת תגובה", wrapper, footer);
        };


        /**
         * Submits a new comment to the server.
         */
        const addComment = async () => {
            if (!validateInput(description)) return;
            try {
                await window.apiCall("/user/api/comment/add", "POST", {
                    recipeId: recipeId.value,
                    description: description.value
                });
                toastBody.textContent = "התגובה נשלחה ומחכה לאישור";
                toast.show();
                addCommentForm.reset();
                description.classList.remove("is-valid", "is-invalid");
                await loadComments();
            } catch (err) {
                showErrorModal("שגיאה", err.enrichedMessage || "שגיאה בשליחת תגובה");
            }
        };


        /**
         * Initializes the comment form logic and validation.
         */
        const initForm = () => {
            loadComments();
            description.oninput = () => validateInput(description);
            addCommentForm.onsubmit = (e) => {
                e.preventDefault();
                addComment();
            };
        };

        const initFavoriteButton = () => {
            const favoriteBtn = document.getElementById("favorite-btn");
            if (!favoriteBtn) return;

            const icon = document.getElementById("favorite-icon");
            const text = document.getElementById("favorite-text");
            const recipeId = favoriteBtn.getAttribute("data-recipe-id");


            (async () => {
                try {
                    const isFavorite = await window.apiCall(`/user/api/favorites/isFavorite?recipeId=${recipeId}`, "GET");
                    updateFavoriteUI(isFavorite);
                    favoriteBtn.setAttribute("data-is-favorite", isFavorite);
                } catch (err) {
                    showErrorModal("שגיאה", err.enrichedMessage || "שגיאה בבדיקת מועדף");
                }
            })();


            favoriteBtn.addEventListener("click", async () => {
                try {
                    const res = await window.apiCall("/user/api/favorites/toggle", "POST", { recipeId });
                    updateFavoriteUI(res.isFavorite);
                    favoriteBtn.setAttribute("data-is-favorite", res.isFavorite);
                    toastBody.textContent = res.isFavorite
                        ? "המתכון נוסף למועדפים"
                        : "המתכון הוסר מהמועדפים";
                    toast.show();
                } catch (err) {
                    showErrorModal("שגיאה", err.enrichedMessage || "שגיאה בסימון מועדף");
                }
            });

            /**
             * Updates the favorite button icon and label text based on favorite state.
             * @param {boolean} isFavorite - Whether the recipe is currently favorited.
             */
            const updateFavoriteUI = (isFavorite) => {
                icon.classList.remove("bi-star", "bi-star-fill");
                icon.classList.add(isFavorite ? "bi-star-fill" : "bi-star");
                text.textContent = isFavorite ? "הסר ממועדפים" : "הוסף למועדפים";
            };
        };

        return {
            initForm,
            initFavoriteButton,
            initRatingStars
        };
    })();

    // Initialize logic on DOM ready
    document.addEventListener("DOMContentLoaded", () => {
        RecipePage.initForm();
        RecipePage.initFavoriteButton();
        RecipePage.initRatingStars();
    });
})();
