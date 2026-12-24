// Kiểm quy tắc chọn lời, lời luận Lục Hào và Mai Hoa, xác suất ba đồng xu.
package vn.hockinhdich.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LuanQueTest {
    private val kyMao = CanChi(Can.KY, Chi.MAO)

    @Test
    fun `vi du tien bac trong bai Luc Hao 10`() {
        val b = LucHao.lap("110010", listOf(2), kyMao, Chi.DAN)
        val k = LuanLucHao.luan(b, DungThan.THE_TAI, Viec.TIEN_BAC)
        val chu = k.lyDo.joinToString("\n") { it.chu }
        assertEquals(Muc.THUAN, k.muc)
        for (s in listOf("đang giữ Thế", "ở thế tướng", "nguyên thần", "giảm dần", "Ứng gặp tuần không")) assertTrue(s, s in chu)
        assertTrue(k.thoiGian, "Tỵ" in k.thoiGian && "Hợi" in k.thoiGian)
    }

    @Test
    fun `dung than an thi dung phuc than`() {
        // Thiên Phong Cấu thiếu Thê Tài, phục Giáp Dần dưới hào 2.
        val c = LuanLucHao.chonDungThan(LucHao.lap("011111", listOf(), kyMao, Chi.DAN), DungThan.THE_TAI)
        assertEquals(Chi.DAN, c.chi)
        assertEquals(2, c.phuc!!.viTri)
    }

    @Test
    fun `moi to hop deu luan duoc`() {
        for (q in kho.mucLuc) for (n in 0 until 64) {
            val dong = (1..6).filter { (n shr (it - 1)) and 1 == 1 }
            assertTrue(TinhQue.chonLoi(q.hao, dong).first().chinh)
            for (d in DungThan.entries) for (thang in listOf(Chi.TY, Chi.THIN, Chi.NGO)) {
                val ngay = CanChi(Can.entries[(q.so + n) % 10], Chi.entries[(q.so + n) % 12])
                val k = LuanLucHao.luan(LucHao.lap(q.hao, dong, ngay, thang), d, Viec.entries[(q.so + n + d.ordinal) % 13])
                assertTrue(k.lyDo.size >= 3 && k.thoiGian.isNotBlank())
            }
        }
        for (a in 1..8) for (b in 1..8) for (d in 1..6) for (c in Chi.entries) LuanMaiHoa.luan(MaiHoa.lap(a, b, d), c, Viec.entries[(a + b + d) % 13])
    }

    @Test
    fun `quy tac Chu Hy`() {
        fun chinh(hao: String, vararg dong: Int) = TinhQue.chonLoi(hao, dong.toList()).first().let { it.oQueBien to it.viTri }
        assertEquals(false to null, chinh("110010"))
        assertEquals(false to 2, chinh("110010", 2))
        assertEquals(false to 5, chinh("110010", 2, 5))
        assertEquals(true to 3, chinh("110010", 1, 2, 4, 5))
        assertEquals(true to 6, chinh("110010", 1, 2, 3, 4, 5))
        assertEquals(true to null, chinh("110010", 1, 2, 3, 4, 5, 6))
        assertEquals(false to LoiCanDoc.DUNG, chinh("111111", 1, 2, 3, 4, 5, 6))
    }

    @Test
    fun `xac suat ba dong xu`() {
        val dem = IntArray(10)
        repeat(80_000) { dem[GieoXu.thanhLan(GieoXu.tung()).tong]++ }
        // Mong đợi 1/8, 3/8, 3/8, 1/8; sai số cho phép gấp hơn 6 lần độ lệch chuẩn.
        for ((tong, mong) in listOf(6 to 10_000, 7 to 30_000, 8 to 30_000, 9 to 10_000)) assertEquals(mong.toDouble(), dem[tong].toDouble(), 900.0)
        assertEquals("100010", GieoXu.hao(listOf(3, 0, 2, 2, 1, 0).map(::LanGieo)))
        assertEquals(listOf(1, 2, 6), GieoXu.haoDong(listOf(3, 0, 2, 2, 1, 0).map(::LanGieo)))
    }
}
