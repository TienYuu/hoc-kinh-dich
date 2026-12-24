// Từng dạng câu hỏi quiz sinh ra từ dữ liệu quẻ và quy tắc tính; mỗi hàm tạo một câu ngẫu nhiên.
package vn.hockinhdich.model

import kotlin.random.Random

internal class DangCauHoi(private val kho: KhoNoiDung, private val r: Random) {
    /** Trộn đáp án đúng với tối đa ba đáp án sai khác nhau. */
    fun hoi(dang: String, bai: String, chu: String, dung: String, sai: Collection<String>, giai: String): CauQuiz {
        val pa = (sai.distinct().filter { it != dung }.shuffled(r).take(3) + dung).shuffled(r)
        return CauQuiz(CauHoi(chu, pa, pa.indexOf(dung), giai), dang, bai)
    }

    // Nhận mặt 64 quẻ

    private fun que(): QueTomTat = kho.mucLuc.random(r)

    private fun haiHinh(q: QueTomTat) = "Trên là ${TinhQue.quaiTren(q.hao).tuong.lowercase()}, dưới là ${TinhQue.quaiDuoi(q.hao).tuong.lowercase()}"

    /** Quẻ có chung quẻ trên hoặc quẻ dưới, dùng làm đáp án sai cho khó đoán mò. */
    private fun gan(q: QueTomTat) = kho.mucLuc.filter { it.so != q.so && (it.hao.take(3) == q.hao.take(3) || it.hao.drop(3) == q.hao.drop(3)) }.map { it.tenDayDu }

    fun hinhTen(): CauQuiz {
        val q = que()
        return hoi("hinh-ten", "nen-tang-12", "Đây là quẻ nào?", q.tenDayDu, gan(q), "${haiHinh(q)}: ${q.tenDayDu}. ${q.cauNho}").copy(hao = q.hao)
    }

    fun tranhTen(): CauQuiz {
        val q = que()
        val giai = "${kho.tranh(q.so)?.moTa.orEmpty()} ${q.tenDayDu}: ${q.cauNho}"
        return hoi("tranh-ten", "nen-tang-12", "Tranh này vẽ cho quẻ nào?", q.tenDayDu, kho.mucLuc.map { it.tenDayDu }, giai).copy(tranh = q.so)
    }

    fun yTen(): CauQuiz {
        val q = que()
        return hoi("y-ten", "nen-tang-12", "Câu này tóm ý của quẻ nào? \"${q.cauNho}\"", q.tenDayDu, kho.mucLuc.map { it.tenDayDu }, "${q.tenDayDu}. ${haiHinh(q)}.")
    }

    fun tenCach(): CauQuiz {
        val ds = kho.mucLuc.shuffled(r).take(4)
        val cach = ds.map { kho.que(it.so).cach.replaceFirstChar(Char::uppercase) }
        return hoi("ten-cach", "nen-tang-12", "Quẻ ${ds[0].ten} khuyên cư xử thế nào?", cach[0], cach, "${ds[0].tenDayDu}: ${ds[0].cauNho}")
    }

    private fun chuTen(q: Quai) = when (q) {
        Quai.CAN -> "Thiên"; Quai.DOAI -> "Trạch"; Quai.LY -> "Hỏa"; Quai.CHAN -> "Lôi"
        Quai.TON -> "Phong"; Quai.KHAM -> "Thủy"; Quai.CAN_NUI -> "Sơn"; Quai.KHON -> "Địa"
    }

    fun chuQuai(): CauQuiz {
        val q = kho.mucLuc.filter { it.hao.take(3) != it.hao.drop(3) }.random(r)
        val tren = r.nextBoolean()
        val x = if (tren) TinhQue.quaiTren(q.hao) else TinhQue.quaiDuoi(q.hao)
        return hoi(
            "chu-quai", "nen-tang-12", "Trong quẻ ${q.tenDayDu}, quẻ ${if (tren) "trên" else "dưới"} là quẻ đơn nào?", x.ten, Quai.entries.map { it.ten },
            "Tên quẻ đọc hình trên trước, hình dưới sau. Chữ ${chuTen(x)} chỉ ${x.tuong.lowercase()}, tức quẻ ${x.ten}.",
        )
    }

