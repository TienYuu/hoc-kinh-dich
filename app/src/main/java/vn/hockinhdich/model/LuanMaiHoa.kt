// Luận quẻ Mai Hoa: so Thể với Dụng, mùa, quẻ hỗ, quẻ biến rồi kết luận.
package vn.hockinhdich.model

/** Điểm số là cách giản lược của app để cộng các lực lại, không có trong sách cổ. */
object LuanMaiHoa {
    fun luan(q: QueMaiHoa, chiThang: Chi): KetLuan {
        val the = q.the
        val cuoi = TheDung.xet(the.hanh, q.dungBien.hanh)
        val lyDo = buildList {
            add(YLuan(0, "Hào ${q.dong} động, nên ${ten(q.dung)} là Dụng (sự việc) và ${ten(the)} là Thể (bạn)."))
            add(YLuan(diemDau(q.quanHe), "Lúc đầu, ${q.quanHe.ten}: ${q.quanHe.nghia.lowercase()}."))
            add(xetMua(the, chiThang))
            add(xetHo(the, "trên", TinhQue.quaiTren(q.ho)))
            add(xetHo(the, "dưới", TinhQue.quaiDuoi(q.ho)))
            add(YLuan(diemCuoi(cuoi), "Kết cục, Dụng biến thành ${ten(q.dungBien)}: ${cuoi.ten}, ${cuoi.nghia.lowercase()}."))
        }
        val tong = lyDo.sumOf { it.diem }
        val muc = if (tong >= 3) Muc.THUAN else if (tong >= 0) Muc.TRUNG else Muc.KHO
        return KetLuan(muc, tomTat(muc, diemDau(q.quanHe), diemCuoi(cuoi)), lyDo, thoiGian(q))
    }

    private fun ten(q: Quai) = "${q.ten} (${q.tuong}, ${q.hanh.ten})"

    private fun diemDau(t: TheDung) = when (t) {
        TheDung.DUNG_SINH_THE -> 3
        TheDung.TY_HOA -> 2
        TheDung.THE_KHAC_DUNG -> 1
        TheDung.THE_SINH_DUNG -> -2
        TheDung.DUNG_KHAC_THE -> -3
    }

    private fun diemCuoi(t: TheDung) = when (t) {
        TheDung.DUNG_SINH_THE -> 2
        TheDung.TY_HOA -> 1
        TheDung.THE_KHAC_DUNG -> 0
        TheDung.THE_SINH_DUNG -> -1
        TheDung.DUNG_KHAC_THE -> -2
    }

    private fun xetMua(the: Quai, thang: Chi): YLuan {
        val v = VuongSuy.xet(the.hanh, thang.hanh)
        val dau = "Tháng ${thang.ten} thuộc ${thang.hanh.ten}, Thể ${the.hanh.ten} ở thế ${v.ten.lowercase()}"
        return when {
            v.coLuc -> YLuan(1, "$dau: bạn đang có sức.")
            v == VuongSuy.HUU -> YLuan(0, "$dau: sức vừa phải.")
            else -> YLuan(-1, "$dau: sức của bạn đang yếu.")
        }
    }

    private fun xetHo(the: Quai, viTri: String, q: Quai): YLuan {
        val dau = "Ở giữa, quẻ hỗ $viTri là ${ten(q)}"
        return when (TheDung.xet(the.hanh, q.hanh)) {
            TheDung.DUNG_SINH_THE -> YLuan(1, "$dau, sinh cho Thể: có người hoặc việc giúp.")
            TheDung.TY_HOA -> YLuan(1, "$dau, cùng hành với Thể: có thêm chỗ dựa.")
            TheDung.THE_KHAC_DUNG -> YLuan(0, "$dau, bị Thể khắc: xử lý được.")
            TheDung.THE_SINH_DUNG -> YLuan(0, "$dau, được Thể sinh: phải tốn thêm công.")
            TheDung.DUNG_KHAC_THE -> YLuan(-1, "$dau, khắc Thể: giữa chừng có trở ngại.")
        }
    }

    private fun tomTat(muc: Muc, dau: Int, cuoi: Int): String {
        val nen = when (muc) {
            Muc.THUAN -> "Việc nghiêng về thuận."
            Muc.TRUNG -> "Việc có cả thuận lẫn khó."
            Muc.KHO -> "Việc nghiêng về khó, nên giữ sức và đừng vội."
        }
        val dien = when {
            dau < 0 && cuoi > 0 -> " Trước khó sau dễ, đáng để kiên nhẫn."
            dau > 0 && cuoi < 0 -> " Trước dễ sau khó, nên chốt sớm và phòng phần cuối."
            else -> ""
        }
        return nen + dien
    }

    /** Lấy hành của quẻ sinh Thể; không có thì xem hành khắc Thể để đề phòng. */
    private fun thoiGian(q: QueMaiHoa): String {
        val cac = listOf(q.dung, TinhQue.quaiTren(q.ho), TinhQue.quaiDuoi(q.ho), q.dungBien)
        val sinh = cac.firstOrNull { it.hanh == q.the.hanh.me }
        val khac = cac.firstOrNull { it.hanh.khac == q.the.hanh }
        return when {
            sinh != null -> "${sinh.ten} sinh cho Thể, nên chú ý ngày ${ngay(sinh.hanh)} hoặc số ${so(sinh.hanh)}: dễ có tin tốt."
            khac != null -> "${khac.ten} khắc Thể, nên cẩn thận vào ngày ${ngay(khac.hanh)} hoặc số ${so(khac.hanh)}."
            else -> "Không có quẻ nào sinh hay khắc Thể rõ ràng, nên khó đoán thời điểm."
        }
    }

    private fun ngay(h: Hanh) = Chi.entries.filter { it.hanh == h }.joinToString(", ") { it.ten }

    /** Số Hà Đồ của từng hành. */
    private fun so(h: Hanh) = when (h) {
        Hanh.THUY -> "1 và 6"
        Hanh.HOA -> "2 và 7"
        Hanh.MOC -> "3 và 8"
        Hanh.KIM -> "4 và 9"
        Hanh.THO -> "5 và 10"
    }
}
