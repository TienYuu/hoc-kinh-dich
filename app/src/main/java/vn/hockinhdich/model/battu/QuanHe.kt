// Quan hệ giữa các trụ: can hợp, can xung, lục hợp, tam hợp, tam hội, lục xung, hình, hại.
package vn.hockinhdich.model.battu

import vn.hockinhdich.model.Can
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.Hanh

enum class LoaiQuanHe { CAN_HOP, CAN_XUNG, LUC_HOP, TAM_HOP, BAN_HOP, TAM_HOI, LUC_XUNG, HINH, TU_HINH, LUC_HAI }

/** [hanh] là hành mà hợp hoặc hội hướng về, null với xung, hình, hại. */
data class QuanHe(val loai: LoaiQuanHe, val chu: List<String>, val viTri: List<ViTri>, val hanh: Hanh?)

object TimQuanHe {
    private val LUC_HOP = mapOf(
        Chi.TY to Hanh.THO, Chi.SUU to Hanh.THO, Chi.DAN to Hanh.MOC, Chi.HOI to Hanh.MOC, Chi.MAO to Hanh.HOA, Chi.TUAT to Hanh.HOA,
        Chi.THIN to Hanh.KIM, Chi.DAU to Hanh.KIM, Chi.TI to Hanh.THUY, Chi.THAN to Hanh.THUY, Chi.NGO to Hanh.THO, Chi.MUI to Hanh.THO,
    )
    private val HINH_BA = listOf(setOf(Chi.DAN, Chi.TI, Chi.THAN), setOf(Chi.SUU, Chi.TUAT, Chi.MUI))
    private val TU_HINH = setOf(Chi.THIN, Chi.NGO, Chi.DAU, Chi.HOI)

    /** Hành của tam hợp chứa [c]: là hành của chi giữa Tý, Ngọ, Mão, Dậu. */
    fun giuaTamHop(c: Chi): Chi = listOf(Chi.TY, Chi.DAU, Chi.NGO, Chi.MAO)[c.ordinal % 4]
    private fun hanhMua(c: Chi): Int = ((c.ordinal + 10) % 12) / 3

    fun haiCan(a: Can, b: Can): LoaiQuanHe? = when (kotlin.math.abs(a.ordinal - b.ordinal)) {
        5 -> LoaiQuanHe.CAN_HOP
        6 -> LoaiQuanHe.CAN_XUNG
        else -> null
    }

    /** Can hợp: Giáp Kỷ hướng về Thổ, rồi lần lượt Kim, Thủy, Mộc, Hỏa. */
    private fun hanhCanHop(a: Can): Hanh = Hanh.entries[(a.ordinal % 5 + 2) % 5]

    /** Các quan hệ của riêng hai chi; hai chi có thể vừa hợp vừa hình. */
    fun haiChi(a: Chi, b: Chi): List<LoaiQuanHe> = buildList {
        if (a == b) { if (a in TU_HINH) add(LoaiQuanHe.TU_HINH); return@buildList }
        if (a.hop == b) add(LoaiQuanHe.LUC_HOP)
        if (a.xung == b) add(LoaiQuanHe.LUC_XUNG)
        if ((a.ordinal + b.ordinal) % 12 == 7) add(LoaiQuanHe.LUC_HAI)
        val cap = setOf(a, b)
        if (cap == setOf(Chi.TY, Chi.MAO) || a.xung != b && HINH_BA.any { it.containsAll(cap) }) add(LoaiQuanHe.HINH)
        if (a.ordinal % 4 == b.ordinal % 4 && giuaTamHop(a) in cap) add(LoaiQuanHe.BAN_HOP)
    }

    /** Cùng một cặp chữ gặp nhau ở nhiều trụ thì gộp làm một. */
    fun tim(tru: List<Tru>): List<QuanHe> = timHet(tru).groupBy { it.loai to it.chu.toSet() }.values.map { ds ->
        ds.first().copy(viTri = ds.flatMap { it.viTri }.distinct().sorted())
    }

    private fun timHet(tru: List<Tru>): List<QuanHe> = buildList {
        val cap = tru.indices.flatMap { i -> (i + 1 until tru.size).map { tru[i] to tru[it] } }
        for ((a, b) in cap) haiCan(a.can, b.can)?.let { l ->
            add(QuanHe(l, listOf(a.can.ten, b.can.ten), listOf(a.viTri, b.viTri), if (l == LoaiQuanHe.CAN_HOP) hanhCanHop(a.can) else null))
        }
        // Đủ ba chi thì chỉ nêu cả khối, không nêu lại từng cặp.
        fun khoi(l: LoaiQuanHe, nhom: Set<Chi>, h: Hanh?): Set<Chi> {
            if (!tru.map { it.chi }.containsAll(nhom)) return emptySet()
            add(QuanHe(l, nhom.map { it.ten }, tru.filter { it.chi in nhom }.map { it.viTri }, h))
            return nhom
        }
        val hop = (0..3).map { d -> khoi(LoaiQuanHe.TAM_HOP, Chi.entries.filter { it.ordinal % 4 == d }.toSet(), giuaTamHop(Chi.entries[d]).hanh) }
        for (m in 0..3) khoi(LoaiQuanHe.TAM_HOI, Chi.entries.filter { hanhMua(it) == m }.toSet(), listOf(Hanh.MOC, Hanh.HOA, Hanh.KIM, Hanh.THUY)[m])
        val hinh = HINH_BA.map { khoi(LoaiQuanHe.HINH, it, null) }
        for ((a, b) in cap) for (l in haiChi(a.chi, b.chi)) {
            if (l == LoaiQuanHe.BAN_HOP && hop.any { a.chi in it } || l == LoaiQuanHe.HINH && hinh.any { a.chi in it && b.chi in it }) continue
            val h = when (l) { LoaiQuanHe.LUC_HOP -> LUC_HOP[a.chi]; LoaiQuanHe.BAN_HOP -> giuaTamHop(a.chi).hanh; else -> null }
            add(QuanHe(l, listOf(a.chi.ten, b.chi.ten), listOf(a.viTri, b.viTri), h))
        }
    }
}
