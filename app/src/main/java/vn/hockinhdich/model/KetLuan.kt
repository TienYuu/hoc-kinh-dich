// Kiểu dữ liệu chung của phần luận quẻ: việc hỏi, dụng thần, ý luận có điểm, kết luận.
package vn.hockinhdich.model

/** `ten` phải trùng tên việc trong phần gợi ý của 64 quẻ. */
enum class Viec(val ten: String, val dungThan: DungThan) {
    HIEN_TAI("Tình thế hiện tại", DungThan.THE), TUONG_LAI("Tương lai", DungThan.THE),
    SU_NGHIEP("Sự nghiệp", DungThan.QUAN_QUY), HOC_TAP("Học tập", DungThan.PHU_MAU),
    TIEN_BAC("Tiền bạc", DungThan.THE_TAI), TINH_CAM("Tình cảm", DungThan.UNG),
    CON_CAI("Con cái", DungThan.TU_TON), SUC_KHOE("Sức khỏe", DungThan.THE),
    DI_LAI("Đi lại", DungThan.THE), TRANH_CHAP("Tranh chấp", DungThan.THE),
    NHA_CUA("Nhà cửa", DungThan.PHU_MAU), TIM_DO("Tìm đồ mất", DungThan.THE_TAI),
    GIAY_TO("Giấy tờ", DungThan.PHU_MAU),
}

enum class DungThan(val ten: String, val nghia: String, val lucThan: LucThan?) {
    THE("Thế", "bản thân", null),
    UNG("Ứng", "người kia, đối tác", null),
    PHU_MAU("Phụ Mẫu", "cha mẹ, nhà, giấy tờ, học hành", LucThan.PHU_MAU),
    HUYNH_DE("Huynh Đệ", "anh em, bạn bè", LucThan.HUYNH_DE),
    TU_TON("Tử Tôn", "con cái, thú nuôi", LucThan.TU_TON),
    THE_TAI("Thê Tài", "tiền, hàng hóa, vợ hoặc bạn gái", LucThan.THE_TAI),
    QUAN_QUY("Quan Quỷ", "công việc, chức vụ, chồng hoặc bạn trai", LucThan.QUAN_QUY),
}

/** Mức app chấm, cũng dùng để ghi việc thật diễn ra thế nào ([tenThucTe]). */
enum class Muc(val ten: String, val tenThucTe: String) {
    THUAN("Thuận", "Thuận lợi"), TRUNG("Lưng chừng", "Nửa được nửa không"), KHO("Khó", "Trắc trở");

    fun doiChieu(thucTe: Muc): DoiChieu = DoiChieu.entries[kotlin.math.abs(ordinal - thucTe.ordinal)]

    companion object {
        /** Hai mốc chọn sao cho gieo ngẫu nhiên thì ba mức ra gần đều nhau. */
        const val TU_THUAN = 2
        const val DEN_KHO = -3

        fun theoDiem(tong: Int): Muc = if (tong >= TU_THUAN) THUAN else if (tong > DEN_KHO) TRUNG else KHO
    }
}

/** Lời luận so với việc thật; thứ tự là số bậc chênh nhau. */
enum class DoiChieu(val ten: String) { KHOP("Khớp"), LECH("Lệch một bậc"), NGUOC("Ngược hẳn") }

/** Nhóm lý do, để màn hình xếp các ý theo thứ tự luận. */
enum class Nhom(val ten: String) {
    SUC("Sức của dụng thần"), DONG("Các hào đang động"), CA_QUE("Cả quẻ, Thế và Ứng"), VIEC("Riêng việc này")
}

/** Một lý do trong lời luận. Điểm dương là giúp, âm là cản, 0 là thông tin thêm. */
data class YLuan(val diem: Int, val chu: String, val nhom: Nhom = Nhom.SUC)

data class KetLuan(val muc: Muc, val tomTat: String, val lyDo: List<YLuan>, val thoiGian: String) {
    val tongDiem: Int get() = lyDo.sumOf { it.diem }
}
