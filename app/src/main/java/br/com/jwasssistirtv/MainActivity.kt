
package br.com.jwasssistirtv

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var rootLayout: FrameLayout

    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    private val homeUrl =
        "https://www.jw.org/pt/biblioteca/videos/"

    @Suppress("DEPRECATION")
    private fun activateFullscreen() {

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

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

        window.setBackgroundDrawableResource(android.R.color.black)

        activateFullscreen()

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

                    view?.evaluateJavascript(
                        playerScript,
                        null
                    )

                    activateFullscreen()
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

                    activateFullscreen()
                }

                override fun onHideCustomView() {
                    exitPlayerFullscreen()
                }

                override fun onConsoleMessage(
                    consoleMessage: ConsoleMessage
                ): Boolean {

                    android.util.Log.d(
                        "JW_ASSISTIR_TV",
                        consoleMessage.message()
                    )

                    return true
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

        // Sempre começa diretamente na biblioteca de vídeos.
        webView.loadUrl(homeUrl)
    }

    private fun exitPlayerFullscreen() {

        if (fullscreenView == null) return

        fullscreenView = null

        rootLayout.removeAllViews()

        rootLayout.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val callback = fullscreenCallback
        fullscreenCallback = null

        callback?.onCustomViewHidden()

        activateFullscreen()
    }

    /*
     * Identifica o player e tenta ampliar somente o vídeo.
     *
     * Se for HTML5, amplia o próprio vídeo.
     * Se for iframe, amplia o quadro incorporado.
     *
     * O conteúdo interno de um iframe de outro domínio não pode
     * ser controlado diretamente pela página principal.
     */

    private val playerScript = """
        (function() {

            if (window.__jwAssistirTVStarted) return;

            window.__jwAssistirTVStarted = true;

            var buttonClicked = false;
            var expanded = false;

            function normalize(text) {
                return (text || '')
                    .replace(/\s+/g, ' ')
                    .trim()
                    .toLowerCase();
            }

            function isVisible(el) {

                if (!el) return false;

                var rect = el.getBoundingClientRect();
                var style = window.getComputedStyle(el);

                return rect.width > 100 &&
                       rect.height > 70 &&
                       style.display !== 'none' &&
                       style.visibility !== 'hidden';
            }

            // Procura o botão Assistir agora.
            function clickWatchNow() {

                if (buttonClicked) return;

                var elements = Array.from(
                    document.querySelectorAll(
                        'a, button, [role="button"]'
                    )
                );

                var target = elements.find(function(el) {

                    var text = normalize(
                        el.innerText ||
                        el.textContent ||
                        el.getAttribute('aria-label')
                    );

                    return text.includes('assistir agora');
                });

                if (target) {

                    buttonClicked = true;

                    target.click();

                    console.log(
                        'JW TV: Assistir agora acionado.'
                    );
                }
            }

            // Coloca um elemento na tela inteira.
            function expandElement(el, isVideo) {

                if (!el || expanded || !isVisible(el)) return;

                expanded = true;

                document.documentElement.style.setProperty(
                    'background', '#000', 'important'
                );

                document.documentElement.style.setProperty(
                    'overflow', 'hidden', 'important'
                );

                document.body.style.setProperty(
                    'background', '#000', 'important'
                );

                document.body.style.setProperty(
                    'overflow', 'hidden', 'important'
                );

                document.body.style.setProperty(
                    'margin', '0', 'important'
                );

                el.style.setProperty(
                    'position', 'fixed', 'important'
                );

                el.style.setProperty(
                    'top', '0', 'important'
                );

                el.style.setProperty(
                    'left', '0', 'important'
                );

                el.style.setProperty(
                    'width', '100vw', 'important'
                );

                el.style.setProperty(
                    'height', '100vh', 'important'
                );

                el.style.setProperty(
                    'max-width', '100vw', 'important'
                );

                el.style.setProperty(
                    'max-height', '100vh', 'important'
                );

                el.style.setProperty(
                    'margin', '0', 'important'
                );

                el.style.setProperty(
                    'padding', '0', 'important'
                );

                el.style.setProperty(
                    'border', '0', 'important'
                );

                el.style.setProperty(
                    'z-index', '2147483647', 'important'
                );

                el.style.setProperty(
                    'background', '#000', 'important'
                );

                if (isVideo) {

                    el.setAttribute('controls', 'true');

                    el.style.setProperty(
                        'object-fit', 'contain', 'important'
                    );

                    el.style.setProperty(
                        'display', 'block', 'important'
                    );
                }

                console.log(
                    'JW TV: player ampliado para a tela.'
                );

                // Solicitação nativa de tela cheia.
                // Pode ser bloqueada se não houver gesto do usuário.
                try {

                    if (el.requestFullscreen) {

                        var result = el.requestFullscreen();

                        if (result && result.catch) {
                            result.catch(function(error) {
                                console.log(
                                    'Fullscreen nativo não autorizado.'
                                );
                            });
                        }
                    }

                } catch(error) {
                    console.log(error);
                }
            }

            function findPlayer() {

                if (expanded) return;

                // Primeiro: vídeos HTML5.
                var videos = Array.from(
                    document.querySelectorAll('video')
                );

                var playing = videos.find(function(video) {
                    return !video.paused && isVisible(video);
                });

                if (playing) {
                    expandElement(playing, true);
                    return;
                }

                var visibleVideo = videos.find(isVisible);

                if (visibleVideo) {
                    expandElement(visibleVideo, true);
                    return;
                }

                // Segundo: iframes de vídeo.
                var frames = Array.from(
                    document.querySelectorAll('iframe')
                ).filter(isVisible);

                if (frames.length === 0) return;

                frames.sort(function(a, b) {

                    var ar = a.getBoundingClientRect();
                    var br = b.getBoundingClientRect();

                    return (br.width * br.height) -
                           (ar.width * ar.height);
                });

                var frame = frames.find(function(el) {

                    var info = normalize(
                        (el.src || '') + ' ' +
                        (el.title || '') + ' ' +
                        (el.getAttribute('aria-label') || '')
                    );

                    return /video|player|media|watch|stream|jwplayer/.test(info);
                });

                // Se o botão já foi acionado e existe um único
                // quadro incorporado visível, tenta ampliá-lo.
                if (!frame && buttonClicked && frames.length === 1) {
                    frame = frames[0];
                }

                if (frame) {
                    expandElement(frame, false);
                }
            }

            function scan() {

                clickWatchNow();

                findPlayer();
            }

            scan();

            var observer = new MutationObserver(scan);

            observer.observe(document.documentElement, {
                childList: true,
                subtree: true,
                attributes: true
            });

            setInterval(scan, 700);

            // Detecta início da reprodução de vídeos HTML5.
            document.addEventListener(
                'playing',
                function(event) {

                    if (
                        event.target &&
                        event.target.tagName === 'VIDEO'
                    ) {
                        expanded = false;

                        expandElement(
                            event.target,
                            true
                        );
                    }
                },
                true
            );

        })();
    """.trimIndent()

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            activateFullscreen()
        }
    }

    override fun onBackPressed() {

        if (fullscreenView != null) {
            exitPlayerFullscreen()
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
            onBackPressed()
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {

        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }

        super.onDestroy()
    }
}
