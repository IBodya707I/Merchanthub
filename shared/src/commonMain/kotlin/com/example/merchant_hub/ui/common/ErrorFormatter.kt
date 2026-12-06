package com.example.merchant_hub.ui.common

data class UiErrorInfo(
    val title: String,
    val description: String,
    val isOffline: Boolean
)

fun formatUiError(rawMessage: String?, isUk: Boolean): UiErrorInfo {
    val msg = rawMessage?.trim().orEmpty()
    val lower = msg.lowercase()

    val isConnectionRefused = lower.contains("connection refused") ||
        lower.contains("getsockopt") ||
        lower.contains("failed to connect") ||
        lower.contains("econnrefused") ||
        lower.contains("unresolvedaddress") ||
        lower.contains("unknownhost") ||
        lower.contains("connectexception") ||
        lower.contains("noroutetohost") ||
        lower.contains("network is unreachable") ||
        lower.contains("unable to resolve host")

    if (isConnectionRefused) {
        return UiErrorInfo(
            title = if (isUk) "Сервер недоступний" else "Server Unreachable",
            description = if (isUk) {
                "Не вдалося підключитися до бекенду. Переконайтеся, що сервер запущено, і спробуйте ще раз."
            } else {
                "Could not connect to the backend. Make sure the server is running and try again."
            },
            isOffline = true
        )
    }

    val isTimeout = lower.contains("timeout") || lower.contains("timed out")
    if (isTimeout) {
        return UiErrorInfo(
            title = if (isUk) "Перевищено час очікування" else "Connection Timed Out",
            description = if (isUk) {
                "Сервер не відповів вчасно. Перевірте з'єднання або стан бекенду та повторіть спробу."
            } else {
                "The server took too long to respond. Check your connection or backend status and retry."
            },
            isOffline = true
        )
    }

    val isUnauthorized = lower.contains("401") ||
        lower.contains("403") ||
        lower.contains("unauthorized") ||
        lower.contains("forbidden")
    if (isUnauthorized) {
        return UiErrorInfo(
            title = if (isUk) "Потрібна авторизація" else "Authentication Required",
            description = if (isUk) {
                "Термін дії сесії завершився або недостатньо прав. Увійдіть повторно."
            } else {
                "Your session has expired or lacks permission. Please sign in again."
            },
            isOffline = false
        )
    }

    val isServerError = lower.contains("500") ||
        lower.contains("502") ||
        lower.contains("503") ||
        lower.contains("504")
    if (isServerError) {
        return UiErrorInfo(
            title = if (isUk) "Помилка сервера" else "Server Error",
            description = if (isUk) {
                "Сервер повернув тимчасову помилку. Спробуйте повторити запит через кілька секунд."
            } else {
                "The server returned a temporary error. Please try again in a few seconds."
            },
            isOffline = false
        )
    }

    val fallbackDesc = if (msg.isNotBlank()) {
        msg
    } else if (isUk) {
        "Сталася неочікувана помилка під час завантаження даних."
    } else {
        "An unexpected error occurred while loading data."
    }

    return UiErrorInfo(
        title = if (isUk) "Не вдалося завантажити дані" else "Failed to Load Data",
        description = fallbackDesc,
        isOffline = false
    )
}
