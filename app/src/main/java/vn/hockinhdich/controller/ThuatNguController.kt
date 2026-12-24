// Giải thích thuật ngữ: tìm từ trong câu, giữ từ đang mở và bài học liên quan.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.Manh
import vn.hockinhdich.model.ThuatNgu
import vn.hockinhdich.model.TimThuatNgu

class ThuatNguController(private val kho: KhoNoiDung) {
    private val tim by lazy { TimThuatNgu(kho.thuatNgu) }
    var dangMo by mutableStateOf<ThuatNgu?>(null)
        private set

    fun tach(cau: String, daGach: MutableSet<String> = mutableSetOf()): List<Manh> = tim.tach(cau, daGach)

    fun theoTen(ten: String): ThuatNgu? = kho.thuatNgu.find { ten in it.cachViet }

    fun mo(t: ThuatNgu) {
        dangMo = t
    }

    fun dong() {
        dangMo = null
    }

    fun tenBai(t: ThuatNgu): String = kho.bai(t.idBai).tieuDe
}
