// Màn hình sao lưu: tạo nội dung file, nhận file từ máy khác rồi gộp vào dữ liệu đang có.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDateTime
import vn.hockinhdich.model.GoiSaoLuu
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoTienDo
import vn.hockinhdich.model.PhanSaoLuu
import vn.hockinhdich.model.SaoLuu

class SaoLuuController(
    private val nhatKy: KhoNhatKy, private val tienDo: KhoTienDo, private val them: List<PhanSaoLuu> = emptyList(),
    private val bayGio: () -> LocalDateTime = LocalDateTime::now, private val sauKhiNhan: () -> Unit,
) {
    var thongBao by mutableStateOf<String?>(null)
        private set

    val tenFile: String get() = "hoc-kinh-dich-${bayGio().toLocalDate()}.json"

    /** Tóm tắt dữ liệu đang có trong máy này. */
    val dangCo: String get() = "${nhatKy.tatCa.size} lượt gieo, ${tienDo.baiXong.size} bài đã xong, ${tienDo.the.size} thẻ đã học" + them.joinToString("") { ", ${it.dem()} ${it.ten}" }

    fun noiDung(): String = SaoLuu.ghi(GoiSaoLuu(nhatKy.tatCa, tienDo.tienDo), bayGio(), them)

    fun daLuu(xong: Boolean) {
        thongBao = if (xong) "Đã lưu file $tenFile." else "Chưa lưu được file. Bạn thử lại hoặc chọn chỗ lưu khác."
    }

    /** Gộp chứ không thay, nên nhận nhầm file cũ cũng không mất gì. */
    fun nhan(chu: String?) {
        val g = chu?.let { SaoLuu.doc(it, them) }
        if (g == null) {
            thongBao = "File này không phải bản sao lưu của app, hoặc đã hỏng. Dữ liệu trong máy vẫn giữ nguyên."
            return
        }
        val truoc = nhatKy.tatCa.size
        nhatKy.ghep(g.nhatKy)
        tienDo.ghep(g.tienDo)
        g.ghepThem.forEach { it() }
        sauKhiNhan()
        thongBao = "Đã nhận file, thêm ${nhatKy.tatCa.size - truoc} lượt gieo. Máy này giờ có $dangCo."
    }

    fun boThongBao() {
        thongBao = null
    }
}
