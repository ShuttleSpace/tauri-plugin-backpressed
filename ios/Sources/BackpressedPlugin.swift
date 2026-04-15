import Foundation
import Tauri
import WebKit

class BackpressedPlugin: Plugin, WKNavigationDelegate {
  private var pending: [String: (WKNavigationActionPolicy) -> Void] = [:]
  private let timeoutSeconds: TimeInterval = 1.2

  override func load(webview: WKWebView) {
    super.load(webview: webview)

    webview.navigationDelegate = self
  }

  @objc public func resolveBackpressed(_ invoke: Invoke) {
    guard let requestId = invoke.getString("requestId") else {
      invoke.reject("requestId is required")
      return
    }

    let handled = invoke.getBool("handled") ?? false
    guard let decisionHandler = pending.removeValue(forKey: requestId) else {
      invoke.resolve()
      return
    }

    if handled {
      // JS 已处理，取消系统默认导航
      decisionHandler(.cancel)
    } else {
      // JS 不处理，走系统默认导航
      decisionHandler(.allow)
    }

    invoke.resolve()
  }

  func webView(
    _ webView: WKWebView,
    decidePolicyFor navigationAction: WKNavigationAction,
    decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
  ) {
    if navigationAction.navigationType != .backForward {
      decisionHandler(.allow)
      return
    }

    let requestId = UUID().uuidString
    pending[requestId] = decisionHandler

    trigger("backpressed", data: [
      "requestId": requestId,
      "source": "ios_back_forward",
      "url": navigationAction.request.url?.absoluteString ?? "",
      "canGoBack": webView.canGoBack,
    ])

    DispatchQueue.main.asyncAfter(deadline: .now() + timeoutSeconds) { [weak self] in
      guard let self else { return }
      if let fallbackHandler = self.pending.removeValue(forKey: requestId) {
        fallbackHandler(.allow)
      }
    }
  }
}

@_cdecl("init_plugin_backpressed")
func initPluginBackpressed(name: SRString, webview: WKWebView?) {
  guard let webview else { return }
  Tauri.registerPlugin(webview: webview, name: name.toString(), plugin: BackpressedPlugin())
}