    fun doiHao(): CauQuiz {
        val q = que()
        val n = r.nextInt(1, 7)
        fun bien(i: Int) = kho.theoHao(TinhQue.doiHao(q.hao, listOf(i)))
        val doi = if (q.hao[n - 1] == '1') "đang dương đổi thành âm" else "đang âm đổi thành dương"
        return hoi(
            "doi-hao", "nen-tang-08", "Quẻ ${q.ten} có hào $n động thì biến thành quẻ nào?", bien(n).tenDayDu, (1..6).map { bien(it).tenDayDu },
            "Hào $n $doi. ${haiHinh(bien(n))}: ${bien(n).tenDayDu}.",
        ).copy(hao = q.hao, dong = listOf(n))
    }

    // Nền tảng

    private fun quai(): Quai = Quai.entries.random(r)

    fun quaiHinh(): CauQuiz {
        val q = quai()
        return hoi("quai-hinh", "nen-tang-02", "Đây là quẻ đơn nào?", q.ten, Quai.entries.map { it.ten }, "${q.ten} là ${q.tuong.lowercase()}, thuộc ${q.hanh.ten}.").copy(hao = q.hao)
    }

    fun quaiTuong(): CauQuiz {
        val q = quai()
        return hoi("quai-tuong", "nen-tang-02", "Quẻ ${q.ten} là hình ảnh của gì?", q.tuong, Quai.entries.map { it.tuong }, "${q.ten} là ${q.tuong.lowercase()}. Trong tên quẻ sáu hào, nó được gọi là ${chuTen(q)}.")
    }

    fun quaiHanh(): CauQuiz {
        val q = quai()
        return hoi("quai-hanh", "nen-tang-03", "Quẻ ${q.ten} thuộc hành nào?", q.hanh.ten, Hanh.entries.map { it.ten }, "${q.ten} là ${q.tuong.lowercase()}, thuộc ${q.hanh.ten}.")
    }

    fun sinhKhac(): CauQuiz {
        val h = Hanh.entries.random(r)
        val (chu, dung, giai) = when (r.nextInt(4)) {
            0 -> Triple("Hành nào sinh ra ${h.ten}?", h.me, "${h.me.ten} sinh ${h.ten}. $VONG_SINH")
            1 -> Triple("${h.ten} sinh ra hành nào?", h.sinh, "${h.ten} sinh ${h.sinh.ten}. $VONG_SINH")
            2 -> Triple("${h.ten} khắc hành nào?", h.khac, "${h.ten} khắc ${h.khac.ten}. $VONG_KHAC")
            else -> Hanh.entries.first { it.khac == h }.let { Triple("Hành nào khắc ${h.ten}?", it, "${it.ten} khắc ${h.ten}. $VONG_KHAC") }
        }
        return hoi("sinh-khac", "nen-tang-03", chu, dung.ten, Hanh.entries.map { it.ten }, giai)
    }

    fun chiHanh(): CauQuiz {
        val c = Chi.entries.random(r)
        val cung = Chi.entries.filter { it.hanh == c.hanh }.joinToString(", ") { it.ten }
        return hoi("chi-hanh", "nen-tang-10", "Chi ${c.ten} thuộc hành nào?", c.hanh.ten, Hanh.entries.map { it.ten }, "Các chi thuộc ${c.hanh.ten}: $cung.")
    }

    fun xungHop(): CauQuiz {
        val c = Chi.entries.random(r)
        val tatCa = Chi.entries.filter { it != c }.map { it.ten }
        return if (r.nextBoolean()) hoi("xung-hop", "luc-hao-06", "Chi nào xung với ${c.ten}?", c.xung.ten, tatCa, "${c.ten} và ${c.xung.ten} đối nhau, cách nhau sáu bậc trong vòng mười hai chi.")
        else hoi("xung-hop", "luc-hao-08", "Chi nào hợp với ${c.ten}?", c.hop.ten, tatCa, "${c.ten} hợp với ${c.hop.ten}. $LUC_HOP")
    }

