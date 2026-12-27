// Kiểm lưu và đọc lại nhật ký, tiến độ học, tranh, lời chú và lời Dịch lâm.
package vn.hockinhdich.model

import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class KhoTest {
    @get:Rule
    val tam = TemporaryFolder()

    @Test
    fun `nhat ky luu va doc lai`() {
        val f = File(tam.root, "a/nhat-ky.json")
        val l = LuotGieo(1, LocalDateTime.of(2026, 12, 24, 10, 0), CachGieo.DONG_XU, "Có nên \"đi\"?", Viec.DI_LAI, "110010", listOf(2), DungThan.THE)
        KhoNhatKy(f).apply { them(l); them(l.copy(id = 2)); sua(l.copy(ghiChu = "đúng")); xoa(2) }
        assertEquals(listOf(l.copy(ghiChu = "đúng")), KhoNhatKy(f).tatCa)
    }

    @Test
    fun `file hong thi giu ban sao`() {
        val f = File(tam.root, "nhat-ky.json").apply { writeText("{hỏng") }
        assertTrue(KhoNhatKy(f).tatCa.isEmpty())
        assertEquals("{hỏng", File(f.path + ".loi").readText())
    }

    @Test
    fun `the ghi nho gian dan`() {
        val f = File(tam.root, "tien-do.json")
        val nay = LocalDate.of(2026, 12, 24)
        val k = KhoTienDo(f)
        assertEquals((1..8).toList(), k.canOn(nay))
        k.traLoi(1, true, nay); k.traLoi(2, false, nay); k.danhDauXong("mai-hoa-01")
        val lai = KhoTienDo(f)
        assertEquals(2, lai.canOn(nay).first())
        assertTrue(1 !in lai.canOn(nay) && 1 in lai.canOn(nay.plusDays(1)))
        assertEquals(setOf("mai-hoa-01"), lai.baiXong)
    }

    @Test
    fun `tranh doc duoc va dung khoa mau`() {
        fun moi(ds: List<HinhVe>): List<HinhVe> = ds.flatMap { h -> h.trong?.let(::moi) ?: listOf(h) }
        val co = kho.mucLuc.mapNotNull { q -> kho.tranh(q.so)?.let { q.so to it } }
        assertTrue(co.map { it.first }.size == 64)
        for ((so, t) in co) {
            val ds = moi(t.hinh)
            assertTrue("$so", t.moTa.length > 20 && ds.size > 5 && ds.all { it.to != null || it.ke != null })
            assertTrue("$so", ds.flatMap { listOfNotNull(it.to, it.ke) }.all { it in "nds" })
        }
    }

    @Test
    fun `loi chu Trinh Di, Chu Hy va Dich lam du cho moi que`() {
        val cacLoi = kho.mucLuc.flatMap { q -> listOf(kho.que(q.so).loiQue) + kho.que(q.so).loiHao }
        assertEquals(448, cacLoi.size)
        assertEquals(4, cacLoi.count { it.trinhDi.isEmpty() })
        assertEquals(4, cacLoi.count { it.chuHy.isEmpty() })
        val lam = (1..64).flatMap { kho.dichLam(it) }
        assertEquals(4096, lam.size)
        assertTrue(lam.all { it.han.length >= 10 && it.dich.length > 15 })
    }
}
