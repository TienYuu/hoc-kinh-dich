// Luận bảng Lục Hào theo dụng thần: xét tháng, ngày, tuần không, hào động, Thế Ứng rồi kết luận.
package vn.hockinhdich.model

/** Điểm số là cách giản lược của app để cộng các lực lại, không có trong sách cổ. */
object LuanLucHao {
    /** Hào dụng thần đã chọn; `phuc` khác null khi dụng thần không hiện trên quẻ. */
    data class DungThanDaChon(val hao: HaoLucHao, val phuc: PhucThan?) {
        val chi: Chi get() = phuc?.canChi?.chi ?: hao.chi
    }

    /** Nhiều hào cùng loại thì ưu tiên hào động, rồi hào giữ Thế, rồi hào có lực. */
    fun chonDungThan(b: BangLucHao, d: DungThan): DungThanDaChon {
        if (d == DungThan.THE) return DungThanDaChon(b.haoThe, null)
        if (d == DungThan.UNG) return DungThanDaChon(b.haoUng, null)
        val hao = b.cacHao.filter { it.lucThan == d.lucThan }
            .maxWithOrNull(compareBy({ it.dong }, { it.viTri == b.the }, { !it.nguyetPha }, { it.vuongSuy.coLuc }))
        if (hao != null) return DungThanDaChon(hao, null)
        val phuc = b.phucThan.first { it.lucThan == d.lucThan }
        return DungThanDaChon(b.cacHao[phuc.viTri - 1], phuc)
    }

    fun luan(b: BangLucHao, d: DungThan): KetLuan {
        val chon = chonDungThan(b, d)
        val chi = chon.chi
        val hienTren = chon.phuc == null
        val thang = xetThang(chi, b.chiThang)
        val khong = chi in b.ngay.tuanKhong
        val lyDo = buildList {
            add(YLuan(if (hienTren) 0 else -2, gioiThieu(b, d, chon)))
            add(thang)
            add(xetNgay(chi, b.ngay.chi, hienTren && chon.hao.dong, thang.diem > 0))
            if (khong) add(
                if (thang.diem > 0) YLuan(-1, "${chi.ten} gặp tuần không nhưng có lực: chưa tới lúc, chưa phải là mất.")
                else YLuan(-2, "${chi.ten} gặp tuần không lại yếu: việc dễ hụt.")
            )
            if (hienTren) chon.hao.bien?.let { add(xetBien(chon.hao.chi, it.canChi.chi)) }
            addAll(xetHaoDong(b, chon))
            if (d != DungThan.THE) add(xetVoiThe(b, chon))
            if (d != DungThan.UNG && b.haoUng.tuanKhong)
                add(YLuan(0, "Hào Ứng gặp tuần không: phía bên kia chưa sẵn sàng hoặc chưa thật lòng."))
        }
        val tong = lyDo.sumOf { it.diem }
        val muc = if (tong >= 3) Muc.THUAN else if (tong >= 0) Muc.TRUNG else Muc.KHO
        return KetLuan(muc, tomTat(muc, d, chi), lyDo, ungKy(b, chon, thang.diem))
    }

    private fun gioiThieu(b: BangLucHao, d: DungThan, c: DungThanDaChon): String {
        val vaiTro = "Dụng thần là ${d.ten} (${d.nghia})"
        c.phuc?.let {
            return "$vaiTro, nhưng quẻ không có hào này. Nó nấp dưới hào ${it.viTri}, ${it.canChi} ${it.canChi.chi.hanh.ten}. Điều bạn hỏi còn ẩn, khó nắm."
        }
        val giu = if (c.hao.viTri == b.the && d != DungThan.THE) ", và đang giữ Thế" else ""
        return "$vaiTro, ở hào ${c.hao.viTri}, ${c.hao.canChi} ${c.hao.hanh.ten}$giu."
    }

