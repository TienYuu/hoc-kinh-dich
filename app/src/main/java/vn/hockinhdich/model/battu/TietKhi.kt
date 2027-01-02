// Giờ vào mười hai tiết mở đầu tháng can chi, tính từ hoàng kinh mặt trời. Mốc thời gian là ngày Julius theo giờ quốc tế.
package vn.hockinhdich.model.battu

import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.LichAm

/** [chi] là tháng mà tiết này mở đầu. */
data class Tiet(val ten: String, val chi: Chi, val jd: Double)

object TietKhi {
    private val TEN = listOf(
        "Lập xuân", "Kinh trập", "Thanh minh", "Lập hạ", "Mang chủng", "Tiểu thử", "Lập thu", "Bạch lộ", "Hàn lộ", "Lập đông", "Đại tuyết", "Tiểu hàn",
    )

    /** Mỗi ngày mặt trời đi trung bình chừng này độ. */
    private const val DO_MOI_NGAY = 360 / 365.2422

    /** [phut] là phút trong ngày theo giờ Việt Nam, UTC+7. */
    fun jd(ngay: LocalDate, phut: Int): Double = LichAm.soJulius(ngay) - 0.5 + (phut / 60.0 - 7) / 24

    /** Thứ tự tháng kể từ tháng Dần, 0 đến 11. */
    fun thang(jd: Double): Int = floor((LichAm.hoangKinh(jd) - 315).mod(360.0) / 30).toInt()

    /** Tiết vừa qua và tiết sắp tới. */
    fun quanh(jd: Double): Pair<Tiet, Tiet> {
        val t = thang(jd)
        val daQua = (LichAm.hoangKinh(jd) - 315).mod(360.0) - t * 30
        return tiet(t, jd - daQua / DO_MOI_NGAY) to tiet((t + 1) % 12, jd + (30 - daQua) / DO_MOI_NGAY)
    }

    private fun tiet(t: Int, gan: Double): Tiet {
        var x = gan
        repeat(8) {
            val lech = (315 + 30 * t - LichAm.hoangKinh(x) + 180).mod(360.0) - 180
            x += lech / DO_MOI_NGAY
        }
        return Tiet(TEN[t], Chi.entries[(t + 2) % 12], x)
    }

    fun phutGiua(a: Double, b: Double): Int = (abs(a - b) * 1440).roundToInt()
}
