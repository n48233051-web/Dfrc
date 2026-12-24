package com.example.ui.apps

import android.annotation.SuppressLint
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SingularityCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber
import java.io.File

private const val NVOC_START_PORTAL_URL = "nvoc://home"
private const val DESKTOP_CHROME_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
private const val MOBILE_CHROME_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

private fun buildStartPortalHtml(): String = """
    <!DOCTYPE html>
    <html lang="en">
    <head>
      <meta charset="UTF-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
      <title>NVOC Start</title>
      <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }
        body {
          min-height: 100vh;
          background: radial-gradient(circle at top, #131c33 0%, #060912 72%);
          color: #f1f5f9;
          font-family: system-ui, -apple-system, sans-serif;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          padding: 20px;
        }
        .badge {
          font-size: 11px;
          letter-spacing: 2px;
          color: #22d3ee;
          border: 1px solid rgba(34,211,238,0.4);
          border-radius: 99px;
          padding: 4px 12px;
          margin-bottom: 10px;
        }
        h1 { font-size: 26px; letter-spacing: 3px; color: #f5b942; margin-bottom: 4px; }
        p { color: #94a3b8; font-size: 12px; margin-bottom: 18px; }
        .grid {
          display: grid;
          grid-template-columns: repeat(4, minmax(96px, 136px));
          gap: 10px;
          width: 100%;
          max-width: 580px;
        }
        a.card {
          text-decoration: none;
          color: #f8fafc;
          background: rgba(20, 27, 45, 0.88);
          border: 1px solid rgba(255,255,255,0.12);
          border-radius: 12px;
          padding: 12px 8px;
          text-align: center;
          font-size: 12px;
          font-weight: 700;
        }
        a.card:active { border-color: #f5b942; }
        .sub { display: block; font-size: 9px; color: #94a3b8; font-weight: 400; margin-top: 3px; }
      </style>
    </head>
    <body>
      <div class="badge">NV.iso • GPU TURBO ENGINE</div>
      <h1>NV BROWSER</h1>
      <p>Fast hardware-accelerated web, games &amp; streaming</p>
      <div class="grid">
        <a class="card" href="https://poki.com">Poki Games<span class="sub">Free Games</span></a>
        <a class="card" href="https://www.bgames.com">Bgames<span class="sub">Arcade Games</span></a>
        <a class="card" href="https://www.netflix.com">Netflix<span class="sub">Streaming</span></a>
        <a class="card" href="https://www.instagram.com">Instagram<span class="sub">Reels &amp; Chat</span></a>
        <a class="card" href="https://m.youtube.com">YouTube<span class="sub">Video &amp; Music</span></a>
        <a class="card" href="https://www.google.com">Google<span class="sub">Search Engine</span></a>
        <a class="card" href="https://github.com">GitHub<span class="sub">Code &amp; APKs</span></a>
        <a class="card" href="https://en.m.wikipedia.org">Wikipedia<span class="sub">Knowledge</span></a>
      </div>
    </body>
    </html>
""".trimIndent()

