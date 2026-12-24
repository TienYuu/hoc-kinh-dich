// Luận bảng Lục Hào theo dụng thần: xét sức, hào động, cả quẻ, riêng từng việc rồi kết luận và đoán thời gian.
package vn.hockinhdich.model

/** Điểm số là cách giản lược của app để cộng các lực lại, không có trong sách cổ. */
object LuanLucHao {
    /** Hào dụng thần đã chọn; `phuc` khác null khi dụng thần không hiện trên quẻ. */
    data class DungThanDaChon(val hao: HaoLucHao, val phuc: PhucThan?) {
        val chi: Chi get() = phuc?.canChi?.chi ?: hao.chi
        val dong: Boolean get() = phuc == null && hao.dong
    }

    /** Nhiều hào cùng loại: ưu tiên hào động, rồi hào trống hoặc bị phá, hào bị ngày xung hợp, hào giữ Thế hay Ứng, hào gần Ứng. */
    fun chonDungThan(b: BangLucHao, d: DungThan): DungThanDaChon {
        if (d == DungThan.THE) return DungThanDaChon(b.haoThe, null)
        if (d == DungThan.UNG) return DungThanDaChon(b.haoUng, null)
        val ngay = b.ngay.chi
        val hao = b.cacHao.filter { it.lucThan == d.lucThan }.maxWithOrNull(
            compareBy(
                { it.dong }, { it.tuanKhong || it.nguyetPha }, { it.chi.xung == ngay || it.chi.hop == ngay },
                { it.viTri == b.the || it.viTri == b.ung }, { -kotlin.math.abs(it.viTri - b.ung) },
            ),
        )
        if (hao != null) return DungThanDaChon(hao, null)
        val phuc = b.phucThan.first { it.lucThan == d.lucThan }
        return DungThanDaChon(b.cacHao[phuc.viTri - 1], phuc)
    }

    fun luan(b: BangLucHao, d: DungThan, viec: Viec): KetLuan {
        val chon = chonDungThan(b, d)
        val chi = chon.chi
        val hienTren = chon.phuc == null
        val thang = SucHao.xetThang(chi, b.chiThang)
        val cuc = CaQue.tamHop(b)
        val lyDo = buildList {
            add(YLuan(if (hienTren) 0 else -2, gioiThieu(b, d, chon)))
            add(thang)
            add(SucHao.xetNgay(chi, b.ngay.chi, chon.dong, thang.diem > 0))
            if (chi in b.ngay.tuanKhong) add(SucHao.xetKhong(chi, b.ngay.chi, SucHao.coGoc(b, chi)))
            if (hienTren) chon.hao.bien?.let { add(SucHao.xetBien(chon.hao.chi, it.canChi.chi)) }
            cuc?.let { add(CaQue.xetTamHop(it, chi.hanh)) }
            addAll(xetHaoDong(b, chon, cuc))
            addAll(listOfNotNull(CaQue.xetXungHop(b, viec), CaQue.xetNgam(b), CaQue.xetHon(b, viec)))
            addAll(LuanTheoViec.xet(b, d, chon, viec))
        }
        val muc = Muc.theoDiem(lyDo.sumOf { it.diem })
        return KetLuan(muc, tomTat(muc, d, chi, viec), lyDo.sortedBy { it.nhom }, ungKy(b, chon, thang.diem, cuc))
    }

    private fun gioiThieu(b: BangLucHao, d: DungThan, c: DungThanDaChon): String {
        val vaiTro = "Dụng thần là ${d.ten} (${d.nghia})"
        c.phuc?.let {
            return "$vaiTro, nhưng quẻ không có hào này. Nó nấp dưới hào ${it.viTri}, ${it.canChi} ${it.canChi.chi.hanh.ten}. " +
                "${xetPhiThan(c.hao.hanh, it.canChi.chi.hanh)}"
        }
        val giu = if (c.hao.viTri == b.the && d != DungThan.THE) ", và đang giữ Thế" else ""
        return "$vaiTro, ở hào ${c.hao.viTri}, ${c.hao.canChi} ${c.hao.hanh.ten}$giu."
    }

    /** Hào nằm trên phục thần gọi là phi thần. */
    private fun xetPhiThan(phi: Hanh, phuc: Hanh): String = when (phuc) {
        phi.sinh -> "Hào nằm trên nó lại sinh cho nó, nên tuy ẩn mà vẫn được nuôi."
        phi.khac -> "Hào nằm trên nó khắc nó, nên khó ló ra."
        phi.me -> "Nó phải sinh cho hào nằm trên, nên hao sức."
        else -> "Điều bạn hỏi còn ẩn, khó nắm."
    }

