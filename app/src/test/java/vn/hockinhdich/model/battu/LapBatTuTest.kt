// So cách lập bốn trụ với 401 lá số của thư viện lunar_python (noi-dung/mau-bat-tu.json) và các chỗ giáp ranh.
package vn.hockinhdich.model.battu

import java.io.File
import java.time.LocalDate
import kotlin.math.abs
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.chuoi
import vn.hockinhdich.model.doiTuong

class LapBatTuTest {
    private val mau = JSONArray(File("../noi-dung/mau-bat-tu.json").readText()).doiTuong()

    @Test
    fun `khop thu vien lunar tren 401 la so`() {
        for (o in mau) {
            val luc = o.getString("luc")
            val (gio, phut) = luc.substringAfter(' ').split(":").map { it.toInt() }
            val b = LapBatTu.lap(SinhBatTu(1, "", o.getInt("nam") == 1, LocalDate.parse(luc.substringBefore(' ')), gio * 60 + phut, o.getInt("giu") == 1))
            assertEquals(luc, o.getJSONArray("tru").chuoi(), b.tru.map { it.canChi.toString() })
            assertEquals(luc, o.getJSONArray("khong").chuoi().toSet(), b.tuanKhong.map { it.ten }.toSet())
            val (ngay, cuoi) = b.tru.takeLast(2)
            assertEquals(luc, o.getJSONArray("than").chuoi(), listOf(cuoi.than!!.ten) + ngay.tang.map { it.than.ten } + cuoi.tang.map { it.than.ten })
            assertEquals(luc, o.getJSONArray("sinh").chuoi(), listOf(ngay.truongSinh, cuoi.truongSinh))
            val van = b.daiVan.take(8).map { it.canChi.toString() }
            assertEquals(luc, o.getJSONArray("van").chuoi(), van)
            val k = o.getJSONArray("khoi").let { a -> List(3) { a.getInt(it) } }
            // Hai bên tính giờ vào tiết lệch nhau vài phút, mỗi 12 phút thành một ngày khởi vận.
            val lech = abs((k[0] * 360 + k[1] * 30 + k[2]) - (b.khoiVan.nam * 360 + b.khoiVan.thang * 30 + b.khoiVan.ngay))
            assertTrue("$luc lệch $lech ngày khởi vận", lech <= 2)
        }
    }

    @Test
    fun `tru nam doi o Lap xuan chu khong o Tet`() {
        // Lập xuân 2024 lúc 15 giờ 27 ngày 4/2 theo giờ Việt Nam; Tết là 10/2.
        fun nam(ngay: Int, phut: Int) = LapBatTu.lap(SinhBatTu(1, "", true, LocalDate.of(2024, 2, ngay), phut))
        assertEquals("Quý Mão", nam(4, 15 * 60).truNam.canChi.toString())
        assertEquals("Giáp Thìn", nam(4, 16 * 60).truNam.canChi.toString())
        assertEquals("Bính Dần", nam(4, 16 * 60).truThang.canChi.toString())
        assertEquals(2023, nam(4, 15 * 60).namSinh)
        assertTrue(nam(4, 15 * 60).phutToiTiet < 45)
        assertEquals("Lập xuân", LapBatTu.tietTrongNgay(LocalDate.of(2024, 2, 4))!!.ten)
        assertEquals(null, LapBatTu.tietTrongNgay(LocalDate.of(2024, 2, 10)))
        assertEquals("Giáp Thìn", LapBatTu.lap(SinhBatTu(1, "", true, LocalDate.of(2024, 12, 31), 600)).truNam.canChi.toString())
    }

    @Test
    fun `sinh sau 23 gio va khong ro gio`() {
        val ngay = LocalDate.of(2000, 8, 24)
        val sang = LapBatTu.lap(SinhBatTu(1, "", true, ngay, 23 * 60 + 30))
        val giu = LapBatTu.lap(SinhBatTu(1, "", true, ngay, 23 * 60 + 30, giuNgay = true))
        assertEquals(listOf("Ất Mão", "Bính Tý"), sang.tru.takeLast(2).map { it.canChi.toString() })
        assertEquals(listOf("Giáp Dần", "Bính Tý"), giu.tru.takeLast(2).map { it.canChi.toString() })
        assertEquals(3, LapBatTu.lap(SinhBatTu(1, "", true, ngay, null)).tru.size)
    }

    @Test
    fun `thap than du muoi loai cho moi nhat chu`() {
        for (c in Can.entries) assertEquals(10, Can.entries.map { ThapThan.cua(c, it) }.toSet().size)
        assertEquals(ThapThan.CHINH_QUAN, ThapThan.cua(Can.GIAP, Can.TAN))
        assertEquals(ThapThan.THIEN_AN, ThapThan.cua(Can.GIAP, Can.NHAM))
    }
}
