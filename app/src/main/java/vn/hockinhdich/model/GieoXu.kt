// Gieo quẻ bằng ba đồng xu: sinh ngẫu nhiên và đổi sáu lần gieo thành quẻ.
package vn.hockinhdich.model

import java.security.SecureRandom

/** Một lần tung ba xu. Ngửa tính 3, sấp tính 2, nên tổng là 6, 7, 8 hoặc 9. */
data class LanGieo(val ngua: Int) {
    val tong: Int get() = 6 + ngua
    val duong: Boolean get() = tong % 2 == 1
    val dong: Boolean get() = tong == 6 || tong == 9
    val ten: String
        get() = when (tong) {
            6 -> "Lão âm"
            7 -> "Thiếu dương"
            8 -> "Thiếu âm"
            else -> "Lão dương"
        }
}

object GieoXu {
    private val ngauNhien = SecureRandom()

    /** Ba đồng xu, true là ngửa. */
    fun tung(): List<Boolean> = List(3) { ngauNhien.nextBoolean() }

    fun thanhLan(xu: List<Boolean>): LanGieo = LanGieo(xu.count { it })

    fun hao(lan: List<LanGieo>): String = lan.joinToString("") { if (it.duong) "1" else "0" }

    fun haoDong(lan: List<LanGieo>): List<Int> = lan.indices.filter { lan[it].dong }.map { it + 1 }
}
