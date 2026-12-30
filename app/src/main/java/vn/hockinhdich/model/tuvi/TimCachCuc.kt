// Dò các cách cục quanh cung Mệnh; điều kiện viết bằng lời ở noi-dung/nguon/tu-vi/cach-cuc.txt.
package vn.hockinhdich.model.tuvi

import vn.hockinhdich.model.Chi

object TimCachCuc {
    /** Mã các cách mà lá số có, theo thứ tự trong [DO]. */
    fun tim(l: LaSo): List<String> = DO.filter { (_, dung) -> dung(l) }.map { it.first }

    private fun LaSo.menhCo(vararg sao: String) = sao.all(menh::co)
    private fun LaSo.menhO(vararg c: Chi) = menh.chi in c

    /** Sao hội về Mệnh: ở Mệnh, hai cung tam hợp hoặc cung xung chiếu. */
    private fun LaSo.hoi(vararg sao: String) = tuChinh(menh).let { ds -> sao.all { s -> ds.any { it.co(s) } } }
    private fun LaSo.hoaHoi(h: Hoa) = tuChinh(menh).any { c -> c.sao.any { it.hoa == h } }
    private fun LaSo.o(sao: String, c: Chi) = cuaSao(sao).chi == c
    private fun LaSo.ham(sao: String) = cuaSao(sao).sao.first { it.ten == sao }.sang == DoSang.HAM

    private val DO: List<Pair<String, (LaSo) -> Boolean>> = listOf(
        "VO_CHINH_DIEU" to { l -> l.menh.chinhTinh.isEmpty() },
        "TU_PHU_DONG_CUNG" to { l -> l.menhCo("Tử Vi", "Thiên Phủ") },
        "QUAN_THAN" to { l -> l.menhCo("Tử Vi") && l.hoi("Tả Phù", "Hữu Bật") },
        "TU_PHU_TRIEU_VIEN" to { l -> l.menhO(Chi.DAN, Chi.THAN) && l.hoi("Tử Vi", "Thiên Phủ") && !l.menhCo("Tử Vi") },
        "PHU_TUONG" to { l -> l.tamHop(l.menh).let { ds -> ds.any { it.co("Thiên Phủ") } && ds.any { it.co("Thiên Tướng") } } },
        "CO_NGUYET" to { l -> l.hoi("Thiên Cơ", "Thái Âm", "Thiên Đồng", "Thiên Lương") },
        "TU_PHU_VU_TUONG" to { l -> l.hoi("Tử Vi", "Thiên Phủ", "Vũ Khúc", "Thiên Tướng") },
        "SAT_PHA_THAM" to { l -> listOf("Thất Sát", "Phá Quân", "Tham Lang").any { l.menhCo(it) } },
        "NHAT_CHIEU" to { l -> l.menhO(Chi.MAO) && l.menhCo("Thái Dương") },
        "NGUYET_LANG" to { l -> l.menhO(Chi.HOI) && l.menhCo("Thái Âm") },
        "KIM_XAN" to { l -> l.menhO(Chi.NGO) && l.menhCo("Thái Dương") },
        "TINH_MINH" to { l -> l.menhO(Chi.SUU) && l.o("Thái Dương", Chi.TI) && l.o("Thái Âm", Chi.DAU) },
        "MINH_CHAU" to { l -> l.menhO(Chi.MUI) && l.o("Thái Dương", Chi.MAO) && l.o("Thái Âm", Chi.HOI) },
        "CU_NHAT" to { l -> l.menhCo("Cự Môn", "Thái Dương") },
        "CU_CO" to { l -> l.menhO(Chi.MAO) && l.menhCo("Cự Môn", "Thiên Cơ") },
        "THACH_TRUNG" to { l -> l.menhO(Chi.TY, Chi.NGO) && l.menhCo("Cự Môn") && listOf(Hoa.LOC, Hoa.QUYEN, Hoa.KHOA).any { l.hoaHoi(it) } },
        "TRIEU_DAU" to { l -> l.menhO(Chi.DAN, Chi.THAN, Chi.TY, Chi.NGO) && l.menhCo("Thất Sát") },
        "ANH_TINH" to { l -> l.menhO(Chi.TY, Chi.NGO) && l.menhCo("Phá Quân") },
        "HUNG_TU" to { l -> l.menhO(Chi.THAN, Chi.MUI) && l.menhCo("Liêm Trinh") },
        "HOA_THAM" to { l -> l.menhCo("Tham Lang") && (l.tamHop(l.menh) + l.menh).any { it.co("Hỏa Tinh") || it.co("Linh Tinh") } },
        "THAM_VU" to { l ->
            l.menhO(Chi.THIN, Chi.TUAT, Chi.SUU, Chi.MUI) && listOf(l.menh, l.xungChieu(l.menh)).let { ds -> ds.any { it.co("Tham Lang") } && ds.any { it.co("Vũ Khúc") } }
        },
        "CO_LUONG" to { l -> l.menhO(Chi.THIN, Chi.TUAT) && l.menhCo("Thiên Cơ", "Thiên Lương") },
        "TAM_KY" to { l -> l.hoaHoi(Hoa.LOC) && l.hoaHoi(Hoa.QUYEN) && l.hoaHoi(Hoa.KHOA) },
        "LOC_MA" to { l -> l.hoi("Thiên Mã") && (l.hoi("Lộc Tồn") || l.hoaHoi(Hoa.LOC)) && !maBiChan(l) },
        "TOA_QUY" to { l ->
            val khac = listOf(l.than, l.xungChieu(l.menh)).filter { it != l.menh }
            listOf("Thiên Khôi" to "Thiên Việt", "Thiên Việt" to "Thiên Khôi").any { (a, b) -> l.menhCo(a) && khac.any { it.co(b) } }
        },
        "MA_KHONG" to { l -> l.hoi("Thiên Mã") && maBiChan(l) },
        "PHAN_BOI" to { l -> l.hoi("Thái Dương", "Thái Âm") && l.ham("Thái Dương") && l.ham("Thái Âm") },
    )

    private fun maBiChan(l: LaSo) = l.cuaSao("Thiên Mã").let { it.tuan || it.triet }
}
