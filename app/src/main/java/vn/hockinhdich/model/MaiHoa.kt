// Lập quẻ Mai Hoa theo thời gian hoặc theo hai số, xác định Thể và Dụng.
package vn.hockinhdich.model

enum class TheDung(val ten: String, val nghia: String) {
    DUNG_SINH_THE("Dụng sinh Thể", "Rất thuận, được giúp"),
    TY_HOA("Tỷ hòa", "Thuận, hợp nhau"),
    THE_KHAC_DUNG("Thể khắc Dụng", "Được, nhưng tốn sức"),
    THE_SINH_DUNG("Thể sinh Dụng", "Hao tổn, phải cho đi"),
    DUNG_KHAC_THE("Dụng khắc Thể", "Bất lợi, bị ép");

    companion object {
        fun xet(the: Hanh, dung: Hanh): TheDung = when (dung) {
            the -> TY_HOA
            the.me -> DUNG_SINH_THE
            the.sinh -> THE_SINH_DUNG
            the.khac -> THE_KHAC_DUNG
            else -> DUNG_KHAC_THE
        }
    }
}

/** Quẻ Mai Hoa. Hào động nằm ở quẻ đơn nào thì quẻ đơn đó là Dụng. */
data class QueMaiHoa(val ban: String, val dong: Int) {
    val ho: String get() = TinhQue.queHo(ban)
    val bien: String get() = TinhQue.doiHao(ban, listOf(dong))
    private val dungODuoi: Boolean get() = dong <= 3
    val the: Quai get() = if (dungODuoi) TinhQue.quaiTren(ban) else TinhQue.quaiDuoi(ban)
    val dung: Quai get() = if (dungODuoi) TinhQue.quaiDuoi(ban) else TinhQue.quaiTren(ban)

    /** Quẻ đơn mà Dụng biến thành. */
    val dungBien: Quai get() = if (dungODuoi) TinhQue.quaiDuoi(bien) else TinhQue.quaiTren(bien)
    val quanHe: TheDung get() = TheDung.xet(the.hanh, dung.hanh)
}

object MaiHoa {
    fun lap(soTren: Int, soDuoi: Int, tong: Int): QueMaiHoa =
        QueMaiHoa(Quai.theoSo(soDuoi).hao + Quai.theoSo(soTren).hao, (tong - 1).mod(6) + 1)

    fun theoHaiSo(soTren: Int, soDuoi: Int): QueMaiHoa =
        // Rút gọn trước khi cộng để số rất lớn không tràn.
        lap(soTren, soDuoi, soTren % 6 + soDuoi % 6)

    fun theoThoiGian(chiNam: Chi, thang: Int, ngay: Int, chiGio: Chi): QueMaiHoa {
        val tren = chiNam.so + thang + ngay
        return lap(tren, tren + chiGio.so, tren + chiGio.so)
    }

    fun theoThoiDiem(td: ThoiDiem): QueMaiHoa =
        theoThoiGian(td.ngayAm.canChiNam.chi, td.ngayAm.thang, td.ngayAm.ngay, td.chiGio)
}
