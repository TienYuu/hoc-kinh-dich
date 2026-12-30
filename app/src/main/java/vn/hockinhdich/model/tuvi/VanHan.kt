// Vận hạn của lá số: đại vận mười năm, tiểu hạn, cung lưu niên và chín sao lưu của năm đang xem.
package vn.hockinhdich.model.tuvi

import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi

/** [daiVan] null khi chưa tới tuổi vào đại vận đầu. */
data class NamHan(
    val nam: Int, val canChi: CanChi, val tuoi: Int, val daiVan: Cung?, val tieuHan: Cung, val luuNien: Cung, val saoLuu: Map<Cung, List<String>>,
)

object VanHan {
    private val LUU = listOf("Thái Tuế", "Tang Môn", "Bạch Hổ", "Thiên Khốc", "Thiên Hư", "Lộc Tồn", "Kình Dương", "Đà La", "Thiên Mã")

    fun canChiNam(nam: Int) = CanChi(Can.entries[(nam + 6).mod(10)], Chi.entries[(nam + 8).mod(12)])

    /** [nam] là năm âm lịch. Tuổi tính theo tuổi âm, sinh ra là một tuổi. */
    fun xem(l: LaSo, nam: Int): NamHan {
        val tuoi = nam - l.ngayAm.nam + 1
        val cc = canChiNam(nam)
        // Cung khởi tiểu hạn theo nhóm tam hợp của năm sinh; nam luôn thuận, nữ luôn nghịch.
        val khoi = listOf(10, 7, 4, 1)[l.goc.namSinh.chi.ordinal % 4]
        val tieu = (khoi + (tuoi - 1) * if (l.goc.nam) 1 else -1).mod(12)
        val vt = AnSao.viTri(l.goc.copy(namSinh = cc))
        return NamHan(
            nam, cc, tuoi, l.cung.find { tuoi in it.daiVan..it.daiVan + 9 }, l.cung[tieu], l.cung[cc.chi.ordinal],
            LUU.groupBy({ l.cung[vt.getValue(it)] }) { "Lưu $it" },
        )
    }
}
