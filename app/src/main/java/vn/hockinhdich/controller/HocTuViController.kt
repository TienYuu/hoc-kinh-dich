// Bài học Tử Vi: tiến độ và câu trả lời, lưu riêng với bài học Kinh Dịch.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import vn.hockinhdich.model.BaiHoc
import vn.hockinhdich.model.KhoTienDo
import vn.hockinhdich.model.tuvi.AnSao
import vn.hockinhdich.model.tuvi.KhoTuVi
import vn.hockinhdich.model.tuvi.LaSo
import vn.hockinhdich.model.tuvi.NguoiSinh

class HocTuViController(private val kho: KhoTuVi, private val tienDo: KhoTienDo, private val baoXongBai: () -> Unit = {}) {
    val bai: List<BaiHoc> get() = kho.baiHoc
    var baiXong by mutableStateOf(tienDo.baiXong)
        private set
    private val daChon = mutableStateMapOf<String, Int>()

    /** Lá số mẫu dùng trong bài đọc lá số. */
    val laSoMau: LaSo by lazy { AnSao.lap(NguoiSinh(0, "Lá số mẫu", true, LocalDate.of(2000, 8, 24), 10)) }

    fun bai(id: String): BaiHoc = bai.first { it.id == id }
    fun baiSau(id: String): BaiHoc? = bai.getOrNull(bai.indexOfFirst { it.id == id } + 1)
    fun luaChon(id: String, cau: Int): Int? = daChon["$id/$cau"]

    fun taiLai() { baiXong = tienDo.baiXong }

    /** Trả lời hết câu hỏi thì bài được tính là xong. */
    fun traLoi(id: String, cau: Int, phuongAn: Int) {
        daChon["$id/$cau"] = phuongAn
        if (bai(id).cauHoi.indices.all { luaChon(id, it) != null }) {
            if (id !in tienDo.baiXong) baoXongBai()
            tienDo.danhDauXong(id, LocalDate.now())
            baiXong = tienDo.baiXong
        }
    }
}