    private fun xetThang(chi: Chi, thang: Chi): YLuan {
        val dau = "Tháng ${thang.ten} (${thang.hanh.ten}):"
        if (chi == thang) return YLuan(3, "$dau trùng đúng chi của tháng, mạnh nhất.")
        if (chi.xung == thang) return YLuan(-3, "$dau xung ${chi.ten}, gọi là nguyệt phá, rất yếu trong tháng này.")
        return when (VuongSuy.xet(chi.hanh, thang.hanh)) {
            VuongSuy.VUONG -> YLuan(2, "$dau cùng hành ${chi.hanh.ten}, dụng thần vượng.")
            VuongSuy.TUONG -> YLuan(2, "$dau ${thang.hanh.ten} sinh ${chi.hanh.ten}, dụng thần ở thế tướng.")
            VuongSuy.HUU -> YLuan(-1, "$dau ${chi.hanh.ten} phải sinh cho tháng, dụng thần hưu, lực giảm.")
            VuongSuy.TU -> YLuan(-1, "$dau ${chi.hanh.ten} khắc tháng, dụng thần tù, lực giảm.")
            VuongSuy.TUR -> YLuan(-2, "$dau ${thang.hanh.ten} khắc ${chi.hanh.ten}, dụng thần yếu.")
        }
    }

    private fun xetNgay(chi: Chi, ngay: Chi, dong: Boolean, manh: Boolean): YLuan {
        val dau = "Ngày ${ngay.ten} (${ngay.hanh.ten}):"
        return when {
            chi == ngay -> YLuan(2, "$dau trùng đúng chi của ngày, có lực.")
            chi.xung == ngay && dong -> YLuan(-1, "$dau xung hào đang động, lực bị phân tán.")
            chi.xung == ngay && manh -> YLuan(1, "$dau xung hào tĩnh có lực, thành ám động, việc ngầm chuyển.")
            chi.xung == ngay -> YLuan(-3, "$dau xung hào yếu, gọi là nhật phá, vô lực.")
            chi.hanh.me == ngay.hanh -> YLuan(2, "$dau ${ngay.hanh.ten} sinh ${chi.hanh.ten}, thêm lực.")
            ngay == mo(chi.hanh) -> YLuan(-1, "$dau ${chi.hanh.ten} nhập mộ ở ${ngay.ten}, như bị cất kín, phải chờ.")
            ngay.hanh.khac == chi.hanh ->
                YLuan(-2, "$dau ${ngay.hanh.ten} khắc ${chi.hanh.ten}, bị cản${if (chi.hop == ngay) ", tuy có hợp" else ""}.")
            chi.hop == ngay -> YLuan(0, "$dau hợp với ${chi.ten}: có gắn kết nhưng dễ bị giữ chân.")
            chi.hanh == ngay.hanh -> YLuan(1, "$dau cùng hành, được đỡ thêm.")
            else -> YLuan(0, "$dau không giúp cũng không cản.")
        }
    }

    private fun mo(h: Hanh): Chi? = when (h) {
        Hanh.MOC -> Chi.MUI
        Hanh.HOA -> Chi.TUAT
        Hanh.KIM -> Chi.SUU
        Hanh.THUY -> Chi.THIN
        Hanh.THO -> null // Thổ gặp ngày Thìn là cùng hành, app coi là được đỡ
    }

    private fun xetBien(chi: Chi, bien: Chi): YLuan {
        val dau = "Dụng thần động, ${chi.ten} hóa ${bien.ten}:"
        return when {
            chi == bien -> YLuan(-1, "$dau phục ngâm, trì trệ, muốn đổi mà chưa đổi được.")
            bien.hanh.sinh == chi.hanh -> YLuan(2, "$dau hồi đầu sinh, càng về sau càng có lực.")
            bien.hanh.khac == chi.hanh -> YLuan(-3, "$dau hồi đầu khắc, việc dễ tự hỏng về sau.")
            chi.tien == bien -> YLuan(1, "$dau tiến thần, lực tăng dần.")
            bien.tien == chi -> YLuan(-1, "$dau thoái thần, lực giảm dần.")
            chi.xung == bien -> YLuan(-1, "$dau phản ngâm, lật đi lật lại.")
            else -> YLuan(0, "$dau việc đang chuyển, chưa rõ lợi hại.")
        }
    }

