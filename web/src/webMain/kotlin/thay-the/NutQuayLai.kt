// Thay thế BackHandler cho bản web: nút Quay lại của trình duyệt đi theo điều hướng trong app.
package androidx.activity.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

// index.html gọi window.kinhDichQuayLai khi có sự kiện popstate.
@OptIn(ExperimentalWasmJsInterop::class)
private fun dat(xuLy: () -> Unit): Unit = js("window.kinhDichQuayLai = xuLy")

@OptIn(ExperimentalWasmJsInterop::class)
private fun bo(): Unit = js("{ window.kinhDichQuayLai = null }")

@Composable
fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
    val moiNhat by rememberUpdatedState(onBack)
    DisposableEffect(enabled) {
        if (enabled) dat { moiNhat() } else bo()
        onDispose { bo() }
    }
}
