// Luận lá số Bát Tự: tổng luận, đọc từng trụ, đại vận và từng năm, lời nào cũng kèm lý do.
package vn.hockinhdich.model.battu

import kotlin.math.roundToInt
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.Hanh
import vn.hockinhdich.model.tuvi.DoanLuan
import vn.hockinhdich.model.tuvi.LyDo
import vn.hockinhdich.model.tuvi.MucCung

data class LuanVanBatTu(val canChi: CanChi, val than: ThapThan, val muc: MucCung, val lyDo: List<LyDo>, val khuyen: String)

class LuanBatTu(private val kho: KhoBatTu) {
    fun tongLuan(b: BatTu): List<DoanLuan> {
        val c = CanDoi(b)
        val cach = kho.cach(c.cach)
        return listOf(
            DoanLuan("Con người", nguoi(b)),
            DoanLuan("Sức của nhật chủ: ${c.suc.ten.lowercase()}", suc(b, c)),
            DoanLuan("Dụng thần", dung(c)),
            DoanLuan("Cách cục", listOf("**${cach.ten}.** ${cach.nghia}", "**Việc hợp:** ${cach.viec}.")),
            DoanLuan("Mười thần trong lá số", muoiThan(b, c)),
            DoanLuan("Tiền bạc", listOf(tien(c))),
            DoanLuan("Tình cảm", tinh(b)),
            DoanLuan("Các trụ gặp nhau", quanHe(b)),
            DoanLuan("Thần sát", thanSat(b)),
            DoanLuan("Gói lại", listOf(goi(b, c))),
        )
    }

    private fun nguoi(b: BatTu): List<String> {
        val n = kho.can(b.nhatChu)
        return listOf(
            "Can ngày là **${b.nhatChu.ten}**, hành ${b.nhatChu.hanh.ten}, ví như ${n.hinh}. Đây là chữ chỉ chính mình.",
            "**Mặt mạnh:** ${n.tinh}", "**Mặt yếu:** ${n.yeu}",
        )
    }

    private fun suc(b: BatTu, c: CanDoi): List<String> = buildList {
        add("App tính phần đỡ nhật chủ được ${c.phanDo.roundToInt()} phần trăm. Từ ${CanDoi.MOC_VUONG} trở lên là vượng, từ ${CanDoi.MOC_NHUOC} trở xuống là nhược.")
        val t = b.truThang
        add("**${if (c.dacLenh) "Được mùa" else "Trái mùa"}:** sinh tháng ${t.chi.ten}, khí chính là ${t.tang.first().can.ten} ${t.tang.first().can.hanh.ten}, ${NGHIA_NHOM.getValue(t.tang.first().than.nhom)}.")
        add(if (c.re.isEmpty()) "**Không có rễ:** không chi nào chứa hành ${b.nhatChu.hanh.ten}." else "**Có rễ:** chi ở trụ ${c.re.ten()} chứa hành ${b.nhatChu.hanh.ten}.")
        add(if (c.dacThe == 0) "**Ít bạn:** không can nào khác đỡ mình." else "**Có bạn:** ${c.dacThe} can khác đỡ mình.")
        add(kho.nen(c.suc.name))
    }

    private fun dung(c: CanDoi): List<String> = buildList {
        val d = c.dungThan
        add("**Cần nhất là ${d.dung.ten}**, sau đó là ${d.hy.ten}. ${kho.nen(d.lyDo)}")
        add("**Nên bớt ${d.ky.ten}**, vì hành này đang làm lệch nhiều nhất.")
        d.dieuHau?.let { h ->
            val co = if (c.phanHanh.getValue(h) == 0) "Lá số không có ${h.ten}." else "Lá số có ${c.phanHanh[h]} phần trăm ${h.ten}."
            val trai = if (h == d.ky || c.diem(h) < 1) " Hai phép xem ở đây chỉ hai hướng khác nhau, chuyện này thường gặp và mỗi thầy chọn một bên." else ""
            add("**Xét theo mùa:** ${kho.nen(if (h == Hanh.HOA) "LANH" else "NONG")} $co$trai")
        }
        val n = kho.hanh(d.dung)
        add("**Đem ${d.dung.ten} vào đời sống:** ${n.nuoi}. Nghề hay gắn với ${d.dung.ten}: ${n.nghe}.")
        for (h in Hanh.entries) if (c.phanHanh[h] == 0) add("**Vắng ${h.ten}.** ${kho.hanh(h).vang} Vắng một hành là chuyện thường, không phải cứ thiếu là phải bù.")
    }

