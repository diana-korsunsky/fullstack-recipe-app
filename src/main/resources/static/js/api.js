/**
 * Sends an HTTP request using Axios with optional JSON or FormData body,
 * handles CSRF tokens automatically, and enriches thrown errors with user-friendly messages.
 *
 * @global
 * @function
 * @param {string} url - The endpoint to which the request is sent.
 * @param {string} method - The HTTP method (e.g., "GET", "POST", "PUT", "DELETE").
 * @param {Object|FormData} [body] - The request body to send. Should be a plain object or FormData depending on isFormData.
 * @param {boolean} [isFormData=false] - If true, sends the body as FormData; otherwise sends as JSON.
 * @returns {Promise<any>} - A Promise that resolves with the response data.
 * @throws {Error} - Throws an error object with an additional `enrichedMessage` field describing the error.
 */
window.apiCall = async (url, method, body, isFormData = false) => {
    try {
        const config = {
            method,
            url,
            headers: {}
        };

        // CSRF
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
        if (csrfToken && csrfHeader) {
            config.headers[csrfHeader] = csrfToken;
        }

        // הגדרת גוף הבקשה
        if (!["GET", "DELETE"].includes(method.toUpperCase()) && body) {
            if (isFormData) {
                config.data = body; // אין headers – axios יטפל בזה
            } else {
                config.headers["Content-Type"] = "application/json";
                config.data = body;
            }
        }

        const response = await axios(config);
        return response.data;

    } catch (error) {
        // הודעת שגיאה ידידותית
        if (error.response?.data && typeof error.response.data === 'object') {
            const firstFieldError = Object.values(error.response.data)[0];
            if (firstFieldError) {
                error.enrichedMessage = firstFieldError;
            }
        }

        if (!error.enrichedMessage) {
            error.enrichedMessage =
                typeof error.response?.data === 'string'
                    ? error.response.data
                    : error.response?.data?.error || error.message || "שגיאה לא ידועה";
        }

        throw error;
    }
};
