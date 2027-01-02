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
import vn.hockinhdich.controller.SaoLuuController
import vn.hockinhdich.model.tuvi.KhoLaSo
import vn.hockinhdich.model.tuvi.NguoiSinh
import vn.hockinhdich.model.tuvi.TuyChon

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
        k.traLoi(1, true, nay); k.traLoi(2, false, nay); k.danhDauXong("mai-hoa-01", nay)
        val lai = KhoTienDo(f)
        assertEquals(2, lai.canOn(nay).first())
        assertTrue(1 !in lai.canOn(nay) && 1 in lai.canOn(nay.plusDays(1)))
        assertEquals(setOf("mai-hoa-01"), lai.baiXong)
        assertEquals(NgayHoc(bai = 1, the = 2, theMoi = 2), lai.trongNgay(nay))
    }

    @Test
    fun `moi ngay toi da tam the moi`() {
        val nay = LocalDate.of(2026, 12, 24)
        val k = KhoTienDo(File(tam.root, "tien-do.json"))
        k.canOn(nay).forEach { k.traLoi(it, true, nay) }
        assertEquals(emptyList<Int>(), k.canOn(nay))
        assertEquals((9..16).toList(), k.theMoi(8))
        assertEquals((1..16).toList(), k.canOn(nay.plusDays(1)))
    }

    @Test
    fun `chuoi ngay hoc tinh ca khi hom nay chua hoc`() {
        val nay = LocalDate.of(2027, 1, 2)
        val k = KhoTienDo(File(tam.root, "tien-do.json"))
        assertEquals(0, k.chuoiNgay(nay))
        for (lui in listOf(5L, 3L, 2L, 1L)) k.xongBoQuiz(ChuDeQuiz.TRON, 60, nay.minusDays(lui))
        assertEquals(3, k.chuoiNgay(nay))
        k.danhDauXong("nen-tang-01", nay)
        assertEquals(4, k.chuoiNgay(nay))
        assertEquals(0, k.chuoiNgay(nay.plusDays(2)))
    }

    /** File của bản 0.7: chưa có `ngay` và `thucTe`. */
    @Test
    fun `doc duoc du lieu ban cu`() {
        val f = File(tam.root, "tien-do.json").apply { writeText("""{"baiXong":["nen-tang-01"],"the":{"3":{"hop":2,"henOn":"2026-12-25"}},"dangQuiz":{},"diemQuiz":{"TRON":{"soLan":1,"caoNhat":80}}}""") }
        val k = KhoTienDo(f)
        assertEquals(setOf("nen-tang-01"), k.baiXong)
        assertEquals(80, k.diemQuiz.getValue(ChuDeQuiz.TRON).caoNhat)
        val n = File(tam.root, "nhat-ky.json").apply { writeText("""[{"id":5,"luc":"2026-12-24T10:00","cach":"DONG_XU","cauHoi":"a","viec":"DI_LAI","hao":"110010","dong":[2],"dungThan":"THE","ghiChu":""}]""") }
        assertEquals(null, KhoNhatKy(n).tatCa.single().thucTe)
    }

    @Test
    fun `sao luu roi gop sang may khac`() {
        val nay = LocalDate.of(2026, 12, 24)
        val luc = LocalDateTime.of(2026, 12, 24, 10, 0)
        val l = LuotGieo(1, luc, CachGieo.DONG_XU, "Có nên \"đi\"?", Viec.DI_LAI, "110010", listOf(2), DungThan.THE)
        val a = KhoNhatKy(File(tam.root, "a.json")).apply { them(l.copy(ghiChu = "máy A", thucTe = Muc.KHO)); them(l.copy(id = 3)) }
        val ta = KhoTienDo(File(tam.root, "ta.json")).apply { danhDauXong("nen-tang-01", nay); traLoi(1, true, nay); xongBoQuiz(ChuDeQuiz.TRON, 90, nay) }
        val chu = SaoLuu.ghi(GoiSaoLuu(a.tatCa, ta.tienDo), luc)

        val b = KhoNhatKy(File(tam.root, "b.json")).apply { them(l); them(l.copy(id = 2, ghiChu = "máy B")) }
        val tb = KhoTienDo(File(tam.root, "tb.json")).apply { danhDauXong("nen-tang-02", nay); traLoi(1, false, nay); traLoi(2, true, nay) }
        val c = SaoLuuController(b, tb, bayGio = { luc }) {}
        repeat(2) { c.nhan(chu) } // nhận hai lần cũng như một
        val sau = KhoNhatKy(File(tam.root, "b.json")).tatCa
        assertEquals(listOf(3L, 2L, 1L), sau.map { it.id })
        assertEquals(l.copy(ghiChu = "máy A", thucTe = Muc.KHO), sau.last())
        assertEquals("máy B", sau[1].ghiChu)
        val t = KhoTienDo(File(tam.root, "tb.json"))
        assertEquals(setOf("nen-tang-01", "nen-tang-02"), t.baiXong)
        assertEquals(The(1, nay.plusDays(1)), t.the.getValue(1))
        assertEquals(90, t.diemQuiz.getValue(ChuDeQuiz.TRON).caoNhat)
        assertEquals(NgayHoc(1, 2, 2, 1), t.trongNgay(nay))

        // File lạ hoặc hỏng thì không đụng tới dữ liệu
        val hao = chu.replace("110010", "11001x")
        for (x in listOf(null, "", "[]", "{}", """{"app":"khac"}""", chu.dropLast(5), hao, chu.replace("\"phienBan\":1", "\"phienBan\":9"), chu.replace("\"dong\":[2]", "\"dong\":[7]"))) {
            c.nhan(x)
            assertTrue("$x", c.thongBao!!.startsWith("File này không phải"))
        }
        assertEquals(sau, b.tatCa)
    }

    @Test
    fun `sao luu kem la so va bai tu vi`() {
        val nay = LocalDate.of(2027, 1, 2)
        fun may(x: String): Triple<KhoLaSo, KhoTienDo, SaoLuuController> {
            val ls = KhoLaSo(File(tam.root, "$x-ls.json"))
            val td = KhoTienDo(File(tam.root, "$x-tv.json"))
            val phan = listOf(
                PhanSaoLuu("laSoTuVi", "lá số Tử Vi", { ls.tatCa.size }, ls::xuat, ls::chuanBiGhep),
                PhanSaoLuu("tienDoTuVi", "bài Tử Vi đã xong", { td.baiXong.size }, td::xuat, td::chuanBiGhep),
            )
            return Triple(ls, td, SaoLuuController(KhoNhatKy(File(tam.root, "$x-nk.json")), KhoTienDo(File(tam.root, "$x-td.json")), phan) {})
        }
        val p = NguoiSinh(5, "Mẫu \"một\"", false, LocalDate.of(1988, 2, 29), 12, TuyChon(true, true))
        val (la, ta, a) = may("a")
        la.luu(p); la.luu(p.copy(id = 7, ten = "Bảy")); ta.danhDauXong("tu-vi-01", nay)
        val (lb, tb, b) = may("b")
        lb.luu(p.copy(ten = "Tên ở máy B"))
        val chu = a.noiDung()
        // Một phần hỏng thì cả file bị từ chối, không ghi nửa chừng
        b.nhan(chu.replace("1988-02-29", "1988-02-31"))
        assertEquals(1 to 0, lb.tatCa.size to tb.baiXong.size)
        repeat(2) { b.nhan(chu) }
        assertEquals(listOf("Bảy", "Tên ở máy B"), lb.tatCa.map { it.ten })
        assertEquals(setOf("tu-vi-01"), tb.baiXong)
        // File không có phần Tử Vi vẫn nhận được
        b.nhan(SaoLuu.ghi(GoiSaoLuu(emptyList(), TienDo()), LocalDateTime.of(2027, 1, 2, 9, 0)))
        assertTrue(b.thongBao!!.startsWith("Đã nhận file"))
        // Chủ đề quiz lạ của bản mới hơn thì bỏ qua, không hỏng cả file
        assertEquals(0, TienDo.tuJson(org.json.JSONObject("""{"baiXong":[],"diemQuiz":{"MON_MOI":{"soLan":1,"caoNhat":9}}}""")).diemQuiz.size)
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
