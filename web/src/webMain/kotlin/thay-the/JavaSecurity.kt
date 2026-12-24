// Thay thế SecureRandom cho bản web, dùng bộ sinh ngẫu nhiên an toàn của trình duyệt.
package java.security

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

@OptIn(ExperimentalWasmJsInterop::class)
private fun byteNgauNhien(): Int = js("crypto.getRandomValues(new Uint8Array(1))[0]")

class SecureRandom {
    fun nextBoolean(): Boolean = byteNgauNhien() and 1 == 1
}
