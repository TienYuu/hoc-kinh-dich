// Xét cả quẻ: tam hợp cục, quẻ lục xung và lục hợp, phản ngâm, phục ngâm, du hồn, quy hồn.
package vn.hockinhdich.model

/** Tam hợp cục. `thieu` khác null là mới có hai chi, còn chờ chi thứ ba. */
data class TamHop(val chi: List<Chi>, val hanh: Hanh, val thieu: Chi?, val viTri: Set<Int>, val chuaChac: Boolean)

object CaQue {
    enum class Kieu { XUNG, HOP, THUONG }

    /** Chi ở giữa quyết định hành của cục, nên bắt buộc phải có trong quẻ. */
    private val cacCuc = listOf(
        listOf(Chi.THAN, Chi.TY, Chi.THIN) to Hanh.THUY, listOf(Chi.HOI, Chi.MAO, Chi.MUI) to Hanh.MOC,
        listOf(Chi.DAN, Chi.NGO, Chi.TUAT) to Hanh.HOA, listOf(Chi.TI, Chi.DAU, Chi.SUU) to Hanh.KIM,
    )

    /** Chỉ hào động, hào ám động và hào biến được góp cục; tháng và ngày chỉ bù chi thứ ba. */
    fun tamHop(b: BangLucHao): TamHop? {
        val gop = b.cacHao.filter { it.dong || SucHao.amDong(b, it) }
        val trongQue = gop.flatMap { listOfNotNull(it.chi, it.bien?.canChi?.chi) }.toSet()
        return cacCuc.mapNotNull { (chi, hanh) ->
            val co = chi.filter { it in trongQue }
            if (co.size < 2 || chi[1] !in co) return@mapNotNull null
            val thieu = chi.firstOrNull { it !in co && it != b.ngay.chi && it != b.chiThang }
            val hao = gop.filter { it.chi in chi }
            TamHop(chi, hanh, thieu, hao.map { it.viTri }.toSet(), hao.any { it.tuanKhong || it.nguyetPha })
        }.minByOrNull { if (it.thieu == null) 0 else 1 }
    }

    fun xetTamHop(t: TamHop, dich: Hanh): YLuan {
        val ten = t.chi.joinToString(" ") { it.ten }
        val cuc = "cục ${t.hanh.ten}"
        t.thieu?.let {
            val giup = t.hanh == dich || t.hanh.sinh == dich
            val y = if (giup) "Khi đủ thì giúp dụng thần" else if (t.hanh.khac == dich) "Khi đủ thì khắc dụng thần" else "Khi đủ thì việc mới rõ"
            return YLuan(0, "Tam hợp $ten mới có hai chi, còn thiếu ${it.ten}. $y, nên để ý ngày ${it.ten}.", Nhom.DONG)
        }
        val cham = if (t.chuaChac) " Có hào còn trống hoặc bị phá, nên phải chờ mới thành." else ""
        val (diem, y) = when (dich) {
            t.hanh -> 2 to "cùng hành với dụng thần, như có nhiều người chung sức."
            t.hanh.sinh -> 2 to "sinh cho dụng thần, lực giúp rất lớn."
            t.hanh.khac -> -2 to "khắc dụng thần, nhiều lực cản kết lại với nhau."
            t.hanh.me -> -1 to "hút lực của dụng thần, phải bỏ ra nhiều."
            else -> 0 to "dụng thần khắc cục này, lo được nhưng rất tốn sức."
        }
        return YLuan(if (t.chuaChac) diem / 2 else diem, "Tam hợp $ten thành $cuc, $y$cham", Nhom.DONG)
    }

    /** Hào 1 với 4, 2 với 5, 3 với 6 cùng xung là quẻ lục xung, cùng hợp là quẻ lục hợp. */
    fun kieu(hao: String): Kieu {
        val chi = LucHao.napGiap(hao).map { it.chi }
        return when {
            (0..2).all { chi[it].xung == chi[it + 3] } -> Kieu.XUNG
            (0..2).all { chi[it].hop == chi[it + 3] } -> Kieu.HOP
            else -> Kieu.THUONG
        }
    }