    private fun muoiThan(b: BatTu, c: CanDoi): List<String> {
        val dem = b.tru.flatMap { t -> listOfNotNull(t.than) + t.tang.first().than }.groupingBy { it }.eachCount()
        // Thần đứng trên can và thần ở khí chính của chi là những thần thấy rõ nhất.
        val noi = dem.entries.sortedWith(compareByDescending<Map.Entry<ThapThan, Int>> { it.value }.thenByDescending { c.phanNhom.getValue(it.key.nhom) }).take(3)
        val vang = NhomThan.entries.filter { n -> c.phanNhom.getValue(n) < 0.5 }
        return noi.map { (t, so) -> kho.than(t).let { "**${t.ten}, ${so} chỗ:** nói về ${it.noiVe}. ${it.nhieu}" } } +
            if (vang.isEmpty()) "Năm nhóm đều có mặt." else "Nhóm vắng mặt: ${vang.joinToString(", ") { it.ten }}."
    }

    private fun tien(c: CanDoi): String = kho.nen(
        when {
            c.phanNhom.getValue(NhomThan.TAI) < 0.5 -> "TAI_KHONG"
            c.phanDo >= CanDoi.MOC_VUONG -> "TAI_VUONG"
            c.phanDo <= CanDoi.MOC_NHUOC -> "TAI_NHUOC"
            else -> "TAI_TRUNG"
        }
    )

    private fun tinh(b: BatTu): List<String> {
        val nhom = if (b.nguoi.nam) NhomThan.TAI else NhomThan.QUAN
        // Chỉ đếm can lộ và khí chính; tàng can phụ quá mờ.
        val so = b.tru.sumOf { t -> listOfNotNull(t.than, t.tang.first().than).count { it.nhom == nhom } }
        val ngay = b.truNgay
        val lienQuan = TimQuanHe.tim(b.tru).filter { ViTri.NGAY in it.viTri }
        return listOf(
            "**Cung vợ chồng là chi ngày ${ngay.chi.ten}.** ${kho.than(ngay.tang.first().than).tru[ViTri.NGAY.ordinal]}",
            kho.nen(if (lienQuan.any { it.loai == LoaiQuanHe.LUC_XUNG }) "NGAY_XUNG" else if (lienQuan.any { it.loai in HOP_CHI }) "NGAY_HOP" else "NGAY_YEN"),
            "Sách cổ lấy ${nhom.ten} làm sao chỉ ${if (b.nguoi.nam) "vợ" else "chồng"}. " + kho.nen(if (so == 0) "TINH_KHONG" else if (so <= 2) "TINH_MOT" else "TINH_NHIEU"),
        )
    }

    private fun quanHe(b: BatTu): List<String> = TimQuanHe.tim(b.tru).map { q ->
        val n = kho.quanHe(q.loai)
        "**${q.chu.joinToString(", ")}, ${n.ten.lowercase()}** ở trụ ${q.viTri.ten()}${q.hanh?.let { ", hướng về ${it.ten}" } ?: ""}. ${n.nghia}"
    }.ifEmpty { listOf("Không trụ nào hợp, xung, hình hay hại nhau. Lá số yên, ít biến động từ bên trong.") }

    private fun thanSat(b: BatTu): List<String> = ThanSat.tim(b.tru).map { (ten, tru) -> "**$ten** ở trụ ${tru.ten()}: ${kho.thanSat.getValue(ten).nghia}" }
        .ifEmpty { listOf("Không gặp thần sát nào trong mười bốn thần app dò.") } +
        "Thần sát chỉ là nét điểm thêm. Vượng nhược và dụng thần mới là phần chính."

    private fun goi(b: BatTu, c: CanDoi): String {
        val n = kho.can(b.nhatChu)
        val sau = if (c.suc == SucNhatChu.VUONG || c.suc == SucNhatChu.LECH_VUONG) "sức nhiều, cần chỗ để dùng" else if (c.suc == SucNhatChu.TRUNG_HOA) "sức vừa phải, cần giữ nhịp" else "sức ít hơn việc, cần được đỡ"
        return "Người ví như ${n.hinh}, $sau. Lá số đi theo ${c.cach}, nên dựa vào ${c.dungThan.dung.ten} và ${c.dungThan.hy.ten}."
    }