    fun gio(): CauQuiz {
        val h = r.nextInt(24)
        val c = Chi.entries[(h + 1) / 2 % 12]
        return hoi("gio", "nen-tang-10", "$h giờ 30 là giờ gì?", c.ten, Chi.entries.map { it.ten }, "Giờ ${c.ten} từ ${(c.ordinal * 2 + 23) % 24} giờ đến ${c.ordinal * 2 + 1} giờ.")
    }

    // Mai Hoa

    fun theDung(): CauQuiz {
        val t = quai()
        val d = quai()
        val q = TheDung.xet(t.hanh, d.hanh)
        return hoi(
            "the-dung", "mai-hoa-04", "Thể là ${t.ten} (${t.hanh.ten}), Dụng là ${d.ten} (${d.hanh.ten}). Quan hệ là gì?", q.ten, TheDung.entries.map { it.ten },
            (if (q == TheDung.TY_HOA) "Hai quẻ cùng hành ${t.hanh.ten}" else quanHe(t.hanh, d.hanh)) + ". ${q.nghia}.",
        )
    }

    private fun quanHe(a: Hanh, b: Hanh) = when (b) {
        a -> "Cùng hành ${a.ten}"
        a.sinh -> "${a.ten} sinh ${b.ten}"
        a.khac -> "${a.ten} khắc ${b.ten}"
        a.me -> "${b.ten} sinh ${a.ten}"
        else -> "${b.ten} khắc ${a.ten}"
    }

    fun theODau(): CauQuiz {
        val q = kho.mucLuc.filter { it.hao.take(3) != it.hao.drop(3) }.random(r)
        val m = QueMaiHoa(q.hao, r.nextInt(1, 7))
        val (dungO, theO) = if (m.dong <= 3) "dưới" to "trên" else "trên" to "dưới"
        return hoi(
            "the-o-dau", "mai-hoa-04", "Quẻ ${q.tenDayDu}, hào ${m.dong} động. Quẻ đơn nào là Thể?", m.the.ten, listOf(m.dung.ten) + (Quai.entries - m.the - m.dung).shuffled(r).take(2).map { it.ten },
            "Hào ${m.dong} thuộc quẻ $dungO, nên ${m.dung.ten} là Dụng. Quẻ $theO không có hào động, ${m.the.ten} là Thể.",
        ).copy(hao = q.hao, dong = listOf(m.dong))
    }

    private fun chia(n: Int, m: Int) = if (n % m == 0) "$n chia hết cho $m nên lấy số $m" else "$n chia $m dư ${n % m}"

    fun lapSo(): CauQuiz {
        val a = r.nextInt(1, 41)
        val b = r.nextInt(1, 41)
        fun que(x: Int, y: Int) = kho.theoHao(Quai.theoSo(y).hao + Quai.theoSo(x).hao)
        return hoi(
            "lap-so", "mai-hoa-03", "Lấy số $a làm quẻ trên, số $b làm quẻ dưới. Được quẻ nào?", que(a, b).tenDayDu,
            listOf(que(b, a).tenDayDu, que(a + 1, b).tenDayDu, que(a, b + 1).tenDayDu, que(a + 2, b).tenDayDu, que(a, b + 3).tenDayDu),
            "${chia(a, 8)}, là ${Quai.theoSo(a).ten}. ${chia(b, 8)}, là ${Quai.theoSo(b).ten}.",
        )
    }

    fun chiaSau(): CauQuiz {
        val n = r.nextInt(7, 100)
        return hoi("chia-sau", "mai-hoa-01", "Tổng các số là $n thì hào nào động?", "Hào ${(n - 1) % 6 + 1}", (1..6).map { "Hào $it" }, "${chia(n, 6)}, là hào ${(n - 1) % 6 + 1}.")
    }

