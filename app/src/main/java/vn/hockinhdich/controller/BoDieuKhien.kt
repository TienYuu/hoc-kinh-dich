// Tạo mọi controller từ kho nội dung và thư mục lưu dữ liệu; dùng chung cho bản Android và bản web.
package vn.hockinhdich.controller

import java.io.File
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.KhoTienDo

class BoDieuKhien(kho: KhoNoiDung, thuMuc: File) {
    private val khoNhatKy = KhoNhatKy(File(thuMuc, "nhat-ky.json"))

    val dieuHuong = DieuHuong()
    val gieoQue = GieoQueController(khoNhatKy, moKetQua = { dieuHuong.mo(Man.KetQua(it)) })
    val ketQua = KetQuaController(kho, khoNhatKy)
    val thuatNgu = ThuatNguController(kho)
    val traCuu = TraCuuController(kho)
    val hoc = HocController(kho, KhoTienDo(File(thuMuc, "tien-do.json")))
    val nhatKy = NhatKyController(kho, khoNhatKy)
}