    /** Lời đọc một trụ, chưa kể bảng chữ đã hiện ở trên. */
    fun tru(b: BatTu, v: ViTri): List<DoanLuan> {
        val t = b.tru.first { it.viTri == v }
        val sat = ThanSat.tim(b.tru).filterValues { v in it }.keys
        return listOf(
            DoanLuan("Trụ ${v.ten.lowercase()} ${t.canChi}", listOfNotNull(
                kho.nen("CUNG_${v.name}"),
                t.than?.let { "**Can ${t.can.ten} là ${it.ten}**, nói về ${kho.than(it).noiVe}. ${kho.than(it).tru[v.ordinal]}" },
                "**Khí chính của ${t.chi.ten} là ${t.tang.first().can.ten}, ${t.tang.first().than.ten}.** ${kho.than(t.tang.first().than).tru[v.ordinal]}",
            )),
            DoanLuan("Can ẩn trong ${t.chi.ten}", t.tang.map { "**${it.can.ten} ${it.can.hanh.ten}, ${it.than.ten}**, chừng ${it.phan} phần trăm: nói về ${kho.than(it.than).noiVe}." }),
            DoanLuan("Chi tiết thêm", buildList {
                add("**${t.truongSinh}:** ở chi ${t.chi.ten}, nhật chủ ${b.nhatChu.ten} đang ở chặng ${kho.truongSinh(t.truongSinh)}.")
                add("**Nạp âm:** ${t.napAm}.")
                if (v != ViTri.NGAY && t.chi in b.tuanKhong) add("**Tuần không:** chi ${t.chi.ten} trống so với trụ ngày, nên việc của trụ này hay nhẹ đi hoặc đến chậm.")
                for (s in sat) add("**$s:** ${kho.thanSat.getValue(s).nghia} ${kho.thanSat.getValue(s).cachTra}")
            }),
        )
    }

    /** Đại vận tính cả can lẫn chi; chi nặng hơn can. */
    fun daiVan(b: BatTu, d: DaiVan): LuanVanBatTu {
        val lyDo = lyDo(b, d.canChi, 1, 2)
        return ket(b, d.canChi, lyDo, mucVan(lyDo.sumOf { it.diem }), KHUYEN_VAN)
    }

    /** Năm xem trên nền đại vận đang đi; chưa vào vận thì xét riêng năm. */
    fun nam(b: BatTu, nam: Int): LuanVanBatTu {
        val cc = LapBatTu.canChiNam(nam)
        val lyDo = buildList {
            addAll(lyDo(b, cc, 1, 2))
            b.vanCua(nam)?.let { v ->
                val nen = mucVan(lyDo(b, v.canChi, 1, 2).sumOf { it.diem })
                add(LyDo(when (nen) { MucCung.THUAN -> 2; MucCung.VUA -> 0; MucCung.GANG -> -2 }, "Nền mười năm ${v.canChi} đang ở mức ${nen.ten.lowercase()}"))
            }
            if (cc.chi == b.truNam.chi) add(LyDo(0, "Năm trùng chi năm sinh, tục gọi là năm tuổi. Hay có cảm giác bồn chồn, không có nghĩa là năm xấu"))
        }
        return ket(b, cc, lyDo, mucNam(lyDo.sumOf { it.diem }), KHUYEN_NAM)
    }

    private fun ket(b: BatTu, cc: CanChi, lyDo: List<LyDo>, muc: MucCung, khuyen: List<String>) =
        LuanVanBatTu(cc, ThapThan.cua(b.nhatChu, cc.can), muc, lyDo, khuyen[muc.ordinal])

