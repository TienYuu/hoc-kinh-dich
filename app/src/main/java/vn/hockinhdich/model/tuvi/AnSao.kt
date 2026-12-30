// An sao Tử Vi theo lối phổ biến ở Việt Nam (Tử Vi Đẩu Số Tân Biên); mọi vị trí tính bằng số cung, Tý là 0, Hợi là 11.
package vn.hockinhdich.model.tuvi

import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.Hanh
import vn.hockinhdich.model.LichAm

object AnSao {
    val CHINH_TINH = listOf(
        "Tử Vi", "Thiên Cơ", "Thái Dương", "Vũ Khúc", "Thiên Đồng", "Liêm Trinh", "Thiên Phủ",
        "Thái Âm", "Tham Lang", "Cự Môn", "Thiên Tướng", "Thiên Lương", "Thất Sát", "Phá Quân",
    )
    private val THAI_TUE = listOf("Thái Tuế", "Thiếu Dương", "Tang Môn", "Thiếu Âm", "Quan Phù", "Tử Phù", "Tuế Phá", "Long Đức", "Bạch Hổ", "Phúc Đức", "Điếu Khách", "Trực Phù")
    private val BAC_SI = listOf("Bác Sĩ", "Lực Sĩ", "Thanh Long", "Tiểu Hao", "Tướng Quân", "Tấu Thư", "Phi Liêm", "Hỷ Thần", "Bệnh Phù", "Đại Hao", "Phục Binh", "Quan Phủ")
    val TRANG_SINH = listOf("Tràng Sinh", "Mộc Dục", "Quan Đới", "Lâm Quan", "Đế Vượng", "Suy", "Bệnh", "Tử", "Mộ", "Tuyệt", "Thai", "Dưỡng")

    /** Nạp âm của 60 hoa giáp, mỗi tên ứng với hai năm liền nhau. */
    private val NAP_AM = listOf(
        "Hải Trung Kim", "Lư Trung Hỏa", "Đại Lâm Mộc", "Lộ Bàng Thổ", "Kiếm Phong Kim", "Sơn Đầu Hỏa", "Giản Hạ Thủy", "Thành Đầu Thổ", "Bạch Lạp Kim", "Dương Liễu Mộc",
        "Tuyền Trung Thủy", "Ốc Thượng Thổ", "Tích Lịch Hỏa", "Tùng Bách Mộc", "Trường Lưu Thủy", "Sa Trung Kim", "Sơn Hạ Hỏa", "Bình Địa Mộc", "Bích Thượng Thổ", "Kim Bạch Kim",
        "Phú Đăng Hỏa", "Thiên Hà Thủy", "Đại Trạch Thổ", "Thoa Xuyến Kim", "Tang Đố Mộc", "Đại Khê Thủy", "Sa Trung Thổ", "Thiên Thượng Hỏa", "Thạch Lựu Mộc", "Đại Hải Thủy",
    )

    /** Độ sáng của 14 chính tinh từ Tý tới Hợi, theo bảng Việt Nam. */
    private val SANG = mapOf(
        "Tử Vi" to "BĐMBVMMĐMBVB", "Liêm Trinh" to "VĐVHMHVĐVHMH", "Thiên Đồng" to "VHMĐHĐHHMHHĐ", "Vũ Khúc" to "VMVĐMHVMVĐMH",
        "Thái Dương" to "HĐVVVMMĐHHHH", "Thiên Cơ" to "ĐĐHMMVĐĐVMMH", "Thiên Phủ" to "MBMBVĐMĐMBVĐ", "Thái Âm" to "VĐHHHHHĐVMMM",
        "Tham Lang" to "HMĐHVHHMĐHVH", "Cự Môn" to "VHVMHHVHĐMHĐ", "Thiên Tướng" to "VĐMHVĐVĐMHVĐ", "Thiên Lương" to "VĐVVMHMĐVHMH",
        "Thất Sát" to "MĐMHHVMĐMHHV", "Phá Quân" to "MVHHĐHMVHHĐH",
    )

    /** Phụ tinh có phân đắc, hãm: các cung đắc, ngoài ra là hãm. */
    private val DAC: Map<String, Set<Int>> = buildMap {
        for (s in listOf("Kình Dương", "Đà La")) put(s, setOf(1, 4, 7, 10))
        for (s in listOf("Địa Không", "Địa Kiếp")) put(s, setOf(2, 5, 8, 11))
        for (s in listOf("Hỏa Tinh", "Linh Tinh")) put(s, setOf(2, 3, 4, 5, 6))
        for (s in listOf("Văn Xương", "Văn Khúc")) put(s, setOf(1, 4, 5, 7, 10, 11))
    }

