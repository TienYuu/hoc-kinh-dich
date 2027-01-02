// Màn hình tra cứu 64 quẻ: tìm không dấu theo tên, số, chữ Hán hoặc câu nhớ.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.Normalizer
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.LoiLam
import vn.hockinhdich.model.QueDayDu
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.Tranh

class TraCuuController(private val kho: KhoNoiDung) {
    var tuKhoa by mutableStateOf("")

    /** true là xem dạng thẻ bài, false là danh sách. */
    var xemThe by mutableStateOf(false)
    private val chiMuc by lazy {
        kho.mucLuc.map { it to boDau("${it.tenDayDu} ${it.ten} ${it.chuHan} ${it.cauNho}") }
    }

    val ketQua: List<QueTomTat>
        get() {
            val k = boDau(tuKhoa.trim())
            if (k.isEmpty()) return kho.mucLuc
            k.toIntOrNull()?.let { so -> return kho.mucLuc.filter { it.so == so } }
            return chiMuc.filter { k in it.second }.map { it.first }
        }

    fun que(so: Int): QueDayDu = kho.que(so)
    fun dichLam(so: Int): List<LoiLam> = kho.dichLam(so)
    fun tranh(so: Int): Tranh? = kho.tranh(so)
    fun tomTat(so: Int): QueTomTat = kho.tomTat(so)

    private fun boDau(s: String): String =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").replace('đ', 'd')
}
