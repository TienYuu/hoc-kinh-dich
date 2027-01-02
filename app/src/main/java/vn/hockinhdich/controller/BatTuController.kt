// Lập và luận lá số Bát Tự: nhập ngày giờ sinh, lưu, chọn trụ, chọn đại vận và năm.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.Instant
import java.time.LocalDate
import vn.hockinhdich.model.LichDoi
import vn.hockinhdich.model.NgayAm
import vn.hockinhdich.model.battu.BatTu
import vn.hockinhdich.model.battu.CanDoi
import vn.hockinhdich.model.battu.DaiVan
import vn.hockinhdich.model.battu.KhoBatTu
import vn.hockinhdich.model.battu.KhoSinhBatTu
import vn.hockinhdich.model.battu.LapBatTu
import vn.hockinhdich.model.battu.LuanBatTu
import vn.hockinhdich.model.battu.LuanVanBatTu
import vn.hockinhdich.model.battu.SinhBatTu
import vn.hockinhdich.model.battu.TietKhi
import vn.hockinhdich.model.battu.ViTri
import vn.hockinhdich.model.tuvi.DoanLuan

enum class PhanBatTu(val ten: String) { TONG("Tổng luận"), TRU("Từng trụ"), VAN("Vận hạn") }

class BatTuController(
    kho: KhoBatTu, private val khoSinh: KhoSinhBatTu, private val moLaSo: (Long) -> Unit, private val homNay: () -> LocalDate = LocalDate::now,
) {
    private val luan = LuanBatTu(kho)
    var danhSach by mutableStateOf(khoSinh.tatCa)
        private set
    var vuaXoa by mutableStateOf<SinhBatTu?>(null)
        private set

    // Ô nhập
    var ten by mutableStateOf("")
    var ngay by mutableStateOf("")
        private set
    var thang by mutableStateOf("")
        private set
    var nam by mutableStateOf("")
        private set
    var gio by mutableStateOf("")
        private set
    var phut by mutableStateOf("")
        private set
    var amLich by mutableStateOf(false)
    var thangNhuan by mutableStateOf(false)
    var laNam by mutableStateOf<Boolean?>(null)
    var roGio by mutableStateOf(true)
    var giuNgay by mutableStateOf(false)
    private var dangSua by mutableStateOf<Long?>(null)
    val laSua: Boolean get() = dangSua != null

    fun nhapNgay(s: String) { ngay = so(s, 2) }
    fun nhapThang(s: String) { thang = so(s, 2) }
    fun nhapNam(s: String) { nam = so(s, 4) }
    fun nhapGio(s: String) { gio = so(s, 2) }
    fun nhapPhut(s: String) { phut = so(s, 2) }
    private fun so(s: String, dai: Int) = s.filter(Char::isDigit).take(dai)

    fun batDauNhap(p: SinhBatTu? = null) {
        dangSua = p?.id
        ten = p?.ten.orEmpty()
        ngay = p?.ngay?.dayOfMonth?.toString().orEmpty()
        thang = p?.ngay?.monthValue?.toString().orEmpty()
        nam = p?.ngay?.year?.toString().orEmpty()
        gio = p?.phut?.let { "${it / 60}" }.orEmpty()
        phut = p?.phut?.let { "${it % 60}" }.orEmpty()
        amLich = false
        thangNhuan = false
        laNam = p?.nam
        roGio = p == null || p.phut != null
        giuNgay = p?.giuNgay ?: false
    }

    /** Ngày dương lịch đã nhập; null khi chưa đủ hoặc không có ngày ấy. */
    val ngayDuong: LocalDate?
        get() {
            val d = ngay.toIntOrNull() ?: return null
            val t = thang.toIntOrNull() ?: return null
            val y = nam.toIntOrNull() ?: return null
            if (y !in 1900..2100 || t !in 1..12 || d < 1) return null
            return if (amLich) LichDoi.duongTuAm(NgayAm(d, t, y, thangNhuan)) else LichDoi.duong(y, t, d)
        }
    val duSo: Boolean get() = ngay.isNotEmpty() && thang.isNotEmpty() && nam.length == 4

    /** Phút trong ngày; để trống ô phút thì coi là 0. null khi chưa nhập giờ hoặc giờ không có thật. */
    val phutTrongNgay: Int?
        get() {
            val h = gio.toIntOrNull() ?: return null
            val m = if (phut.isEmpty()) 0 else phut.toInt()
            return if (h in 0..23 && m in 0..59) h * 60 + m else null
        }
    val gioHong: Boolean get() = roGio && gio.isNotEmpty() && phutTrongNgay == null
    val hoiGioTy: Boolean get() = roGio && (phutTrongNgay ?: 0) >= 23 * 60
    val duNhap: Boolean get() = ngayDuong != null && laNam != null && (!roGio || phutTrongNgay != null)

    private fun nguoi(id: Long): SinhBatTu? =
        if (!duNhap) null else SinhBatTu(id, ten.trim(), laNam!!, ngayDuong!!, if (roGio) phutTrongNgay else null, hoiGioTy && giuNgay)

    /** Lời nhắc khi sinh sát giờ đổi tiết, vì lệch ít phút cũng đổi trụ tháng, có khi cả trụ năm. */
    val nhacTiet: String?
        get() = nguoi(0)?.let { nhacTiet(LapBatTu.lap(it)) }

    fun nhacTiet(b: BatTu): String? {
        if (b.nguoi.phut == null) return LapBatTu.tietTrongNgay(b.nguoi.ngay)?.let {
            "Ngày này có tiết ${it.ten}, ${truDoi(it.ten)} đổi trong ngày. Không rõ giờ nên app tạm tính theo 12 giờ trưa."
        }
        if (b.phutToiTiet > 60) return null
        val giua = (b.tietTruoc.jd + b.tietSau.jd) / 2
        val vuaQua = TietKhi.jd(b.nguoi.ngay, b.nguoi.phut) < giua
        val tiet = (if (vuaQua) b.tietTruoc else b.tietSau).ten
        return "Sinh ${if (vuaQua) "sau" else "trước"} tiết $tiet chừng ${b.phutToiTiet} phút. Giờ sinh lệch một chút là ${truDoi(tiet)} đổi, nên hãy lập thêm một lá số ở phía bên kia để so."
    }

    private fun truDoi(tiet: String) = if (tiet == "Lập xuân") "cả trụ năm và trụ tháng" else "trụ tháng"

    fun lap() {
        val id = dangSua ?: maxOf(Instant.now().toEpochMilli(), (khoSinh.tatCa.firstOrNull()?.id ?: 0) + 1)
        khoSinh.luu(nguoi(id) ?: return)
        danhSach = khoSinh.tatCa
        dangSua = null
        moLaSo(id)
    }

    fun taiLai() { danhSach = khoSinh.tatCa }

    fun xoa(p: SinhBatTu) {
        khoSinh.xoa(p.id)
        vuaXoa = p
        taiLai()
    }

    fun hoanTac() {
        vuaXoa?.let(khoSinh::luu)
        vuaXoa = null
        taiLai()
    }

    fun boHoanTac() { vuaXoa = null }

    // Màn hình lá số
    private var dangXem: BatTu? = null
    var phan by mutableStateOf(PhanBatTu.TONG)
    var chon by mutableStateOf(ViTri.NGAY)
        private set
    var namXem by mutableStateOf(0)
        private set
    private var idXem by mutableStateOf<Long?>(null)

    fun laSo(id: Long): BatTu? {
        val p = khoSinh.tim(id) ?: return null
        dangXem?.let { if (it.nguoi == p) return it }
        return LapBatTu.lap(p).also { dangXem = it }
    }

    /** Mở một lá số khác thì về phần tổng luận, trụ ngày và năm nay. */
    fun moXem(id: Long) {
        if (idXem == id) return
        idXem = id
        phan = PhanBatTu.TONG
        chon = ViTri.NGAY
        namXem = homNay().year
    }

    fun chonTru(v: ViTri) {
        chon = v
        phan = PhanBatTu.TRU
    }

    /** Sửa lá số sang không rõ giờ thì trụ giờ không còn. */
    fun truDangXem(b: BatTu): ViTri = if (b.tru.any { it.viTri == chon }) chon else ViTri.NGAY

    fun namTrongTam(b: BatTu): Int = namXem.coerceIn(b.namSinh, b.daiVan.last().den)
    fun doiNam(b: BatTu, buoc: Int) { namXem = (namTrongTam(b) + buoc).coerceIn(b.namSinh, b.daiVan.last().den) }

    /** Chọn một vận thì năm đang xem nhảy tới năm đầu của vận ấy, trừ khi đã nằm trong vận. */
    fun chonVan(d: DaiVan) { if (namXem !in d.tu..d.den) namXem = d.tu }

    fun canDoi(b: BatTu) = CanDoi(b)
    fun tongLuan(b: BatTu): List<DoanLuan> = luan.tongLuan(b)
    fun luanTru(b: BatTu): List<DoanLuan> = luan.tru(b, truDangXem(b))
    fun luanVan(b: BatTu, d: DaiVan): LuanVanBatTu = luan.daiVan(b, d)
    fun luanNam(b: BatTu): LuanVanBatTu = luan.nam(b, namTrongTam(b))
}
