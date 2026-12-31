package bd.com.khidmah.android

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.webkit.WebSettings
import android.webkit.WebView

/** A WebView with safe settings that also knows when a downward pull should scroll, not refresh. */
class SiteWebView(context: Context) : WebView(context) {

    private var touchingOverlayOrScroller = false

    init {
        applySafeSettings()
    }

    // The website's menu and messages need JavaScript. Only Khidmah pages open here,
    // and the app gives scripts no access to the phone.
    @SuppressLint("SetJavaScriptEnabled")
    private fun applySafeSettings() {
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
    }

    fun shouldScrollInsteadOfRefresh(): Boolean = scrollY > 0 || touchingOverlayOrScroller

    // A pull inside the website's slide-out menu is not a pull on the page, but scrollY is
    // still 0. Ask the page whether the finger is on something that floats above it or
    // scrolls separately.
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            touchingOverlayOrScroller = false
            val density = resources.displayMetrics.density
            evaluateJavascript("$OVERLAY_OR_SCROLLER_CHECK(${event.x / density}, ${event.y / density})") {
                touchingOverlayOrScroller = it == "true"
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private companion object {
        const val OVERLAY_OR_SCROLLER_CHECK = """(function (x, y) {
            var node = document.elementFromPoint(x, y);
            while (node && node !== document.body && node !== document.documentElement) {
                var style = getComputedStyle(node);
                var scrolls = style.overflowY === 'auto' || style.overflowY === 'scroll';
                if (style.position === 'fixed' || (scrolls && node.scrollHeight > node.clientHeight)) {
                    return true;
                }
                node = node.parentElement;
            }
            return false;
        })"""
    }
}
