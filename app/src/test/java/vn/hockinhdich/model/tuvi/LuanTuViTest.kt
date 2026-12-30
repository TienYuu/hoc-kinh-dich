// Kiểm phần luận lá số: lá số mẫu khớp lời trong bài học, mọi lá số đều có đủ lời, ba mức ra cân nhau.
package vn.hockinhdich.model.tuvi

import java.io.File
import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.KhoNoiDung

class LuanTuViTest {
    private val kho = KhoTuVi(KhoNoiDung { File("src/main/assets/noi-dung/$it").readText() })
    private val luan = LuanTuVi(kho)
    private val mau = AnSao.lap(NguoiSinh(1, "", true, LocalDate.of(2000, 8, 24), 10))
    private fun ngauNhien(n: Int, r: Random = Random(7)) =
        List(n) { AnSao.lap(NguoiSinh(1, "", r.nextBoolean(), LocalDate.of(1930, 1, 1).plusDays(r.nextLong(36000)), r.nextInt(13))) }

    /** Các dữ kiện mà bài "Đọc một lá số từ đầu tới cuối" dựa vào. */
    @Test
    fun `la so mau dung nhu bai hoc`() {
        fun o(c: ChucNang) = mau.theo(c)
        assertEquals(setOf("Liêm Trinh", "Thiên Phủ"), o(ChucNang.MENH).chinhTinh.map { it.ten }.toSet())
        assertTrue(o(ChucNang.MENH).co("Tả Phù") && o(ChucNang.THIEN_DI).co("Hữu Bật") && o(ChucNang.THIEN_DI).co("Thất Sát"))
        assertTrue(o(ChucNang.TAI_BACH).let { it.co("Tử Vi") && it.triet && it.laThan })
        assertEquals(setOf("Vũ Khúc", "Thiên Tướng"), o(ChucNang.QUAN_LOC).chinhTinh.map { it.ten }.toSet())
        assertEquals(Hoa.QUYEN, o(ChucNang.QUAN_LOC).sao.first { it.ten == "Vũ Khúc" }.hoa)
        assertEquals(Hoa.KY, o(ChucNang.DIEN_TRACH).sao.first { it.ten == "Thiên Đồng" }.hoa)
        val chu = luan.tongLuan(mau).flatMap { it.cau }.joinToString("\n")
        assertTrue(chu, listOf("Thân ở Tài Bạch", "thuận lý", "Cục sinh Mệnh", "Tử Phủ Vũ Tướng").all { it in chu })
    }

    @Test
    fun `moi la so deu luan du va ba muc can nhau`() {
        val dem = HashMap<MucCung, Int>()
        val demNam = HashMap<MucCung, Int>()
        val cach = HashSet<String>()
        for (l in ngauNhien(3000)) {
            assertEquals(6, luan.tongLuan(l).size)
            cach += TimCachCuc.tim(l)
            for (c in luan.tatCa(l)) {
                dem[c.muc] = (dem[c.muc] ?: 0) + 1
                assertTrue(c.loiSao.isNotEmpty() && c.lyDo.isNotEmpty() && c.khuyen.isNotEmpty())
            }
            val v = luan.van(l, l.ngayAm.nam + 30)
            demNam[v.muc] = (demNam[v.muc] ?: 0) + 1
            assertEquals(31, v.han.tuoi)
        }
        println("Cung: $dem, năm: $demNam, cách chưa gặp: ${kho.cachCuc.keys - cach}")
        assertEquals(kho.cachCuc.keys, cach)
        for (m in MucCung.entries) assertTrue("$dem", dem.getValue(m) in 9000..15000)
    }

    /** Nơi mỗi cách cục có tên phải đúng sao, đúng cung. */
    @Test
    fun `khung chinh tinh dung luat doi xung`() {
        for (l in ngauNhien(500)) {
            assertEquals(14, l.cung.sumOf { it.chinhTinh.size })
            assertEquals(4, (l.cuaSao("Tử Vi").chi.ordinal + l.cuaSao("Thiên Phủ").chi.ordinal) % 12)
            assertEquals(4, l.cung.flatMap { it.sao }.count { it.hoa != null })
            assertEquals((0..11).toList(), l.cung.map { (it.daiVan - l.cuc.so) / 10 }.sorted())
            assertEquals(l.menh.chi.xung, l.theo(ChucNang.THIEN_DI).chi)
        }
        assertEquals(Chi.TUAT, mau.menh.chi)
    }

    @Test
    fun `du 22 bai hoc, moi bai co cau hoi`() {
        assertEquals(22, kho.baiHoc.size)
        assertTrue(kho.baiHoc.all { it.cauHoi.size >= 3 && it.noiDung.length > 300 })
    }
}
