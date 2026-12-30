// Luận lá số: chấm từng cung theo sao tại cung và sao chiếu về, rồi ghép thành lời kèm lý do; tổng luận và luận vận năm.
package vn.hockinhdich.model.tuvi

/** Thang ba mức do app đặt để dễ đọc, không có trong sách cổ. */
enum class MucCung(val ten: String) { THUAN("Thuận"), VUA("Vừa"), GANG("Cần gắng") }

/** [diem] dương là đỡ, âm là cản, 0 là chỉ để biết. */
data class LyDo(val diem: Int, val chu: String)

/** Lời đọc của một chính tinh ở cung; [muon] là sao mượn từ cung đối diện khi cung trống. */
data class LoiSao(val sao: SaoAn, val nghia: NghiaChinhTinh, val muon: Boolean, val taiCung: String, val doSang: String?)

data class LuanCung(
    val cung: Cung, val nghia: NghiaCung, val muc: MucCung, val diem: Int, val tomTat: String, val loiSao: List<LoiSao>, val lyDo: List<LyDo>, val khuyen: String,
)

/** Một đoạn của phần tổng luận. */
data class DoanLuan(val tieuDe: String, val cau: List<String>)

data class LuanVan(val han: NamHan, val daiVan: LuanCung?, val nam: List<String>, val muc: MucCung, val khuyen: String)

class LuanTuVi(private val kho: KhoTuVi) {
    fun cung(l: LaSo, c: Cung): LuanCung {
        val nghia = kho.cung(c.chucNang)
        val trong = c.chinhTinh.isEmpty()
        val doi = l.xungChieu(c)
        val lyDo = lyDo(l, c)
        val tho = lyDo.sumOf { it.diem }
        // Tuần, Triệt làm giảm cả tốt lẫn xấu.
        val diem = if (c.tuan || c.triet) tho / 2 else tho
        val muc = muc(diem)
        val loi = (if (trong) doi else c).chinhTinh.map { s ->
            val n = kho.chinhTinh.getValue(s.ten)
            LoiSao(s, n, trong, n.cung.getValue(c.chucNang.ten), s.sang?.takeIf { it != DoSang.BINH }?.let { if (it.sang) n.sang else n.ham })
        }
        val tinh = loi.map { it.nghia.gon }
        val tomTat = buildString {
            append(if (trong) "Cung này không có chính tinh, nên mượn ${loi.ten()} ở ${doi.chucNang.ten} chiếu sang. " else "")
            append("Trong chuyện ${nghia.chuVe}, nổi lên ${tinh.joinToString("; cùng với ")}. ")
            append(
                when (muc) {
                    MucCung.THUAN -> "Sức đỡ nhiều hơn sức cản."
                    MucCung.VUA -> "Sức đỡ và sức cản gần ngang nhau."
                    MucCung.GANG -> "Sức cản nhiều hơn sức đỡ, nên phải gắng hơn."
                }
            )
        }
        return LuanCung(c, nghia, muc, diem, tomTat, loi, lyDo, nghia.khuyen[muc.ordinal])
    }

    private fun List<LoiSao>.ten() = joinToString(" và ") { it.sao.ten }

