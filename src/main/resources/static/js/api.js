window.apiCall = async (url, method, body) => {
    try {
        const config = {
            method,
            url,
            headers: {
                "Content-Type": "application/json",
            },
        };

        // הוספת CSRF Token אם קיים
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
        if (csrfToken && csrfHeader) {
            config.headers[csrfHeader] = csrfToken;
        }

        if (!["GET", "DELETE"].includes(method.toUpperCase()) && body) {
            config.data = body;
        }

        const response = await axios(config);
        return response.data;

    } catch (error) {
        const enrichedError = new Error(
            typeof error.response?.data === 'string'
                ? error.response.data
                : error.response?.data?.error || error.message || "שגיאה לא ידועה"
        );
        enrichedError.response = error.response;
        enrichedError.code = error.code;
        enrichedError.config = error.config;
        throw enrichedError;
    }
};
