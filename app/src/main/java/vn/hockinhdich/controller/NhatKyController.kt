// Màn hình nhật ký: danh sách lượt gieo, xóa có hoàn tác.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.LuotGieo
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.TinhQue

class NhatKyController(private val kho: KhoNoiDung, private val nhatKy: KhoNhatKy) {
    var danhSach by mutableStateOf(nhatKy.tatCa)
        private set
    var vuaXoa by mutableStateOf<LuotGieo?>(null)
        private set

    fun taiLai() {
        danhSach = nhatKy.tatCa
    }

    fun ban(l: LuotGieo): QueTomTat = kho.theoHao(l.hao)

    fun bien(l: LuotGieo): QueTomTat? =
        if (l.dong.isEmpty()) null else kho.theoHao(TinhQue.doiHao(l.hao, l.dong))

    fun xoa(l: LuotGieo) {
        nhatKy.xoa(l.id)
        vuaXoa = l
        taiLai()
    }

    fun hoanTac() {
        vuaXoa?.let(nhatKy::khoiPhuc)
        vuaXoa = null
        taiLai()
    }

    fun boHoanTac() {
        vuaXoa = null
    }
}
