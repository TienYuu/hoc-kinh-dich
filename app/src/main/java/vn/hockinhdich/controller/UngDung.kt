// Nơi tạo kho dữ liệu và mọi controller; sống qua lần xoay màn hình.
package vn.hockinhdich.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import java.io.File
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.KhoTienDo

class UngDung(app: Application) : AndroidViewModel(app) {
    private val kho = KhoNoiDung { ten -> app.assets.open("noi-dung/$ten").bufferedReader().use { it.readText() } }
    private val khoNhatKy = KhoNhatKy(File(app.filesDir, "nhat-ky.json"))

    val dieuHuong = DieuHuong()
    val gieoQue = GieoQueController(khoNhatKy, moKetQua = { dieuHuong.mo(Man.KetQua(it)) })
    val ketQua = KetQuaController(kho, khoNhatKy)
    val traCuu = TraCuuController(kho)
    val hoc = HocController(kho, KhoTienDo(File(app.filesDir, "tien-do.json")))
    val nhatKy = NhatKyController(kho, khoNhatKy)
}
