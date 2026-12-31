package bd.com.khidmah.android

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkPolicyTest {

    private fun check(expected: LinkAction, scheme: String?, host: String?) =
        assertEquals("$scheme://$host", expected, decideLink(scheme, host))

    @Test
    fun khidmahPagesOpenInTheApp() {
        check(LinkAction.OPEN_IN_APP, "https", "khidmah.com.bd")
        check(LinkAction.OPEN_IN_APP, "https", "www.khidmah.com.bd")
        check(LinkAction.OPEN_IN_APP, "HTTPS", "Khidmah.com.BD")
    }

    @Test
    fun insecureKhidmahLinksUseHttps() {
        check(LinkAction.OPEN_IN_APP_AS_HTTPS, "http", "khidmah.com.bd")
        check(LinkAction.OPEN_IN_APP_AS_HTTPS, "http", "www.khidmah.com.bd")
    }

    @Test
    fun otherWebsitesOpenInTheBrowser() {
        check(LinkAction.OPEN_IN_BROWSER, "https", "example.com")
        check(LinkAction.OPEN_IN_BROWSER, "http", "example.com")
    }

    @Test
    fun lookalikeAddressesAreNotTrusted() {
        listOf(
            "khidmah.com.bd.evil.com",
            "evilkhidmah.com.bd",
            "evil.khidmah.com.bd",
            "khidmah.com",
            "khidmah.com.bd."
        ).forEach { check(LinkAction.OPEN_IN_BROWSER, "https", it) }
    }

    @Test
    fun phoneAndEmailLinksOpenTheirApps() {
        check(LinkAction.DIAL, "tel", null)
        check(LinkAction.EMAIL, "mailto", null)
        check(LinkAction.EMAIL, "MAILTO", null)
    }

    @Test
    fun everythingElseIsBlocked() {
        listOf("intent", "file", "content", "javascript", "data", "about", "sms", "market", "", null)
            .forEach { check(LinkAction.BLOCK, it, "khidmah.com.bd") }
        check(LinkAction.BLOCK, "https", null)
        check(LinkAction.BLOCK, "https", "")
        check(LinkAction.BLOCK, "http", null)
    }
}
