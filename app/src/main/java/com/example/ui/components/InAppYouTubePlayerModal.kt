package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.VideoTrailer

private val SAFE_YOUTUBE_KEY_REGEX = Regex("^[A-Za-z0-9_-]{6,20}$")

private sealed interface PlayerLoadState {
    data object Loading : PlayerLoadState
    data object Ready : PlayerLoadState
    data class Error(val code: Int, val message: String) : PlayerLoadState
}

private fun Context.findHostActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun buildYouTubePlayerHtml(videoId: String, origin: String): String {
    val safeId = videoId.takeIf { SAFE_YOUTUBE_KEY_REGEX.matches(it) } ?: ""
    return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <meta name="referrer" content="strict-origin-when-cross-origin" />
          <style>
            html, body {
              margin: 0;
              padding: 0;
              width: 100%;
              height: 100%;
              background: #020617;
              overflow: hidden;
            }
            #player {
              position: fixed;
              inset: 0;
              width: 100%;
              height: 100%;
              border: 0;
            }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var tag = document.createElement('script');
            tag.src = 'https://www.youtube.com/iframe_api';
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

            var ytPlayer = null;
            var didReportReady = false;

            function onYouTubeIframeAPIReady() {
              try {
                ytPlayer = new YT.Player('player', {
                  height: '100%',
                  width: '100%',
                  videoId: '$safeId',
                  host: 'https://www.youtube-nocookie.com',
                  playerVars: {
                    autoplay: 1,
                    playsinline: 1,
                    rel: 0,
                    modestbranding: 1,
                    controls: 1,
                    fs: 1,
                    iv_load_policy: 3,
                    origin: '$origin'
                  },
                  events: {
                    onReady: function(event) {
                      if (!didReportReady) {
                        didReportReady = true;
                        if (window.CineNexusPlayerBridge) window.CineNexusPlayerBridge.onReady();
                      }
                      try { event.target.playVideo(); } catch (e) {}
                    },
                    onError: function(event) {
                      var code = (event && typeof event.data === 'number') ? event.data : -1;
                      if (window.CineNexusPlayerBridge) window.CineNexusPlayerBridge.onError(code);
                    }
                  }
                });
              } catch (e) {
                if (window.CineNexusPlayerBridge) window.CineNexusPlayerBridge.onError(-2);
              }
            }

            setTimeout(function() {
              if (!didReportReady && window.CineNexusPlayerBridge) {
                window.CineNexusPlayerBridge.onTimeout();
              }
            }, 9000);
          </script>
        </body>
        </html>
    """.trimIndent()
}

private fun errorMessageForCode(code: Int): String = when (code) {
    101, 150 -> "The video owner disabled playback inside other apps. You can retry or choose to open it on YouTube."
    100 -> "This video was removed or marked private on YouTube."
    153 -> "YouTube player configuration could not be verified on this device. Retry or open on YouTube."
    2 -> "This trailer link appears invalid."
    5 -> "This video cannot be played in the embedded player right now."
    else -> "Unable to start playback inside the app right now. Check your connection or retry."
}

private fun isAllowedEmbedUrl(uri: Uri?): Boolean {
    if (uri == null) return false
    val scheme = uri.scheme?.lowercase() ?: return false
    if (scheme == "about" || scheme == "data" || scheme == "blob") return true
    if (scheme != "https") return false
    val host = uri.host?.lowercase() ?: return false
    val path = uri.path?.lowercase() ?: ""
    val isYouTubeHost = host == "www.youtube.com" ||
        host == "youtube.com" ||
        host == "m.youtube.com" ||
        host == "www.youtube-nocookie.com" ||
        host == "youtube-nocookie.com"
    if (isYouTubeHost) {
        return path.startsWith("/embed/") ||
            path.startsWith("/iframe_api") ||
            path.startsWith("/s/player/") ||
            path.startsWith("/youtubei/")
    }
    return host == "s.ytimg.com" ||
        host == "i.ytimg.com" ||
        host.endsWith(".googlevideo.com") ||
        host.endsWith(".gstatic.com") ||
        host == "com.aistudio.cinenexus.kxvqmr"
}

/**
 * Cinema-dark in-app YouTube trailer modal backed by the official YouTube IFrame Player API:
 * - Blocks automatic redirects to the external YouTube app via strict URL allowlisting.
 * - Supports fullscreen landscape playback with automatic system-bar hiding and clean restoration.
 * - Detects restricted/blocked embeds (codes 101, 150, 153) with Retry and an explicit optional
 *   "Open in YouTube" fallback button.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppYouTubePlayerModal(
    trailers: List<VideoTrailer>,
    initialTrailer: VideoTrailer,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var activeTrailer by remember(initialTrailer.key) { mutableStateOf(initialTrailer) }
    var loadState by remember(activeTrailer.key) { mutableStateOf<PlayerLoadState>(PlayerLoadState.Loading) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var isFullscreen by remember { mutableStateOf(false) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val previousOrientation = remember(activity) {
        activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    fun applyFullscreenSystemUi(fullscreen: Boolean) {
        val window = activity?.window ?: return
        val controller = WindowCompat.getInsetsController(window, view)
        if (fullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            activity.requestedOrientation = previousOrientation
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun exitFullscreen() {
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        customFullscreenView = null
        isFullscreen = false
        applyFullscreenSystemUi(false)
    }

    fun toggleManualFullscreen() {
        if (isFullscreen) {
            exitFullscreen()
        } else {
            isFullscreen = true
            applyFullscreenSystemUi(true)
        }
    }

    fun dismissAndCleanup() {
        if (isFullscreen) {
            exitFullscreen()
        }
        webViewRef?.let { wv ->
            runCatching {
                wv.stopLoading()
                wv.loadUrl("about:blank")
                wv.onPause()
                wv.destroy()
            }
        }
        webViewRef = null
        onDismiss()
    }

    LaunchedEffect(activeTrailer.key, reloadNonce) {
        loadState = if (SAFE_YOUTUBE_KEY_REGEX.matches(activeTrailer.key)) {
            PlayerLoadState.Loading
        } else {
            PlayerLoadState.Error(2, errorMessageForCode(2))
        }
    }

    // Pause audio immediately when app goes to background & restore orientation on disposal
    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching { webViewRef?.onPause() }
                Lifecycle.Event.ON_RESUME -> runCatching { webViewRef?.onResume() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching {
                activity?.requestedOrientation = previousOrientation
                activity?.window?.let { win ->
                    WindowCompat.getInsetsController(win, view).show(WindowInsetsCompat.Type.systemBars())
                }
            }
            webViewRef?.let { wv ->
                runCatching {
                    wv.stopLoading()
                    wv.loadUrl("about:blank")
                    wv.onPause()
                    wv.destroy()
                }
            }
            webViewRef = null
        }
    }

    val embedOrigin = remember(context) { "https://${context.packageName}" }
    val playerHtml = remember(activeTrailer.key, embedOrigin) {
        buildYouTubePlayerHtml(activeTrailer.key, embedOrigin)
    }

    Dialog(
        onDismissRequest = {
            if (isFullscreen) exitFullscreen() else dismissAndCleanup()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler {
            if (isFullscreen) exitFullscreen() else dismissAndCleanup()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF020617).copy(alpha = if (isFullscreen) 1f else 0.90f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isFullscreen
                ) { dismissAndCleanup() }
                .testTag("inapp_youtube_modal_backdrop"),
            contentAlignment = Alignment.Center
        ) {
            if (customFullscreenView != null) {
                // Native WebChromeClient fullscreen video surface
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            setBackgroundColor(AndroidColor.BLACK)
                        }
                    },
                    update = { container ->
                        val fsView = customFullscreenView ?: return@AndroidView
                        if (fsView.parent !== container) {
                            (fsView.parent as? ViewGroup)?.removeView(fsView)
                            container.removeAllViews()
                            container.addView(
                                fsView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Surface(
                    modifier = Modifier
                        .then(
                            if (isFullscreen) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier
                                    .safeDrawingPadding()
                                    .padding(horizontal = 14.dp, vertical = 20.dp)
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp)
                            }
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* absorb clicks inside modal */ }
                        .testTag("inapp_youtube_modal_card"),
                    shape = RoundedCornerShape(if (isFullscreen) 0.dp else 24.dp),
                    color = Color(0xFF0B1120),
                    border = if (isFullscreen) {
                        null
                    } else {
                        BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.20f),
                                    Color(0xFFE11D48).copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            )
                        )
                    }
                ) {
                    Column(modifier = if (isFullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
                        // Modal Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = if (isFullscreen) 8.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFE11D48).copy(alpha = 0.20f)
                                    ) {
                                        Text(
                                            text = activeTrailer.type.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color(0xFFFB7185),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "Playing in CineNexus",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = activeTrailer.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = { toggleManualFullscreen() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("inapp_youtube_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen landscape",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(
                                onClick = { dismissAndCleanup() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("inapp_youtube_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close trailer player",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // 16:9 Stage (or full viewport in manual landscape fullscreen)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isFullscreen) Modifier.weight(1f)
                                    else Modifier.aspectRatio(16f / 9f)
                                )
                                .background(Color(0xFF020617)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (loadState !is PlayerLoadState.Error) {
                                AndroidView(
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            setBackgroundColor(AndroidColor.BLACK)
                                            settings.apply {
                                                javaScriptEnabled = true
                                                domStorageEnabled = true
                                                mediaPlaybackRequiresUserGesture = false
                                                loadWithOverviewMode = true
                                                useWideViewPort = true
                                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                                setSupportMultipleWindows(false)
                                            }
                                            addJavascriptInterface(
                                                object {
                                                    @JavascriptInterface
                                                    fun onReady() {
                                                        mainHandler.post {
                                                            loadState = PlayerLoadState.Ready
                                                        }
                                                    }

                                                    @JavascriptInterface
                                                    fun onError(code: Int) {
                                                        mainHandler.post {
                                                            loadState = PlayerLoadState.Error(code, errorMessageForCode(code))
                                                        }
                                                    }

                                                    @JavascriptInterface
                                                    fun onTimeout() {
                                                        mainHandler.post {
                                                            if (loadState is PlayerLoadState.Loading) {
                                                                loadState = PlayerLoadState.Ready
                                                            }
                                                        }
                                                    }
                                                },
                                                "CineNexusPlayerBridge"
                                            )
                                            webViewClient = object : WebViewClient() {
                                                override fun shouldOverrideUrlLoading(
                                                    view: WebView?,
                                                    request: WebResourceRequest?
                                                ): Boolean {
                                                    val uri = request?.url
                                                    // Strictly keep navigation inside the embedded player; never auto-redirect to YouTube app
                                                    return !isAllowedEmbedUrl(uri)
                                                }
                                            }
                                            webChromeClient = object : WebChromeClient() {
                                                override fun onShowCustomView(
                                                    view: View?,
                                                    callback: CustomViewCallback?
                                                ) {
                                                    if (view == null) return
                                                    customFullscreenView = view
                                                    customViewCallback = callback
                                                    isFullscreen = true
                                                    applyFullscreenSystemUi(true)
                                                }

                                                override fun onHideCustomView() {
                                                    exitFullscreen()
                                                }
                                            }
                                            tag = "${activeTrailer.key}_$reloadNonce"
                                            loadDataWithBaseURL(
                                                embedOrigin,
                                                playerHtml,
                                                "text/html",
                                                "UTF-8",
                                                null
                                            )
                                            webViewRef = this
                                        }
                                    },
                                    update = { wv ->
                                        val desiredTag = "${activeTrailer.key}_$reloadNonce"
                                        if (wv.tag != desiredTag) {
                                            wv.tag = desiredTag
                                            wv.loadDataWithBaseURL(
                                                embedOrigin,
                                                playerHtml,
                                                "text/html",
                                                "UTF-8",
                                                null
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = loadState is PlayerLoadState.Loading,
                                enter = fadeIn(tween(150)),
                                exit = fadeOut(tween(220))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF020617).copy(alpha = 0.72f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color(0xFFE11D48),
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Text(
                                            text = "Loading trailer…",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                            }

                            val err = loadState as? PlayerLoadState.Error
                            if (err != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF0F172A))
                                        .padding(horizontal = 24.dp, vertical = 16.dp)
                                        .testTag("inapp_youtube_error_card"),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = Color(0xFFFB7185),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Playback restricted in embedded player",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = err.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1),
                                        textAlign = TextAlign.Center,
                                        maxLines = 3
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = { reloadNonce++ },
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                            modifier = Modifier.testTag("inapp_youtube_retry_button")
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text("Retry")
                                        }
                                        Button(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeTrailer.youtubeUrl)))
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFE11D48),
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("inapp_youtube_fallback_button")
                                        ) {
                                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text("Open in YouTube")
                                        }
                                    }
                                }
                            }
                        }

                        // Multi-Clip Switcher Strip (hidden during fullscreen)
                        if (!isFullscreen && trailers.size > 1) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(trailers, key = { it.key }) { trailer ->
                                    val selected = trailer.key == activeTrailer.key
                                    Surface(
                                        onClick = {
                                            if (trailer.key != activeTrailer.key) {
                                                activeTrailer = trailer
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) Color(0xFFE11D48).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) Color(0xFFFB7185) else Color.White.copy(alpha = 0.12f)
                                        ),
                                        modifier = Modifier
                                            .widthIn(max = 210.dp)
                                            .semantics { contentDescription = "Play ${trailer.name}" }
                                            .testTag("inapp_youtube_clip_${trailer.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (selected) Color(0xFFE11D48) else Color.White.copy(alpha = 0.14f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                                Text(
                                                    text = trailer.type.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    color = if (selected) Color(0xFFFB7185) else Color(0xFF94A3B8)
                                                )
                                                Text(
                                                    text = trailer.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (!isFullscreen) {
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}
