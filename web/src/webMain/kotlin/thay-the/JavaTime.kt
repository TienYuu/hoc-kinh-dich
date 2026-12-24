// Thay thế phần java.time mà Model dùng, cho bản web.
package java.time

import java.time.format.DateTimeFormatter
import java.time.temporal.JulianFields
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

@OptIn(ExperimentalWasmJsInterop::class)
private fun msQuocTe(): Double = js("Date.now()")

@OptIn(ExperimentalWasmJsInterop::class)
private fun msDiaPhuong(): Double = js("Date.now() - new Date().getTimezoneOffset() * 60000")

class Instant private constructor(private val ms: Long) {
    fun toEpochMilli(): Long = ms

    companion object {
        fun now() = Instant(msQuocTe().toLong())
    }
}

/** [ngay] là số ngày kể từ 1/1/1970. Đổi lịch theo thuật toán của Howard Hinnant. */
class LocalDate private constructor(private val ngay: Long) : Comparable<LocalDate> {
    val year: Int
    val monthValue: Int
    val dayOfMonth: Int

    init {
        val z = ngay + 719468
        val ky = z.floorDiv(146097L)
        val doe = z - ky * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        dayOfMonth = (doy - (153 * mp + 2) / 5 + 1).toInt()
        monthValue = (if (mp < 10) mp + 3 else mp - 9).toInt()
        year = (yoe + ky * 400 + if (monthValue <= 2) 1 else 0).toInt()
    }

    fun plusDays(n: Long) = LocalDate(ngay + n)
    fun getLong(@Suppress("UNUSED_PARAMETER") f: JulianFields): Long = ngay + 2440588
    override fun compareTo(other: LocalDate) = ngay.compareTo(other.ngay)
    override fun equals(other: Any?) = other is LocalDate && other.ngay == ngay
    override fun hashCode() = ngay.hashCode()
    override fun toString() = "${year.toString().padStart(4, '0')}-${hai(monthValue)}-${hai(dayOfMonth)}"

    companion object {
        internal fun theoNgay(n: Long) = LocalDate(n)
        fun now(): LocalDate = LocalDateTime.now().toLocalDate()
        fun parse(s: String): LocalDate = s.split("-").map { it.toInt() }.let { (n, t, d) -> of(n, t, d) }
        fun of(nam: Int, thang: Int, ngay: Int): LocalDate {
            val y = (if (thang <= 2) nam - 1 else nam).toLong()
            val ky = y.floorDiv(400L)
            val yoe = y - ky * 400
            val doy = (153 * (if (thang > 2) thang - 3 else thang + 9) + 2) / 5 + ngay - 1
            return LocalDate(ky * 146097 + yoe * 365 + yoe / 4 - yoe / 100 + doy - 719468)
        }
    }
}

data class LocalDateTime(private val d: LocalDate, val hour: Int, val minute: Int, val second: Int) {
    fun toLocalDate() = d
    fun withNano(@Suppress("UNUSED_PARAMETER") n: Int) = this
    fun format(f: DateTimeFormatter): String = f.ghi(this)
    override fun toString() = "${d}T${hai(hour)}:${hai(minute)}:${hai(second)}"

    companion object {
        fun now(): LocalDateTime {
            val giay = (msDiaPhuong() / 1000).toLong()
            val trong = giay.mod(86400L).toInt()
            return LocalDateTime(LocalDate.theoNgay(giay.floorDiv(86400L)), trong / 3600, trong / 60 % 60, trong % 60)
        }

        fun parse(s: String): LocalDateTime {
            val g = s.substringAfter('T').split(":").map { it.toInt() }
            return LocalDateTime(LocalDate.parse(s.substringBefore('T')), g[0], g[1], g.getOrElse(2) { 0 })
        }
    }
}

internal fun hai(n: Int) = n.toString().padStart(2, '0')
