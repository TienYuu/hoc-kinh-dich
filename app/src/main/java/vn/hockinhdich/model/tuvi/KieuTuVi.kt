// Kiểu dữ liệu của lá số Tử Vi: người sinh, mười hai cung, sao đã an, cục, bản mệnh. Không phụ thuộc Android.
package vn.hockinhdich.model.tuvi

import java.time.LocalDate
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.Hanh
import vn.hockinhdich.model.NgayAm

/** Mười hai cung chức năng, xếp thuận chiều kim đồng hồ kể từ Mệnh. */
enum class ChucNang(val ten: String) {
    MENH("Mệnh"), PHU_MAU("Phụ Mẫu"), PHUC_DUC("Phúc Đức"), DIEN_TRACH("Điền Trạch"), QUAN_LOC("Quan Lộc"), NO_BOC("Nô Bộc"),
    THIEN_DI("Thiên Di"), TAT_ACH("Tật Ách"), TAI_BACH("Tài Bạch"), TU_TUC("Tử Tức"), PHU_THE("Phu Thê"), HUYNH_DE("Huynh Đệ")
}

enum class DoSang(val ten: String, val chu: String) {
    MIEU("miếu", "M"), VUONG("vượng", "V"), DAC("đắc", "Đ"), BINH("bình", "B"), HAM("hãm", "H");

    val sang: Boolean get() = this == MIEU || this == VUONG || this == DAC
}

enum class Hoa(val ten: String) { LOC("Hóa Lộc"), QUYEN("Hóa Quyền"), KHOA("Hóa Khoa"), KY("Hóa Kỵ") }

enum class Cuc(val ten: String, val so: Int, val hanh: Hanh) {
    THUY("Thủy nhị cục", 2, Hanh.THUY), MOC("Mộc tam cục", 3, Hanh.MOC), KIM("Kim tứ cục", 4, Hanh.KIM),
    THO("Thổ ngũ cục", 5, Hanh.THO), HOA("Hỏa lục cục", 6, Hanh.HOA)
}

/** [sang] null là sao không xét sáng hãm ở app này. */
data class SaoAn(val ten: String, val chinh: Boolean, val sang: DoSang?, val hoa: Hoa?)

data class Cung(
    val chi: Chi, val can: Can, val chucNang: ChucNang, val laThan: Boolean, val sao: List<SaoAn>,
    val trangSinh: String, val tuan: Boolean, val triet: Boolean,
    /** Tuổi âm bắt đầu đại vận mười năm ở cung này. */
    val daiVan: Int,
) {
    val chinhTinh: List<SaoAn> get() = sao.filter { it.chinh }
    val phuTinh: List<SaoAn> get() = sao.filter { !it.chinh }
    fun co(ten: String): Boolean = sao.any { it.ten == ten }
}

/** Hai chỗ các sách khác nhau mà người dùng chọn được. */
data class TuyChon(
    /** Sinh sau ngày 15 của tháng nhuận thì tính sang tháng sau. */
    val nhuanChiaDoi: Boolean = false,
    /** Tuổi Canh: Thiên Đồng hóa Khoa, Thái Âm hóa Kỵ; mặc định là ngược lại. */
    val canhAmKy: Boolean = false,
)

/** [gio] là số thứ tự khoảng giờ: 0 là 0 giờ tới 1 giờ, 1 là giờ Sửu... 11 là giờ Hợi, 12 là 23 giờ tới nửa đêm. */
data class NguoiSinh(
    val id: Long, val ten: String, val nam: Boolean, val ngay: LocalDate, val gio: Int, val tuyChon: TuyChon = TuyChon(),
)

/** Dữ kiện đủ để an sao, đã đổi sang âm lịch. [thang] đã xét tháng nhuận. */
data class Goc(val namSinh: CanChi, val thang: Int, val ngay: Int, val gio: Chi, val nam: Boolean) {
    val duong: Boolean get() = namSinh.can.ordinal % 2 == 0

    /** Dương nam, Âm nữ đi thuận (1); Âm nam, Dương nữ đi nghịch (-1). */
    val chieu: Int get() = if (duong == nam) 1 else -1
    val amDuong: String get() = (if (duong) "Dương" else "Âm") + if (nam) " nam" else " nữ"
}

class LaSo(
    val nguoi: NguoiSinh, val ngayAm: NgayAm, val goc: Goc, val cuc: Cuc, val banMenh: String, val hanhMenh: Hanh,
    /** Xếp theo địa chi, từ Tý tới Hợi. */
    val cung: List<Cung>,
) {
    val menh: Cung get() = theo(ChucNang.MENH)
    val than: Cung get() = cung.first { it.laThan }

    fun theo(c: ChucNang): Cung = cung.first { it.chucNang == c }
    fun cuaSao(ten: String): Cung = cung.first { it.co(ten) }
    fun xungChieu(c: Cung): Cung = cung[c.chi.xung.ordinal]
    fun tamHop(c: Cung): List<Cung> = listOf(4, 8).map { cung[(c.chi.ordinal + it) % 12] }

    /** Tam phương tứ chính: cung đang xem, hai cung tam hợp và cung xung chiếu. */
    fun tuChinh(c: Cung): List<Cung> = listOf(c) + tamHop(c) + xungChieu(c)
}
