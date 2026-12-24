// Tiến độ học: bài đã xong, thẻ ghi nhớ 64 quẻ theo cách ôn giãn dần (Leitner), kết quả quiz.
package vn.hockinhdich.model

import java.io.File
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Hộp 1..5. Nhớ thì lên một hộp, quên thì về hộp 1. */
data class The(val hop: Int, val henOn: LocalDate)

/** Số câu đã trả lời đúng và sai của một dạng câu hỏi. */
data class DemDang(val dung: Int, val sai: Int)

/** `caoNhat` tính theo phần trăm. */
data class DiemQuiz(val soLan: Int, val caoNhat: Int)

class KhoTienDo(private val file: File) {
    var baiXong: Set<String> = emptySet()
        private set
    var the: Map<Int, The> = emptyMap()
        private set

    var dangQuiz: Map<String, DemDang> = emptyMap()
        private set
    var diemQuiz: Map<ChuDeQuiz, DiemQuiz> = emptyMap()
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
            // Bản 0.5 trở về trước chưa có quiz.
            o.optJSONObject("dangQuiz")?.let { d ->
                dangQuiz = d.keys().asSequence().associateWith { k -> d.getJSONObject(k).let { DemDang(it.getInt("dung"), it.getInt("sai")) } }
            }
            o.optJSONObject("diemQuiz")?.let { d ->
                diemQuiz = d.keys().asSequence().associate { k ->
                    ChuDeQuiz.valueOf(k) to d.getJSONObject(k).let { DiemQuiz(it.getInt("soLan"), it.getInt("caoNhat")) }
                }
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

    fun ghiCauQuiz(dang: String, dung: Boolean) {
        val cu = dangQuiz[dang] ?: DemDang(0, 0)
        dangQuiz = dangQuiz + (dang to if (dung) cu.copy(dung = cu.dung + 1) else cu.copy(sai = cu.sai + 1))
        luu()
    }

    fun ghiDiemQuiz(chuDe: ChuDeQuiz, phanTram: Int) {
        val cu = diemQuiz[chuDe] ?: DiemQuiz(0, 0)
        diemQuiz = diemQuiz + (chuDe to DiemQuiz(cu.soLan + 1, maxOf(cu.caoNhat, phanTram)))
        luu()
    }

    private fun luu() {
        val t = JSONObject()
        the.forEach { (so, x) -> t.put(so.toString(), JSONObject().put("hop", x.hop).put("henOn", x.henOn.toString())) }
        val d = JSONObject()
        dangQuiz.forEach { (k, x) -> d.put(k, JSONObject().put("dung", x.dung).put("sai", x.sai)) }
        val q = JSONObject()
        diemQuiz.forEach { (k, x) -> q.put(k.name, JSONObject().put("soLan", x.soLan).put("caoNhat", x.caoNhat)) }
        file.ghiAnToan(JSONObject().put("baiXong", JSONArray(baiXong.toList())).put("the", t).put("dangQuiz", d).put("diemQuiz", q).toString())
    }

    private companion object {
        val KHOANG = longArrayOf(1, 3, 7, 14, 30)
    }
}
