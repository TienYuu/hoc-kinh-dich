// So bộ an sao với bản Python viết theo lối tra bảng, và với hai lá số mẫu đã đăng trên mạng.
package vn.hockinhdich.model.tuvi

import java.io.File
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.chuoi

class AnSaoTest {
    @get:Rule
    val tam = TemporaryFolder()

    private fun nguoi(nam: Boolean, y: Int, m: Int, d: Int, gio: Int, tc: TuyChon = TuyChon()) = NguoiSinh(1, "", nam, LocalDate.of(y, m, d), gio, tc)
    private fun ten(i: Int) = Chi.entries[i].ten

    @Test
    fun `khop bo tinh Python o moi mau`() {
        val ds = JSONArray(File("../noi-dung/mau-tu-vi.json").readText())
        assertEquals(240, ds.length())
        for (i in 0 until ds.length()) {
            val vao = ds.getJSONObject(i).getJSONArray("vao")
            val ra = ds.getJSONObject(i).getJSONObject("ra")
            val g = Goc(CanChi(Can.theoTen(vao.getString(0)), Chi.theoTen(vao.getString(1))), vao.getInt(2), vao.getInt(3), Chi.theoTen(vao.getString(4)), vao.getBoolean(5))
            val noi = vao.toString()
            assertEquals(noi, ra.getString("menh") to ra.getString("than"), ten(AnSao.menh(g)) to ten(AnSao.than(g)))
            val cuc = AnSao.cuc(g)
            assertEquals(noi, ra.getInt("cuc"), cuc.so)
            val sao: JSONObject = ra.getJSONObject("sao")
            assertEquals(noi, sao.keys().asSequence().associateWith { sao.getString(it) }, AnSao.viTri(g).mapValues { ten(it.value) })
            assertEquals(noi, ra.getJSONArray("hoa").chuoi(), AnSao.tuHoa(g.namSinh.can).entries.sortedBy { it.value }.map { it.key })
            assertEquals(noi, ra.getJSONArray("triet").chuoi().toSet(), AnSao.triet(g.namSinh.can).map(::ten).toSet())
            assertEquals(noi, ra.getJSONArray("tuan").chuoi(), g.namSinh.tuanKhong.map { it.ten })
            assertEquals(noi, ra.getJSONArray("canCung").chuoi(), (0..11).map { AnSao.canCung(g.namSinh.can, it).ten })
            ra.getJSONArray("trangSinh").chuoi().forEachIndexed { k, c -> assertEquals(noi, AnSao.TRANG_SINH[k], AnSao.trangSinh(cuc, g.chieu, Chi.theoTen(c).ordinal)) }
        }
    }

    /** Lá số mẫu của tuvivietnam.vn: nam, 24/8/2000, giờ Tuất. */
    @Test
    fun `la so mau tu ngay duong lich`() {
        val l = AnSao.lap(nguoi(true, 2000, 8, 24, 10))
        assertEquals(listOf(25, 7, 2000), listOf(l.ngayAm.ngay, l.ngayAm.thang, l.ngayAm.nam))
        assertEquals("Dương nam", l.goc.amDuong)
        assertEquals(Chi.TUAT to Chi.NGO, l.menh.chi to l.than.chi)
        assertEquals(Cuc.THO, l.cuc)
        assertEquals(listOf("Liêm Trinh", "Thiên Phủ"), l.menh.chinhTinh.map { it.ten })
        assertEquals(listOf(5, 15), listOf(l.menh.daiVan, l.cung[Chi.HOI.ordinal].daiVan))
        assertEquals("Bạch Lạp Kim", l.banMenh)
        assertEquals(ChucNang.QUAN_LOC, l.cung[Chi.DAN.ordinal].chucNang)
        assertEquals(Hoa.KY, l.cuaSao("Thiên Đồng").sao.first { it.ten == "Thiên Đồng" }.hoa)
        val khac = AnSao.lap(nguoi(true, 2000, 8, 24, 10, TuyChon(canhAmKy = true)))
        assertEquals(Hoa.KY, khac.cuaSao("Thái Âm").sao.first { it.ten == "Thái Âm" }.hoa)
    }

    @Test
    fun `gio Ty sau 23 gio tinh sang ngay hom sau`() {
        val muon = AnSao.lap(nguoi(true, 2000, 8, 24, 12))
        val som = AnSao.lap(nguoi(true, 2000, 8, 25, 0))
        assertEquals(som.goc, muon.goc)
        assertEquals(26, muon.ngayAm.ngay)
        // Đêm giao thừa: qua 23 giờ là sang năm mới
        assertEquals("Ất Tỵ", AnSao.goc(nguoi(false, 2025, 1, 28, 12)).namSinh.toString())
        assertEquals("Giáp Thìn", AnSao.goc(nguoi(false, 2025, 1, 28, 11)).namSinh.toString())
    }

    @Test
    fun `thang nhuan tinh theo tuy chon`() {
        // 10/8/2025 là 17 tháng 6 nhuận năm Ất Tỵ
        val chung = AnSao.goc(nguoi(true, 2025, 8, 10, 3))
        val chia = AnSao.goc(nguoi(true, 2025, 8, 10, 3, TuyChon(nhuanChiaDoi = true)))
        assertEquals(17 to 6, chung.ngay to chung.thang)
        assertEquals(7, chia.thang)
        assertEquals(6, AnSao.goc(nguoi(true, 2025, 7, 30, 3, TuyChon(nhuanChiaDoi = true))).thang)
    }

    @Test
    fun `van han theo tuoi am`() {
        val l = AnSao.lap(nguoi(true, 2000, 8, 24, 10))
        val h = VanHan.xem(l, 2026)
        assertEquals("Bính Ngọ" to 27, h.canChi.toString() to h.tuoi)
        assertEquals(Chi.TY, h.daiVan!!.chi) // 5 Tuất, 15 Hợi, 25 Tý
        assertEquals(Chi.TY, h.tieuHan.chi) // tuổi Thìn khởi ở Tuất, nam đi thuận, 27 tuổi là bước thứ 26
        assertEquals(Chi.NGO, h.luuNien.chi)
        assertTrue("Lưu Lộc Tồn" in h.saoLuu.getValue(l.cung[Chi.TI.ordinal]))
        assertEquals(null, VanHan.xem(l, 2003).daiVan)
    }

    @Test
    fun `luu roi doc lai`() {
        val f = File(tam.root, "la-so.json")
        val p = NguoiSinh(5, "Mẫu \"một\"", false, LocalDate.of(1988, 2, 29), 12, TuyChon(true, true))
        KhoLaSo(f).apply { luu(p.copy(id = 4)); luu(p); luu(p.copy(id = 4, ten = "Đổi")); xoa(9) }
        assertEquals(listOf(p, p.copy(id = 4, ten = "Đổi")), KhoLaSo(f).tatCa)
    }
}
