// Màn hình gieo quẻ: câu hỏi, việc, cách gieo, từng lần tung xu; xong thì lưu nhật ký và mở kết quả.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.Instant
import java.time.LocalDateTime
import vn.hockinhdich.model.CachGieo
import vn.hockinhdich.model.GieoXu
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.LanGieo
import vn.hockinhdich.model.LichAm
import vn.hockinhdich.model.LuotGieo
import vn.hockinhdich.model.MaiHoa
import vn.hockinhdich.model.QueMaiHoa
import vn.hockinhdich.model.ThoiDiem
import vn.hockinhdich.model.Viec

class GieoQueController(
    private val nhatKy: KhoNhatKy,
    private val moKetQua: (Long) -> Unit,
    private val bayGio: () -> LocalDateTime = LocalDateTime::now,
) {
    var cauHoi by mutableStateOf("")
    var viec by mutableStateOf(Viec.HIEN_TAI)
    var cach by mutableStateOf(CachGieo.DONG_XU)
        private set

    /** true khi người dùng tung xu thật rồi tự nhập số mặt ngửa. */
    var tuNhap by mutableStateOf(false)
    var cacLan by mutableStateOf(emptyList<LanGieo>())
        private set

    /** Ba đồng xu của lần tung gần nhất, true là ngửa. */
    var xu by mutableStateOf<List<Boolean>?>(null)
        private set
    var soTren by mutableStateOf("")
        private set
    var soDuoi by mutableStateOf("")
        private set

    val duSauHao: Boolean get() = cacLan.size == 6
    val duHaiSo: Boolean get() = (soTren.toIntOrNull() ?: 0) > 0 && (soDuoi.toIntOrNull() ?: 0) > 0

    fun chonCach(c: CachGieo) {
        cach = c
    }

    fun nhapSoTren(s: String) {
        soTren = s.filter(Char::isDigit).take(6)
    }

    fun nhapSoDuoi(s: String) {
        soDuoi = s.filter(Char::isDigit).take(6)
    }

    fun tung() {
        if (duSauHao) return
        val moi = GieoXu.tung()
        xu = moi
        cacLan = cacLan + GieoXu.thanhLan(moi)
    }

    fun nhapSoNgua(ngua: Int) {
        if (duSauHao) return
        xu = List(3) { it < ngua }
        cacLan = cacLan + LanGieo(ngua)
    }

    fun boLanCuoi() {
        cacLan = cacLan.dropLast(1)
        xu = null
    }

    fun gieoLai() {
        cacLan = emptyList()
        xu = null
    }

    fun thoiDiemNay(): ThoiDiem = LichAm.thoiDiem(bayGio())

    fun xemKetQua() {
        if (duSauHao) luu(GieoXu.hao(cacLan), GieoXu.haoDong(cacLan), bayGio())
    }

    fun lapMaiHoa() {
        val luc = bayGio()
        val q: QueMaiHoa = when {
            cach == CachGieo.MAI_HOA_GIO -> MaiHoa.theoThoiDiem(LichAm.thoiDiem(luc))
            duHaiSo -> MaiHoa.theoHaiSo(soTren.toInt(), soDuoi.toInt())
            else -> return
        }
        luu(q.ban, listOf(q.dong), luc)
    }

    private fun luu(hao: String, dong: List<Int>, luc: LocalDateTime) {
        val id = maxOf(Instant.now().toEpochMilli(), (nhatKy.tatCa.firstOrNull()?.id ?: 0) + 1)
        nhatKy.them(LuotGieo(id, luc.withNano(0), cach, cauHoi.trim(), viec, hao, dong, viec.dungThan))
        gieoLai()
        cauHoi = ""
        soTren = ""
        soDuoi = ""
        moKetQua(id)
    }
}
