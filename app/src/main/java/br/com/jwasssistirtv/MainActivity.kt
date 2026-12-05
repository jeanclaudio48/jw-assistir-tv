
package br.com.jwasssistirtv

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.KeyEvent
import android.graphics.Color
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.widget.FrameLayout

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var rootLayout: FrameLayout

    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    private val homeUrl =
        "https://www.jw.org/pt/biblioteca/videos/"

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        hideSystemBars()

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        webView = WebView(this)

        webView.apply {

            setBackgroundColor(Color.BLACK)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadsImagesAutomatically = true
                javaScriptCanOpenWindowsAutomatically = true
                setSupportMultipleWindows(false)
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = false
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_DEFAULT
            }

            webViewClient = object : WebViewClient() {

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val scheme = request?.url?.scheme
                    return scheme != "https" && scheme != "http"
                }

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    super.onPageFinished(view, url)

                    view?.evaluateJavascript(autoPlayScript, null)
                }
            }

            webChromeClient = object : WebChromeClient() {

                override fun onShowCustomView(
                    view: View,
                    callback: CustomViewCallback
                ) {
                    if (fullscreenView != null) {
                        callback.onCustomViewHidden()
                        return
                    }

                    fullscreenView = view
                    fullscreenCallback = callback

                    rootLayout.removeAllViews()

                    rootLayout.addView(
                        view,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    )

                    hideSystemBars()
                }

                override fun onHideCustomView() {
                    fullscreenView = null

                    rootLayout.removeAllViews()

                    rootLayout.addView(
                        webView,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    )

                    fullscreenCallback?.onCustomViewHidden()
                    fullscreenCallback = null

                    hideSystemBars()
                }
            }
        }

        rootLayout.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(rootLayout)

        // Sempre começa diretamente na página de vídeos.
        webView.loadUrl(homeUrl)
    }

    private val autoPlayScript = """
        (function() {

            if (window.jwTvAutomationStarted) return;
            window.jwTvAutomationStarted = true;

            let clicked = false;

            function normalize(text) {
                return (text || '')
                    .replace(/\s+/g, ' ')
                    .trim()
                    .toLowerCase();
            }

            function findPlayButton() {

                if (clicked) return;

                const elements = Array.from(
                    document.querySelectorAll(
                        'a, button, [role="button"], input[type="button"]'
                    )
                );

                const target = elements.find(function(el) {

                    const text = normalize(
                        el.innerText ||
                        el.textContent ||
                        el.value ||
                        el.getAttribute('aria-label')
                    );

                    return text.includes('assistir agora');
                });

                if (target) {
                    clicked = true;
                    target.click();

                    console.log('JW TV: botão Assistir agora acionado.');
                }
            }

            // Procura o botão assim que a página abre.
            findPlayButton();

            // Observa elementos que aparecem depois do carregamento.
            const observer = new MutationObserver(function() {
                findPlayButton();
            });

            observer.observe(document.documentElement, {
                childList: true,
                subtree: true
            });

            const timer = setInterval(function() {

                findPlayButton();

                if (clicked) {
                    clearInterval(timer);
                    observer.disconnect();
                }

            }, 500);

        })();
    """.trimIndent()

    override fun onBackPressed() {

        if (fullscreenView != null) {
            webView.evaluateJavascript(
                "if (document.fullscreenElement) document.exitFullscreen();",
                null
            )
            return
        }

        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onKeyDown(
        keyCode: Int,
        event: KeyEvent?
    ): Boolean {

        if (keyCode == KeyEvent.KEYCODE_BACK) {

            if (fullscreenView != null) {
                onBackPressed()
                return true
            }

            if (::webView.isInitialized && webView.canGoBack()) {
                webView.goBack()
                return true
            }
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            hideSystemBars()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }

        super.onDestroy()
    }
}