    /** Hào động và hào ám động khác sinh hoặc khắc dụng thần. Hào đã vào tam hợp cục thì tính theo cục. */
    private fun xetHaoDong(b: BangLucHao, c: DungThanDaChon, cuc: TamHop?): List<YLuan> {
        val dich = c.chi.hanh
        val trongCuc = cuc?.takeIf { it.thieu == null }?.viTri.orEmpty()
        val tacDong = b.cacHao.filter { h ->
            (c.phuc != null || h.viTri != c.hao.viTri) && h.viTri !in trongCuc && (h.dong || SucHao.amDong(b, h))
        }
        val coNguyenThan = tacDong.any { it.hanh.sinh == dich && SucHao.conLuc(b, it) }
        val coGoc = SucHao.coGoc(b, c.chi)
        return tacDong.mapNotNull { h ->
            val ten = "Hào ${h.viTri} ${h.lucThan.ten} ${h.chi.ten} ${h.hanh.ten} ${if (h.dong) "động" else "ám động"}"
            val giu = if (SucHao.biGiu(b, h)) " Hào này đang bị hợp giữ, chờ ngày ${h.chi.xung.ten} mới thật sự có tác dụng." else ""
            val lui = h.bien?.canChi?.chi?.tien == h.chi
            val nhe = giu.isNotEmpty() || h.tuanKhong || h.nguyetPha
            val y = when {
                h.hanh.sinh == dich && !SucHao.conLuc(b, h) -> 0 to "$ten, muốn giúp dụng thần nhưng tự nó không đủ lực."
                h.hanh.sinh == dich && !coGoc -> 1 to "$ten, là nguyên thần sinh cho dụng thần, nhưng dụng thần không có gốc nên nhận được ít.$giu"
                h.hanh.sinh == dich && lui -> 1 to "$ten, là nguyên thần sinh cho dụng thần, nhưng hóa thoái nên sức giúp giảm dần, nên làm sớm.$giu"
                h.hanh.sinh == dich -> (if (nhe) 1 else 2) to "$ten, là nguyên thần sinh cho dụng thần, có người hoặc việc giúp.$giu"
                h.hanh.khac == dich && !SucHao.conLuc(b, h) -> 0 to "$ten, khắc dụng thần nhưng không đủ lực gây hại."
                h.hanh.khac == dich && coNguyenThan -> 0 to "$ten, là kỵ thần, nhưng lại quay sang sinh nguyên thần, thành sinh nối nhau nên không đáng ngại."
                h.hanh.khac == dich -> (if (nhe || lui) -1 else -2) to
                    "$ten, là kỵ thần khắc dụng thần, đây là lực cản chính${if (lui) ", nhưng hóa thoái nên yếu dần" else ""}.$giu"
                else -> return@mapNotNull null
            }
            YLuan(y.first, y.second, Nhom.DONG)
        }
    }

    private fun tomTat(muc: Muc, d: DungThan, chi: Chi, viec: Viec): String {
        val ai = "${d.ten} ${chi.ten} ${chi.hanh.ten}"
        val suc = when (muc) {
            Muc.THUAN -> "có lực và được giúp"
            Muc.TRUNG -> "có cả lực giúp lẫn lực cản"
            Muc.KHO -> "đang yếu hoặc bị cản"
        }
        return "$ai $suc: ${TongHop.khaNang(viec, muc)}."
    }

    private fun ungKy(b: BangLucHao, c: DungThanDaChon, sucThang: Int, cuc: TamHop?): String {
        val chi = c.chi
        fun hanhSinh() = Chi.entries.filter { it.hanh == chi.hanh.me }.joinToString(", ") { it.ten }
        return when {
            chi in b.ngay.tuanKhong -> "Chờ hết tuần này, rồi xem ngày ${chi.ten} hoặc ngày ${chi.xung.ten}."
            c.phuc != null -> "Dụng thần đang ẩn, thường chờ ngày ${chi.ten} để nó hiện ra, hoặc ngày ${c.hao.chi.xung.ten} xung mở hào che nó."
            chi.xung == b.chiThang -> "Dụng thần bị nguyệt phá, chờ qua tháng này, rồi xem ngày ${chi.ten} hoặc ngày ${chi.hop.ten}."
            b.ngay.chi == SucHao.mo(chi.hanh) -> "Dụng thần nhập mộ, chờ ngày ${b.ngay.chi.xung.ten} xung mở mộ."
            chi.hop == b.ngay.chi -> "Dụng thần bị hợp giữ, chờ ngày ${chi.xung.ten} để gỡ."
            cuc?.thieu != null && (cuc.hanh == chi.hanh || cuc.hanh.sinh == chi.hanh) -> "Tam hợp còn thiếu một chi, xem ngày ${cuc.thieu.ten} là lúc đủ cục."
            sucThang < 0 -> "Dụng thần đang yếu, chờ tháng hoặc ngày sinh cho nó: ${hanhSinh()}."
            c.hao.dong -> "Dụng thần động, xem ngày ${chi.ten} hoặc ngày ${chi.hop.ten}."
            else -> "Dụng thần tĩnh, xem ngày ${chi.ten} hoặc ngày ${chi.xung.ten}."
        }
    }
}
