window.apiCall = async (url, method, body) => {
    try {
        const config = {
            method,
            url,
            headers: {
                "Content-Type": "application/json",
            },
        };

        // CSRF Token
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
        // השלב הקריטי – זריקת השגיאה עם enrich
        error.enrichedMessage =
            typeof error.response?.data === 'string'
                ? error.response.data
                : error.response?.data?.error || error.message || "שגיאה לא ידועה";
        throw error;
    }
};
