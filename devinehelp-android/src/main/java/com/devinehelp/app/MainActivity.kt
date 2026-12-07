package com.devinehelp.app

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {

  companion object {
    private const val PREFS_NAME = "devinehelp_prefs"
    private const val KEY_CUSTOM_URL = "custom_pc_url"
    private const val USB_LOCAL_URL = "http://localhost:3000"
    private const val DEFAULT_LAN_URL = "http://192.168.0.31:3000"
    private const val OFFLINE_HOST = "devinehelp.local"
    private const val OFFLINE_URL = "https://devinehelp.local/"
  }

  private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
  private lateinit var webView: WebView
  private lateinit var offlineBanner: LinearLayout
  private lateinit var bannerText: TextView
  private var filePathCallback: ValueCallback<Array<Uri>>? = null

  private val fileChooserLauncher =
    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val callback = filePathCallback
      filePathCallback = null
      if (callback == null) return@registerForActivityResult

      val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
      callback.onReceiveValue(uris)
    }

  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    WindowCompat.setDecorFitsSystemWindows(window, true)
    window.statusBarColor = Color.parseColor("#020617")
    window.navigationBarColor = Color.parseColor("#020617")
    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
    insetsController.isAppearanceLightStatusBars = false
    insetsController.isAppearanceLightNavigationBars = false

    val root = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setBackgroundColor(Color.parseColor("#020617"))
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    }

    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
      val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
      view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
      insets
    }

    offlineBanner = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      setBackgroundColor(Color.parseColor("#0F172A"))
      setPadding(24, 14, 24, 14)
      visibility = View.GONE
    }

    bannerText = TextView(this).apply {
      text = "Offline mode (PC bridge not detected)"
      setTextColor(Color.parseColor("#94A3B8"))
      textSize = 12f
      layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val reconnectBtn = Button(this).apply {
      text = "Retry PC"
      textSize = 11f
      isAllCaps = false
      setOnClickListener { connectBestEndpoint() }
    }

    val pcUrlBtn = Button(this).apply {
      text = "PC IP"
      textSize = 11f
      isAllCaps = false
      setOnClickListener { promptCustomPcUrl() }
    }

    offlineBanner.addView(bannerText)
    offlineBanner.addView(reconnectBtn)
    offlineBanner.addView(pcUrlBtn)
    root.addView(offlineBanner)

    webView = WebView(this).apply {
      setBackgroundColor(Color.parseColor("#020617"))
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        0,
        1f
      )
      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        allowFileAccess = true
        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        cacheMode = WebSettings.LOAD_DEFAULT
        useWideViewPort = true
        loadWithOverviewMode = true
      }

      webChromeClient = object : WebChromeClient() {
        override fun onShowFileChooser(
          webView: WebView?,
          filePathCallback: ValueCallback<Array<Uri>>?,
          fileChooserParams: FileChooserParams?
        ): Boolean {
          this@MainActivity.filePathCallback?.onReceiveValue(null)
          this@MainActivity.filePathCallback = filePathCallback
          val intent = try {
            fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
              addCategory(Intent.CATEGORY_OPENABLE)
              type = "*/*"
            }
          } catch (_: Exception) {
            Intent(Intent.ACTION_GET_CONTENT).apply {
              addCategory(Intent.CATEGORY_OPENABLE)
              type = "*/*"
            }
          }
          fileChooserLauncher.launch(intent)
          return true
        }
      }

      webViewClient = object : WebViewClient() {
        override fun shouldInterceptRequest(
          view: WebView?,
          request: WebResourceRequest?
        ): WebResourceResponse? {
          val uri = request?.url ?: return null
          if (uri.host != OFFLINE_HOST) return null
          return serveBundledAsset(uri.path ?: "/")
        }

        override fun shouldOverrideUrlLoading(
          view: WebView?,
          request: WebResourceRequest?
        ): Boolean {
          val uri = request?.url ?: return false
          val host = uri.host ?: ""
          val isLocal = host == "localhost" || host == "127.0.0.1" || host == OFFLINE_HOST ||
            host.startsWith("192.168.") || host.startsWith("10.")
          if (!isLocal && (uri.scheme == "http" || uri.scheme == "https")) {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
            return true
          }
          return false
        }
      }
    }

    root.addView(webView)
    setContentView(root)

    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() {
        if (webView.canGoBack()) {
          webView.goBack()
        } else {
          finish()
        }
      }
    })

    connectBestEndpoint()
  }

  private fun connectBestEndpoint() {
    uiScope.launch {
      val usbReachable = withContext(Dispatchers.IO) { probeHealth(USB_LOCAL_URL) }
      if (usbReachable) {
        offlineBanner.visibility = View.GONE
        webView.loadUrl(USB_LOCAL_URL)
        return@launch
      }

      val customUrl = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_CUSTOM_URL, DEFAULT_LAN_URL)
        ?.trim()
        ?.trimEnd('/')

      if (!customUrl.isNullOrEmpty()) {
        val lanReachable = withContext(Dispatchers.IO) { probeHealth(customUrl) }
        if (lanReachable) {
          offlineBanner.visibility = View.GONE
          webView.loadUrl(customUrl)
          return@launch
        }
      }

      bannerText.text = "Offline bundled mode · Tap Retry PC when USB bridge is active"
      offlineBanner.visibility = View.VISIBLE
      webView.loadUrl(OFFLINE_URL)
    }
  }

  private fun probeHealth(baseUrl: String): Boolean {
    return try {
      val conn = (URL("$baseUrl/api/health").openConnection() as HttpURLConnection).apply {
        connectTimeout = 1200
        readTimeout = 1200
        requestMethod = "GET"
      }
      val code = conn.responseCode
      conn.disconnect()
      code in 200..299
    } catch (_: Exception) {
      false
    }
  }

  private fun serveBundledAsset(rawPath: String): WebResourceResponse {
    val cleanPath = rawPath.trimStart('/').ifEmpty { "index.html" }
    val assetPath = "www/$cleanPath"
    return try {
      val stream = assets.open(assetPath)
      WebResourceResponse(guessMimeType(cleanPath), "utf-8", stream)
    } catch (_: Exception) {
      try {
        val fallback = assets.open("www/index.html")
        WebResourceResponse("text/html", "utf-8", fallback)
      } catch (_: Exception) {
        WebResourceResponse(
          "text/plain",
          "utf-8",
          ByteArrayInputStream("Devinehelp assets missing".toByteArray())
        )
      }
    }
  }

  private fun guessMimeType(path: String): String = when {
    path.endsWith(".html") -> "text/html"
    path.endsWith(".js") || path.endsWith(".mjs") -> "application/javascript"
    path.endsWith(".css") -> "text/css"
    path.endsWith(".json") -> "application/json"
    path.endsWith(".svg") -> "image/svg+xml"
    path.endsWith(".png") -> "image/png"
    path.endsWith(".ico") -> "image/x-icon"
    else -> "application/octet-stream"
  }

  private fun promptCustomPcUrl() {
    val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = prefs.getString(KEY_CUSTOM_URL, "http://192.168.0.31:3000") ?: "http://192.168.0.31:3000"
    val input = EditText(this).apply {
      setText(current)
      hint = "http://192.168.0.31:3000"
    }
    AlertDialog.Builder(this)
      .setTitle("Devinehelp PC Server URL")
      .setView(input)
      .setPositiveButton("Connect") { _, _ ->
        val entered = input.text.toString().trim().trimEnd('/')
        if (entered.startsWith("http://") || entered.startsWith("https://")) {
          prefs.edit().putString(KEY_CUSTOM_URL, entered).apply()
          connectBestEndpoint()
        }
      }
      .setNegativeButton("Cancel", null)
      .show()
  }

  override fun onDestroy() {
    uiScope.cancel()
    webView.destroy()
    super.onDestroy()
  }
}
