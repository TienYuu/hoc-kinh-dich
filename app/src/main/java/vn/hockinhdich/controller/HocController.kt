// Bài học và ôn tập: việc của hôm nay, danh sách bài, câu hỏi, ví dụ kèm lời giải, thẻ ghi nhớ 64 quẻ.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import vn.hockinhdich.model.BaiHoc
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.KhoTienDo
import vn.hockinhdich.model.NgayHoc
import vn.hockinhdich.model.QueTomTat

class HocController(
    private val kho: KhoNoiDung, private val tienDo: KhoTienDo, private val tinhKetQua: TinhKetQua,
    private val homNay: () -> LocalDate = LocalDate::now,
) {
    val nhom: List<Pair<String, List<BaiHoc>>> by lazy {
        val ten = mapOf("nen-tang" to "Nền tảng", "mai-hoa" to "Mai Hoa Dịch Số", "luc-hao" to "Lục Hào", "thuc-hanh" to "Thực hành luận quẻ",
            "nguon-goc" to "Nguồn gốc và tư tưởng", "chuyen-xua" to "Chuyện bói trong sử cổ",
            "he-tu" to "Đọc Hệ từ và Thuyết quái", "an-que" to "Án quẻ cổ")
        kho.baiHoc.groupBy { it.nhom }.map { (k, v) -> ten.getValue(k) to v }
    }
    val tongSoBai: Int get() = kho.baiHoc.size
    var baiXong by mutableStateOf(tienDo.baiXong)
        private set

    // Hôm nay
    val baiKeTiep: BaiHoc? get() = kho.baiHoc.firstOrNull { it.id !in baiXong }
    val daLamHomNay: NgayHoc get() = tienDo.trongNgay(homNay())
    val chuoiNgay: Int get() = tienDo.chuoiNgay(homNay())

    /** Bảy ngày gần nhất, hôm nay đứng cuối; true là có học. */
    val bayNgay: List<Pair<LocalDate, Boolean>>
        get() = (6 downTo 0).map { homNay().plusDays(-it.toLong()) }.map { it to (it in tienDo.tienDo.ngay) }

    /** Xong một bài của môn khác (Tử Vi...) cũng tính là hôm nay có học. */
    fun ghiBaiMonKhac() = tienDo.ghiBaiMonKhac(homNay())

    fun taiLai() {
        baiXong = tienDo.baiXong
        thuoc = quayThuoc()
    }

    /** Phương án đã chọn, khóa là "mã bài/số câu". */
    private val daChon = mutableStateMapOf<String, Int>()

    fun bai(id: String): BaiHoc = kho.bai(id)

    fun baiSau(id: String): BaiHoc? = kho.baiHoc.getOrNull(kho.baiHoc.indexOfFirst { it.id == id } + 1)

    fun luaChon(id: String, cau: Int): Int? = daChon["$id/$cau"]

    /** Trả lời hết câu hỏi thì bài được tính là xong. */
    fun traLoi(id: String, cau: Int, phuongAn: Int) {
        daChon["$id/$cau"] = phuongAn
        if (bai(id).cauHoi.indices.all { luaChon(id, it) != null }) {
            tienDo.danhDauXong(id, homNay())
            baiXong = tienDo.baiXong
        }
    }

    private val viDu = HashMap<String, KetQua?>()
    private var daMoGiai by mutableStateOf(emptySet<String>())

    /** Quẻ mẫu của bài, tính bằng đúng bộ luận của màn hình kết quả. */
    fun viDu(id: String): KetQua? = viDu.getOrPut(id) { bai(id).gieo?.let { tinhKetQua.tinh(it.luot) } }

    fun daMoLoiGiai(id: String): Boolean = id in daMoGiai

    fun moLoiGiai(id: String) {
        daMoGiai = daMoGiai + id
    }

    fun tomTat(so: Int): QueTomTat = kho.tomTat(so)

    // Thẻ ghi nhớ
    private var hangDoi by mutableStateOf(emptyList<Int>())
    var daLat by mutableStateOf(false)
        private set
    /** Quẻ đã thuộc: thẻ đã lên hộp 3 trở đi. */
    var thuoc by mutableStateOf(quayThuoc())
        private set

    val theDangHoi: QueTomTat? get() = hangDoi.firstOrNull()?.let(kho::tomTat)
    val conLai: Int get() = hangDoi.size
    fun soTheCanOn(): Int = tienDo.canOn(homNay()).size

    /** Số thẻ chưa học lần nào có thể học thêm khi đã xong phần của hôm nay. */
    val soTheHocThem: Int get() = tienDo.theMoi(KhoTienDo.MOI_MOI_NGAY).size

    fun batDauOn(hocThem: Boolean = false) {
        hangDoi = if (hocThem) tienDo.theMoi(KhoTienDo.MOI_MOI_NGAY) else tienDo.canOn(homNay())
        daLat = false
    }

    private fun quayThuoc(): Set<Int> = tienDo.the.filterValues { it.hop >= 3 }.keys

    fun lat() {
        daLat = true
    }

    /** Quẻ quên được đưa về cuối hàng để hỏi lại trong buổi này. */
    fun danhGia(nho: Boolean) {
        val so = hangDoi.firstOrNull() ?: return
        tienDo.traLoi(so, nho, homNay())
        hangDoi = hangDoi.drop(1) + if (nho) emptyList() else listOf(so)
        thuoc = quayThuoc()
        daLat = false
    }
}
