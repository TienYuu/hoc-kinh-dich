// Kiểm lịch âm Việt Nam, can chi ngày, tiết khí bằng các mốc đã biết.
package vn.hockinhdich.model

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class LichAmTest {
    private fun am(n: Int, t: Int, d: Int) = LichAm.doiSangAm(LocalDate.of(n, t, d)).let { Triple(it.ngay, it.thang, it.nam) to it.nhuan }

    @Test
    fun `mung mot Tet`() {
        val tet = listOf("2023-01-22", "2024-02-10", "2025-01-29", "2026-02-17", "2027-02-06", "2028-01-26",
            "2007-02-17", "1985-01-21", "2030-02-02")  // 1985, 2007, 2030: khác lịch Trung Quốc
        for (s in tet) {
            val d = LocalDate.parse(s)
            assertEquals(s, NgayAm(1, 1, d.year, false), LichAm.doiSangAm(d))
        }
    }

    @Test
    fun `thang nhuan`() {
        assertEquals(Triple(1, 2, 2023) to true, am(2023, 3, 22))
        assertEquals(Triple(1, 6, 2025) to true, am(2025, 7, 25))
    }

    @Test
    fun `can chi`() {
        assertEquals("Mậu Ngọ", LichAm.canChiNgay(LocalDate.of(2000, 1, 1)).toString())
        assertEquals("Bính Ngọ", LichAm.doiSangAm(LocalDate.of(2026, 6, 1)).canChiNam.toString())
    }

    @Test
    fun `tiet khi doi thang`() {
        // Lập xuân 2026 rơi vào khoảng 3 giờ sáng 4/2, giờ Việt Nam.
        assertEquals(Chi.SUU, LichAm.chiThangTiet(LocalDateTime.of(2026, 2, 4, 1, 0)))
        assertEquals(Chi.DAN, LichAm.chiThangTiet(LocalDateTime.of(2026, 2, 4, 6, 0)))
        assertEquals(Chi.TY, LichAm.chiThangTiet(LocalDateTime.of(2026, 12, 24, 10, 0)))
    }

    @Test
    fun `sau 23 gio sang ngay moi`() {
        val truoc = LichAm.thoiDiem(LocalDateTime.of(2026, 12, 24, 22, 59))
        val sau = LichAm.thoiDiem(LocalDateTime.of(2026, 12, 24, 23, 0))
        assertEquals(Chi.HOI, truoc.chiGio)
        assertEquals(Chi.TY, sau.chiGio)
        assertEquals(LichAm.canChiNgay(LocalDate.of(2026, 12, 25)), sau.canChiNgay)
    }
}