    fun mua(): CauQuiz {
        val t = Chi.entries.random(r)
        val q = quai()
        val v = VuongSuy.xet(q.hanh, t.hanh)
        return hoi("mua", "mai-hoa-05", "Tháng ${t.ten} thuộc ${t.hanh.ten}. Thể là ${q.ten} (${q.hanh.ten}) thì ở thế nào?", v.ten, VuongSuy.entries.map { it.ten }, "${quanHe(t.hanh, q.hanh)} nên gọi là ${v.ten.lowercase()}. $CACH_VUONG")
    }

    // Lục Hào

    fun lucThan(): CauQuiz {
        val ho = quai()
        val c = Chi.entries.random(r)
        val l = LucThan.xet(ho.hanh, c.hanh)
        return hoi("luc-than", "luc-hao-04", "Quẻ thuộc họ ${ho.ten} (${ho.hanh.ten}). Hào ${c.ten} (${c.hanh.ten}) là lục thân nào?", l.ten, LucThan.entries.map { it.ten }, "${quanHe(ho.hanh, c.hanh)}. $CACH_LUC_THAN")
    }

    fun dungThan(): CauQuiz {
        val (viec, d) = listOf(
            "tiền bạc, buôn bán" to DungThan.THE_TAI, "món đồ bị mất" to DungThan.THE_TAI, "việc làm, thăng chức" to DungThan.QUAN_QUY,
            "thi cử" to DungThan.PHU_MAU, "giấy tờ, hợp đồng" to DungThan.PHU_MAU, "nhà, xe" to DungThan.PHU_MAU, "sức khỏe của cha mẹ" to DungThan.PHU_MAU,
            "con cái" to DungThan.TU_TON, "con chó nhà mình" to DungThan.TU_TON, "anh em, bạn bè" to DungThan.HUYNH_DE,
            "chính bản thân mình" to DungThan.THE, "một đối tác chưa quen" to DungThan.UNG,
        ).random(r)
        return hoi("dung-than", "luc-hao-05", "Hỏi về $viec thì dụng thần là hào nào?", d.ten, DungThan.entries.map { it.ten }, "${d.ten} chỉ ${d.nghia}.")
    }

    fun nguyenKy(): CauQuiz {
        val h = Hanh.entries.random(r)
        val nguyen = r.nextBoolean()
        val dung = if (nguyen) h.me else Hanh.entries.first { it.khac == h }
        val giai = if (nguyen) "Nguyên thần là hào sinh cho dụng thần: ${dung.ten} sinh ${h.ten}." else "Kỵ thần là hào khắc dụng thần: ${dung.ten} khắc ${h.ten}."
        return hoi("nguyen-ky", "luc-hao-05", "Dụng thần thuộc ${h.ten}. Hào thuộc hành nào là ${if (nguyen) "nguyên thần" else "kỵ thần"}?", dung.ten, Hanh.entries.map { it.ten }, giai)
    }

    fun tuanKhong(): CauQuiz {
        fun ngay(i: Int) = CanChi(Can.entries[i % 10], Chi.entries[i % 12])
        fun trong(c: CanChi) = c.tuanKhong.joinToString(" và ") { it.ten }
        val i = r.nextInt(60)
        val ngay = ngay(i)
        return hoi("tuan-khong", "luc-hao-08", "Gieo ngày $ngay thì hai chi nào gặp tuần không?", trong(ngay), (0..5).map { trong(ngay(it * 10)) }, "Ngày $ngay thuộc tuần ${ngay(i - i % 10)}. Đếm đủ mười ngày thì còn thừa ${trong(ngay)}.")
    }

    fun nguyetPha(): CauQuiz {
        val t = Chi.entries.random(r)
        return hoi("nguyet-pha", "luc-hao-06", "Tháng ${t.ten} thì hào mang chi nào bị nguyệt phá?", t.xung.ten, Chi.entries.map { it.ten }, "Hào bị tháng xung là nguyệt phá. ${t.ten} xung ${t.xung.ten}.")
    }