    private fun lyDo(b: BatTu, cc: CanChi, heCan: Int, heChi: Int): List<LyDo> = buildList {
        val c = CanDoi(b)
        fun vai(h: Hanh) = when (c.diem(h)) { 2 -> "là hành cần nhất"; 1 -> "là hành giúp thêm"; -2 -> "là hành đang thừa"; 0 -> "hợp mùa sinh nhưng không phải dụng thần"; else -> "hơi ngược với điều lá số cần" }
        val than = ThapThan.cua(b.nhatChu, cc.can)
        add(LyDo(c.diem(cc.can.hanh) * heCan, "Can ${cc.can.ten} ${cc.can.hanh.ten} ${vai(cc.can.hanh)}. Là ${than.ten}, nói về ${kho.than(than).noiVe}"))
        val chinh = LapBatTu.tangCan(cc.chi).first()
        val thanChi = ThapThan.cua(b.nhatChu, chinh)
        add(LyDo(c.diem(chinh.hanh) * heChi, "Chi ${cc.chi.ten} ${chinh.hanh.ten} ${vai(chinh.hanh)}. Khí chính là ${thanChi.ten}, nói về ${kho.than(thanChi).noiVe}"))
        for (t in b.tru) for (l in TimQuanHe.haiChi(cc.chi, t.chi)) {
            val d = when (l) {
                LoaiQuanHe.LUC_XUNG -> if (t.viTri == ViTri.NGAY || t.viTri == ViTri.THANG) -2 else -1
                LoaiQuanHe.LUC_HOP -> 1
                LoaiQuanHe.BAN_HOP -> 0
                else -> -1
            }
            add(LyDo(d, "${cc.chi.ten} với ${t.chi.ten} ở trụ ${t.viTri.ten.lowercase()}, ${kho.quanHe(l).ten.lowercase()}: chạm tới ${CHAM.getValue(t.viTri)}"))
        }
        // Chi mới ghép với hai chi có sẵn thành đủ tam hợp.
        val nhom = Chi.entries.filter { it.ordinal % 4 == cc.chi.ordinal % 4 }
        if ((nhom - cc.chi).all { x -> b.tru.any { it.chi == x } }) TimQuanHe.giuaTamHop(cc.chi).hanh.let { h ->
            add(LyDo(c.diem(h), "Ghép đủ tam hợp ${nhom.joinToString(", ") { it.ten }}, khí ${h.ten} mạnh hẳn lên, ${vai(h)}"))
        }
    }

    private fun Collection<ViTri>.ten() = joinToString(", ") { it.ten.lowercase() }

    companion object {
        /** Mốc chọn để ba mức ra gần đều nhau khi lập lá số ngẫu nhiên (xem LuanBatTuTest). */
        fun mucVan(diem: Int): MucCung = if (diem >= 1) MucCung.THUAN else if (diem >= -3) MucCung.VUA else MucCung.GANG
        fun mucNam(diem: Int): MucCung = if (diem >= 1) MucCung.THUAN else if (diem >= -3) MucCung.VUA else MucCung.GANG

        private val HOP_CHI = setOf(LoaiQuanHe.LUC_HOP, LoaiQuanHe.BAN_HOP, LoaiQuanHe.TAM_HOP)
        private val NGHIA_NHOM = mapOf(
            NhomThan.TY to "cùng hành với mình", NhomThan.AN to "sinh ra mình", NhomThan.THUC to "mình phải sinh cho nó", NhomThan.TAI to "mình phải khắc nó", NhomThan.QUAN to "nó khắc mình",
        )
        private val CHAM = mapOf(
            ViTri.NAM to "gốc gác, họ hàng xa", ViTri.THANG to "cha mẹ, anh em, việc làm", ViTri.NGAY to "bản thân và chuyện vợ chồng", ViTri.GIO to "con cái và dự định về sau",
        )
        private val KHUYEN_VAN = listOf(
            "Mười năm có đà. Nên đặt việc lớn vào quãng này và để dành cho quãng sau.",
            "Mười năm có được có mất. Chọn một hướng chính, đi đều, đừng đổi liên tục.",
            "Mười năm nên xây nền. Học thêm nghề, giữ sức khỏe, tránh vay lớn.",
        )
        private val KHUYEN_NAM = listOf(
            "Năm có đà. Việc đã chuẩn bị thì nên làm.",
            "Năm có được có mất. Chọn một, hai việc chính rồi làm tới nơi.",
            "Năm nên giữ sức. Hoãn việc liều, giữ quỹ dự phòng, việc nhỏ làm cho chắc.",
        )
    }
}