    /** Sao tại cung tính trọn, sao ở ba cung chiếu về tính phần nhỏ hơn. */
    private fun lyDo(l: LaSo, c: Cung): List<LyDo> = buildList {
        val goc = c.chinhTinh.ifEmpty { l.xungChieu(c).chinhTinh }
        val muon = c.chinhTinh.isEmpty()
        for (s in goc) {
            val d = when (s.sang) { DoSang.MIEU -> 4; DoSang.VUONG -> 3; DoSang.DAC -> 2; DoSang.HAM -> -3; else -> 0 }
            add(LyDo(if (muon) d / 2 else d, "${s.ten} ${s.sang?.ten.orEmpty()}${if (muon) ", sao mượn nên chỉ tính một nửa" else ""}"))
        }
        for (s in c.sao) {
            s.hoa?.let { add(LyDo(DIEM_HOA.getValue(it), "${s.ten} ${it.ten}: ${kho.nen("HOA_${it.name}")}")) }
            val n = kho.phuTinh[s.ten] ?: continue
            if (s.ten in CAT) add(LyDo(2, "${s.ten} tại cung. ${n.nghia}"))
            if (s.ten in SAT) add(if (s.sang == DoSang.DAC) LyDo(0, "${s.ten} đắc địa, bớt dữ. ${n.nghia}") else LyDo(-2, "${s.ten} tại cung. ${n.nghia}"))
        }
        val chieu = l.tuChinh(c).drop(1)
        for (x in chieu) {
            val cat = x.sao.filter { it.ten in CAT }.map { it.ten } + x.sao.filter { it.hoa != null && it.hoa != Hoa.KY }.map { "${it.ten} ${it.hoa!!.ten}" }
            val sat = x.sao.filter { it.ten in SAT && it.sang != DoSang.DAC }.map { it.ten } + x.sao.filter { it.hoa == Hoa.KY }.map { "${it.ten} Hóa Kỵ" }
            if (cat.isNotEmpty()) add(LyDo(cat.size, "${x.chucNang.ten} chiếu về có ${cat.joinToString(", ")}"))
            if (sat.isNotEmpty()) add(LyDo(-sat.size, "${x.chucNang.ten} chiếu về có ${sat.joinToString(", ")}"))
        }
        val che = listOfNotNull("Tuần".takeIf { c.tuan }, "Triệt".takeIf { c.triet })
        if (che.isNotEmpty()) add(LyDo(0, "Có ${che.joinToString(" và ")} che: tốt xấu đều giảm một nửa, việc dễ chậm hoặc ngắt quãng"))
    }

    fun tatCa(l: LaSo): List<LuanCung> = ChucNang.entries.map { cung(l, l.theo(it)) }

    fun tongLuan(l: LaSo): List<DoanLuan> {
        val ds = tatCa(l)
        val menh = ds.first()
        val gon = menh.loiSao.map { it.nghia.gon }
        val manh = ds.filter { it.muc == MucCung.THUAN }.sortedByDescending { it.diem }.take(3)
        val yeu = ds.filter { it.muc == MucCung.GANG }.sortedBy { it.diem }.take(3)
        val cach = TimCachCuc.tim(l).map(kho.cachCuc::getValue)
        return listOf(
            DoanLuan("Con người", listOf(menh.tomTat) + menh.loiSao.map { "**${it.sao.ten}:** ${it.taiCung}" } + listOf(kho.nen("THAN_${l.than.chucNang.name}"))),
            DoanLuan("Nét nền", listOf(
                kho.nen(if ((l.menh.chi.ordinal % 2 == 0) == l.goc.duong) "THUAN_LY" else "NGHICH_LY"),
                "Bản mệnh ${l.banMenh}, ${l.cuc.ten}. " + kho.nen(menhCuc(l)),
            )),
            DoanLuan("Thế sao quanh Mệnh", cach.map { "**${it.ten}.** ${it.dieuKien} ${it.nghia}" }.ifEmpty { listOf("Không rơi vào cách nào có tên mà app dò. Chuyện này bình thường, cứ đọc từng sao.") }),
            DoanLuan("Bốn dấu Hóa", Hoa.entries.map { h ->
                val c = l.cung.first { x -> x.sao.any { it.hoa == h } }
                "**${h.ten}** gắn vào ${c.sao.first { it.hoa == h }.ten}, ở ${c.chucNang.ten}: ${kho.nen("HOA_${h.name}")}, trong chuyện ${kho.cung(c.chucNang).chuVe}."
            }),
            DoanLuan("Chỗ thuận và chỗ cần gắng", listOf(
                if (manh.isEmpty()) "Không cung nào nổi hẳn lên, lá số khá đều." else "**Thuận nhất:** ${manh.joinToString(", ") { it.nghia.ten }}. " + manh.first().khuyen,
                if (yeu.isEmpty()) "Không cung nào bị cản nặng." else "**Cần gắng nhất:** ${yeu.joinToString(", ") { it.nghia.ten }}. " + yeu.first().khuyen,
            )),
            DoanLuan("Gói lại", listOf(
                "Người mang ${gon.first()}. " +
                    (manh.firstOrNull { it != menh }?.let { "Nên dựa vào chỗ thuận là chuyện ${it.nghia.chuVe}. " } ?: "") +
                    (yeu.firstOrNull { it != menh }?.let { "Nên để ý sớm chuyện ${it.nghia.chuVe}." } ?: ""),
            )),
        )
    }

