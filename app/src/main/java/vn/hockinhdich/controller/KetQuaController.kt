// Màn hình kết quả: mở lượt gieo đã lưu, đổi dụng thần, ghi việc thật ra sao, ghi chú.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import vn.hockinhdich.model.DungThan
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.LuotGieo
import vn.hockinhdich.model.Muc

class KetQuaController(private val tinhKetQua: TinhKetQua, private val nhatKy: KhoNhatKy) {
    private var phienBan by mutableIntStateOf(0)
    private var dem: Pair<Int, KetQua>? = null

    /** Ghi chú đang gõ, chưa lưu; null là chưa sửa. */
    private var nhap by mutableStateOf<Pair<Long, String>?>(null)

    fun xem(id: Long): KetQua? {
        val v = phienBan
        dem?.let { (cu, kq) -> if (cu == v && kq.luot.id == id) return kq }
        return nhatKy.tim(id)?.let(tinhKetQua::tinh)?.also { dem = v to it }
    }

    fun chonDungThan(id: Long, d: DungThan) = sua(id) { it.copy(dungThan = d) }

    /** Bấm lại mức đang chọn thì bỏ chọn. */
    fun ghiThucTe(id: Long, m: Muc) = sua(id) { it.copy(thucTe = if (it.thucTe == m) null else m) }

    fun ghiChu(l: LuotGieo): String = nhap?.takeIf { it.first == l.id }?.second ?: l.ghiChu

    fun daSuaGhiChu(l: LuotGieo): Boolean = ghiChu(l) != l.ghiChu

    fun goGhiChu(id: Long, chu: String) {
        nhap = id to chu
    }

    fun luuGhiChu(id: Long) {
        val (cua, chu) = nhap ?: return
        if (cua == id) sua(id) { it.copy(ghiChu = chu.trim()) }
        nhap = null
    }

    private fun sua(id: Long, doi: (LuotGieo) -> LuotGieo) {
        nhatKy.tim(id)?.let { nhatKy.sua(doi(it)) }
        phienBan++
    }
}
