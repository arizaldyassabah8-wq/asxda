package com.example

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
  private var gameView: WebView? = null

  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    WindowCompat.setDecorFitsSystemWindows(window, false)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    window.decorView.setBackgroundColor(BACKGROUND_COLOR)
    hideSystemBars()

    val webView = WebView(this).apply {
      overScrollMode = View.OVER_SCROLL_NEVER
      isVerticalScrollBarEnabled = false
      isHorizontalScrollBarEnabled = false
      setBackgroundColor(BACKGROUND_COLOR)
      setLayerType(View.LAYER_TYPE_HARDWARE, null)

      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        mediaPlaybackRequiresUserGesture = false
        setSupportZoom(false)
        builtInZoomControls = false
        displayZoomControls = false
        loadWithOverviewMode = true
        useWideViewPort = true
        allowFileAccess = true
        allowContentAccess = false
        cacheMode = WebSettings.LOAD_DEFAULT
      }

      webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
          view: WebView?,
          request: WebResourceRequest?
        ): Boolean {
          val url = request?.url?.toString() ?: return true
          return !url.startsWith("file:///android_asset/")
        }
      }
      webChromeClient = WebChromeClient()
      loadUrl(GAME_ASSET_URL)
    }

    gameView = webView
    setContentView(webView)

    onBackPressedDispatcher.addCallback(
      this,
      object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
          val wv = gameView
          if (wv == null) {
            finish()
            return
          }
          wv.evaluateJavascript(
            "(function(){ if (typeof window.isGameActive === 'function' && window.isGameActive()) { window.togglePause(); return 'paused'; } return 'exit'; })()"
          ) { result ->
            if (result != "\"paused\"") {
              isEnabled = false
              onBackPressedDispatcher.onBackPressed()
              isEnabled = true
            }
          }
        }
      }
    )
  }

  private fun hideSystemBars() {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.systemBars())
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) hideSystemBars()
  }

  override fun onResume() {
    super.onResume()
    gameView?.onResume()
    gameView?.resumeTimers()
    hideSystemBars()
  }

  override fun onPause() {
    gameView?.onPause()
    gameView?.pauseTimers()
    super.onPause()
  }

  override fun onDestroy() {
    gameView?.apply {
      stopLoading()
      loadUrl("about:blank")
      removeAllViews()
      destroy()
    }
    gameView = null
    super.onDestroy()
  }

  companion object {
    private const val GAME_ASSET_URL = "file:///android_asset/index.html"
    private val BACKGROUND_COLOR = Color.parseColor("#08100D")
  }
}