    private val TU_HOA = listOf(
        "Liêm Trinh,Phá Quân,Vũ Khúc,Thái Dương", "Thiên Cơ,Thiên Lương,Tử Vi,Thái Âm", "Thiên Đồng,Thiên Cơ,Văn Xương,Liêm Trinh",
        "Thái Âm,Thiên Đồng,Thiên Cơ,Cự Môn", "Tham Lang,Thái Âm,Hữu Bật,Thiên Cơ", "Vũ Khúc,Tham Lang,Thiên Lương,Văn Khúc",
        "Thái Dương,Vũ Khúc,Thái Âm,Thiên Đồng", "Cự Môn,Thái Dương,Văn Khúc,Văn Xương", "Thiên Lương,Tử Vi,Tả Phù,Vũ Khúc", "Phá Quân,Cự Môn,Thái Âm,Tham Lang",
    ).map { it.split(",") }
    private val LOC_TON = listOf(2, 3, 5, 6, 5, 6, 8, 9, 11, 0)

    fun napAm(cc: CanChi): String {
        // Số thứ tự trong vòng 60: chia 10 dư can, chia 12 dư chi.
        val so = (0 until 60).first { it % 10 == cc.can.ordinal && it % 12 == cc.chi.ordinal }
        return NAP_AM[so / 2]
    }

    fun hanhNapAm(ten: String): Hanh = Hanh.entries.first { ten.endsWith(it.ten) }

    /** Can của cung theo phép ngũ hổ độn; Tý, Sửu là hai cung cuối của năm. */
    fun canCung(canNam: Can, chi: Int): Can = Can.entries[(canNam.ordinal % 5 * 2 + 2 + (chi + 10) % 12) % 10]

    fun menh(g: Goc): Int = (g.thang + 1 - g.gio.ordinal).mod(12)
    fun than(g: Goc): Int = (g.thang + 1 + g.gio.ordinal).mod(12)

    fun cuc(g: Goc): Cuc {
        val m = menh(g)
        val hanh = hanhNapAm(napAm(CanChi(canCung(g.namSinh.can, m), Chi.entries[m])))
        return Cuc.entries.first { it.hanh == hanh }
    }

    fun tuVi(cuc: Int, ngay: Int): Int {
        val thuong = (ngay + cuc - 1) / cuc
        val muon = thuong * cuc - ngay
        return (1 + thuong + if (muon % 2 == 0) muon else -muon).mod(12)
    }

    /** Vị trí mọi sao, kể cả chính tinh. */
    fun viTri(g: Goc): Map<String, Int> {
        val s = LinkedHashMap<String, Int>()
        fun dat(ten: String, cung: Int) { s[ten] = cung.mod(12) }
        val c = g.namSinh.can.ordinal
        val n = g.namSinh.chi.ordinal
        val t = g.thang - 1
        val h = g.gio.ordinal
        val d = g.ngay

        val tv = tuVi(cuc(g).so, d)
        listOf("Tử Vi" to 0, "Thiên Cơ" to 1, "Thái Dương" to 3, "Vũ Khúc" to 4, "Thiên Đồng" to 5, "Liêm Trinh" to 8).forEach { (x, i) -> dat(x, tv - i) }
        listOf("Thiên Phủ" to 0, "Thái Âm" to 1, "Tham Lang" to 2, "Cự Môn" to 3, "Thiên Tướng" to 4, "Thiên Lương" to 5, "Thất Sát" to 6, "Phá Quân" to 10)
            .forEach { (x, i) -> dat(x, 4 - tv + i) }

        // Theo tháng và giờ
        dat("Tả Phù", 4 + t); dat("Hữu Bật", 10 - t)
        dat("Văn Xương", 10 - h); dat("Văn Khúc", 4 + h)
        dat("Thiên Khôi", listOf(1, 0, 11, 11, 1, 0, 6, 6, 3, 3)[c]); dat("Thiên Việt", listOf(7, 8, 9, 9, 7, 8, 2, 2, 5, 5)[c])
        val loc = LOC_TON[c]
        dat("Lộc Tồn", loc); dat("Kình Dương", loc + 1); dat("Đà La", loc - 1)
        dat("Địa Không", 11 - h); dat("Địa Kiếp", 11 + h)
        // Nhóm tam hợp của năm sinh: 0 Thân Tý Thìn, 1 Tỵ Dậu Sửu, 2 Dần Ngọ Tuất, 3 Hợi Mão Mùi
        val tam = n % 4
        dat("Hỏa Tinh", listOf(2, 3, 1, 9)[tam] + g.chieu * h)
        dat("Linh Tinh", listOf(10, 10, 3, 10)[tam] - g.chieu * h)
        dat("Thiên Mã", 2 - 3 * tam); dat("Hoa Cái", 4 - 3 * tam); dat("Đào Hoa", 9 - 3 * tam); dat("Kiếp Sát", 5 - 3 * tam)
        dat("Hồng Loan", 3 - n); dat("Thiên Hỷ", 9 - n)
        dat("Thiên Hình", 9 + t); dat("Thiên Riêu", 1 + t); dat("Thiên Y", 1 + t); dat("Thiên Giải", 8 + t); dat("Địa Giải", 7 + t)
        dat("Thai Phụ", 6 + h); dat("Phong Cáo", 2 + h)

        // Theo ngày
        dat("Tam Thai", 4 + t + d - 1); dat("Bát Tọa", 10 - t - d + 1)
        dat("Ân Quang", 10 - h + d - 2); dat("Thiên Quý", 4 + h - d + 2)

        // Theo can năm
        dat("Quốc Ấn", loc + 8); dat("Đường Phù", loc - 7)
        dat("Thiên Quan", listOf(7, 4, 5, 2, 3, 9, 11, 9, 10, 6)[c]); dat("Thiên Phúc", listOf(9, 8, 0, 11, 3, 2, 6, 5, 6, 5)[c])
        dat("Thiên Trù", listOf(5, 6, 0, 5, 6, 8, 2, 6, 9, 10)[c]); dat("Văn Tinh", listOf(5, 6, 8, 9, 8, 9, 11, 0, 2, 3)[c])
        dat("Lưu Hà", listOf(9, 10, 7, 4, 5, 6, 8, 3, 11, 2)[c])
        BAC_SI.forEachIndexed { i, x -> dat(x, loc + i * g.chieu) }

        // Theo chi năm
        THAI_TUE.forEachIndexed { i, x -> dat(x, n + i) }
        dat("Thiên Không", n + 1)
        dat("Long Trì", 4 + n); dat("Phượng Các", 10 - n); dat("Giải Thần", 10 - n)
        dat("Thiên Khốc", 6 - n); dat("Thiên Hư", 6 + n); dat("Thiên Đức", 9 + n); dat("Nguyệt Đức", 5 + n)
        dat("Phá Toái", listOf(5, 1, 9)[n % 3])
        val mua = (n + 1) % 12 / 3 // 0 Hợi Tý Sửu, 1 Dần Mão Thìn, 2 Tỵ Ngọ Mùi, 3 Thân Dậu Tuất
        dat("Cô Thần", 2 + 3 * mua); dat("Quả Tú", 10 + 3 * mua)

        // Theo Mệnh, Thân và sao đứng yên
        val m = menh(g)
        dat("Thiên Tài", m + n); dat("Thiên Thọ", than(g) + n); dat("Thiên Thương", m + 5); dat("Thiên Sứ", m + 7)
        dat("Thiên La", 4); dat("Địa Võng", 10); dat("Đẩu Quân", n - t + h)
        return s
    }

