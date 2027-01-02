// Quiz: câu nào cũng phải có đúng một đáp án đúng, không lặp; kết quả được lưu; ví dụ trong bài khớp bộ luận.
package vn.hockinhdich.model

import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import vn.hockinhdich.controller.QuizController
import vn.hockinhdich.controller.TinhKetQua

class QuizTest {
    @get:Rule
    val tam = TemporaryFolder()
    private val kho = KhoNoiDung { File("src/main/assets/noi-dung/$it").readText() }

    @Test
    fun `moi cau co phuong an khac nhau va du loi giai`() {
        val dang = mutableSetOf<String>()
        for (hat in 1..40) for (cd in ChuDeQuiz.entries) {
            val bo = SinhCauHoi(kho, Random(hat)).bo(cd, 20)
            assertEquals("$cd", 20, bo.size)
            assertEquals("$cd", 20, bo.map { listOf(it.cau.hoi, it.hao, it.dong, it.tranh) }.toSet().size)
            for (q in bo) {
                val c = q.cau
                dang += q.dang
                assertEquals("$c", c.phuongAn.size, c.phuongAn.toSet().size)
                assertTrue("$c", c.phuongAn.size in 2..4 && c.dung in c.phuongAn.indices && c.phuongAn.all { it.isNotBlank() })
                assertTrue("$c", c.giaiThich.length > 5 && "null" !in c.giaiThich)
                assertFalse("$c", c.hoi.startsWith("Trong ví dụ"))
                kho.bai(q.bai)
            }
        }
        assertEquals("$dang", 6 + 8 + 6 + 11 + 3, dang.size)
    }

    /** Dò lại đáp án bằng cách tính khác với cách đã sinh ra câu hỏi. */
    @Test
    fun `dap an dung khi tinh lai`() {
        val d = DangCauHoi(kho, Random(5))
        fun CauQuiz.dung() = cau.phuongAn[cau.dung]
        repeat(300) {
            d.tuanKhong().let { q ->
                val (can, chi) = q.cau.hoi.removePrefix("Gieo ngày ").split(" ").take(2)
                // Đi ngược về ngày Giáp, đếm mười ngày, hai chi không được gọi tên là trống.
                val lui = Can.theoTen(can).ordinal
                val co = (0..9).map { Chi.entries[(Chi.theoTen(chi).ordinal - lui + it).mod(12)] }
                assertEquals(q.cau.hoi, Chi.entries.filter { it !in co }.map { it.ten }.toSet(), q.dung().split(" và ").toSet())
            }
            d.lapSo().let { q ->
                val (a, b) = Regex("\\d+").findAll(q.cau.hoi).map { it.value.toInt() }.toList()
                assertEquals(q.cau.hoi, kho.theoHao(MaiHoa.theoHaiSo(a, b).ban).tenDayDu, q.dung())
            }
            d.theODau().let { q ->
                val duoi = q.dong.single() <= 3
                val the = if (duoi) q.hao!!.drop(3) else q.hao!!.take(3)
                assertEquals(q.cau.hoi, Quai.theoHao(the).ten, q.dung())
            }
            d.gio().let { q ->
                val h = q.cau.hoi.substringBefore(" giờ").toInt()
                assertEquals(LichAm.thoiDiem(java.time.LocalDateTime.of(2026, 5, 5, h, 30)).chiGio.ten, q.dung())
            }
        }
    }

    @Test
    fun `cham diem luu lai va lam lai cau sai`() {
        val f = File(tam.root, "tien-do.json")
        f.writeText("""{"baiXong":["mai-hoa-01"],"the":{}}""") // file của bản cũ, chưa có quiz
        val c = QuizController(kho, KhoTienDo(f), Random(3))
        c.soCau = 5
        c.batDau(ChuDeQuiz.LUC_HAO)
        repeat(5) { i ->
            val q = c.cauDangHoi!!
            c.tiep() // chưa trả lời thì chưa sang câu
            assertEquals(i, c.viTri)
            c.chon(if (i < 3) q.cau.dung else (q.cau.dung + 1) % q.cau.phuongAn.size)
            c.chon(q.cau.dung) // chọn lại không đổi kết quả
            c.tiep()
        }
        assertFalse(c.dangLam)
        assertEquals(3, c.soDung)
        assertEquals(DiemQuiz(1, 60), c.diemCua(ChuDeQuiz.LUC_HAO))
        c.lamLaiCauSai()
        assertEquals(2, c.bo.size)
        repeat(2) { c.chon(c.cauDangHoi!!.cau.dung); c.tiep() }
        val lai = KhoTienDo(f)
        assertEquals(mapOf(ChuDeQuiz.LUC_HAO to DiemQuiz(1, 60)), lai.diemQuiz)
        assertEquals(5 to 2, lai.dangQuiz.values.sumOf { it.dung } to lai.dangQuiz.values.sumOf { it.sai })
        assertEquals(setOf("mai-hoa-01"), lai.baiXong)
    }

    @Test
    fun `dang hay sai thi gap nhieu hon`() {
        val s = SinhCauHoi(kho, Random(1))
        fun soLan(trongSo: Double) = (1..60).sumOf { s.bo(ChuDeQuiz.MAI_HOA, 10) { if (it == "lap-so") trongSo else 1.0 }.count { q -> q.dang == "lap-so" } }
        assertTrue(soLan(4.0) > soLan(1.0) * 1.5)
    }

    /** Lời giảng của bài ví dụ viết theo kết quả này; đổi quy tắc luận mà lệch thì phải sửa bài. */
    @Test
    fun `que mau trong bai khop voi bo luan`() {
        val co = kho.baiHoc.filter { it.gieo != null }
        assertEquals(15, co.size)
        for (b in co) {
            val k = TinhKetQua(kho).tinh(b.gieo!!.luot)
            assertEquals(b.tieuDe, b.gieo!!.mongDoi, k.luan.muc)
            if (k.maiHoa != null && k.luot.cach == CachGieo.MAI_HOA_GIO) assertEquals(k.maiHoa, MaiHoa.theoThoiDiem(k.thoiDiem))
        }
        assertEquals("Phong Sơn Tiệm", TinhKetQua(kho).tinh(kho.bai("thuc-hanh-06").gieo!!.luot).ho.tenDayDu)
        assertEquals(MaiHoa.theoHaiSo(10, 12), TinhKetQua(kho).tinh(kho.bai("thuc-hanh-06").gieo!!.luot).maiHoa)
        assertNull(kho.bai("thuc-hanh-01").loiGiai)
        assertTrue(kho.baiHoc.none { "!" in it.noiDung.lines().filter { d -> d.startsWith("!") }.joinToString("").replace(Regex("!(bang|luan|tranh [\\d,]+)"), "") })
    }
}
