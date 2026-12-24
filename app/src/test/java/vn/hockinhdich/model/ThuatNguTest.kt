// Kiểm việc tìm thuật ngữ trong câu và việc mọi thuật ngữ đều gặp được trong lời luận.
package vn.hockinhdich.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThuatNguTest {
    private val tim = TimThuatNgu(kho.thuatNgu)
    private fun ten(cau: String, da: MutableSet<String> = mutableSetOf()) = tim.tach(cau, da).mapNotNull { it.thuatNgu?.ten }

    @Test
    fun `tach dung tu va giu nguyen cau`() {
        assertEquals(listOf("dụng thần", "Thê Tài", "Thế"), ten("Dụng thần là Thê Tài, và đang giữ Thế."))
        assertEquals(listOf("tướng"), ten("ở thế tướng, như thế là tốt"))
        assertEquals(listOf("Dụng", "Thể"), ten("Dụng sinh Thể"))
        assertEquals(emptyList<String>(), ten("xungquanh, đối ứng, Thếgiới"))
        val cau = "Tỵ gặp tuần không: chờ ngày xung."
        assertEquals(cau, tim.tach(cau, mutableSetOf()).joinToString("") { it.chu })
    }

    @Test
    fun `moi thuat ngu chi gach mot lan trong mot muc`() {
        val da = mutableSetOf<String>()
        assertEquals(listOf("dụng thần"), ten("Dụng thần tốt, dụng thần vững", da))
        assertEquals(emptyList<String>(), ten("dụng thần", da))
    }

    @Test
    fun `bai lien quan co that va loi giai ngan`() {
        for (t in kho.thuatNgu) {
            assertTrue(t.ten, kho.bai(t.idBai).tieuDe.isNotBlank())
            assertTrue(t.ten, t.nghia.length in 20..220)
        }
    }

    @Test
    fun `cac tu kho trong loi luan deu co giai thich`() {
        val co = kho.thuatNgu.flatMap { it.cachViet }.toSet()
        val hien = LucThan.entries.map { it.ten } + LucThu.entries.map { it.ten } + VuongSuy.entries.map { it.ten } +
            listOf("Thế", "Ứng", "Bản quái", "Quẻ biến", "nguyệt phá", "tuần không")
        assertEquals(emptyList<String>(), hien.filter { it !in co })
        val gap = mutableSetOf<String>()
        for (q in kho.mucLuc) for (n in 0 until 64) {
            val dong = (1..6).filter { (n shr (it - 1)) and 1 == 1 }
            for (i in 0 until 6) {
                val x = q.so * 7 + n * 5 + i
                val b = LucHao.lap(q.hao, dong, CanChi(Can.entries[x % 10], Chi.entries[x % 12]), Chi.entries[(q.so + n + i * 5) % 12])
                val k = LuanLucHao.luan(b, DungThan.entries[(x + i) % 7], Viec.entries[(x + n) % 13])
                (k.lyDo.map { it.chu } + k.tomTat + k.thoiGian).forEach { gap += ten(it) }
            }
        }
        val phaiGap = listOf("dụng thần", "nguyên thần", "kỵ thần", "tuần không", "nguyệt phá", "nhật phá", "nhập mộ", "hợp giữ",
            "ám động", "hồi đầu sinh", "hồi đầu khắc", "tiến thần", "thoái thần", "phục ngâm", "phản ngâm", "xung",
            "tam hợp", "lục xung", "lục hợp", "du hồn", "quy hồn", "hợp vượng")
        assertEquals(emptyList<String>(), phaiGap.filter { it !in gap })
    }
}
