// Lập và luận lá số Tử Vi: nhập ngày giờ sinh, lưu, chọn cung, chọn năm xem vận.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.Instant
import java.time.LocalDate
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.LichAm
import vn.hockinhdich.model.LichDoi
import vn.hockinhdich.model.NgayAm
import vn.hockinhdich.model.tuvi.AnSao
import vn.hockinhdich.model.tuvi.ChucNang
import vn.hockinhdich.model.tuvi.DoanLuan
import vn.hockinhdich.model.tuvi.KhoLaSo
import vn.hockinhdich.model.tuvi.KhoTuVi
import vn.hockinhdich.model.tuvi.LaSo
import vn.hockinhdich.model.tuvi.LuanCung
import vn.hockinhdich.model.tuvi.LuanTuVi
import vn.hockinhdich.model.tuvi.LuanVan
import vn.hockinhdich.model.tuvi.NghiaPhuTinh
import vn.hockinhdich.model.tuvi.NguoiSinh
import vn.hockinhdich.model.tuvi.TuyChon

enum class PhanLuan(val ten: String) { TONG("Tổng luận"), CUNG("Từng cung"), VAN("Vận hạn") }

class TuViController(
    private val kho: KhoTuVi, private val khoLaSo: KhoLaSo, private val moLaSo: (Long) -> Unit, private val homNay: () -> LocalDate = LocalDate::now,
) {
    private val luan = LuanTuVi(kho)
    var danhSach by mutableStateOf(khoLaSo.tatCa)
        private set
    var vuaXoa by mutableStateOf<NguoiSinh?>(null)
        private set

    // Ô nhập
    var ten by mutableStateOf("")
    var ngay by mutableStateOf("")
        private set
    var thang by mutableStateOf("")
        private set
    var nam by mutableStateOf("")
        private set
    var amLich by mutableStateOf(false)
    var thangNhuan by mutableStateOf(false)
    var laNam by mutableStateOf<Boolean?>(null)
    var gio by mutableStateOf<Int?>(null)
    var nhuanChiaDoi by mutableStateOf(false)
    var canhAmKy by mutableStateOf(false)
    private var dangSua by mutableStateOf<Long?>(null)
    val laSua: Boolean get() = dangSua != null

    fun nhapNgay(s: String) { ngay = so(s, 2) }
    fun nhapThang(s: String) { thang = so(s, 2) }
    fun nhapNam(s: String) { nam = so(s, 4) }
    private fun so(s: String, dai: Int) = s.filter(Char::isDigit).take(dai)

    fun batDauNhap(p: NguoiSinh? = null) {
        dangSua = p?.id
        ten = p?.ten.orEmpty()
        ngay = p?.ngay?.dayOfMonth?.toString().orEmpty()
        thang = p?.ngay?.monthValue?.toString().orEmpty()
        nam = p?.ngay?.year?.toString().orEmpty()
        amLich = false
        thangNhuan = false
        laNam = p?.nam
        gio = p?.gio
        nhuanChiaDoi = p?.tuyChon?.nhuanChiaDoi ?: false
        canhAmKy = p?.tuyChon?.canhAmKy ?: false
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

    /** Ngày âm dùng để an sao, đã xét giờ Tý sau 23 giờ. */
    val ngayAm: NgayAm? get() = ngayDuong?.let { LichAm.doiSangAm(if (gio == 12) it.plusDays(1) else it) }
    val hoiNhuan: Boolean get() = ngayAm?.let { it.nhuan && it.ngay > 15 } ?: false
    val hoiCanh: Boolean get() = ngayAm?.canChiNam?.can == Can.CANH
    val duNhap: Boolean get() = ngayDuong != null && laNam != null && gio != null

    fun lap() {
        val d = ngayDuong ?: return
        val id = dangSua ?: maxOf(Instant.now().toEpochMilli(), (khoLaSo.tatCa.firstOrNull()?.id ?: 0) + 1)
        khoLaSo.luu(NguoiSinh(id, ten.trim(), laNam ?: return, d, gio ?: return, TuyChon(hoiNhuan && nhuanChiaDoi, hoiCanh && canhAmKy)))
        danhSach = khoLaSo.tatCa
        dangSua = null
        moLaSo(id)
    }

    fun xoa(p: NguoiSinh) {
        khoLaSo.xoa(p.id)
        vuaXoa = p
        danhSach = khoLaSo.tatCa
    }

    fun hoanTac() {
        vuaXoa?.let(khoLaSo::luu)
        vuaXoa = null
        danhSach = khoLaSo.tatCa
    }

    fun boHoanTac() { vuaXoa = null }

    fun taiLai() { danhSach = khoLaSo.tatCa }

    // Màn hình lá số
    private var dangXem: Pair<NguoiSinh, LaSo>? = null
    var phan by mutableStateOf(PhanLuan.TONG)
    var chon by mutableStateOf(ChucNang.MENH)
        private set
    var namXem by mutableStateOf(0)
        private set
    private var idXem by mutableStateOf<Long?>(null)

    fun laSo(id: Long): LaSo? {
        val p = khoLaSo.tim(id) ?: return null
        dangXem?.let { (cu, l) -> if (cu == p) return l }
        return AnSao.lap(p).also { dangXem = p to it }
    }

    /** Mở một lá số khác thì về phần tổng luận, cung Mệnh và năm nay. */
    fun moXem(id: Long) {
        if (idXem == id) return
        idXem = id
        phan = PhanLuan.TONG
        chon = ChucNang.MENH
        namXem = LichAm.doiSangAm(homNay()).nam
    }

    fun chonCung(c: ChucNang) {
        chon = c
        phan = PhanLuan.CUNG
    }

    fun doiNam(l: LaSo, buoc: Int) {
        namXem = (namXem + buoc).coerceIn(l.ngayAm.nam, l.ngayAm.nam + 119)
    }

    fun tongLuan(l: LaSo): List<DoanLuan> = luan.tongLuan(l)
    fun luanCung(l: LaSo, c: ChucNang): LuanCung = luan.cung(l, l.theo(c))
    fun luanVan(l: LaSo): LuanVan = luan.van(l, namXem.coerceIn(l.ngayAm.nam, l.ngayAm.nam + 119))
    fun phuTinh(ten: String): NghiaPhuTinh? = kho.phuTinh[ten]
    fun trangSinh(ten: String): String = kho.trangSinh.getValue(ten)
}
