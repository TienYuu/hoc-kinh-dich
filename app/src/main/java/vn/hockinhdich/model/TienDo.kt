// Dữ liệu tiến độ học: bài đã xong, thẻ ghi nhớ, kết quả quiz, việc đã học từng ngày; đổi qua JSON và ghép hai máy.
package vn.hockinhdich.model

import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Hộp 1..5. Nhớ thì lên một hộp, quên thì về hộp 1. */
data class The(val hop: Int, val henOn: LocalDate)

/** Số câu đã trả lời đúng và sai của một dạng câu hỏi. */
data class DemDang(val dung: Int, val sai: Int)

/** `caoNhat` tính theo phần trăm. */
data class DiemQuiz(val soLan: Int, val caoNhat: Int)

/** Số việc đã làm trong một ngày. `theMoi` là số thẻ gặp lần đầu, nằm trong `the`. */
data class NgayHoc(val bai: Int = 0, val the: Int = 0, val theMoi: Int = 0, val quiz: Int = 0)

data class TienDo(
    val baiXong: Set<String> = emptySet(), val the: Map<Int, The> = emptyMap(),
    val dangQuiz: Map<String, DemDang> = emptyMap(), val diemQuiz: Map<ChuDeQuiz, DiemQuiz> = emptyMap(),
    val ngay: Map<LocalDate, NgayHoc> = emptyMap(),
) {
    /** Gộp tiến độ của máy khác. Mỗi mục lấy bên học nhiều hơn, nên gộp lại lần nữa cũng không đổi. */
    fun ghep(k: TienDo) = TienDo(
        baiXong + k.baiXong,
        gop(the, k.the) { a, b -> if (b.henOn > a.henOn || (b.henOn == a.henOn && b.hop > a.hop)) b else a },
        gop(dangQuiz, k.dangQuiz) { a, b -> if (b.dung + b.sai > a.dung + a.sai) b else a },
        gop(diemQuiz, k.diemQuiz) { a, b -> DiemQuiz(maxOf(a.soLan, b.soLan), maxOf(a.caoNhat, b.caoNhat)) },
        gop(ngay, k.ngay) { a, b -> NgayHoc(maxOf(a.bai, b.bai), maxOf(a.the, b.the), maxOf(a.theMoi, b.theMoi), maxOf(a.quiz, b.quiz)) },
    )

    fun thanhJson(): JSONObject = JSONObject().put("baiXong", JSONArray(baiXong.toList()))
        .put("the", bang(the) { JSONObject().put("hop", it.hop).put("henOn", it.henOn.toString()) })
        .put("dangQuiz", bang(dangQuiz) { JSONObject().put("dung", it.dung).put("sai", it.sai) })
        .put("diemQuiz", bang(diemQuiz.mapKeys { it.key.name }) { JSONObject().put("soLan", it.soLan).put("caoNhat", it.caoNhat) })
        .put("ngay", bang(ngay) { JSONObject().put("bai", it.bai).put("the", it.the).put("theMoi", it.theMoi).put("quiz", it.quiz) })

    companion object {
        /** `dangQuiz`, `diemQuiz` có từ bản 0.6, `ngay` có từ bản 0.8; thiếu thì coi là chưa có gì. */
        fun tuJson(o: JSONObject) = TienDo(
            o.getJSONArray("baiXong").chuoi().toSet(),
            doc(o.optJSONObject("the")) { The(it.getInt("hop").coerceIn(1, 5), LocalDate.parse(it.getString("henOn"))) }.mapKeys { it.key.toInt() }.filterKeys { it in 1..64 },
            doc(o.optJSONObject("dangQuiz")) { DemDang(it.getInt("dung"), it.getInt("sai")) },
            doc(o.optJSONObject("diemQuiz")) { DiemQuiz(it.getInt("soLan"), it.getInt("caoNhat")) }.filterKeys { k -> ChuDeQuiz.entries.any { it.name == k } }.mapKeys { ChuDeQuiz.valueOf(it.key) },
            doc(o.optJSONObject("ngay")) { NgayHoc(it.getInt("bai"), it.getInt("the"), it.getInt("theMoi"), it.getInt("quiz")) }.mapKeys { LocalDate.parse(it.key) },
        )

        private fun <K, V> gop(a: Map<K, V>, b: Map<K, V>, chon: (V, V) -> V): Map<K, V> =
            a + b.mapValues { (k, v) -> a[k]?.let { chon(it, v) } ?: v }

        private fun <V> bang(m: Map<*, V>, ghi: (V) -> JSONObject): JSONObject =
            JSONObject().also { o -> m.forEach { (k, v) -> o.put(k.toString(), ghi(v)) } }

        private fun <V> doc(o: JSONObject?, doi: (JSONObject) -> V): Map<String, V> =
            o?.keys()?.asSequence()?.associateWith { doi(o.getJSONObject(it)) }.orEmpty()
    }
}
