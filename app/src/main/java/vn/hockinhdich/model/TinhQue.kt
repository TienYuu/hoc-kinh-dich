// Phép tính trên quẻ sáu hào: hào biến, quẻ hỗ, và quy tắc chọn lời để đọc theo số hào động.
package vn.hockinhdich.model

/** Chuỗi `hao` luôn viết từ hào 1 (dưới cùng) lên hào 6. */
object TinhQue {
    fun doiHao(hao: String, viTri: Collection<Int>): String =
        hao.mapIndexed { i, c -> if (i + 1 in viTri) (if (c == '1') '0' else '1') else c }.joinToString("")

    fun queHo(hao: String): String = hao.substring(1, 4) + hao.substring(2, 5)

    fun quaiDuoi(hao: String): Quai = Quai.theoHao(hao.take(3))

    fun quaiTren(hao: String): Quai = Quai.theoHao(hao.drop(3))

    /** Quy tắc Chu Hy. Đoạn chính đứng trước, đoạn đọc kèm đứng sau. */
    fun chonLoi(hao: String, dong: List<Int>): List<LoiCanDoc> {
        val tinh = (1..6).filter { it !in dong }
        fun ban(viTri: Int?, chinh: Boolean) = LoiCanDoc(false, viTri, chinh)
        fun bien(viTri: Int?, chinh: Boolean) = LoiCanDoc(true, viTri, chinh)
        return when (dong.size) {
            0 -> listOf(ban(null, true))
            1 -> listOf(ban(dong[0], true), bien(null, false))
            2 -> listOf(ban(dong.max(), true), ban(dong.min(), false))
            3 -> listOf(ban(null, true), bien(null, false))
            4 -> listOf(bien(tinh.min(), true), bien(tinh.max(), false))
            5 -> listOf(bien(tinh[0], true))
            else -> if (hao == "111111" || hao == "000000") listOf(ban(LoiCanDoc.DUNG, true), bien(null, false))
            else listOf(bien(null, true))
        }
    }
}

/** Một đoạn cần đọc. `viTri` null là lời quẻ, 1..6 là lời hào, [DUNG] là lời Dụng Cửu hoặc Dụng Lục. */
data class LoiCanDoc(val oQueBien: Boolean, val viTri: Int?, val chinh: Boolean) {
    /** Tên viết thường để ghép vào giữa câu. */
    val ten: String get() = if (viTri == null || viTri == DUNG) "lời quẻ" else "lời hào $viTri"

    companion object {
        const val DUNG = 7
    }
}
