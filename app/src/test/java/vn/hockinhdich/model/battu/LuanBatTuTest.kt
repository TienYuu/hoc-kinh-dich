// Kiểm phần luận Bát Tự: lá số mẫu khớp lời trong bài học, mọi lá số đều có đủ lời, ba mức ra cân nhau.
package vn.hockinhdich.model.battu

import java.io.File
import java.time.LocalDate
import kotlin.random.Random
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.hockinhdich.model.Hanh
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.tuvi.MucCung

class LuanBatTuTest {
    private val kho = KhoBatTu(KhoNoiDung { File("src/main/assets/noi-dung/$it").readText() })
    private val luan = LuanBatTu(kho)
    private fun ngauNhien(n: Int, r: Random = Random(7)) = List(n) {
        LapBatTu.lap(SinhBatTu(1, "", r.nextBoolean(), LocalDate.of(1930, 1, 1).plusDays(r.nextLong(36000)), if (it % 10 == 0) null else r.nextInt(1440)))
    }

    @Test
    fun `moi la so deu luan du va cac muc can nhau`() {
        val suc = HashMap<SucNhatChu, Int>()
        val cach = HashMap<String, Int>()
        val sat = HashMap<String, Int>()
        val quanHe = HashSet<LoaiQuanHe>()
        val van = HashMap<MucCung, Int>()
        val nam = HashMap<MucCung, Int>()
        for (b in ngauNhien(3000)) {
            val c = CanDoi(b)
            suc.merge(c.suc, 1, Int::plus); cach.merge(c.cach, 1, Int::plus)
            ThanSat.tim(b.tru).keys.forEach { sat.merge(it, 1, Int::plus) }
            quanHe += TimQuanHe.tim(b.tru).map { it.loai }
            val chu = luan.tongLuan(b)
            assertEquals(10, chu.size)
            assertTrue(chu.all { d -> d.cau.isNotEmpty() && d.cau.all { it.isNotBlank() } })
            b.tru.forEach { assertEquals(3, luan.tru(b, it.viTri).size) }
            b.daiVan.forEach { van.merge(luan.daiVan(b, it).muc, 1, Int::plus) }
            for (x in 20..29) nam.merge(luan.nam(b, b.namSinh + x).muc, 1, Int::plus)
            assertTrue(c.phanHanh.values.sum() in 97..103)
        }
        println("Sức: $suc\nCách: $cach\nThần sát: $sat\nVận: $van\nNăm: $nam")
        assertEquals(LoaiQuanHe.entries.toSet(), quanHe)
        assertEquals(kho.tenCach, cach.keys)
        assertEquals(kho.thanSat.keys, sat.keys)
        for (m in MucCung.entries) {
            assertTrue("$van", van.getValue(m) in 7500..13000)
            assertTrue("$nam", nam.getValue(m) in 7500..13000)
        }
    }

    /** Các dữ kiện mà bài học dựa vào khi nhắc tới lá số mẫu. */
    @Test
    fun `la so mau dung nhu bai hoc`() {
        val b = LapBatTu.lap(SinhBatTu(0, "", false, LocalDate.of(1996, 6, 17), 20 * 60 + 30))
        assertEquals("Bính Tý, Giáp Ngọ, Ất Dậu, Bính Tuất", b.tru.joinToString { it.canChi.toString() })
        val c = CanDoi(b)
        assertEquals(21, c.phanDo.toInt().let { if (c.phanDo - it >= 0.5) it + 1 else it })
        assertTrue(!c.dacLenh && c.re.isEmpty() && c.dacThe == 1 && c.suc == SucNhatChu.NHUOC && c.cach == "Thực Thần cách")
        assertEquals(listOf(Hanh.THUY, Hanh.MOC, Hanh.HOA, Hanh.THUY), c.dungThan.run { listOf(dung, hy, ky, dieuHau) })
        assertEquals(Hanh.HOA, c.phanHanh.maxBy { it.value }.key)
        assertEquals(Hanh.THUY, c.phanHanh.minBy { it.value }.key)
        assertEquals(setOf(LoaiQuanHe.LUC_XUNG, LoaiQuanHe.BAN_HOP, LoaiQuanHe.LUC_HAI), TimQuanHe.tim(b.tru).map { it.loai }.toSet())
        assertTrue(!b.thuan && b.khoiVan.nam == 4 && b.daiVan.first().tu == 2000)
        assertEquals(listOf("Quý Tỵ", "Nhâm Thìn", "Tân Mão"), b.daiVan.take(3).map { it.canChi.toString() })
        assertEquals(MucCung.GANG, luan.nam(b, 2026).muc)
    }

    @Test
    fun `du 24 bai hoc, luu va ghep la so`() {
        assertEquals(24, kho.baiHoc.size)
        assertTrue(kho.baiHoc.all { it.cauHoi.size >= 3 && it.noiDung.length > 300 })
        val f = File.createTempFile("bat-tu", ".json").apply { delete(); deleteOnExit() }
        val a = SinhBatTu(1, "A", true, LocalDate.of(1990, 1, 2), null)
        val b = SinhBatTu(2, "B", false, LocalDate.of(1991, 3, 4), 1439, giuNgay = true)
        KhoSinhBatTu(f).apply { luu(a); luu(b) }
        val k = KhoSinhBatTu(f)
        assertEquals(listOf(b, a), k.tatCa)
        val goi = JSONObject().put("x", k.xuat())
        k.xoa(1); k.chuanBiGhep(goi, "x")()
        assertEquals(listOf(b, a), k.tatCa)
    }
}
