// Đổi dương lịch sang âm lịch Việt Nam, can chi ngày giờ và chi tháng theo tiết khí.
package vn.hockinhdich.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.JulianFields
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class NgayAm(val ngay: Int, val thang: Int, val nam: Int, val nhuan: Boolean) {
    val canChiNam: CanChi get() = CanChi(Can.entries[(nam + 6).mod(10)], Chi.entries[(nam + 8).mod(12)])
}

/** Thời điểm gieo quẻ đã đổi sang mọi dạng cần dùng. */
data class ThoiDiem(
    val ngayAm: NgayAm, val canChiNgay: CanChi, val chiGio: Chi, val chiThangTiet: Chi,
)

/** Thuật toán của Hồ Ngọc Đức, dựa trên Jean Meeus; múi giờ UTC+7. */
object LichAm {
    private const val MUI_GIO = 7.0
    private const val SOC_1900 = 2415021.076998695
    private const val THANG_TRANG = 29.530588853

    /** Từ 23 giờ (đầu giờ Tý) tính sang ngày mới, cho cả can chi ngày lẫn ngày âm. */
    fun thoiDiem(luc: LocalDateTime): ThoiDiem {
        val ngay = if (luc.hour == 23) luc.toLocalDate().plusDays(1) else luc.toLocalDate()
        return ThoiDiem(doiSangAm(ngay), canChiNgay(ngay), Chi.entries[(luc.hour + 1) / 2 % 12], chiThangTiet(luc))
    }

    fun canChiNgay(ngay: LocalDate): CanChi {
        val jd = soJulius(ngay)
        return CanChi(Can.entries[(jd + 9) % 10], Chi.entries[(jd + 1) % 12])
    }

    /** Lập xuân (hoàng kinh 315 độ) mở đầu tháng Dần, cứ 30 độ sang một tháng. */
    fun chiThangTiet(luc: LocalDateTime): Chi {
        val jd = soJulius(luc.toLocalDate()) - 0.5 + (luc.hour + luc.minute / 60.0 - MUI_GIO) / 24
        return Chi.entries[(floor((hoangKinh(jd) - 315).mod(360.0) / 30).toInt() + 2) % 12]
    }

    fun doiSangAm(ngay: LocalDate): NgayAm {
        val jd = soJulius(ngay)
        val k = floor((jd - SOC_1900) / THANG_TRANG).toInt()
        var dauThang = ngaySoc(k + 1)
        if (dauThang > jd) dauThang = ngaySoc(k)
        var a11 = thangMotChap(ngay.year)
        val b11: Int
        var nam: Int
        if (a11 >= dauThang) {
            nam = ngay.year; b11 = a11; a11 = thangMotChap(ngay.year - 1)
        } else {
            nam = ngay.year + 1; b11 = thangMotChap(ngay.year + 1)
        }
        val lech = (dauThang - a11) / 29
        var thang = lech + 11
        var nhuan = false
        if (b11 - a11 > 365) {
            val viTriNhuan = thangNhuan(a11)
            if (lech >= viTriNhuan) {
                thang = lech + 10
                nhuan = lech == viTriNhuan
            }
        }
        if (thang > 12) thang -= 12
        if (thang >= 11 && lech < 4) nam -= 1
        return NgayAm(jd - dauThang + 1, thang, nam, nhuan)
    }

    internal fun soJulius(ngay: LocalDate): Int = ngay.getLong(JulianFields.JULIAN_DAY).toInt()

    /** Số ngày Julius (giờ địa phương) của điểm sóc thứ k kể từ 1/1/1900. */
    private fun ngaySoc(k: Int): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180
        val jd = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3 +
            0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = (359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3) * dr
        val mt = (306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3) * dr
        val f = (21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3) * dr
        val c = (0.1734 - 0.000393 * t) * sin(m) + 0.0021 * sin(2 * m) - 0.4068 * sin(mt) + 0.0161 * sin(2 * mt) -
            0.0004 * sin(3 * mt) + 0.0104 * sin(2 * f) - 0.0051 * sin(m + mt) - 0.0074 * sin(m - mt) +
            0.0004 * sin(2 * f + m) - 0.0004 * sin(2 * f - m) - 0.0006 * sin(2 * f + mt) +
            0.0010 * sin(2 * f - mt) + 0.0005 * sin(2 * mt + m)
        val deltaT = if (t < -11) 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        else -0.000278 + 0.000265 * t + 0.000262 * t2
        return floor(jd + c - deltaT + 0.5 + MUI_GIO / 24).toInt()
    }

    /** Hoàng kinh mặt trời, đơn vị độ, tại ngày Julius theo giờ quốc tế. */
    internal fun hoangKinh(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525
        val dr = PI / 180
        val m = (357.52910 + 35999.05030 * t - 0.0001559 * t * t - 0.00000048 * t * t * t) * dr
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t * t
        val dl = (1.914600 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) + 0.000290 * sin(3 * m)
        val omega = (125.04 - 1934.136 * t) * dr
        return (l0 + dl - 0.00569 - 0.00478 * sin(omega)).mod(360.0)
    }

    /** Cung hoàng đạo (0..11) lúc 0 giờ địa phương của ngày. */
    private fun cung(ngay: Int): Int = (hoangKinh(ngay - 0.5 - MUI_GIO / 24) / 30).toInt()

    /** Ngày đầu tháng 11 âm của năm, tức tháng chứa Đông chí. */
    private fun thangMotChap(nam: Int): Int {
        val k = floor((soJulius(LocalDate.of(nam, 12, 31)) - 2415021) / THANG_TRANG).toInt()
        val soc = ngaySoc(k)
        return if (cung(soc) >= 9) ngaySoc(k - 1) else soc
    }

    /** Tháng nhuận là tháng đầu tiên không có trung khí sau tháng 11. */
    private fun thangNhuan(a11: Int): Int {
        val k = floor((a11 - SOC_1900) / THANG_TRANG + 0.5).toInt()
        var i = 1
        var truoc: Int
        var nay = cung(ngaySoc(k + i))
        do {
            truoc = nay
            i++
            nay = cung(ngaySoc(k + i))
        } while (nay != truoc && i < 14)
        return i - 1
    }
}
