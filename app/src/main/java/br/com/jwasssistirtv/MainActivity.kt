
package br.com.jwasssistirtv

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.KeyEvent
import android.view.Gravity
import android.graphics.Color
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import android.widget.ProgressBar

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var rootLayout: FrameLayout
    private lateinit var progress: ProgressBar

    private var customView: View? = null
    private var customViewCallback:
        WebChromeClient.CustomViewCallback? = null

    private val homeUrl =
        "https://www.jw.org/pt/biblioteca/videos/"

    private fun immersiveMode() {
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        immersiveMode()

        rootLayout = FrameLayout(this)
        rootLayout.setBackgroundColor(Color.BLACK)

        progress = ProgressBar(this).apply {
            isIndeterminate = true
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = false
            settings.displayZoomControls = false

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

                    progress.visibility = View.GONE

                    view?.evaluateJavascript(
                        autoPlayScript,
                        null
                    )
                }
            }

            webChromeClient = object : WebChromeClient() {

                override fun onShowCustomView(
                    view: View,
                    callback: CustomViewCallback
                ) {
                    if (customView != null) {
                        callback.onCustomViewHidden()
                        return
                    }

                    customView = view
                    customViewCallback = callback

                    setContentView(
                        view,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    )

                    immersiveMode()
                }

                override fun onHideCustomView() {
                    customView = null

                    setContentView(rootLayout)

                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null

                    immersiveMode()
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

        rootLayout.addView(
            progress,
            FrameLayout.LayoutParams(
                64,
                64,
                Gravity.CENTER
            )
        )

        setContentView(rootLayout)

        if (savedInstanceState == null) {
            webView.loadUrl(homeUrl)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private val autoPlayScript = """
        (function() {

            if (window.jwTvAutomationStarted) return;
            window.jwTvAutomationStarted = true;

            let attempts = 0;
            let clicked = false;

            function findAndClickPlay() {

                if (clicked) return;

                const elements = Array.from(
                    document.querySelectorAll(
                        'a, button, [role="button"]'
                    )
                );

                const target = elements.find(function(el) {

                    const text = (
                        el.innerText ||
                        el.textContent ||
                        ''
                    ).replace(/\s+/g, ' ').trim();

                    return /assistir agora/i.test(text);
                });

                if (target) {

                    clicked = true;
                    target.click();

                    console.log(
                        'JW Assistir TV: botão acionado.'
                    );

                    return;
                }

                attempts++;

                if (attempts >= 60) {
                    clearInterval(searchTimer);
                }
            }

            const searchTimer = setInterval(
                findAndClickPlay,
                500
            );

            function monitorVideo() {

                const videos =
                    document.querySelectorAll('video');

                videos.forEach(function(video) {

                    if (video.dataset.jwTvFullscreen) return;

                    video.dataset.jwTvFullscreen = 'true';

                    function requestFullscreen() {

                        if (video.paused) return;

                        if (document.fullscreenElement) return;

                        if (video.requestFullscreen) {

                            video.requestFullscreen().catch(
                                function(error) {
                                    console.log(
                                        'Tela cheia indisponível',
                                        error
                                    );
                                }
                            );
                        }
                    }

                    video.addEventListener(
                        'playing',
                        function() {
                            setTimeout(
                                requestFullscreen,
                                700
                            );
                        }
                    );

                    if (!video.paused) {
                        setTimeout(
                            requestFullscreen,
                            700
                        );
                    }
                });
            }

            setInterval(monitorVideo, 1000);

        })();
    """.trimIndent()

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {

        if (customView != null) {

            webView.evaluateJavascript(
                "if(document.fullscreenElement) document.exitFullscreen();",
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

        if (
            keyCode == KeyEvent.KEYCODE_BACK &&
            customView == null &&
            ::webView.isInitialized &&
            webView.canGoBack()
        ) {
            webView.goBack()
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {

        if (::webView.isInitialized) {
            webView.destroy()
        }

        super.onDestroy()
    }
}
