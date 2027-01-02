// Mười bốn thần sát hay dùng, mỗi thần cho biết rơi vào trụ nào. Quy tắc tra ghi bằng lời ở noi-dung/nguon/bat-tu/than-sat.txt.
package vn.hockinhdich.model.battu

import vn.hockinhdich.model.Can
import vn.hockinhdich.model.Chi

object ThanSat {
    private fun chi(s: String) = s.split(" ").map { x -> x.split(",").map(Chi::theoTen).toSet() }

    // Theo thứ tự can ngày từ Giáp tới Quý
    private val THIEN_AT = chi("Sửu,Mùi Tý,Thân Hợi,Dậu Hợi,Dậu Sửu,Mùi Tý,Thân Sửu,Mùi Dần,Ngọ Mão,Tỵ Mão,Tỵ")
    private val VAN_XUONG = chi("Tỵ Ngọ Thân Dậu Thân Dậu Hợi Tý Dần Mão")
    private val LOC = chi("Dần Mão Tỵ Ngọ Tỵ Ngọ Thân Dậu Hợi Tý")
    private val NHAN = mapOf(Can.GIAP to Chi.MAO, Can.BINH to Chi.NGO, Can.MAU to Chi.NGO, Can.CANH to Chi.DAU, Can.NHAM to Chi.TY)

    /** Theo chi tháng từ Tý tới Hợi; bốn tháng giữa mùa dùng chi, còn lại dùng can. */
    private val THIEN_DUC = "Tỵ Canh Đinh Thân Nhâm Tân Hợi Giáp Quý Dần Bính Ất".split(" ")
    private val NGUYET_DUC = listOf(Can.NHAM, Can.CANH, Can.BINH, Can.GIAP)
    private val KHOI_CUONG = setOf("Canh Thìn", "Canh Tuất", "Nhâm Thìn", "Mậu Tuất")

    /** Tên thần sát và các trụ có thần sát ấy, theo thứ tự cố định; bỏ thần sát không gặp. */
    fun tim(tru: List<Tru>): Map<String, List<ViTri>> {
        val nam = tru[0].chi
        val ngay = tru[2]
        val can = ngay.can.ordinal
        val thang = tru[1].chi.ordinal
        val kq = LinkedHashMap<String, List<ViTri>>()
        fun dat(ten: String, dk: (Tru) -> Boolean) { tru.filter(dk).map { it.viTri }.let { if (it.isNotEmpty()) kq[ten] = it } }

        /** Tra từ chi năm và chi ngày; [buoc] tính từ chi giữa của nhóm tam hợp. Trụ làm gốc không tự tính cho mình, trừ chi giữa và chi cuối. */
        fun theoNhom(ten: String, buoc: Int) = dat(ten) { t ->
            listOf(nam, ngay.chi).any { g -> t.chi.ordinal == (TimQuanHe.giuaTamHop(g).ordinal + buoc).mod(12) }
        }
        dat("Thiên Ất") { it.chi in THIEN_AT[can] }
        dat("Văn Xương") { it.chi in VAN_XUONG[can] }
        dat("Thiên Đức") { it.can.ten == THIEN_DUC[thang] || it.chi.ten == THIEN_DUC[thang] }
        dat("Nguyệt Đức") { it.can == NGUYET_DUC[thang % 4] }
        dat("Lộc Thần") { it.chi in LOC[can] }
        theoNhom("Tướng Tinh", 0)
        dat("Dương Nhẫn") { it.chi == NHAN[ngay.can] }
        theoNhom("Dịch Mã", 2)
        theoNhom("Đào Hoa", 9)
        theoNhom("Hoa Cái", 4)
        dat("Khôi Cương") { it.viTri == ViTri.NGAY && it.canChi.toString() in KHOI_CUONG }
        theoNhom("Kiếp Sát", 5)
        // Cô Thần đứng ngay sau ba chi cùng mùa với năm sinh, Quả Tú đứng ngay trước.
        val mua = ((nam.ordinal + 10) % 12) / 3
        dat("Cô Thần") { it.chi.ordinal == (mua * 3 + 5) % 12 }
        dat("Quả Tú") { it.chi.ordinal == (mua * 3 + 1) % 12 }
        return kq
    }
}
