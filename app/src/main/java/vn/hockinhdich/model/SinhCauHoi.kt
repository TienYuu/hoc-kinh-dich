// Sinh câu hỏi quiz từ dữ liệu quẻ và quy tắc tính, trộn với câu hỏi trong bài học.
package vn.hockinhdich.model

import kotlin.random.Random

enum class ChuDeQuiz(val ten: String, val moTa: String) {
    NHAN_QUE("Nhận mặt 64 quẻ", "Nhìn hình, nhìn tranh, nhớ ý chính"),
    NEN_TANG("Nền tảng", "Bát quái, ngũ hành, can chi"),
    MAI_HOA("Mai Hoa", "Lập quẻ, Thể và Dụng, mùa"),
    LUC_HAO("Lục Hào", "Lục thân, dụng thần, tháng và ngày"),
    NGUON_GOC("Nguồn gốc và chuyện xưa", "Lịch sử, đồ hình, chuyện bói trong Tả truyện"),
    TRON("Trộn tất cả", "Mỗi câu một chủ đề khác nhau"),
}

/** `hao` là hình quẻ cần vẽ, `tranh` là số quẻ cần vẽ tranh, `bai` là bài nên đọc lại khi sai. */
data class CauQuiz(
    val cau: CauHoi, val dang: String, val bai: String,
    val hao: String? = null, val dong: List<Int> = emptyList(), val tranh: Int? = null,
)

class SinhCauHoi(private val kho: KhoNoiDung, private val r: Random) {
    private val d = DangCauHoi(kho, r)

    private class Dang(val ten: String, val tao: () -> CauQuiz)

    /** Không lặp câu trong một bộ. [trongSo] cho biết dạng nào nên gặp nhiều hơn. */
    fun bo(chuDe: ChuDeQuiz, soCau: Int, trongSo: (String) -> Double = { 1.0 }): List<CauQuiz> {
        val ra = LinkedHashMap<String, CauQuiz>()
        val don = ChuDeQuiz.entries - ChuDeQuiz.TRON
        var lanThu = 0
        while (ra.size < soCau && lanThu++ < soCau * 50) {
            val cd = if (chuDe == ChuDeQuiz.TRON) don[ra.size % don.size] else chuDe
            val c = chonDang(cacDang.getValue(cd), trongSo).tao()
            ra.getOrPut("${c.cau.hoi}/${c.hao}/${c.dong}/${c.tranh}") { c }
        }
        return ra.values.shuffled(r)
    }

    private fun chonDang(ds: List<Dang>, trongSo: (String) -> Double): Dang {
        var x = r.nextDouble() * ds.sumOf { trongSo(it.ten) }
        return ds.firstOrNull { x -= trongSo(it.ten); x < 0 } ?: ds.last()
    }

    private val cacDang: Map<ChuDeQuiz, List<Dang>> = mapOf(
        ChuDeQuiz.NHAN_QUE to listOf(
            Dang("hinh-ten", d::hinhTen), Dang("tranh-ten", d::tranhTen), Dang("y-ten", d::yTen), Dang("ten-cach", d::tenCach),
            Dang("chu-quai", d::chuQuai), Dang("doi-hao", d::doiHao),
        ),
        ChuDeQuiz.NEN_TANG to listOf(
            Dang("quai-hinh", d::quaiHinh), Dang("quai-tuong", d::quaiTuong), Dang("quai-hanh", d::quaiHanh), Dang("sinh-khac", d::sinhKhac),
            Dang("chi-hanh", d::chiHanh), Dang("xung-hop", d::xungHop), Dang("gio", d::gio), trongBai("nen-tang"),
        ),
        ChuDeQuiz.MAI_HOA to listOf(
            Dang("the-dung", d::theDung), Dang("the-o-dau", d::theODau), Dang("lap-so", d::lapSo), Dang("chia-sau", d::chiaSau),
            Dang("mua", d::mua), trongBai("mai-hoa"),
        ),
        ChuDeQuiz.LUC_HAO to listOf(
            Dang("luc-than", d::lucThan), Dang("dung-than", d::dungThan), Dang("nguyen-ky", d::nguyenKy), Dang("tuan-khong", d::tuanKhong),
            Dang("nguyet-pha", d::nguyetPha), Dang("the-ung", d::theUng), Dang("luc-thu", d::lucThu), Dang("suc-thang", d::sucThang),
            Dang("hoa", d::hoa), trongBai("luc-hao"), trongBai("an-que"),
        ),
        ChuDeQuiz.NGUON_GOC to listOf(trongBai("nguon-goc"), trongBai("chuyen-xua"), trongBai("he-tu")),
    )

    private fun trongBai(nhom: String): Dang {
        val co by lazy { kho.baiHoc.filter { it.nhom == nhom }.flatMap { b -> b.cauHoi.filter { !it.rieng }.map { b.id to it } } }
        return Dang("bai-$nhom") {
            val (bai, c) = co.random(r)
            d.hoi("bai-$nhom", bai, c.hoi, c.phuongAn[c.dung], c.phuongAn, c.giaiThich)
        }
    }
}
