// Xét sức của một hào: với tháng, với ngày, tuần không, hào biến; và hào động có đủ lực tác động hay không.
package vn.hockinhdich.model

object SucHao {
    /** Chi mà mỗi hành nhập mộ. Thổ gặp ngày Thìn là cùng hành, app coi là được đỡ. */
    fun mo(h: Hanh): Chi? = when (h) {
        Hanh.MOC -> Chi.MUI
        Hanh.HOA -> Chi.TUAT
        Hanh.KIM -> Chi.SUU
        Hanh.THUY -> Chi.THIN
        Hanh.THO -> null
    }

    fun xetThang(chi: Chi, thang: Chi): YLuan {
        val dau = "Tháng ${thang.ten} (${thang.hanh.ten}):"
        if (chi == thang) return YLuan(3, "$dau trùng đúng chi của tháng, mạnh nhất.")
        if (chi.xung == thang) return YLuan(-3, "$dau xung ${chi.ten}, gọi là nguyệt phá, rất yếu trong tháng này. Qua tháng thì hết phá.")
        val v = VuongSuy.xet(chi.hanh, thang.hanh)
        if (chi.hop == thang && !v.coLuc) return YLuan(1, "$dau hợp với ${chi.ten}, gọi là hợp vượng. Được tháng kéo lên nên có lực.")
        return when (v) {
            VuongSuy.VUONG -> YLuan(2, "$dau cùng hành ${chi.hanh.ten}, dụng thần vượng.")
            VuongSuy.TUONG -> YLuan(2, "$dau ${thang.hanh.ten} sinh ${chi.hanh.ten}, dụng thần ở thế tướng.")
            VuongSuy.HUU -> YLuan(-1, "$dau ${chi.hanh.ten} phải sinh cho tháng, dụng thần hưu, lực giảm.")
            VuongSuy.TU -> YLuan(-1, "$dau ${chi.hanh.ten} khắc tháng, dụng thần tù, lực giảm.")
            VuongSuy.TUR -> YLuan(-2, "$dau ${thang.hanh.ten} khắc ${chi.hanh.ten}, dụng thần yếu.")
        }
    }

    /** `manh` là đã có lực ở tháng. */
    fun xetNgay(chi: Chi, ngay: Chi, dong: Boolean, manh: Boolean): YLuan {
        val dau = "Ngày ${ngay.ten} (${ngay.hanh.ten}):"
        return when {
            chi == ngay -> YLuan(2, "$dau trùng đúng chi của ngày, có lực.")
            chi.xung == ngay && dong && manh -> YLuan(1, "$dau xung hào vừa động vừa có lực, càng động mạnh.")
            chi.xung == ngay && dong -> YLuan(-2, "$dau xung hào động mà yếu, lực bị tan.")
            chi.xung == ngay && manh -> YLuan(1, "$dau xung hào tĩnh có lực, thành ám động, việc ngầm chuyển.")
            chi.xung == ngay -> YLuan(-3, "$dau xung hào yếu, gọi là nhật phá, vô lực.")
            chi.hanh.me == ngay.hanh -> YLuan(2, "$dau ${ngay.hanh.ten} sinh ${chi.hanh.ten}, thêm lực.")
            ngay == mo(chi.hanh) -> YLuan(-1, "$dau ${chi.hanh.ten} nhập mộ ở ${ngay.ten}, như bị cất kín, phải chờ.")
            ngay.hanh.khac == chi.hanh ->
                YLuan(-2, "$dau ${ngay.hanh.ten} khắc ${chi.hanh.ten}, bị cản${if (chi.hop == ngay) ", tuy có hợp" else ""}.")
            chi.hop == ngay && dong -> YLuan(-1, "$dau hợp với ${chi.ten} đang động: muốn đi mà bị giữ chân.")
            chi.hop == ngay -> YLuan(1, "$dau hợp với ${chi.ten} đang tĩnh: có gắn kết, giữ được.")
            chi.hanh == ngay.hanh -> YLuan(1, "$dau cùng hành, được đỡ thêm.")
            else -> YLuan(0, "$dau không giúp cũng không cản.")
        }
    }

    fun xetKhong(chi: Chi, ngay: Chi, coGoc: Boolean): YLuan = when {
        coGoc && chi.xung == ngay -> YLuan(0, "${chi.ten} gặp tuần không, nhưng ngày xung nên hết trống sớm.")
        coGoc -> YLuan(-1, "${chi.ten} gặp tuần không nhưng có lực: chưa tới lúc, chưa phải là mất.")
        else -> YLuan(-2, "${chi.ten} gặp tuần không lại yếu: việc dễ hụt.")
    }

    fun xetBien(chi: Chi, bien: Chi): YLuan {
        val dau = "Dụng thần động, ${chi.ten} hóa ${bien.ten}:"
        return when {
            chi == bien -> YLuan(-1, "$dau phục ngâm, trì trệ, muốn đổi mà chưa đổi được.")
            bien.hanh.sinh == chi.hanh -> YLuan(2, "$dau hồi đầu sinh, càng về sau càng có lực.")
            bien.hanh.khac == chi.hanh -> YLuan(-3, "$dau hồi đầu khắc, việc dễ tự hỏng về sau.")
            chi.tien == bien -> YLuan(1, "$dau tiến thần, lực tăng dần.")
            bien.tien == chi -> YLuan(-1, "$dau thoái thần, lực giảm dần.")
            chi.xung == bien -> YLuan(-1, "$dau phản ngâm, lật đi lật lại.")
            chi.hop == bien -> YLuan(0, "$dau hóa ra chi hợp với chính nó, bị giữ chân, chờ ngày ${chi.xung.ten} gỡ ra.")
            else -> YLuan(0, "$dau việc đang chuyển, chưa rõ lợi hại.")
        }
    }

    /** Tổng sức của một chi trước tháng và ngày. */
    fun suc(b: BangLucHao, chi: Chi, dong: Boolean = false): Int {
        val thang = xetThang(chi, b.chiThang).diem
        return thang + xetNgay(chi, b.ngay.chi, dong, thang > 0).diem
    }

    /** Có gốc là được ít nhất tháng hoặc ngày nâng đỡ. */
    fun coGoc(b: BangLucHao, chi: Chi): Boolean {
        val thang = xetThang(chi, b.chiThang).diem
        return thang > 0 || xetNgay(chi, b.ngay.chi, false, false).diem > 0
    }

    fun amDong(b: BangLucHao, h: HaoLucHao): Boolean =
        !h.dong && h.chi.xung == b.ngay.chi && xetThang(h.chi, b.chiThang).diem > 0

    /** Hào động hoặc ám động đủ lực để sinh, khắc hào khác. Hào bị phá, bị trống mà có gốc thì vẫn có tác dụng. */
    fun conLuc(b: BangLucHao, h: HaoLucHao): Boolean {
        val goc = coGoc(b, h.chi)
        val bien = h.bien?.canChi?.chi
        return when {
            bien != null && bien.hanh.sinh == h.hanh -> true
            goc -> true
            h.nguyetPha || h.tuanKhong -> false
            bien != null && (bien.hanh.khac == h.hanh || bien.tien == h.chi) -> false
            b.ngay.chi == mo(h.hanh) || h.chi.xung == b.ngay.chi -> false
            else -> true
        }
    }

    /** Hào động đang bị ngày hoặc chính hào biến hợp giữ. */
    fun biGiu(b: BangLucHao, h: HaoLucHao): Boolean = h.dong && (h.chi.hop == b.ngay.chi || h.bien!!.canChi.chi == h.chi.hop)
}