    /** Hào động và hào ám động khác sinh hoặc khắc dụng thần. */
    private fun xetHaoDong(b: BangLucHao, c: DungThanDaChon): List<YLuan> {
        val dich = c.chi.hanh
        val tacDong = b.cacHao.filter { h ->
            (c.phuc != null || h.viTri != c.hao.viTri) && (h.dong || (h.chi.xung == b.ngay.chi && xetThang(h.chi, b.chiThang).diem > 0))
        }
        val coNguyenThan = tacDong.any { it.hanh.sinh == dich && conLuc(it) }
        return tacDong.mapNotNull { h ->
            val ten = "Hào ${h.viTri} ${h.lucThan.ten} ${h.chi.ten} ${h.hanh.ten} ${if (h.dong) "động" else "ám động"}"
            when {
                h.hanh.sinh == dich && conLuc(h) -> YLuan(
                    if (giamDan(h)) 1 else 2,
                    "$ten, là nguyên thần sinh cho dụng thần${if (giamDan(h)) ", nhưng hóa thoái nên sức giúp giảm dần, nên làm sớm" else ", rất tốt"}."
                )
                h.hanh.sinh == dich -> YLuan(0, "$ten, muốn giúp dụng thần nhưng tự nó không đủ lực.")
                h.hanh.khac == dich && !conLuc(h) -> YLuan(0, "$ten, khắc dụng thần nhưng không đủ lực gây hại.")
                h.hanh.khac == dich && coNguyenThan -> YLuan(-1, "$ten, là kỵ thần, nhưng còn bận sinh nguyên thần nên cản nhẹ.")
                h.hanh.khac == dich -> YLuan(-2, "$ten, là kỵ thần khắc dụng thần, đây là lực cản chính.")
                else -> null
            }
        }
    }

    private fun conLuc(h: HaoLucHao): Boolean =
        !h.nguyetPha && !h.tuanKhong && h.bien?.let { it.canChi.chi.hanh.khac != h.hanh } != false

    private fun giamDan(h: HaoLucHao): Boolean = h.bien?.canChi?.chi?.tien == h.chi

    private fun xetVoiThe(b: BangLucHao, c: DungThanDaChon): YLuan {
        val the = b.haoThe
        val h = c.chi.hanh
        return when {
            c.phuc == null && c.hao.viTri == b.the -> YLuan(1, "Dụng thần giữ Thế: việc gắn liền với bạn, bạn chủ động được.")
            h.sinh == the.hanh -> YLuan(1, "Dụng thần sinh Thế: việc hoặc người kia hướng về bạn.")
            h == the.hanh -> YLuan(1, "Dụng thần cùng hành với Thế: hai bên hợp nhau.")
            the.hanh.sinh == h -> YLuan(0, "Thế sinh dụng thần: bạn là bên phải bỏ công nhiều hơn.")
            the.hanh.khac == h -> YLuan(0, "Thế khắc dụng thần: bạn nắm được, nhưng phải tốn sức.")
            else -> YLuan(-1, "Dụng thần khắc Thế: việc này tạo áp lực lên bạn.")
        }
    }

    private fun tomTat(muc: Muc, d: DungThan, chi: Chi): String {
        val ai = "${d.ten} ${chi.ten} ${chi.hanh.ten}"
        return when (muc) {
            Muc.THUAN -> "$ai có lực và được giúp. Việc nghiêng về thuận, nên chủ động làm."
            Muc.TRUNG -> "$ai có cả lực giúp lẫn lực cản. Việc có thể được, nhưng cần thêm công sức và đúng lúc."
            Muc.KHO -> "$ai đang yếu hoặc bị cản. Chưa nên trông chờ nhiều, hãy đợi hoặc đổi cách làm."
        }
    }

    private fun ungKy(b: BangLucHao, c: DungThanDaChon, sucThang: Int): String {
        val chi = c.chi
        fun hanhSinh() = Chi.entries.filter { it.hanh == chi.hanh.me }.joinToString(", ") { it.ten }
        return when {
            chi in b.ngay.tuanKhong -> "Chờ hết tuần này, rồi xem ngày ${chi.ten} hoặc ngày ${chi.xung.ten}."
            c.phuc != null -> "Dụng thần đang ẩn, thường chờ ngày ${chi.ten} để nó hiện ra."
            b.ngay.chi == mo(chi.hanh) -> "Dụng thần nhập mộ, chờ ngày ${b.ngay.chi.xung.ten} xung mở mộ."
            chi.hop == b.ngay.chi -> "Dụng thần bị hợp giữ, chờ ngày ${chi.xung.ten} để gỡ."
            sucThang < 0 -> "Dụng thần đang yếu, chờ tháng hoặc ngày sinh cho nó: ${hanhSinh()}."
            c.hao.dong -> "Dụng thần động, xem ngày ${chi.ten} hoặc ngày ${chi.hop.ten}."
            else -> "Dụng thần tĩnh, xem ngày ${chi.ten} hoặc ngày ${chi.xung.ten}."
        }
    }
}