    fun theUng(): CauQuiz {
        val n = r.nextInt(1, 7)
        return hoi("the-ung", "luc-hao-02", "Thế ở hào $n thì Ứng ở hào nào?", "Hào ${(n + 2) % 6 + 1}", (1..6).filter { it != n }.map { "Hào $it" }, "Ứng luôn cách Thế ba vị trí: 1 với 4, 2 với 5, 3 với 6.")
    }

    fun lucThu(): CauQuiz {
        val c = Can.entries.random(r)
        val t = LucThu.xet(c, 1)
        return hoi("luc-thu", "luc-hao-09", "Gieo ngày có can ${c.ten} thì hào 1 đi với con vật nào?", t.ten, LucThu.entries.map { it.ten }, "Ngày ${Can.entries.filter { LucThu.xet(it, 1) == t }.joinToString(", ") { it.ten }} khởi ${t.ten} ở hào 1, rồi đi lên theo thứ tự.")
    }

    /** Bỏ qua chi trùng, xung, hợp với tháng, vì những chi ấy có tên gọi riêng. */
    fun sucThang(): CauQuiz {
        val t = Chi.entries.random(r)
        val c = Chi.entries.filter { it != t && it != t.xung && it != t.hop }.random(r)
        val v = VuongSuy.xet(c.hanh, t.hanh)
        return hoi("suc-thang", "luc-hao-06", "Tháng ${t.ten} (${t.hanh.ten}). Hào ${c.ten} (${c.hanh.ten}) ở thế nào?", v.ten, VuongSuy.entries.map { it.ten }, "${quanHe(t.hanh, c.hanh)} nên gọi là ${v.ten.lowercase()}. $CACH_VUONG")
    }

    fun hoa(): CauQuiz {
        val c = Chi.entries.random(r)
        val cap = Chi.entries.mapNotNull { b ->
            when {
                c.tien == b -> Triple(b, HOA[0], "${b.ten} đứng sau ${c.ten} và cùng hành, lực tăng dần.")
                b.tien == c -> Triple(b, HOA[1], "${b.ten} đứng trước ${c.ten} và cùng hành, lực giảm dần.")
                b.hanh.sinh == c.hanh -> Triple(b, HOA[2], "${b.ten} thuộc ${b.hanh.ten}, quay lại sinh ${c.ten} thuộc ${c.hanh.ten}.")
                b.hanh.khac == c.hanh -> Triple(b, HOA[3], "${b.ten} thuộc ${b.hanh.ten}, quay lại khắc ${c.ten} thuộc ${c.hanh.ten}.")
                else -> null
            }
        }
        val loai = cap.map { it.second }.distinct().random(r)
        val (b, ten, giai) = cap.filter { it.second == loai }.random(r)
        return hoi("hoa", "luc-hao-07", "Hào ${c.ten} động, hóa ra ${b.ten}. Đó là gì?", ten, HOA, giai)
    }

    private companion object {
        val HOA = listOf("Tiến thần", "Thoái thần", "Hồi đầu sinh", "Hồi đầu khắc")
        const val VONG_SINH = "Vòng sinh: Mộc, Hỏa, Thổ, Kim, Thủy, rồi trở lại Mộc."
        const val VONG_KHAC = "Vòng khắc: Mộc, Thổ, Thủy, Hỏa, Kim, rồi trở lại Mộc."
        const val LUC_HOP = "Sáu cặp hợp: Tý Sửu, Dần Hợi, Mão Tuất, Thìn Dậu, Tỵ Thân, Ngọ Mùi."
        const val CACH_VUONG = "Cùng hành với tháng là vượng, được tháng sinh là tướng, sinh cho tháng là hưu, khắc tháng là tù, bị tháng khắc là tử."
        const val CACH_LUC_THAN = "Cùng hành với họ là Huynh Đệ, họ sinh ra là Tử Tôn, họ khắc là Thê Tài, khắc họ là Quan Quỷ, sinh ra họ là Phụ Mẫu."
    }
}