    private fun menhCuc(l: LaSo) = when (l.cuc.hanh) {
        l.hanhMenh -> "CUNG_HANH"
        l.hanhMenh.me -> "CUC_SINH_MENH"
        l.hanhMenh.sinh -> "MENH_SINH_CUC"
        l.hanhMenh.khac -> "MENH_KHAC_CUC"
        else -> "CUC_KHAC_MENH"
    }

    fun van(l: LaSo, nam: Int): LuanVan {
        val h = VanHan.xem(l, nam)
        val dai = h.daiVan?.let { cung(l, it) }
        val tieu = cung(l, h.tieuHan)
        val nien = cung(l, h.luuNien)
        val cau = buildList {
            add("**Tiểu hạn ở ${tieu.nghia.ten}, ${muc(tieu)}:** năm này hay dính tới chuyện ${tieu.nghia.chuVe}.")
            add("**Cung của năm ${h.canChi} là ${nien.nghia.ten}, ${muc(nien)}:** thêm chuyện ${nien.nghia.chuVe}.")
            // Sao lưu chỉ đáng nói khi rơi vào cung đang chủ sự hoặc cung Mệnh.
            for (c in listOfNotNull(h.tieuHan, h.luuNien, h.daiVan, l.menh).distinct()) {
                val sao = h.saoLuu[c].orEmpty().filter { it != "Lưu Thái Tuế" }
                if (sao.isNotEmpty()) add("${sao.joinToString(", ")} vào ${c.chucNang.ten}: " + sao.map { NGHIA_LUU.getValue(it) }.distinct().joinToString(", ") + ".")
            }
        }
        val luu = listOf(h.tieuHan, h.luuNien).distinct().sumOf { c -> h.saoLuu[c].orEmpty().sumOf { DIEM_LUU[it] ?: 0 } }
        // Đại vận là nền nên tính gấp đôi.
        val tong = if (dai == null) (tieu.diem + nien.diem) / 2 else (2 * dai.diem + tieu.diem + nien.diem) / 4
        val muc = mucNam(tong + luu)
        val khuyen = when (muc) {
            MucCung.THUAN -> "Năm có đà. Việc đã chuẩn bị thì nên làm, và để dành một phần cho năm sau."
            MucCung.VUA -> "Năm có được có mất. Chọn một, hai việc chính rồi làm tới nơi."
            MucCung.GANG -> "Năm nên giữ sức. Hoãn việc liều, giữ quỹ dự phòng, việc nhỏ làm cho chắc."
        }
        return LuanVan(h, dai, cau, muc, khuyen)
    }

    private fun muc(x: LuanCung) = x.muc.ten.lowercase()

    companion object {
        /** Hai mốc chọn để ba mức ra gần đều nhau khi lập lá số ngẫu nhiên (xem LuanTuViTest). */
        fun muc(diem: Int): MucCung = if (diem >= 5) MucCung.THUAN else if (diem >= 2) MucCung.VUA else MucCung.GANG

        /** Điểm năm là trung bình nhiều cung nên dao động hẹp hơn, hai mốc cũng gần nhau hơn. */
        fun mucNam(diem: Int): MucCung = if (diem >= 4) MucCung.THUAN else if (diem >= 1) MucCung.VUA else MucCung.GANG

        val CAT = setOf("Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc", "Thiên Khôi", "Thiên Việt", "Lộc Tồn")
        val SAT = setOf("Kình Dương", "Đà La", "Hỏa Tinh", "Linh Tinh", "Địa Không", "Địa Kiếp")
        private val DIEM_HOA = mapOf(Hoa.LOC to 3, Hoa.QUYEN to 2, Hoa.KHOA to 2, Hoa.KY to -3)
        private val DIEM_LUU = mapOf("Lưu Lộc Tồn" to 2, "Lưu Thiên Mã" to 1, "Lưu Kình Dương" to -1, "Lưu Đà La" to -1, "Lưu Tang Môn" to -1, "Lưu Bạch Hổ" to -1)
        private val NGHIA_LUU = mapOf(
            "Lưu Lộc Tồn" to "có thêm lộc", "Lưu Thiên Mã" to "hay đi lại, đổi chỗ", "Lưu Kình Dương" to "dễ va chạm", "Lưu Đà La" to "việc dễ dây dưa",
            "Lưu Tang Môn" to "dễ có chuyện buồn lòng", "Lưu Bạch Hổ" to "dễ căng thẳng", "Lưu Thiên Khốc" to "hay lo nghĩ", "Lưu Thiên Hư" to "hay lo nghĩ",
        )
    }
}
