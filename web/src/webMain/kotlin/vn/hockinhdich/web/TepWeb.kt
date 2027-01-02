// Lưu và mở file sao lưu trên trình duyệt: tải xuống một file, hoặc mở hộp chọn file. Phần JavaScript nằm ở cai-dat.js.
package vn.hockinhdich.web

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js
import vn.hockinhdich.controller.SaoLuuController
import vn.hockinhdich.view.TepNgoai

@OptIn(ExperimentalWasmJsInterop::class)
private fun taiXuong(ten: String, chu: String): Boolean =
    js("window.kinhDichTaiXuong(ten, chu)")

/** File quá 20 MB thì không phải bản sao lưu, trả về null để khỏi đọc. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun chonFile(xong: (String?) -> Unit): Unit =
    js("window.kinhDichChonFile(xong)")

class TepWeb(private val c: SaoLuuController) : TepNgoai {
    override fun luu() = c.daLuu(taiXuong(c.tenFile, c.noiDung()))
    override fun mo() = chonFile(c::nhan)
}
