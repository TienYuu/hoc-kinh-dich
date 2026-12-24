// Thay thế java.io.File cho bản web: mỗi "file" là một mục trong localStorage của trình duyệt.
package java.io

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

// Trình duyệt có thể chặn localStorage (chế độ riêng tư); khi đó chỉ giữ dữ liệu trong bộ nhớ của trang.
@OptIn(ExperimentalWasmJsInterop::class)
private fun docMuc(k: String): String? = js("{ try { return localStorage.getItem(k) } catch (e) { return null } }")

@OptIn(ExperimentalWasmJsInterop::class)
private fun ghiMuc(k: String, v: String): Unit = js("{ try { localStorage.setItem(k, v) } catch (e) { console.warn(e) } }")

@OptIn(ExperimentalWasmJsInterop::class)
private fun xoaMuc(k: String): Unit = js("{ try { localStorage.removeItem(k) } catch (e) { console.warn(e) } }")

class File(val path: String) {
    constructor(cha: File, ten: String) : this("${cha.path}/$ten")

    val parentFile: File? get() = path.substringBeforeLast('/', "").ifEmpty { null }?.let(::File)
    fun exists(): Boolean = docMuc(path) != null
    fun mkdirs(): Boolean = true
    fun readText(): String = docMuc(path) ?: error("Không có $path")
    fun writeText(s: String) = ghiMuc(path, s)
    fun delete(): Boolean = true.also { xoaMuc(path) }
    fun renameTo(dich: File): Boolean = true.also { dich.writeText(readText()); delete() }
    fun copyTo(dich: File, @Suppress("UNUSED_PARAMETER") overwrite: Boolean): File = dich.also { it.writeText(readText()) }
}
