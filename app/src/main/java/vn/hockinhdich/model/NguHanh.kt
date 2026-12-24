// Ngũ hành, can chi, tám quẻ đơn và các quan hệ sinh, khắc, xung, hợp. Không phụ thuộc Android.
package vn.hockinhdich.model

enum class Hanh(val ten: String) {
    MOC("Mộc"), HOA("Hỏa"), THO("Thổ"), KIM("Kim"), THUY("Thủy");

    /** Hành mà hành này sinh ra. */
    val sinh: Hanh get() = entries[(ordinal + 1) % 5]

    /** Hành mà hành này khắc. */
    val khac: Hanh get() = entries[(ordinal + 2) % 5]

    /** Hành sinh ra hành này. */
    val me: Hanh get() = entries[(ordinal + 4) % 5]
}

enum class Can(val ten: String) {
    GIAP("Giáp"), AT("Ất"), BINH("Bính"), DINH("Đinh"), MAU("Mậu"),
    KY("Kỷ"), CANH("Canh"), TAN("Tân"), NHAM("Nhâm"), QUY("Quý");

    companion object {
        fun theoTen(ten: String): Can = entries.first { it.ten == ten }
    }
}

enum class Chi(val ten: String, val hanh: Hanh) {
    TY("Tý", Hanh.THUY), SUU("Sửu", Hanh.THO), DAN("Dần", Hanh.MOC), MAO("Mão", Hanh.MOC),
    THIN("Thìn", Hanh.THO), TI("Tỵ", Hanh.HOA), NGO("Ngọ", Hanh.HOA), MUI("Mùi", Hanh.THO),
    THAN("Thân", Hanh.KIM), DAU("Dậu", Hanh.KIM), TUAT("Tuất", Hanh.THO), HOI("Hợi", Hanh.THUY);

    /** Số của chi: Tý 1 đến Hợi 12. */
    val so: Int get() = ordinal + 1
    val xung: Chi get() = entries[(ordinal + 6) % 12]
    val hop: Chi get() = entries[(13 - ordinal) % 12]

    /** Chi kế tiếp cùng hành, dùng để xét tiến thần và thoái thần. */
    val tien: Chi?
        get() = when (this) {
            DAN -> MAO; TI -> NGO; THAN -> DAU; HOI -> TY
            SUU -> THIN; THIN -> MUI; MUI -> TUAT; TUAT -> SUU
            else -> null
        }

    companion object {
        fun theoTen(ten: String): Chi = entries.first { it.ten == ten }
    }
}

data class CanChi(val can: Can, val chi: Chi) {
    override fun toString() = "${can.ten} ${chi.ten}"

    /** Hai chi trống của tuần chứa can chi này. */
    val tuanKhong: List<Chi>
        get() {
            val dau = (chi.ordinal - can.ordinal + 12) % 12
            return listOf(Chi.entries[(dau + 10) % 12], Chi.entries[(dau + 11) % 12])
        }
}

/** Tám quẻ đơn theo thứ tự tiên thiên. `hao` viết từ dưới lên, 1 là dương. */
enum class Quai(
    val ten: String, val hao: String, val hanh: Hanh, val tuong: String,
    val nguoi: String, val coThe: String, val huong: String,
) {
    CAN("Càn", "111", Hanh.KIM, "Trời", "Cha, người lớn tuổi", "Đầu", "Tây bắc"),
    DOAI("Đoài", "110", Hanh.KIM, "Đầm", "Thiếu nữ", "Miệng", "Tây"),
    LY("Ly", "101", Hanh.HOA, "Lửa", "Con gái giữa", "Mắt", "Nam"),
    CHAN("Chấn", "100", Hanh.MOC, "Sấm", "Con trai cả", "Chân", "Đông"),
    TON("Tốn", "011", Hanh.MOC, "Gió", "Con gái cả", "Đùi", "Đông nam"),
    KHAM("Khảm", "010", Hanh.THUY, "Nước", "Con trai giữa", "Tai", "Bắc"),
    CAN_NUI("Cấn", "001", Hanh.THO, "Núi", "Con trai út", "Tay", "Đông bắc"),
    KHON("Khôn", "000", Hanh.THO, "Đất", "Mẹ", "Bụng", "Tây nam");

    companion object {
        fun theoHao(hao: String): Quai = entries.first { it.hao == hao }

        /** Số bất kỳ chia 8 lấy dư, dư 0 là Khôn. */
        fun theoSo(so: Int): Quai = entries[(so - 1).mod(8)]
    }
}

/** Sức của một hành trong tháng. */
enum class VuongSuy(val ten: String) {
    VUONG("Vượng"), TUONG("Tướng"), HUU("Hưu"), TU("Tù"), TUR("Tử");

    val coLuc: Boolean get() = this == VUONG || this == TUONG

    companion object {
        fun xet(hanh: Hanh, hanhThang: Hanh): VuongSuy = when (hanhThang) {
            hanh -> VUONG
            hanh.me -> TUONG
            hanh.sinh -> HUU
            hanh.khac -> TU
            else -> TUR
        }
    }
}
