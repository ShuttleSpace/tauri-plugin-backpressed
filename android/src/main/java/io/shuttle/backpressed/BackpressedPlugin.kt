package io.shuttle.backpressed

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcherOwner
import app.tauri.annotation.Command
import app.tauri.annotation.InvokeArg
import app.tauri.annotation.TauriPlugin
import app.tauri.plugin.Invoke
import app.tauri.plugin.JSObject
import app.tauri.plugin.Plugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@InvokeArg
class ResolveBackpressedArgs {
  var requestId: String = ""
  var handled: Boolean = false
}

@TauriPlugin
class BackpressedPlugin(private val activity: Activity) : Plugin(activity) {
  private var backPressedCallback: OnBackPressedCallback? = null
  private var pluginWebView: android.webkit.WebView? = null
  private val pendingBackRequestIds = ConcurrentHashMap<String, Long>()
  private val mainHandler = Handler(Looper.getMainLooper())
  private val timeoutMs = 1200L

  override fun load(webView: android.webkit.WebView) {
    super.load(webView)
    pluginWebView = webView

    if (backPressedCallback != null) {
      return
    }

    backPressedCallback = object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() {
        val requestId = UUID.randomUUID().toString()
        pendingBackRequestIds[requestId] = System.currentTimeMillis()

        val payload = JSObject()
        payload.put("requestId", requestId)
        payload.put("source", "android_back_button")
        payload.put("canGoBack", webView.canGoBack())
        payload.put("url", webView.url ?: "")

        trigger("backpressed", payload)

        mainHandler.postDelayed({
          // JS 无响应时回退到系统默认行为
          if (pendingBackRequestIds.remove(requestId) != null) {
            performDefaultBack(webView)
          }
        }, timeoutMs)
      }
    }

    backDispatcherOwner()?.onBackPressedDispatcher?.addCallback(backPressedCallback!!)
  }

  @Command
  fun resolveBackpressed(invoke: Invoke) {
    val args = invoke.parseArgs(ResolveBackpressedArgs::class.java)

    if (pendingBackRequestIds.remove(args.requestId) == null) {
      invoke.resolve()
      return
    }

    mainHandler.post {
      val webView = pluginWebView
      if (args.handled) {
        invoke.resolve()
      } else {
        if (webView != null) {
          performDefaultBack(webView)
        }
        invoke.resolve()
      }
    }
  }

  private fun performDefaultBack(webView: android.webkit.WebView) {
    if (webView.canGoBack()) {
      webView.goBack()
      return
    }

    val dispatcher = backDispatcherOwner()?.onBackPressedDispatcher
    val callback = backPressedCallback
    if (dispatcher != null && callback != null) {
      callback.isEnabled = false
      dispatcher.onBackPressed()
      callback.isEnabled = true
    } else if (dispatcher != null) {
      dispatcher.onBackPressed()
    } else {
      activity.finish()
    }
  }

  private fun backDispatcherOwner(): OnBackPressedDispatcherOwner? {
    return activity as? OnBackPressedDispatcherOwner
  }
}
