// Kiểm ngày dương lịch và đổi ngày âm sang dương, dùng cho ô nhập ngày sinh.
package vn.hockinhdich.model

import java.time.LocalDate

object LichDoi {
    /** null khi không có ngày ấy, ví dụ 30 tháng 2. */
    fun duong(nam: Int, thang: Int, ngay: Int): LocalDate? {
        val nhuan = nam % 4 == 0 && nam % 100 != 0 || nam % 400 == 0
        val dai = when (thang) { 2 -> if (nhuan) 29 else 28; 4, 6, 9, 11 -> 30; else -> 31 }
        return if (thang in 1..12 && ngay in 1..dai) LocalDate.of(nam, thang, ngay) else null
    }

    /** null khi tháng ấy không nhuận, hoặc tháng thiếu không có ngày 30. */
    fun duongTuAm(a: NgayAm): LocalDate? {
        // Mồng 1 tháng t âm rơi sớm nhất khoảng 20 ngày sau đầu tháng dương cùng số.
        val dau = LocalDate.of(a.nam, 1, 20).plusDays((a.thang - 1) * 29L + a.ngay - 1)
        return (0L..75L).map(dau::plusDays).firstOrNull { LichAm.doiSangAm(it) == a }
    }
}
