// So phần tính Kotlin với bộ tính tham chiếu Python (noi-dung/mau-*.json) và với dữ liệu 64 quẻ.
package vn.hockinhdich.model

import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Thư mục gốc dự án, dù test chạy từ gốc hay từ app/. */
internal val goc: File = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "noi-dung").isDirectory }
internal val kho = KhoNoiDung { File(goc, "app/src/main/assets/noi-dung/$it").readText() }

class DoiChieuTest {
    private fun mau(ten: String) = JSONArray(File(goc, "noi-dung/$ten").readText()).doiTuong()

    private fun soLucHao(o: JSONObject) {
        val v = o.getJSONArray("vao")
        val r = o.getJSONObject("ra")
        val dong = v.getJSONArray(1).let { a -> List(a.length()) { a.getInt(it) } }
        val b = LucHao.lap(v.getString(0), dong, CanChi(Can.theoTen(v.getString(2)), Chi.theoTen(v.getString(3))), Chi.theoTen(v.getString(4)))
        val noi = v.toString()
        assertEquals(noi, r.getString("ho"), b.ho.ten)
        assertEquals(noi, r.getString("theHe"), b.theHe)
        assertEquals(noi, r.getInt("the") to r.getInt("ung"), b.the to b.ung)
        assertEquals(noi, r.getString("bien"), b.queBien)
        assertEquals(noi, r.getJSONArray("tuanKhong").chuoi(), b.ngay.tuanKhong.map { it.ten })
        r.getJSONArray("hao").doiTuong().zip(b.cacHao) { m, h ->
            assertEquals(noi, "${m.getString("can")} ${m.getString("chi")}", h.canChi.toString())
            assertEquals(noi, m.getString("hanh"), h.hanh.ten)
            assertEquals(noi, m.getString("lucThan"), h.lucThan.ten)
            assertEquals(noi, m.getString("lucThu"), h.lucThu.ten)
            assertEquals(noi, m.getString("vuongSuy"), h.vuongSuy.ten)
            assertEquals(noi, m.getBoolean("khong"), h.tuanKhong)
            assertEquals(noi, m.getBoolean("nguyetPha"), h.nguyetPha)
            assertEquals(noi, m.getBoolean("dong"), h.dong)
            m.optJSONObject("bien")?.let {
                assertEquals(noi, "${it.getString("can")} ${it.getString("chi")}", h.bien!!.canChi.toString())
                assertEquals(noi, it.getString("lucThan"), h.bien!!.lucThan.ten)
            }
        }
    }

    @Test
    fun `Luc Hao khop ban tham chieu`() {
        val ds = mau("mau-luc-hao.json")
        assertEquals(64, ds.size)
        ds.forEach(::soLucHao)
    }

    @Test
    fun `vi du trong bai hoc`() {
        for (o in mau("mau-kiem-thu.json")) {
            val v = o.getJSONArray("vao")
            if (o.getString("loai") == "luc-hao") { soLucHao(o); continue }
            val q = if (o.getString("loai") == "mai-hoa-so") MaiHoa.theoHaiSo(v.getInt(0), v.getInt(1))
            else MaiHoa.theoThoiGian(Chi.theoTen(v.getString(0)), v.getInt(1), v.getInt(2), Chi.theoTen(v.getString(3)))
            val r = o.getJSONObject("ra")
            assertEquals(r.getString("ban"), kho.theoHao(q.ban).tenDayDu)
            assertEquals(r.getString("ho"), kho.theoHao(q.ho).tenDayDu)
            assertEquals(r.getString("bien"), kho.theoHao(q.bien).tenDayDu)
            assertEquals(r.getInt("dong"), q.dong)
            assertEquals(r.getString("the"), q.the.ten)
            assertEquals(r.getString("quanHe"), q.quanHe.ten)
        }
    }

    @Test
    fun `du lieu 64 que doc duoc va phuc than khop`() {
        val viec = Viec.entries.map { it.ten }.toSet()
        for (t in kho.mucLuc) {
            val q = kho.que(t.so)
            assertEquals(6, q.loiHao.size)
            assertEquals(viec, q.goiY.keys)
            val o = JSONObject(File(goc, "app/src/main/assets/noi-dung/que/%02d.json".format(t.so)).readText())
            val mong = o.getJSONArray("phucThan").doiTuong().map { "${it.getInt("hao")} ${it.getString("can")} ${it.getString("chi")} ${it.getString("lucThan")}" }
            val b = LucHao.lap(t.hao, listOf(), CanChi(Can.GIAP, Chi.TY), Chi.TY)
            assertEquals(t.ten, mong.toSet(), b.phucThan.map { "${it.viTri} ${it.canChi} ${it.lucThan.ten}" }.toSet())
        }
        assertEquals(mapOf("nen-tang" to 15, "mai-hoa" to 12, "luc-hao" to 15, "thuc-hanh" to 9, "nguon-goc" to 12, "chuyen-xua" to 7, "he-tu" to 13, "an-que" to 10), kho.baiHoc.groupingBy { it.nhom }.eachCount())
        assertTrue(kho.baiHoc.all { b -> b.cauHoi.all { it.dung in it.phuongAn.indices } })
    }
}
