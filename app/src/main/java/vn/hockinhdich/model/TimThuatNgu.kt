// Tìm thuật ngữ trong một câu và cắt câu thành các mảnh, để View gạch chân mảnh nào chạm được.
package vn.hockinhdich.model

data class ThuatNgu(val ten: String, val cachViet: List<String>, val nghia: String, val idBai: String)

/** Một mảnh của câu; `thuatNgu` null là chữ thường. */
data class Manh(val chu: String, val thuatNgu: ThuatNgu?)

class TimThuatNgu(tatCa: List<ThuatNgu>) {
    // Cách viết dài đứng trước, để "Dụng thần" không bị nhận nhầm thành "Dụng".
    private val theoChuDau = tatCa.flatMap { t -> t.cachViet.map { it to t } }
        .sortedByDescending { it.first.length }.groupBy { it.first[0] }

    /** Từ đã có trong [daGach] thì để nguyên, nhờ vậy mỗi mục chỉ gạch chân một thuật ngữ một lần. */
    fun tach(cau: String, daGach: MutableSet<String>): List<Manh> {
        val ra = mutableListOf<Manh>()
        var dau = 0
        var i = 0
        while (i < cau.length) {
            val khop = if (i > 0 && cau[i - 1].isLetter()) null else theoChuDau[cau[i]]?.firstOrNull { (viet, _) ->
                cau.startsWith(viet, i) && cau.getOrNull(i + viet.length)?.isLetter() != true
            }
            if (khop == null) { i++; continue }
            val (viet, t) = khop
            if (daGach.add(t.ten)) {
                if (i > dau) ra += Manh(cau.substring(dau, i), null)
                ra += Manh(viet, t)
                dau = i + viet.length
            }
            i += viet.length
        }
        if (dau < cau.length) ra += Manh(cau.substring(dau), null)
        return ra
    }
}
