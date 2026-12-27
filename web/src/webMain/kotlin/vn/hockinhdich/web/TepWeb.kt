// Lưu và mở file sao lưu trên trình duyệt: tải xuống một file, hoặc mở hộp chọn file.
package vn.hockinhdich.web

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js
import vn.hockinhdich.controller.SaoLuuController
import vn.hockinhdich.view.TepNgoai

@OptIn(ExperimentalWasmJsInterop::class)
private fun taiXuong(ten: String, chu: String): Boolean =
    js("{ try { const a = document.createElement('a'); a.href = URL.createObjectURL(new Blob([chu], { type: 'application/json' })); a.download = ten; document.body.append(a); a.click(); a.remove(); setTimeout(() => URL.revokeObjectURL(a.href), 60000); return true } catch (e) { console.warn(e); return false } }")

/** File quá 20 MB thì không phải bản sao lưu, trả về null để khỏi đọc. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun chonFile(xong: (String?) -> Unit): Unit =
    js("{ const o = document.createElement('input'); o.type = 'file'; o.style.display = 'none'; o.addEventListener('change', () => { const f = o.files[0]; o.remove(); if (!f) return; if (f.size > 20000000) xong(null); else f.text().then(t => xong(t), () => xong(null)) }); document.body.append(o); o.click() }")

class TepWeb(private val c: SaoLuuController) : TepNgoai {
    override fun luu() = c.daLuu(taiXuong(c.tenFile, c.noiDung()))
    override fun mo() = chonFile(c::nhan)
}