    fun tuHoa(can: Can, canhAmKy: Boolean = false): Map<String, Hoa> {
        val ds = if (can == Can.CANH && canhAmKy) listOf("Thái Dương", "Vũ Khúc", "Thiên Đồng", "Thái Âm") else TU_HOA[can.ordinal]
        return ds.zip(Hoa.entries).toMap()
    }

    fun triet(can: Can): Set<Int> = (8 - 2 * (can.ordinal % 5)).let { setOf(it, it + 1) }

    fun trangSinh(cuc: Cuc, chieu: Int, cung: Int): String {
        val khoi = when (cuc) { Cuc.THUY, Cuc.THO -> 8; Cuc.MOC -> 11; Cuc.KIM -> 5; Cuc.HOA -> 2 }
        return TRANG_SINH[((cung - khoi) * chieu).mod(12)]
    }

    fun doSang(sao: String, cung: Int): DoSang? =
        SANG[sao]?.let { b -> DoSang.entries.first { it.chu == b[cung].toString() } } ?: DAC[sao]?.let { if (cung in it) DoSang.DAC else DoSang.HAM }

    fun goc(p: NguoiSinh): Goc {
        // Từ 23 giờ tính sang ngày hôm sau, giống phần gieo quẻ.
        val am = LichAm.doiSangAm(if (p.gio == 12) p.ngay.plusDays(1) else p.ngay)
        val sangThang = am.nhuan && p.tuyChon.nhuanChiaDoi && am.ngay > 15
        return Goc(am.canChiNam, if (sangThang) am.thang % 12 + 1 else am.thang, am.ngay, Chi.entries[p.gio % 12], p.nam)
    }

    fun lap(p: NguoiSinh): LaSo {
        val g = goc(p)
        val m = menh(g)
        val t = than(g)
        val cuc = cuc(g)
        val hoa = tuHoa(g.namSinh.can, p.tuyChon.canhAmKy)
        val theoCung = viTri(g).entries.groupBy({ it.value }) { (ten, cung) -> SaoAn(ten, ten in CHINH_TINH, doSang(ten, cung), hoa[ten]) }
        val tuan = g.namSinh.tuanKhong.map { it.ordinal }
        val triet = triet(g.namSinh.can)
        val cung = (0 until 12).map { i ->
            Cung(
                Chi.entries[i], canCung(g.namSinh.can, i), ChucNang.entries[(i - m).mod(12)], i == t, theoCung[i].orEmpty(),
                trangSinh(cuc, g.chieu, i), i in tuan, i in triet, cuc.so + 10 * ((i - m) * g.chieu).mod(12),
            )
        }
        val nap = napAm(g.namSinh)
        val am = LichAm.doiSangAm(if (p.gio == 12) p.ngay.plusDays(1) else p.ngay)
        return LaSo(p, am, g, cuc, nap, hanhNapAm(nap), cung)
    }
}
