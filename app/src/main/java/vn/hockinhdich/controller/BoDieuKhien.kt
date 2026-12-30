// Tạo mọi controller từ kho nội dung và thư mục lưu dữ liệu; dùng chung cho bản Android và bản web.
package vn.hockinhdich.controller

import java.io.File
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.KhoTienDo
import vn.hockinhdich.model.tuvi.KhoLaSo
import vn.hockinhdich.model.tuvi.KhoTuVi

class BoDieuKhien(kho: KhoNoiDung, thuMuc: File) {
    private val khoNhatKy = KhoNhatKy(File(thuMuc, "nhat-ky.json"))
    private val khoTienDo = KhoTienDo(File(thuMuc, "tien-do.json"))
    private val tinhKetQua = TinhKetQua(kho)

    val dieuHuong = DieuHuong()
    val gieoQue = GieoQueController(khoNhatKy, moKetQua = { dieuHuong.mo(Man.KetQua(it)) })
    val ketQua = KetQuaController(tinhKetQua, khoNhatKy)
    val thuatNgu = ThuatNguController(kho)
    val traCuu = TraCuuController(kho)
    val hoc = HocController(kho, khoTienDo, tinhKetQua)
    val quiz = QuizController(kho, khoTienDo)
    val nhatKy = NhatKyController(kho, khoNhatKy)

    private val khoTuVi = KhoTuVi(kho)
    val tuVi = TuViController(khoTuVi, KhoLaSo(File(thuMuc, "la-so.json")), { dieuHuong.thay(Man.XemLaSo(it)) })
    val hocTuVi = HocTuViController(khoTuVi, KhoTienDo(File(thuMuc, "tien-do-tu-vi.json")))
}