    fun xetXungHop(b: BangLucHao, viec: Viec): YLuan? {
        val ban = kieu(b.hao)
        val bien = if (b.queBien == b.hao) null else kieu(b.queBien)
        val (diem, chu) = when {
            ban == Kieu.XUNG && bien == Kieu.HOP -> 2 to "Quẻ lục xung biến thành quẻ lục hợp: trước tan sau hợp, càng về sau càng dễ."
            ban == Kieu.HOP && bien == Kieu.XUNG -> -2 to "Quẻ lục hợp biến thành quẻ lục xung: trước gắn sau tan, nên chốt sớm."
            ban == Kieu.XUNG && bien == Kieu.XUNG -> -2 to "Quẻ lục xung lại biến ra lục xung: việc dễ tan, khó giữ lâu."
            ban == Kieu.XUNG -> -1 to "Đây là quẻ lục xung: các hào đối nhau từng đôi, việc nhanh nhưng dễ tan."
            ban == Kieu.HOP -> 1 to "Đây là quẻ lục hợp: các hào gắn nhau từng đôi, việc bền và dễ hòa hợp."
            bien == Kieu.XUNG -> -1 to "Quẻ biến là quẻ lục xung: về sau dễ rời ra."
            bien == Kieu.HOP -> 1 to "Quẻ biến là quẻ lục hợp: về sau dễ gắn lại."
            else -> return null
        }
        return when (viec) {
            Viec.TRANH_CHAP -> YLuan(if (diem < 0) 1 else 0, "$chu ${if (diem < 0) "Với chuyện tranh chấp, tan lại là tốt." else "Với chuyện tranh chấp, hợp là dễ kéo dài, nhưng còn hòa giải được."}", Nhom.CA_QUE)
            Viec.SUC_KHOE -> YLuan(0, "$chu Theo sách, bệnh mới thì mừng gặp xung, bệnh lâu thì mừng gặp hợp.", Nhom.CA_QUE)
            else -> YLuan(diem, chu, Nhom.CA_QUE)
        }
    }

    /** Cả quẻ trên hoặc quẻ dưới biến ra chi xung với chính nó (phản ngâm) hay giữ nguyên chi (phục ngâm). */
    fun xetNgam(b: BangLucHao): YLuan? {
        val truoc = LucHao.napGiap(b.hao).map { it.chi }
        val sau = LucHao.napGiap(b.queBien).map { it.chi }
        for ((ten, dau) in listOf("dưới" to 0, "trên" to 3)) {
            val ba = dau..dau + 2
            if (b.hao.substring(ba) == b.queBien.substring(ba)) continue
            if (ba.all { truoc[it].xung == sau[it] }) return YLuan(-1, "Quẻ $ten phản ngâm: việc phải làm đi làm lại, giữa đường hay đổi ý.", Nhom.CA_QUE)
            if (ba.all { truoc[it] == sau[it] }) return YLuan(-1, "Quẻ $ten phục ngâm: động mà như không động, chậm và bứt rứt.", Nhom.CA_QUE)
        }
        return null
    }

    fun xetHon(b: BangLucHao, viec: Viec): YLuan? {
        val duHon = b.theHe == "Du hồn"
        if (!duHon && b.theHe != "Quy hồn") return null
        val y = when (viec) {
            Viec.DI_LAI -> if (duHon) "đi thì dễ ham đi, chưa muốn về." else "khó đi xa, hoặc đi rồi sớm về."
            Viec.TIM_DO -> if (duHon) "có thể chính bạn để quên ở đâu đó." else "đồ còn ở trong nhà hoặc quanh nhà."
            Viec.SU_NGHIEP -> if (duHon) "công việc hay có thay đổi, lòng chưa yên." else "hợp giữ chỗ cũ, khó chuyển chỗ."
            else -> if (duHon) "lòng chưa yên, việc còn dễ thay đổi." else "việc có xu hướng quay về chỗ cũ, chỗ quen."
        }
        return YLuan(0, "Quẻ ${b.theHe.lowercase()}: $y", Nhom.CA_QUE)
    }
}
