// Quiz: chọn chủ đề và số câu, trả lời từng câu, chấm điểm, làm lại câu sai.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import kotlin.random.Random
import vn.hockinhdich.model.CauQuiz
import vn.hockinhdich.model.ChuDeQuiz
import vn.hockinhdich.model.DiemQuiz
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.KhoTienDo
import vn.hockinhdich.model.SinhCauHoi

class QuizController(private val kho: KhoNoiDung, private val tienDo: KhoTienDo, ngauNhien: Random = Random.Default, private val homNay: () -> LocalDate = LocalDate::now) {
    private val sinh = SinhCauHoi(kho, ngauNhien)

    var soCau by mutableIntStateOf(CAC_SO_CAU[1])
    var chuDe by mutableStateOf<ChuDeQuiz?>(null)
        private set
    var bo by mutableStateOf(emptyList<CauQuiz>())
        private set

    /** Phương án đã chọn của từng câu; câu đang hỏi chưa chọn thì chưa có trong danh sách. */
    private var traLoi by mutableStateOf(emptyList<Int>())
    var viTri by mutableIntStateOf(0)
        private set
    private var lamLai = false
    var diem by mutableStateOf(tienDo.diemQuiz)
        private set

    val dangLam: Boolean get() = viTri < bo.size
    val cauDangHoi: CauQuiz? get() = bo.getOrNull(viTri)
    val daChon: Int? get() = traLoi.getOrNull(viTri)
    val soDung: Int get() = traLoi.indices.count { traLoi[it] == bo[it].cau.dung }
    val cauSai: List<CauQuiz> get() = bo.filterIndexed { i, c -> traLoi.getOrNull(i)?.let { it != c.cau.dung } ?: false }

    fun diemCua(c: ChuDeQuiz): DiemQuiz? = diem[c]
    fun tenBai(id: String): String = kho.bai(id).tieuDe

    fun batDau(c: ChuDeQuiz) {
        // Dạng nào hay sai thì gặp nhiều hơn, tối đa gấp bốn dạng chưa sai lần nào.
        mo(c, sinh.bo(c, soCau) { ten -> tienDo.dangQuiz[ten]?.let { 1 + 3.0 * it.sai / (it.dung + it.sai) } ?: 1.0 }, false)
    }

    fun lamLaiCauSai() {
        mo(chuDe ?: return, cauSai.shuffled(), true)
    }

    private fun mo(c: ChuDeQuiz, ds: List<CauQuiz>, laLamLai: Boolean) {
        chuDe = c
        bo = ds
        traLoi = emptyList()
        viTri = 0
        lamLai = laLamLai
    }

    /** Mỗi câu chỉ tính lần chọn đầu tiên. */
    fun chon(phuongAn: Int) {
        val c = cauDangHoi ?: return
        if (daChon != null) return
        traLoi = traLoi + phuongAn
        tienDo.ghiCauQuiz(c.dang, phuongAn == c.cau.dung)
    }

    fun tiep() {
        if (daChon == null) return
        viTri++
        // Làm lại câu sai là để luyện, không tính vào điểm cao nhất.
        if (!dangLam) {
            tienDo.xongBoQuiz(chuDe!!, if (lamLai) null else soDung * 100 / bo.size, homNay())
            taiLai()
        }
    }

    fun taiLai() {
        diem = tienDo.diemQuiz
    }

    fun doiChuDe() {
        chuDe = null
        bo = emptyList()
        traLoi = emptyList()
        viTri = 0
    }

    companion object {
        val CAC_SO_CAU = listOf(5, 10, 20)
    }
}
