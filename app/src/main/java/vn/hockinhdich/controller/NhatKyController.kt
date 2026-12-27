// Màn hình nhật ký: danh sách lượt gieo, lọc lượt cần xem lại, so lời luận với việc thật, xóa có hoàn tác.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import vn.hockinhdich.model.DoiChieu
import vn.hockinhdich.model.DungThan
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.LuotGieo
import vn.hockinhdich.model.Muc
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.TinhQue
import vn.hockinhdich.model.Viec

class NhatKyController(
    private val kho: KhoNoiDung, private val nhatKy: KhoNhatKy, private val tinhKetQua: TinhKetQua,
    private val homNay: () -> LocalDate = LocalDate::now,
) {
    private var tatCa by mutableStateOf(nhatKy.tatCa)
    var chiCanXemLai by mutableStateOf(false)
    var vuaXoa by mutableStateOf<LuotGieo?>(null)
        private set

    val soLuot: Int get() = tatCa.size
    val danhSach: List<LuotGieo> get() = if (chiCanXemLai) tatCa.filter(::canXemLai) else tatCa
    val soCanXemLai: Int get() = tatCa.count(::canXemLai)

    /** Đã qua một tuần mà chưa ghi việc thật ra sao. Hỏi tình thế hiện tại thì không có gì để chờ. */
    fun canXemLai(l: LuotGieo): Boolean =
        l.thucTe == null && l.viec != Viec.HIEN_TAI && l.luc.toLocalDate().plusDays(CHO_NGAY) <= homNay()

    private val daCham = HashMap<Pair<Long, DungThan>, Muc>()

    fun doiChieu(l: LuotGieo): DoiChieu? =
        l.thucTe?.let { daCham.getOrPut(l.id to l.dungThan) { tinhKetQua.tinh(l).luan.muc }.doiChieu(it) }

    /** Số lượt theo từng mức so sánh, chỉ tính lượt đã ghi việc thật. */
    val thongKe: Map<DoiChieu, Int> get() = tatCa.mapNotNull(::doiChieu).groupingBy { it }.eachCount()

    fun taiLai() {
        tatCa = nhatKy.tatCa
        if (soCanXemLai == 0) chiCanXemLai = false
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

    companion object {
        const val CHO_NGAY = 7L
    }
}
