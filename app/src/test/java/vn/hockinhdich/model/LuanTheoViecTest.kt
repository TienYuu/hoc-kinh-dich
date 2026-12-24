// Kiểm các quy tắc thêm từ sách: tam hợp, lục xung, lục hợp, chọn dụng thần, luận riêng từng việc, đoạn tổng hợp.
package vn.hockinhdich.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LuanTheoViecTest {
    private fun hao(ten: String) = kho.mucLuc.first { it.ten == ten || it.tenDayDu == ten }.hao
    private fun ngay(can: Can, chi: Chi) = CanChi(can, chi)

    @Test
    fun `muoi que luc xung va tam que luc hop`() {
        val xung = kho.mucLuc.filter { CaQue.kieu(it.hao) == CaQue.Kieu.XUNG }
        val hop = kho.mucLuc.filter { CaQue.kieu(it.hao) == CaQue.Kieu.HOP }
        assertEquals(setOf(1, 2, 25, 29, 30, 34, 51, 52, 57, 58), xung.map { it.so }.toSet())
        assertEquals(setOf(11, 12, 16, 22, 24, 47, 56, 60), hop.map { it.so }.toSet())
    }

    @Test
    fun `tam hop can chi giua va khong nhan hao tinh`() {
        // Càn: Tý, Dần, Thìn, Ngọ, Thân, Tuất. Động hào 2, 4, 6 đủ Dần Ngọ Tuất.
        val du = CaQue.tamHop(LucHao.lap("111111", listOf(2, 4, 6), ngay(Can.AT, Chi.SUU), Chi.SUU))!!
        assertEquals(Hanh.HOA to null, du.hanh to du.thieu)
        val thieu = CaQue.tamHop(LucHao.lap("111111", listOf(2, 4), ngay(Can.AT, Chi.SUU), Chi.SUU))!!
        assertEquals(Chi.TUAT, thieu.thieu)
        val nhoNgay = CaQue.tamHop(LucHao.lap("111111", listOf(2, 4), ngay(Can.GIAP, Chi.TUAT), Chi.SUU))!!
        assertNull(nhoNgay.thieu)
        assertNull(CaQue.tamHop(LucHao.lap("111111", listOf(), ngay(Can.AT, Chi.SUU), Chi.SUU)))
    }

    @Test
    fun `hai hao cung loai thi lay hao trong hoac bi pha truoc hao giu The`() {
        // Đoài Thổ có hai hào Phụ Mẫu: Sửu hào 3, Mùi hào 6 giữ Thế. Tháng Mùi phá Sửu.
        val b = LucHao.lap(hao("Thuần Đoài"), listOf(), ngay(Can.GIAP, Chi.TY), Chi.MUI)
        assertEquals(Chi.SUU, LuanLucHao.chonDungThan(b, DungThan.PHU_MAU).chi)
        val dong = LucHao.lap(hao("Thuần Đoài"), listOf(6), ngay(Can.GIAP, Chi.TY), Chi.MUI)
        assertEquals(Chi.MUI, LuanLucHao.chonDungThan(dong, DungThan.PHU_MAU).chi)
    }

    @Test
    fun `thang hop thi hao yeu thanh co luc`() {
        assertTrue(SucHao.xetThang(Chi.NGO, Chi.MUI).diem > 0)
        assertTrue(SucHao.xetThang(Chi.TI, Chi.MUI).diem < 0)
    }

    @Test
    fun `nguyen than va ky than cung dong thi khong bi tru`() {
        // Hỏi công việc ở quẻ Càn: Quan Quỷ Ngọ Hỏa. Dần Mộc sinh Ngọ, Tý Thủy khắc Ngọ.
        val b = LucHao.lap("111111", listOf(1, 2), ngay(Can.GIAP, Chi.DAN), Chi.HOI)
        val y = LuanLucHao.luan(b, DungThan.QUAN_QUY, Viec.SU_NGHIEP).lyDo.first { "kỵ thần" in it.chu }
        assertEquals(0, y.diem)
    }

    @Test
    fun `cung mot que hoi viec khac nhau thi loi khac nhau`() {
        val b = LucHao.lap(hao("Thuần Cấn"), listOf(3), ngay(Can.KY, Chi.MAO), Chi.TY)
        val rieng = Viec.entries.map { v -> LuanLucHao.luan(b, v.dungThan, v).lyDo.filter { it.nhom == Nhom.VIEC }.map { it.chu } }
        assertTrue(rieng.all { it.isNotEmpty() })
        assertTrue(rieng.distinct().size >= 12)
    }

    /** Lời kết luận không được khuyên hành động, để khỏi trái với lời quẻ. */
    @Test
    fun `doan tong hop khong trai nhau`() {
        for (m in Muc.entries) for (c in Muc.entries) {
            val s = TongHop.viet("Lục Hào", m, "lời quẻ", c, "Cấn", kho.que(52).cach)
            assertTrue(s, "dừng đúng lúc" in s && s.endsWith("."))
        }
        for (v in Viec.entries) for (m in Muc.entries) assertTrue("nên" !in TongHop.khaNang(v, m))
    }

    /** Ba mức phải xuất hiện đủ, không lệch hẳn về một phía. */
    @Test
    fun `cac muc phan bo hop ly`() {
        val may = java.util.Random(7)
        for (v in Viec.entries) {
            val dem = IntArray(3)
            repeat(4000) {
                val lan = List(6) { List(3) { may.nextInt(2) }.sum() }.map(::LanGieo)
                val x = may.nextInt(60)
                val b = LucHao.lap(GieoXu.hao(lan), GieoXu.haoDong(lan), ngay(Can.entries[x % 10], Chi.entries[x % 12]), Chi.entries[may.nextInt(12)])
                dem[LuanLucHao.luan(b, v.dungThan, v).muc.ordinal]++
            }
            println("${v.ten}: thuận ${dem[0] / 40}% lưng chừng ${dem[1] / 40}% khó ${dem[2] / 40}%")
            assertTrue(v.ten, dem.all { it in 800..2000 })
        }
        val maiHoa = IntArray(3)
        for (a in 1..8) for (b in 1..8) for (d in 1..6) for (c in Chi.entries) maiHoa[LuanMaiHoa.luan(MaiHoa.lap(a, b, d), c, Viec.TIEN_BAC).muc.ordinal]++
        println("Mai Hoa: ${maiHoa.map { it * 100 / maiHoa.sum() }}")
        assertTrue(maiHoa.all { it * 100 / maiHoa.sum() in 15..50 })
    }
}
