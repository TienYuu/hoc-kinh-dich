// Kho tiến độ học: ghi bài xong, thẻ ghi nhớ 64 quẻ theo cách ôn giãn dần (Leitner), quiz và chuỗi ngày học.
package vn.hockinhdich.model

import java.io.File
import java.time.LocalDate
import org.json.JSONObject

class KhoTienDo(private val file: File) {
    var tienDo: TienDo = docFile()
        private set

    val baiXong: Set<String> get() = tienDo.baiXong
    val the: Map<Int, The> get() = tienDo.the
    val dangQuiz: Map<String, DemDang> get() = tienDo.dangQuiz
    val diemQuiz: Map<ChuDeQuiz, DiemQuiz> get() = tienDo.diemQuiz

    fun trongNgay(d: LocalDate): NgayHoc = tienDo.ngay[d] ?: NgayHoc()

    /** Số ngày học liền nhau tính tới [homNay]; hôm nay chưa học thì tính tới hôm qua. */
    fun chuoiNgay(homNay: LocalDate): Int {
        val dau = if (homNay in tienDo.ngay) 0L else 1L
        return generateSequence(dau) { it + 1 }.takeWhile { homNay.plusDays(-it) in tienDo.ngay }.count()
    }

    fun danhDauXong(idBai: String, homNay: LocalDate) {
        if (idBai in baiXong) return
        luu(tienDo.copy(baiXong = baiXong + idBai), homNay) { it.copy(bai = it.bai + 1) }
    }

    /** Môn khác giữ danh sách bài riêng, ở đây chỉ đếm vào ngày học. */
    fun ghiBaiMonKhac(homNay: LocalDate) = luu(tienDo, homNay) { it.copy(bai = it.bai + 1) }

    fun traLoi(so: Int, nho: Boolean, homNay: LocalDate) {
        val moi = so !in the
        val hop = if (nho) minOf((the[so]?.hop ?: 0) + 1, 5) else 1
        // Quên thì hôm nay hỏi lại, nhớ thì giãn dần theo hộp.
        val t = The(hop, homNay.plusDays(if (nho) KHOANG[hop - 1] else 0))
        luu(tienDo.copy(the = the + (so to t)), homNay) { it.copy(the = it.the + 1, theMoi = it.theMoi + if (moi) 1 else 0) }
    }

    /** Thẻ đến hạn trước, sau đó thêm thẻ chưa học theo thứ tự quẻ, mỗi ngày tối đa [moi] thẻ mới. */
    fun canOn(homNay: LocalDate, moi: Int = MOI_MOI_NGAY): List<Int> {
        val denHan = the.filterValues { it.henOn <= homNay }.keys.sortedBy { the.getValue(it).henOn }
        return denHan + theMoi(maxOf(0, moi - trongNgay(homNay).theMoi))
    }

    /** [n] thẻ chưa học lần nào. */
    fun theMoi(n: Int): List<Int> = (1..64).filter { it !in the }.take(n)

    fun ghiCauQuiz(dang: String, dung: Boolean) {
        val cu = dangQuiz[dang] ?: DemDang(0, 0)
        luu(tienDo.copy(dangQuiz = dangQuiz + (dang to if (dung) cu.copy(dung = cu.dung + 1) else cu.copy(sai = cu.sai + 1))))
    }

    /** Gọi khi làm xong một bộ. [phanTram] null là bộ làm lại câu sai, chỉ để luyện nên không tính điểm. */
    fun xongBoQuiz(chuDe: ChuDeQuiz, phanTram: Int?, homNay: LocalDate) {
        val cu = diemQuiz[chuDe] ?: DiemQuiz(0, 0)
        val diem = if (phanTram == null) diemQuiz else diemQuiz + (chuDe to DiemQuiz(cu.soLan + 1, maxOf(cu.caoNhat, phanTram)))
        luu(tienDo.copy(diemQuiz = diem), homNay) { it.copy(quiz = it.quiz + 1) }
    }

    fun ghep(k: TienDo) = luu(tienDo.ghep(k))

    fun xuat(): Any = tienDo.thanhJson()

    /** Đọc thử trước, hỏng thì ném lỗi; hàm trả về mới ghi thật. */
    fun chuanBiGhep(o: JSONObject, khoa: String): () -> Unit = TienDo.tuJson(o.getJSONObject(khoa)).let { { ghep(it) } }

    private fun luu(t: TienDo, homNay: LocalDate, doi: (NgayHoc) -> NgayHoc) = luu(t.copy(ngay = t.ngay + (homNay to doi(trongNgay(homNay)))))

    private fun luu(t: TienDo) {
        file.ghiAnToan(t.thanhJson().toString())
        tienDo = t
    }

    private fun docFile(): TienDo = if (!file.exists()) TienDo() else try {
        TienDo.tuJson(JSONObject(file.readText()))
    } catch (e: Exception) {
        // Giữ lại file lỗi để còn cứu được, không ghi đè.
        file.copyTo(File(file.path + ".loi"), overwrite = true)
        TienDo()
    }

    companion object {
        const val MOI_MOI_NGAY = 8
        private val KHOANG = longArrayOf(1, 3, 7, 14, 30)
    }
}
