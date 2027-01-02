// Tạo mọi controller từ kho nội dung và thư mục lưu dữ liệu; dùng chung cho bản Android và bản web.
package vn.hockinhdich.controller

import java.io.File
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.KhoTienDo
import vn.hockinhdich.model.PhanSaoLuu
import vn.hockinhdich.model.battu.KhoBatTu
import vn.hockinhdich.model.battu.KhoSinhBatTu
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
    val nhatKy = NhatKyController(kho, khoNhatKy, tinhKetQua)

    private val khoTuVi = KhoTuVi(kho)
    private val khoLaSo = KhoLaSo(File(thuMuc, "la-so.json"))
    private val tienDoTuVi = KhoTienDo(File(thuMuc, "tien-do-tu-vi.json"))
    val tuVi = TuViController(khoTuVi, khoLaSo, { dieuHuong.thay(Man.XemLaSo(it)) })
    val hocTuVi = HocTuViController(khoTuVi, tienDoTuVi, hoc::ghiBaiMonKhac)

    private val khoBatTu = KhoBatTu(kho)
    private val khoSinhBatTu = KhoSinhBatTu(File(thuMuc, "bat-tu.json"))
    private val tienDoBatTu = KhoTienDo(File(thuMuc, "tien-do-bat-tu.json"))
    val batTu = BatTuController(khoBatTu, khoSinhBatTu, { dieuHuong.thay(Man.XemBatTu(it)) })
    val hocBatTu = HocBatTuController(khoBatTu, tienDoBatTu, hoc::ghiBaiMonKhac)

    /** Mỗi môn thêm vào file sao lưu bằng một dòng ở đây. */
    private val phanThem = listOf(
        PhanSaoLuu("laSoTuVi", "lá số Tử Vi", { khoLaSo.tatCa.size }, khoLaSo::xuat, khoLaSo::chuanBiGhep),
        PhanSaoLuu("tienDoTuVi", "bài Tử Vi đã xong", { tienDoTuVi.baiXong.size }, tienDoTuVi::xuat, tienDoTuVi::chuanBiGhep),
        PhanSaoLuu("laSoBatTu", "lá số Bát Tự", { khoSinhBatTu.tatCa.size }, khoSinhBatTu::xuat, khoSinhBatTu::chuanBiGhep),
        PhanSaoLuu("tienDoBatTu", "bài Bát Tự đã xong", { tienDoBatTu.baiXong.size }, tienDoBatTu::xuat, tienDoBatTu::chuanBiGhep),
    )
    val saoLuu = SaoLuuController(khoNhatKy, khoTienDo, phanThem) { hoc.taiLai(); quiz.taiLai(); nhatKy.taiLai(); tuVi.taiLai(); hocTuVi.taiLai(); batTu.taiLai(); hocBatTu.taiLai() }
}
