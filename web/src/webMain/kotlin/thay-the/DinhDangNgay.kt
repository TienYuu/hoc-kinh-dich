// Thay thế DateTimeFormatter cho bản web; chỉ hiểu HH, mm, d, M, yyyy.
package java.time.format

import java.time.LocalDateTime
import java.time.hai

class DateTimeFormatter private constructor(private val mau: String) {
    internal fun ghi(t: LocalDateTime): String {
        val d = t.toLocalDate()
        return Regex("HH|mm|yyyy|d|M").replace(mau) {
            when (it.value) {
                "HH" -> hai(t.hour)
                "mm" -> hai(t.minute)
                "yyyy" -> d.year.toString()
                "d" -> d.dayOfMonth.toString()
                else -> d.monthValue.toString()
            }
        }
    }

    companion object {
        fun ofPattern(mau: String) = DateTimeFormatter(mau)
    }
}
