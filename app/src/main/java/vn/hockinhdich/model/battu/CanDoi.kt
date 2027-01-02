// Cân sức lá số: tỉ lệ năm hành, nhật chủ vượng hay nhược, cách cục theo tháng, dụng thần phù ức và điều hậu.
package vn.hockinhdich.model.battu

import kotlin.math.roundToInt
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.Hanh

enum class SucNhatChu(val ten: String) { LECH_VUONG("Vượng lệch hẳn"), VUONG("Vượng"), TRUNG_HOA("Gần cân bằng"), NHUOC("Nhược"), LECH_NHUOC("Nhược lệch hẳn") }

/** [dung] là hành cần nhất, [hy] là hành giúp thêm, [ky] là hành đang gây lệch nhiều nhất. */
data class DungThanBatTu(val dung: Hanh, val hy: Hanh, val ky: Hanh, val lyDo: String, val dieuHau: Hanh?)

class CanDoi(b: BatTu) {
    /** Phần trăm của từng hành, tính cả can ngày. */
    val phanHanh: Map<Hanh, Int>

    /** Phần trăm của từng nhóm thập thần, không tính can ngày. */
    val phanNhom: Map<NhomThan, Double>
    val dacLenh: Boolean
    val re: List<ViTri>
    val dacThe: Int
    val suc: SucNhatChu
    val cach: String
    val dungThan: DungThanBatTu

    /** Phần trăm đỡ nhật chủ, gồm Tỷ Kiếp và Ấn. */
    val phanDo: Double

    init {
        val h = b.nhatChu.hanh
        val khac = HashMap<Hanh, Double>()
        for (t in b.tru) {
            if (t.viTri != ViTri.NGAY) khac.cong(t.can.hanh, CAN)
            for (g in t.tang) khac.cong(g.can.hanh, CHI.getValue(t.viTri) * g.phan / 100)
        }
        val tong = khac.values.sum()
        phanNhom = NhomThan.entries.associateWith { (khac[it.hanh(h)] ?: 0.0) * 100 / tong }
        phanHanh = Hanh.entries.associateWith { (((khac[it] ?: 0.0) + if (it == h) CAN else 0.0) * 100 / (tong + CAN)).roundToInt() }
        phanDo = phan(NhomThan.TY) + phan(NhomThan.AN)
        dacLenh = nhom(b.truThang.tang.first()) in DO
        re = b.tru.filter { t -> t.tang.any { it.can.hanh == h } }.map { it.viTri }
        dacThe = b.tru.count { it.than?.nhom in DO }
        suc = when {
            phanDo >= 88 -> SucNhatChu.LECH_VUONG
            phanDo >= MOC_VUONG -> SucNhatChu.VUONG
            phanDo > MOC_NHUOC -> SucNhatChu.TRUNG_HOA
            phanDo > 8 -> SucNhatChu.NHUOC
            else -> SucNhatChu.LECH_NHUOC
        }
        cach = cach(b)
        dungThan = dungThan(h, b.truThang.chi)
    }

    private fun HashMap<Hanh, Double>.cong(h: Hanh, x: Double) { this[h] = (this[h] ?: 0.0) + x }
    private fun phan(n: NhomThan) = phanNhom.getValue(n)
    private fun nhom(t: TangCan) = t.than.nhom

    /** Bản khí của tháng lộ ra thì lấy bản khí, không thì lấy tàng can nào lộ ra, không nữa thì vẫn lấy bản khí. */
    private fun cach(b: BatTu): String {
        val tang = b.truThang.tang
        if (b.truThang.truongSinh == "Lâm Quan") return "Kiến Lộc cách"
        if (b.nhatChu.duong && b.truThang.truongSinh == "Đế Vượng") return "Dương Nhẫn cách"
        if (tang.first().than.nhom == NhomThan.TY) return theoTangLo(b, tang.drop(1)) ?: "Nguyệt Kiếp cách"
        return theoTangLo(b, tang) ?: "${tang.first().than.ten} cách"
    }

    private fun theoTangLo(b: BatTu, tang: List<TangCan>): String? {
        val lo = b.tru.filter { it.viTri != ViTri.NGAY }.map { it.can }
        return tang.firstOrNull { it.can in lo && it.than.nhom != NhomThan.TY }?.let { "${it.than.ten} cách" }
    }

    private fun dungThan(h: Hanh, thang: Chi): DungThanBatTu {
        fun dt(d: NhomThan, y: NhomThan, k: NhomThan, ly: String) = DungThanBatTu(
            d.hanh(h), y.hanh(h), k.hanh(h), ly,
            when (thang) { Chi.HOI, Chi.TY, Chi.SUU -> Hanh.HOA; Chi.TI, Chi.NGO, Chi.MUI -> Hanh.THUY; else -> null },
        )
        val can = listOf(NhomThan.THUC, NhomThan.TAI, NhomThan.QUAN).maxBy(::phan)
        return when {
            phanDo >= GIUA && phan(NhomThan.AN) > phan(NhomThan.TY) -> dt(NhomThan.TAI, NhomThan.THUC, NhomThan.AN, "DUNG_TAI_AN")
            phanDo >= GIUA && phan(NhomThan.QUAN) >= 10 -> dt(NhomThan.QUAN, NhomThan.TAI, NhomThan.TY, "DUNG_QUAN_TY")
            phanDo >= GIUA -> dt(NhomThan.THUC, NhomThan.TAI, NhomThan.TY, "DUNG_THUC_TY")
            can == NhomThan.QUAN -> dt(NhomThan.AN, NhomThan.TY, can, "DUNG_AN_QUAN")
            can == NhomThan.THUC -> dt(NhomThan.AN, NhomThan.TY, can, "DUNG_AN_THUC")
            else -> dt(NhomThan.TY, NhomThan.AN, can, "DUNG_TY_TAI")
        }
    }

    /** Hành này giúp hay cản lá số, từ +2 tới −2. */
    fun diem(x: Hanh): Int = when (x) {
        dungThan.dung -> 2
        dungThan.hy -> 1
        dungThan.ky -> -2
        else -> if (x == dungThan.dieuHau) 0 else -1
    }

    companion object {
        /** Trọng số do app chọn: mỗi can 10, chi tháng gấp ba vì nắm mùa sinh. Sách cổ chỉ nói nặng nhẹ, không cho số. */
        private const val CAN = 10.0
        private val CHI = mapOf(ViTri.NAM to 10.0, ViTri.THANG to 30.0, ViTri.NGAY to 14.0, ViTri.GIO to 12.0)
        private val DO = setOf(NhomThan.TY, NhomThan.AN)
        const val MOC_VUONG = 50
        const val MOC_NHUOC = 36
        private const val GIUA = 43
    }
}
