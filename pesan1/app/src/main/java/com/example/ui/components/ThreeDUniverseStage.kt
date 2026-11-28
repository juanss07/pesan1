package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.io.IOException

enum class ThreeDScenePreset(val jsKey: String, val title: String) {
    GRAMOPHONE("gramophone", "Vinyl"),
    ORRERY("orrery", "Rose Vase"),
    LOCKET("locket", "Flower Bud"),
    ORBITS("orbits", "Twin Blooms"),
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeDUniverseStage(
    preset: ThreeDScenePreset,
    vinylSpinning: Boolean,
    surpriseRevealed: Boolean,
    orbitAligned: Boolean,
    exploreMode: Boolean,
    resetCameraTick: Int,
    modifier: Modifier = Modifier,
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(pageLoaded, preset) {
        if (pageLoaded) {
            webViewRef?.evaluateJavascript("window.Universe3D && window.Universe3D.setScene('${preset.jsKey}');", null)
        }
    }

    LaunchedEffect(pageLoaded, vinylSpinning, surpriseRevealed, orbitAligned, exploreMode) {
        if (pageLoaded) {
            webViewRef?.evaluateJavascript(
                "window.Universe3D && window.Universe3D.setFlags($vinylSpinning, $surpriseRevealed, $orbitAligned, $exploreMode);",
                null,
            )
        }
    }

    LaunchedEffect(pageLoaded, resetCameraTick) {
        if (pageLoaded && resetCameraTick > 0) {
            webViewRef?.evaluateJavascript("window.Universe3D && window.Universe3D.resetCamera();", null)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(AndroidColor.parseColor("#140B16"))
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest,
                    ): WebResourceResponse? {
                        val url = request.url
                        if (url.host == "appassets.androidplatform.net") {
                            val assetPath = url.path?.removePrefix("/assets/") ?: return null
                            val mime = when {
                                assetPath.endsWith(".html") -> "text/html"
                                assetPath.endsWith(".js") || assetPath.endsWith(".mjs") -> "application/javascript"
                                assetPath.endsWith(".css") -> "text/css"
                                else -> "application/octet-stream"
                            }
                            return try {
                                WebResourceResponse(
                                    mime,
                                    "UTF-8",
                                    context.assets.open(assetPath),
                                )
                            } catch (_: IOException) {
                                null
                            }
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        pageLoaded = true
                    }
                }

                loadUrl("https://appassets.androidplatform.net/assets/three/universe3d.html")
                webViewRef = this
            }
        },
        update = { view ->
            webViewRef = view
        },
    )
}
