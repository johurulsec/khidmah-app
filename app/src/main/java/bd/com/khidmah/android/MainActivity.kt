package bd.com.khidmah.android

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.http.SslError
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : ComponentActivity() {

    private lateinit var webViewContainer: FrameLayout
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var errorView: View
    private lateinit var errorMessage: TextView
    private lateinit var webView: SiteWebView

    /** The address to try again. It is set only while the error screen is needed. */
    private var failedUrl: String? = null

    // Enabled only when there is a previous page; otherwise Android closes the app as usual.
    private val backToPreviousPage = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            failedUrl = null
            webView.goBack()
        }
    }

    private val connectionCallback = object : ConnectivityManager.NetworkCallback() {
        private var wasOnline = false

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val isOnline = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            if (isOnline && !wasOnline) retry()
            wasOnline = isOnline
        }

        override fun onLost(network: Network) {
            wasOnline = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)

        webViewContainer = findViewById(R.id.web_view_container)
        swipeRefresh = findViewById(R.id.swipe_refresh)
        progressBar = findViewById(R.id.progress_bar)
        errorView = findViewById(R.id.error_view)
        errorMessage = findViewById(R.id.error_message)

        keepContentClearOfSystemBars()
        swipeRefresh.setColorSchemeResources(R.color.brand_green)
        swipeRefresh.setOnRefreshListener { webView.reload() }
        swipeRefresh.setOnChildScrollUpCallback { _, _ -> webView.shouldScrollInsteadOfRefresh() }
        findViewById<View>(R.id.retry_button).setOnClickListener { retry() }
        onBackPressedDispatcher.addCallback(this, backToPreviousPage)

        val isDebugBuild = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        WebView.setWebContentsDebuggingEnabled(isDebugBuild)

        addWebView()
        webView.loadUrl(savedInstanceState?.getString(STATE_URL) ?: START_URL)
    }

    override fun onStart() {
        super.onStart()
        getSystemService(ConnectivityManager::class.java)
            .registerDefaultNetworkCallback(connectionCallback, Handler(Looper.getMainLooper()))
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onStop() {
        getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(connectionCallback)
        super.onStop()
    }

    // Reopens the same page if Android closes the app in the background to free memory.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val url = failedUrl ?: webView.url ?: return
        val uri = url.toUri()
        if (decideLink(uri.scheme, uri.host) == LinkAction.OPEN_IN_APP) outState.putString(STATE_URL, url)
    }

    override fun onDestroy() {
        removeWebView()
        super.onDestroy()
    }

    private fun addWebView() {
        webView = SiteWebView(this).apply {
            webViewClient = SiteClient()
            webChromeClient = LoadingClient()
        }
        webViewContainer.addView(
            webView,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    private fun removeWebView() {
        webViewContainer.removeView(webView)
        webView.destroy()
    }

    // Android 15 and later draw apps behind the system bars, so the page needs its own margins.
    private fun keepContentClearOfSystemBars() {
        val statusBarBackground = findViewById<View>(R.id.status_bar_background)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { root, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            root.setPadding(insets.left, 0, insets.right, insets.bottom)
            statusBarBackground.layoutParams = statusBarBackground.layoutParams.apply { height = insets.top }
            WindowInsetsCompat.CONSUMED
        }
    }

    /** Does nothing unless the last page load failed. */
    private fun retry() {
        val url = failedUrl ?: return
        failedUrl = null
        // The error screen stays until the page has loaded, so a second failure does not flicker.
        webView.loadUrl(url)
    }

    private fun showError(url: String, messageId: Int) {
        failedUrl = url
        errorMessage.setText(messageId)
        errorView.visibility = View.VISIBLE
        webView.visibility = View.INVISIBLE
        stopLoadingIndicators()
    }

    private fun showPage() {
        errorView.visibility = View.GONE
        webView.visibility = View.VISIBLE
    }

    private fun stopLoadingIndicators() {
        progressBar.visibility = View.GONE
        swipeRefresh.isRefreshing = false
    }

    private fun openInOtherApp(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app_for_link, Toast.LENGTH_LONG).show()
        }
    }

    private inner class LoadingClient : WebChromeClient() {
        override fun onProgressChanged(view: WebView, newProgress: Int) {
            progressBar.progress = newProgress
            progressBar.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
        }
    }

    private inner class SiteClient : WebViewClient() {

        /** Returning false lets the WebView open the link; true means it was handled here. */
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            when (decideLink(uri.scheme, uri.host)) {
                LinkAction.OPEN_IN_APP -> return false
                LinkAction.OPEN_IN_APP_AS_HTTPS ->
                    view.loadUrl(uri.buildUpon().scheme("https").encodedAuthority(uri.host).build().toString())
                LinkAction.OPEN_IN_BROWSER -> {
                    // Content embedded in a Khidmah page, such as a map, stays in the page.
                    if (!request.isForMainFrame) return false
                    // BROWSABLE makes Android use the default browser instead of asking which app to open.
                    openInOtherApp(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
                }
                LinkAction.DIAL -> openInOtherApp(Intent(Intent.ACTION_DIAL, uri))
                LinkAction.EMAIL -> openInOtherApp(Intent(Intent.ACTION_SENDTO, uri))
                LinkAction.BLOCK -> Unit
            }
            return true
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
            backToPreviousPage.isEnabled = view.canGoBack()
        }

        // Android also calls this after a failed load, so check before hiding the error screen.
        override fun onPageFinished(view: WebView, url: String?) {
            stopLoadingIndicators()
            if (failedUrl == null) showPage()
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            // A missing image or script must not replace the whole page.
            if (request.isForMainFrame) showError(request.url.toString(), R.string.error_connection)
        }

        // Never continue past a certificate problem. The site loads everything from its own
        // address, so a bad certificate there means the page itself cannot be trusted.
        override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
            handler.cancel()
            if (isInternalHost(error.url.toUri().host)) showError(error.url, R.string.error_security)
        }

        // Without this, Android closes the whole app when the page's process stops.
        override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
            val url = failedUrl ?: view.url ?: START_URL
            removeWebView()
            addWebView()
            backToPreviousPage.isEnabled = false
            showError(url, R.string.error_page_stopped)
            return true
        }
    }

    private companion object {
        const val START_URL = "https://khidmah.com.bd/"
        const val STATE_URL = "url"
    }
}
