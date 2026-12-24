// Tiến độ học: bài đã xong và hộp thẻ ghi nhớ 64 quẻ theo cách ôn giãn dần (Leitner).
package vn.hockinhdich.model

import java.io.File
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Hộp 1..5. Nhớ thì lên một hộp, quên thì về hộp 1. */
data class The(val hop: Int, val henOn: LocalDate)

class KhoTienDo(private val file: File) {
    var baiXong: Set<String> = emptySet()
        private set
    var the: Map<Int, The> = emptyMap()
        private set

    init {
        if (file.exists()) try {
            val o = JSONObject(file.readText())
            baiXong = o.getJSONArray("baiXong").chuoi().toSet()
            val t = o.getJSONObject("the")
            the = t.keys().asSequence().associate { k ->
                val x = t.getJSONObject(k)
                k.toInt() to The(x.getInt("hop"), LocalDate.parse(x.getString("henOn")))
            }
        } catch (e: Exception) {
            file.copyTo(File(file.path + ".loi"), overwrite = true)
        }
    }

    fun danhDauXong(idBai: String) {
        baiXong = baiXong + idBai
        luu()
    }

    fun traLoi(so: Int, nho: Boolean, homNay: LocalDate) {
        val hop = if (nho) minOf((the[so]?.hop ?: 0) + 1, 5) else 1
        // Quên thì hôm nay hỏi lại, nhớ thì giãn dần theo hộp.
        the = the + (so to The(hop, homNay.plusDays(if (nho) KHOANG[hop - 1] else 0)))
        luu()
    }

    /** Thẻ đến hạn trước, sau đó thêm tối đa [moi] thẻ chưa học theo thứ tự quẻ. */
    fun canOn(homNay: LocalDate, moi: Int = 8): List<Int> {
        val denHan = the.filterValues { it.henOn <= homNay }.keys.sortedBy { the.getValue(it).henOn }
        return denHan + (1..64).filter { it !in the }.take(moi)
    }

    private fun luu() {
        val t = JSONObject()
        the.forEach { (so, x) -> t.put(so.toString(), JSONObject().put("hop", x.hop).put("henOn", x.henOn.toString())) }
        file.ghiAnToan(JSONObject().put("baiXong", JSONArray(baiXong.toList())).put("the", t).toString())
    }

    private companion object {
        val KHOANG = longArrayOf(1, 3, 7, 14, 30)
    }
}
