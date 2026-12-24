// Thay thế Normalizer cho bản web, dùng String.normalize của trình duyệt.
package java.text

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

@OptIn(ExperimentalWasmJsInterop::class)
private fun tachDau(s: String): String = js("s.normalize('NFD')")

object Normalizer {
    enum class Form { NFD }

    fun normalize(s: String, @Suppress("UNUSED_PARAMETER") f: Form): String = tachDau(s)
}
