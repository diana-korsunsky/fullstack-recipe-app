(() => {
    'use strict';
    /**
     * AdminCommentPage module handles the logic for managing admin comment actions
     * such as approval, rejection, deletion, editing, replying, and filtering.
     */
    const AdminCommentPage = (() => {
        const commentResults = document.getElementById('comment-results');
        const toast = bootstrap.Toast.getOrCreateInstance(document.getElementById('successToast'));
        const toastBody = document.getElementById('successToastBody');
        const filterBox = document.getElementById('filter-box');
        const filterSelect = document.getElementById('filterSelect');

        let activeTab = null;
        let selectedFilterId = null;

        /**
         * API endpoint definitions for different actions.
         */

        const API_ENDPOINTS = {
            approve: { method: "POST", url: "/admin/api/comments/approved" },
            reject: { method: "POST", url: "/admin/api/comments/reject" },
            restore: { method: "POST", url: "/admin/api/comments/dis/delete" },
            favorite: { method: "POST", url: "/admin/api/comments/favorite" },
            delete: (id) => ({ method: "DELETE", url: `/admin/api/comments/${id}` }),
            deleteAdmin: (id) => ({ method: "DELETE", url: `/admin/api/comments/admin/${id}` })
        };

        /**
         * Display a toast message.
         * @param {string} message - Message to display.
         */

        const showToast = (message) => {
            toastBody.textContent = message;
            toast.show();
        };

        /**
         * Open modal to edit admin reply.
         * @param {number} commentId - The ID of the comment to edit.
         */
        const openEditModal = async (commentId) => {
            try {
                const comment = await window.apiCall(`/admin/api/comments/${commentId}`, "GET");
                const modalTitle = document.getElementById("genericModalTitle");
                const modalBody = document.getElementById("genericModalBody");
                const modalFooter = document.getElementById("genericModalFooter");

                modalTitle.textContent = "עריכת תגובת מנהל";
                modalBody.innerHTML = "";
                modalFooter.innerHTML = "";

                const textarea = document.createElement("textarea");
                textarea.id = "editText";
                textarea.className = "form-control";
                textarea.rows = 4;
                textarea.value = comment.description;

                const hiddenInput = document.createElement("input");
                hiddenInput.type = "hidden";
                hiddenInput.id = "editId";
                hiddenInput.value = commentId;

                modalBody.appendChild(textarea);
                modalBody.appendChild(hiddenInput);

                const cancelBtn = document.createElement("button");
                cancelBtn.type = "button";
                cancelBtn.className = "btn btn-secondary";
                cancelBtn.dataset.bsDismiss = "modal";
                cancelBtn.textContent = "ביטול";

                const saveBtn = document.createElement("button");
                saveBtn.type = "button";
                saveBtn.className = "btn btn-primary";
                saveBtn.id = "updateReplyBtn";
                saveBtn.textContent = "שמור שינויים";

                saveBtn.addEventListener("click", async () => {
                    const description = textarea.value.trim();
                    const id = hiddenInput.value;

                    if (!description) {
                        showToast("לא ניתן לשמור תגובה ריקה");
                        return;
                    }

                    try {
                        await window.apiCall(`/admin/api/comments/${id}`, "PUT", { description });
                        showToast("התגובה עודכנה בהצלחה");
                        bootstrap.Modal.getInstance(document.getElementById("genericModal")).hide();
                        if (activeTab) loadTab(activeTab);
                    } catch (err) {
                        showToast(err.enrichedMessage || "שגיאה בעדכון תגובה");
                    }
                });

                modalFooter.append(cancelBtn, saveBtn);
                const modal = new bootstrap.Modal(document.getElementById("genericModal"));
                modal.show();

            } catch (err) {
                showToast("שגיאה בטעינת תוכן העריכה");
            }
        };

        /**
         * Format ISO date to readable string in Hebrew.
         * @param {string} isoDate - ISO formatted date string.
         * @returns {string} - Formatted date.
         */
        const formatDate = (isoDate) => {
            const d = new Date(isoDate);
            return d.toLocaleDateString("he-IL") + " " + d.toLocaleTimeString("he-IL", {
                hour: '2-digit',
                minute: '2-digit'
            });
        };

        /**
         * Open modal for replying to a comment.
         * @param {number} commentId - The ID of the parent comment.
         */
        const openReplyModal = (commentId) => {
            const modalTitle = document.getElementById("genericModalTitle");
            const modalBody = document.getElementById("genericModalBody");
            const modalFooter = document.getElementById("genericModalFooter");

            modalTitle.textContent = "תגובה לתגובה";
            modalBody.innerHTML = "";
            modalFooter.innerHTML = "";

            const textarea = document.createElement("textarea");
            textarea.id = "replyText";
            textarea.className = "form-control";
            textarea.rows = 4;
            textarea.placeholder = "כתוב את תגובתך כאן...";

            const hiddenInput = document.createElement("input");
            hiddenInput.type = "hidden";
            hiddenInput.id = "replyToId";
            hiddenInput.value = commentId;

            modalBody.append(textarea, hiddenInput);

            const cancelBtn = document.createElement("button");
            cancelBtn.type = "button";
            cancelBtn.className = "btn btn-secondary";
            cancelBtn.dataset.bsDismiss = "modal";
            cancelBtn.textContent = "ביטול";

            const sendBtn = document.createElement("button");
            sendBtn.type = "button";
            sendBtn.className = "btn btn-primary";
            sendBtn.id = "sendReplyBtn";
            sendBtn.textContent = "שלח תגובה";

            sendBtn.addEventListener("click", async () => {
                const description = textarea.value.trim();
                const parentId = hiddenInput.value;

                if (!description) {
                    showToast("לא ניתן לשלוח תגובה ריקה");
                    return;
                }

                try {
                    await window.apiCall("/admin/api/comments/reply", "POST", {
                        parentId,
                        description
                    });

                    showToast("התגובה נשלחה בהצלחה");
                    bootstrap.Modal.getInstance(document.getElementById("genericModal")).hide();
                    if (activeTab) loadTab(activeTab);
                } catch (err) {
                    showToast(err.enrichedMessage || "שגיאה בשליחת תגובה");
                }
            });

            modalFooter.append(cancelBtn, sendBtn);
            const modal = new bootstrap.Modal(document.getElementById("genericModal"));
            modal.show();
        };

        /**
         * Load and display the selected tab's comments.
         * @param {string} type - The type of comments to load (pending, approved, deleted, byRecipe, byUser).
         */
        const loadTab = async (type) => {
            activeTab = type;
            filterBox.classList.add("d-none");
            document.querySelectorAll(".nav-link").forEach(btn => btn.classList.remove("active"));
            const activeButton = document.querySelector(`.nav-link[data-type='${type}']`);
            if (activeButton) activeButton.classList.add("active");

            if (type === "byRecipe" || type === "byUser") {
                await handleFilterTab(type);
                if (selectedFilterId) {
                    filterSelect.value = selectedFilterId;
                    const url = `/admin/api/comments/${type}/${selectedFilterId}`;
                    await fetchAndRenderComments(url);
                }
            } else {
                selectedFilterId = null; // איפוס בחירה כאשר חוזרים לטאב רגיל
                await fetchAndRenderComments(`/admin/api/comments/${type}`);
            }
        };

        /**
         * Perform a specific action on a comment.
         * @param {string} action - The action type (approve, reject, restore, delete, favorite, reply, edit).
         * @param {number} commentId - The ID of the comment to act upon.
         */
        const doAction = async (action, commentId) => {
            if (action === "reply") return openReplyModal(commentId);
            if (action === "edit") return openEditModal(commentId);

            try {
                let config = typeof API_ENDPOINTS[action] === 'function'
                    ? API_ENDPOINTS[action](commentId)
                    : API_ENDPOINTS[action];
                const body = config.method === "POST" ? { id: commentId } : null;
                await window.apiCall(config.url, config.method, body);
                showToast("בוצעה פעולה: " + action);
                if (activeTab) loadTab(activeTab);
            } catch (err) {
                showToast(err.enrichedMessage || "שגיאה בביצוע הפעולה");
            }
        };

        /**
         * Create a button for a specific action.
         * @param {string} label - Button label.
         * @param {string} className - CSS class names.
         * @param {string} action - Action name.
         * @param {number} commentId - The ID related to the action.
         * @returns {HTMLButtonElement} - The created button element.
         */
        const createActionButton = (label, className, action, commentId) => {
            const btn = document.createElement("button");
            btn.className = `btn btn-sm ${className}`;
            btn.textContent = label;
            btn.onclick = () => doAction(action, commentId);
            return btn;
        };

        /**
         * Render a single comment card including user comment, metadata, actions, and admin reply if exists.
         * @param {object} comment - Comment object with properties to display.
         * @returns {HTMLDivElement} - Rendered comment card.
         */
        const renderCommentCard = (comment) => {
            const wrapper = document.createElement("div");
            wrapper.className = "row justify-content-center mb-4";

            const col = document.createElement("div");
            col.className = "col-12 col-md-10 col-lg-8";


            const card = document.createElement("div");
            card.className = "card shadow-sm w-100";


            const body = document.createElement("div");
            body.className = "card-body";

            const title = document.createElement("h5");
            title.className = "card-title text-primary";
            title.textContent = `${comment.userName} | ${formatDate(comment.createdAt)}`;
            body.appendChild(title);

            const recipeRow = document.createElement("div");

            recipeRow.className = "d-flex flex-column flex-md-row justify-content-between align-items-start bg-light rounded p-2 mt-2 gap-2";

            const viewRecipeLink = document.createElement("a");
            viewRecipeLink.href = `/admin/recipe/${comment.recipeId}`;
            viewRecipeLink.className = "btn btn-sm btn-outline-secondary";
            viewRecipeLink.target = "_blank";
            viewRecipeLink.textContent = "צפה במתכון";

            const recipeInfo = document.createElement("div");
            recipeInfo.className = "d-flex align-items-center gap-2";

            const recipeIcon = document.createElement("i");
            recipeIcon.className = "bi bi-book-fill text-secondary";

            const recipeName = document.createElement("span");
            recipeName.className = "fw-bold";
            recipeName.textContent = "מתכון: " + comment.recipeName;

            recipeInfo.append(recipeIcon, recipeName);
            recipeRow.append(recipeInfo, viewRecipeLink);
            body.appendChild(recipeRow);

            const desc = document.createElement("p");
            desc.className = "card-text fs-5 mt-3 mb-2";
            desc.textContent = comment.description;
            body.appendChild(desc);

            const btnRow = document.createElement("div");
            btnRow.className = "d-flex flex-wrap gap-2 justify-content-end";

            const isApproved = comment.status === "APPROVED";
            const isDeleted = comment.status === "DELETED";
            const isPending = comment.status === "PENDING";
            const hasAdminReply = !!comment.adminReply;

            if (comment.status === "DELETED") {
                btnRow.append(
                    createActionButton("בטל מחיקה רכה", "btn-warning", "restore", comment.commentId),
                    createActionButton("מחק", "btn-danger", "delete", comment.commentId)
                );
            } else {
                if (!isApproved) {
                    btnRow.append(createActionButton("אשר", "btn-success", "approve", comment.commentId));
                }
                if (!isDeleted) {
                    btnRow.append(createActionButton("מחק רך", "btn-warning", "reject", comment.commentId));
                }
                if (!hasAdminReply && isApproved) {
                    btnRow.append(createActionButton("תגובה", "btn-secondary", "reply", comment.commentId));
                }
                const favoriteBtn = document.createElement("button");
                favoriteBtn.className = "btn btn-sm btn-outline-warning d-flex align-items-center gap-1";
                favoriteBtn.innerHTML = `
                    <i class="bi ${comment.favorite ? 'bi-star-fill' : 'bi-star'}"></i>
                    ${comment.favorite ? 'הסר מועדף' : 'סמן כמועדף'}
                `;
                favoriteBtn.onclick = () => doAction("favorite", comment.commentId);
                btnRow.append(favoriteBtn);
            }

            body.appendChild(btnRow);

            if (comment.adminReply) {
                const adminCard = document.createElement("div");
                adminCard.className = "card mt-3 ms-5 border-start border-4 border-primary bg-light p-3 shadow-sm";

                const adminBody = document.createElement("div");
                adminBody.className = "card-body";

                const adminTitle = document.createElement("h6");
                adminTitle.className = "card-subtitle mb-2 text-primary d-flex align-items-center gap-2";

                const icon = document.createElement("i");
                icon.className = "bi bi-person-fill-check";

                const label = document.createTextNode("תגובת מנהל");

                const userSpan = document.createElement("strong");
                userSpan.className = "text-dark";
                userSpan.textContent = ` (${comment.adminReply.userName})`;

                const separator = document.createTextNode(" | " + formatDate(comment.adminReply.createdAt));

                adminTitle.append(icon, label, userSpan, separator);

                const adminDesc = document.createElement("p");
                adminDesc.className = "card-text mb-2";
                adminDesc.textContent = comment.adminReply.description;

                const adminBtnRow = document.createElement("div");
                adminBtnRow.className = "text-end";
                adminBtnRow.append(
                    createActionButton("ערוך תגובה", "btn-sm btn-outline-primary me-2", "edit", comment.adminReply.commentId),
                    createActionButton("מחק תגובת מנהל", "btn-sm btn-outline-danger", "deleteAdmin", comment.adminReply.commentId)
                );

                adminBody.append(adminTitle, adminDesc, adminBtnRow);
                adminCard.appendChild(adminBody);
                body.appendChild(adminCard);
            }

            card.appendChild(body);
            wrapper.appendChild(card);
            return wrapper;
        };


        /**
         * Render a list of comments inside the result container.
         * @param {Array} comments - Array of comment objects.
         */
        const renderComments = (comments) => {
            commentResults.innerHTML = "";
            if (!comments.length) {
                const empty = document.createElement("p");
                empty.className = "text-center text-muted fs-5";
                empty.textContent = "אין תגובות להציג.";

                const wrapper = document.createElement("div");
                wrapper.className = "row justify-content-center mb-4";

                const col = document.createElement("div");
                col.className = "col-12 col-md-10 col-lg-8";
                col.appendChild(empty);

                wrapper.appendChild(col);
                commentResults.appendChild(wrapper);
                return;
            }
            comments.forEach(c => commentResults.appendChild(renderCommentCard(c)));
        };

        /**
         * Handle filter dropdown population and logic when switching to 'byRecipe' or 'byUser' tab.
         * @param {string} type - Either 'byRecipe' or 'byUser'.
         */
        const handleFilterTab = async (type) => {
            const isRecipe = type === "byRecipe";
            const listUrl = `/admin/api/comments/${isRecipe ? 'recipes' : 'users'}`;
            const list = await window.apiCall(listUrl, "GET");

            filterSelect.innerHTML = "";
            list.forEach(item => {
                const opt = document.createElement("option");
                opt.value = item.id;
                opt.textContent = item.name;
                filterSelect.appendChild(opt);
            });

            filterBox.classList.remove("d-none");

            if (selectedFilterId) {
                filterSelect.value = selectedFilterId;
            } else {
                selectedFilterId = filterSelect.value;
            }

            filterSelect.onchange = async () => {
                selectedFilterId = filterSelect.value;
                const url = `/admin/api/comments/${type}/${selectedFilterId}`;
                await fetchAndRenderComments(url);
            };


            const url = `/admin/api/comments/${type}/${selectedFilterId}`;
            await fetchAndRenderComments(url);
        };

        /**
         * Fetch comments from given URL and render them.
         * @param {string} url - The API URL to fetch comments from.
         */
        const fetchAndRenderComments = async (url) => {
            const comments = await window.apiCall(url, "GET");
            renderComments(comments);
        };

        /**
         * Initialize the admin comment page by binding event listeners and loading default tab.
         */
        const init = () => {
            document.querySelectorAll(".nav-link").forEach(btn => {
                btn.addEventListener("click", () => loadTab(btn.dataset.type));
            });
            loadTab("pending");
        };

        return { init };
    })();

    document.addEventListener("DOMContentLoaded", AdminCommentPage.init);
})();
