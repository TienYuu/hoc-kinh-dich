// Kiểu dữ liệu của lá số Bát Tự: người sinh, bốn trụ, tàng can, thập thần, đại vận. Không phụ thuộc Android.
package vn.hockinhdich.model.battu

import java.time.LocalDate
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.Hanh

val Can.hanh: Hanh get() = Hanh.entries[ordinal / 2]
val Can.duong: Boolean get() = ordinal % 2 == 0
val Can.han: String get() = "甲乙丙丁戊己庚辛壬癸"[ordinal].toString()
val Chi.han: String get() = "子丑寅卯辰巳午未申酉戌亥"[ordinal].toString()

/** Năm nhóm thập thần, xếp theo quan hệ với nhật chủ: cùng hành, mình sinh, mình khắc, khắc mình, sinh mình. */
enum class NhomThan(val ten: String) {
    TY("Tỷ Kiếp"), THUC("Thực Thương"), TAI("Tài"), QUAN("Quan Sát"), AN("Ấn");

    /** Hành của nhóm này đối với một nhật chủ. */
    fun hanh(nhatChu: Hanh): Hanh = Hanh.entries[(nhatChu.ordinal + ordinal) % 5]

    companion object {
        fun cua(nhatChu: Hanh, h: Hanh): NhomThan = entries[(h.ordinal - nhatChu.ordinal).mod(5)]
    }
}

/** Mỗi nhóm có hai thần, thần đứng trước là cùng âm dương với nhật chủ. */
enum class ThapThan(val ten: String, val han: String, val nhom: NhomThan) {
    TY_KIEN("Tỷ Kiên", "比肩", NhomThan.TY), KIEP_TAI("Kiếp Tài", "劫財", NhomThan.TY),
    THUC_THAN("Thực Thần", "食神", NhomThan.THUC), THUONG_QUAN("Thương Quan", "傷官", NhomThan.THUC),
    THIEN_TAI("Thiên Tài", "偏財", NhomThan.TAI), CHINH_TAI("Chính Tài", "正財", NhomThan.TAI),
    THAT_SAT("Thất Sát", "七殺", NhomThan.QUAN), CHINH_QUAN("Chính Quan", "正官", NhomThan.QUAN),
    THIEN_AN("Thiên Ấn", "偏印", NhomThan.AN), CHINH_AN("Chính Ấn", "正印", NhomThan.AN);

    companion object {
        fun cua(nhatChu: Can, c: Can): ThapThan =
            entries[NhomThan.cua(nhatChu.hanh, c.hanh).ordinal * 2 + if (nhatChu.duong == c.duong) 0 else 1]
    }
}

enum class ViTri(val ten: String) { NAM("Năm"), THANG("Tháng"), NGAY("Ngày"), GIO("Giờ") }

/** Can ẩn trong chi; [phan] là tỉ lệ phần trăm app gán khi cân lực. */
data class TangCan(val can: Can, val than: ThapThan, val phan: Int)

data class Tru(
    val viTri: ViTri, val canChi: CanChi, /** null ở trụ ngày, vì can ngày chính là mình. */ val than: ThapThan?, val tang: List<TangCan>,
    val truongSinh: String, val napAm: String,
) {
    val can: Can get() = canChi.can
    val chi: Chi get() = canChi.chi
}

/** [phut] là phút trong ngày theo giờ Việt Nam, null khi không rõ giờ sinh. */
data class SinhBatTu(
    val id: Long, val ten: String, val nam: Boolean, val ngay: LocalDate, val phut: Int?,
    /** Sinh từ 23 giờ tới nửa đêm mà vẫn giữ trụ ngày của hôm ấy; mặc định là sang ngày sau. */
    val giuNgay: Boolean = false,
)

/** [tu] là năm dương lịch bắt đầu vận. */
data class DaiVan(val canChi: CanChi, val tu: Int) {
    val den: Int get() = tu + 9
}

/** Tuổi vào đại vận đầu tiên, ba ngày tính thành một năm. */
data class KhoiVan(val nam: Int, val thang: Int, val ngay: Int, val ngayVao: LocalDate)

class BatTu(
    val nguoi: SinhBatTu, /** Ba trụ khi không rõ giờ sinh. */ val tru: List<Tru>, val thuan: Boolean, val khoiVan: KhoiVan, val daiVan: List<DaiVan>,
    val tietTruoc: Tiet, val tietSau: Tiet, /** Số phút tới tiết gần nhất. */ val phutToiTiet: Int,
) {
    val nhatChu: Can get() = truNgay.can
    val truNam: Tru get() = tru[0]
    val truThang: Tru get() = tru[1]
    val truNgay: Tru get() = tru[2]

    /** Chi ngày và chi năm đều có thể làm gốc tra, nên để lộ tuần không của trụ ngày ở đây. */
    val tuanKhong: List<Chi> get() = truNgay.canChi.tuanKhong

    /** Năm can chi của người sinh, đổi ở Lập xuân nên có thể lùi một năm so với năm dương lịch. */
    val namSinh: Int get() = if (nguoi.ngay.monthValue <= 2 && truNam.canChi != LapBatTu.canChiNam(nguoi.ngay.year)) nguoi.ngay.year - 1 else nguoi.ngay.year

    fun tuoi(nam: Int): Int = nam - namSinh + 1
    fun vanCua(nam: Int): DaiVan? = daiVan.find { nam in it.tu..it.den }
}
