package bd.com.khidmah.android

enum class LinkAction { OPEN_IN_APP, OPEN_IN_APP_AS_HTTPS, OPEN_IN_BROWSER, DIAL, EMAIL, BLOCK }

private val INTERNAL_HOSTS = setOf("khidmah.com.bd", "www.khidmah.com.bd")

/** Compares the whole host, so "khidmah.com.bd.example.com" is not treated as Khidmah. */
fun isInternalHost(host: String?): Boolean = host?.lowercase() in INTERNAL_HOSTS

/** Decides what happens to a link. Anything not listed here is blocked. */
fun decideLink(scheme: String?, host: String?): LinkAction = when (scheme?.lowercase()) {
    "https" -> when {
        host.isNullOrEmpty() -> LinkAction.BLOCK
        isInternalHost(host) -> LinkAction.OPEN_IN_APP
        else -> LinkAction.OPEN_IN_BROWSER
    }
    "http" -> when {
        host.isNullOrEmpty() -> LinkAction.BLOCK
        isInternalHost(host) -> LinkAction.OPEN_IN_APP_AS_HTTPS
        else -> LinkAction.OPEN_IN_BROWSER
    }
    "tel" -> LinkAction.DIAL
    "mailto" -> LinkAction.EMAIL
    else -> LinkAction.BLOCK
}