private fun safeDestroyWebView(webView: WebView?) {
    if (webView == null) return
    runCatching {
        webView.stopLoading()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.onPause()
        webView.removeAllViews()
        webView.destroy()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NvocBrowserApp(
    initialUrl: String = NVOC_START_PORTAL_URL,
    localHtmlFilePath: String? = null,
    isYouTubeMode: Boolean = false,
    hideQuickStrip: Boolean = false,
    gpuAcceleration: Boolean = true,
    defaultDesktopMode: Boolean = false,
    isGameMode: Boolean = false,
    gameTurboMode: Boolean = true,
    blockPopups: Boolean = true,
    allowThirdPartyCookies: Boolean = true,
    cacheVersion: Int = 0,
    onInstallCurrentSite: (title: String, url: String) -> Unit = { _, _ -> }
) {
    val homeTarget = if (isYouTubeMode) "https://m.youtube.com" else initialUrl
    var activeUrl by remember(initialUrl, localHtmlFilePath) {
        mutableStateOf(localHtmlFilePath?.let { "file://$it" } ?: initialUrl)
    }
    var addressText by remember(initialUrl, localHtmlFilePath) {
        mutableStateOf(localHtmlFilePath?.let { "file://$it" } ?: initialUrl)
    }
    var currentTitle by remember { mutableStateOf(if (isYouTubeMode) "YouTube" else "NV Browser") }
    var loadProgress by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // Default to GPU hardware acceleration to eliminate browser lag; fallback to software only after crash
    var useSoftwareLayer by remember(gpuAcceleration) { mutableStateOf(!gpuAcceleration) }
    var desktopMode by remember(defaultDesktopMode) { mutableStateOf(defaultDesktopMode) }
    var webViewInstanceKey by remember { mutableIntStateOf(0) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    LaunchedEffect(cacheVersion) {
        if (cacheVersion > 0) {
            runCatching { webViewRef?.clearCache(true) }
        }
    }

    val turboActive = isGameMode || gameTurboMode
    val effectiveHardware = (gpuAcceleration || turboActive) && !useSoftwareLayer

    val applyUserAgent: (WebView, Boolean) -> Unit = { wv, isDesk ->
        wv.settings.userAgentString = if (isDesk) DESKTOP_CHROME_UA else MOBILE_CHROME_UA
        wv.settings.useWideViewPort = isDesk || isGameMode
        wv.settings.loadWithOverviewMode = isDesk || isGameMode
        wv.setInitialScale(0)
    }

    val loadTargetInView: (WebView, String) -> Unit = { wv, target ->
        errorMessage = null
        when {
            target == NVOC_START_PORTAL_URL -> {
                wv.loadDataWithBaseURL(
                    "https://nvoc.local/",
                    buildStartPortalHtml(),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
            !localHtmlFilePath.isNullOrBlank() && target == "file://$localHtmlFilePath" -> {
                val file = File(localHtmlFilePath)
                if (file.exists()) {
                    val html = runCatching { file.readText() }.getOrDefault("<h1>File not found</h1>")
                    wv.loadDataWithBaseURL("file://${file.parent}/", html, "text/html", "UTF-8", null)
                } else {
                    errorMessage = "Local HTML file was not found."
                }
            }
            else -> wv.loadUrl(target)
        }
    }

    val navigateTo: (String) -> Unit = { raw ->
        val trimmed = raw.trim()
        val finalUrl = when {
            trimmed.equals(NVOC_START_PORTAL_URL, ignoreCase = true) || trimmed.isBlank() -> NVOC_START_PORTAL_URL
            trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("file://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${trimmed.replace(" ", "+")}"
        }
        addressText = finalUrl
        activeUrl = finalUrl
        errorMessage = null
        if (rendererCrashed) {
            rendererCrashed = false
            useSoftwareLayer = !gpuAcceleration
            webViewInstanceKey += 1
        } else {
            val wv = webViewRef
            if (wv != null) {
                loadTargetInView(wv, finalUrl)
            }
        }
    }

    val recreateWebView: (safePortal: Boolean, forceSoft: Boolean) -> Unit = { safePortal, forceSoft ->
        safeDestroyWebView(webViewRef)
        webViewRef = null
        customFullscreenView = null
        customViewCallback = null
        rendererCrashed = false
        errorMessage = null
        useSoftwareLayer = forceSoft
        if (safePortal) {
            activeUrl = NVOC_START_PORTAL_URL
            addressText = NVOC_START_PORTAL_URL
        }
        webViewInstanceKey += 1
    }

    DisposableEffect(webViewInstanceKey) {
        onDispose {
            runCatching { customViewCallback?.onCustomViewHidden() }
            safeDestroyWebView(webViewRef)
            webViewRef = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Address & Navigation Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (!rendererCrashed && webViewRef?.canGoBack() == true) webViewRef?.goBack() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { if (!rendererCrashed && webViewRef?.canGoForward() == true) webViewRef?.goForward() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward", modifier = Modifier.size(18.dp))
            }
            IconButton(
                onClick = {
                    if (rendererCrashed || webViewRef == null) {
                        recreateWebView(false, useSoftwareLayer)
                    } else {
                        errorMessage = null
                        webViewRef?.reload()
                    }
                }
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reload", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { navigateTo(homeTarget) }) {
                Icon(
                    imageVector = if (isYouTubeMode) Icons.Rounded.PlayCircle else Icons.Rounded.Home,
                    contentDescription = "Home",
                    tint = if (isYouTubeMode) Color(0xFFFF4D4D) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // URL Input Field
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    BasicTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { navigateTo(addressText) }),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("browser_url_input")
                    )
                }
            }

            // Clearly visible Desktop Site toggle pill
            Spacer(Modifier.width(4.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (desktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                border = BorderStroke(
                    1.dp,
                    if (desktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .height(28.dp)
                    .clickable {
                        val next = !desktopMode
                        desktopMode = next
                        webViewRef?.let {
                            applyUserAgent(it, next)
                            it.reload()
                        }
                    }
                    .testTag("browser_desktop_mode_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Computer,
                        contentDescription = "Toggle Desktop Site",
                        tint = if (desktopMode) ObsidianVoid else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (desktopMode) "Desktop ON" else "Desktop",
                        color = if (desktopMode) ObsidianVoid else MaterialTheme.colorScheme.onSurface,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Ultra-Smooth Game Turbo / GPU Toggle Pill
            Spacer(Modifier.width(4.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (effectiveHardware) VerifiedGreen.copy(alpha = 0.2f) else WarningAmber.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, if (effectiveHardware) VerifiedGreen.copy(alpha = 0.7f) else WarningAmber.copy(alpha = 0.7f)),
                modifier = Modifier
                    .height(28.dp)
                    .clickable { recreateWebView(false, !useSoftwareLayer) }
                    .testTag("browser_gpu_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = "Toggle GPU Turbo",
                        tint = if (effectiveHardware) VerifiedGreen else WarningAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (isGameMode && effectiveHardware) "TURBO" else if (effectiveHardware) "GPU" else "SAFE",
                        color = if (effectiveHardware) VerifiedGreen else WarningAmber,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (localHtmlFilePath == null && addressText != NVOC_START_PORTAL_URL) {
                IconButton(
                    onClick = { onInstallCurrentSite(currentTitle, addressText) },
                    modifier = Modifier.testTag("browser_install_site_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = "Install Website as NVOC App",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Quick Bookmark Strip (Browser mode)
        if (!hideQuickStrip && !isYouTubeMode && localHtmlFilePath == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Home" to NVOC_START_PORTAL_URL,
                    "Poki" to "https://poki.com",
                    "Bgames" to "https://www.bgames.com",
                    "Netflix" to "https://www.netflix.com",
                    "Instagram" to "https://www.instagram.com",
                    "YouTube" to "https://m.youtube.com",
                    "Google" to "https://www.google.com",
                    "GitHub" to "https://github.com",
                    "Wikipedia" to "https://en.m.wikipedia.org",
                    "MDN" to "https://developer.mozilla.org"
                ).forEach { (label, url) ->
                    Text(
                        text = label,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .clickable { navigateTo(url) }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        if (loadProgress in 1..99 && !rendererCrashed) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }

        // WebView Surface with GPU Acceleration + Crash Isolation
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF060912))
        ) {
            if (rendererCrashed) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0F1628),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Web Renderer Recovered Safely",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "The browser engine stopped unexpectedly. NVOC isolated it and switched to safe rendering mode.",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { recreateWebView(true, true) },
                                border = BorderStroke(1.dp, SingularityCyan.copy(alpha = 0.6f))
                            ) {
                                Text("Start Portal", color = SingularityCyan, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { recreateWebView(false, true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarGold,
                                    contentColor = ObsidianVoid
                                )
                            ) {
                                Text("Safe Reload", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                key(webViewInstanceKey) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                // Hardware acceleration eliminates lag on Poki, Bgames, YouTube, Netflix & Instagram
                                setLayerType(
                                    if (effectiveHardware) View.LAYER_TYPE_HARDWARE else View.LAYER_TYPE_SOFTWARE,
                                    null
                                )
                                isVerticalScrollBarEnabled = !turboActive
                                isHorizontalScrollBarEnabled = !turboActive
                                isScrollbarFadingEnabled = true
                                overScrollMode = View.OVER_SCROLL_NEVER
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
                                }

                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = !localHtmlFilePath.isNullOrBlank()
                                settings.allowContentAccess = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.cacheMode = WebSettings.LOAD_DEFAULT
                                settings.useWideViewPort = desktopMode || isGameMode
                                settings.loadWithOverviewMode = desktopMode || isGameMode
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                settings.setSupportMultipleWindows(false)
                                settings.javaScriptCanOpenWindowsAutomatically = !blockPopups
                                applyUserAgent(this, desktopMode)

                                runCatching {
                                    val cm = CookieManager.getInstance()
                                    cm.setAcceptCookie(true)
                                    cm.setAcceptThirdPartyCookies(this, allowThirdPartyCookies)
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val u = request?.url?.toString() ?: return false
                                        return if (u.startsWith("http://") || u.startsWith("https://") || u.startsWith("file://")) {
                                            addressText = u
                                            activeUrl = u
                                            false
                                        } else {
                                            true
                                        }
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        if (url != null && !url.startsWith("https://nvoc.local")) {
                                            addressText = url
                                            activeUrl = url
                                        }
                                        view?.title?.takeIf { it.isNotBlank() }?.let { currentTitle = it }
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        super.onReceivedError(view, request, error)
                                        if (request?.isForMainFrame == true) {
                                            errorMessage = error?.description?.toString() ?: "Unable to load page."
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        safeDestroyWebView(view)
                                        webViewRef = null
                                        useSoftwareLayer = true
                                        rendererCrashed = true
                                        return true
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        loadProgress = newProgress
                                    }

                                    override fun onPermissionRequest(request: PermissionRequest?) {
                                        // Allow protected media (DRM) for Netflix / streaming video playback inside WebView
                                        if (request == null) return
                                        val drmResources = request.resources.filter {
                                            it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
                                        }.toTypedArray()
                                        if (drmResources.isNotEmpty()) {
                                            request.grant(drmResources)
                                        } else {
                                            request.deny()
                                        }
                                    }

                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        if (view == null) return
                                        customFullscreenView = view
                                        customViewCallback = callback
                                    }

                                    override fun onHideCustomView() {
                                        customFullscreenView = null
                                        customViewCallback = null
                                    }
                                }

                                loadTargetInView(this, activeUrl)
                                webViewRef = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Fullscreen video overlay (for YouTube / Netflix / Poki fullscreen)
                customFullscreenView?.let { fsView ->
                    AndroidView(
                        factory = { fsView },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    )
                }

                errorMessage?.let { msg ->
                    Surface(
                        color = Color(0xEE111827),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Connection issue: $msg",
                            color = WarningAmber,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}
