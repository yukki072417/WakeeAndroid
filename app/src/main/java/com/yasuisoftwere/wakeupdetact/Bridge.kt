import android.webkit.JavascriptInterface

class Bridge(
    private val onMessage: (String) -> Unit,
    private val onVibrate: () -> Unit
) {
    @JavascriptInterface
    fun postMessage(msg: String) {
        onMessage(msg)
    }

    @JavascriptInterface
    fun vibrate() {
        onVibrate()
    }
}
