// Nội dung chữ của phần Bát Tự: nghĩa can, thập thần, cách cục, thần sát, lời khuyên và bài học; đọc từ assets/noi-dung/bat-tu.
package vn.hockinhdich.model.battu

import org.json.JSONArray
import org.json.JSONObject
import vn.hockinhdich.model.BaiHoc
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CauHoi
import vn.hockinhdich.model.Hanh
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.chuoi
import vn.hockinhdich.model.doiTuong

data class NghiaCan(val hinh: String, val tinh: String, val yeu: String)

/** [noiVe] đọc nối sau "nói về"; [tru] theo thứ tự của [ViTri]. */
data class NghiaThan(val noiVe: String, val nhieu: String, val tru: List<String>)

data class NghiaCach(val ten: String, val han: String, val nghia: String, val viec: String)

data class NghiaHanh(val net: String, val nghe: String, val nuoi: String, val vang: String)

/** [loai] là cat, sat hoặc khac. */
data class NghiaThanSat(val ten: String, val han: String, val loai: String, val cachTra: String, val nghia: String)

data class NghiaQuanHe(val ten: String, val nghia: String)

class KhoBatTu(private val kho: KhoNoiDung) {
    private val goi by lazy { JSONObject(kho.doc("bat-tu/giai-nghia.json")) }
    private val nen by lazy { goi.getJSONObject("nen") }
    private val truongSinh by lazy { goi.getJSONObject("truongSinh") }
    private fun bang(khoa: String) = goi.getJSONArray(khoa).doiTuong()

    private val can by lazy { bang("can").associate { it.getString("ten") to NghiaCan(it.getString("hinh"), it.getString("tinh"), it.getString("yeu")) } }
    private val than by lazy { bang("than").associate { it.getString("ten") to NghiaThan(it.getString("noiVe"), it.getString("nhieu"), it.getJSONArray("tru").chuoi()) } }
    private val cach by lazy { bang("cach").map { NghiaCach(it.getString("ten"), it.getString("han"), it.getString("nghia"), it.getString("viec")) }.associateBy { it.ten } }
    private val hanh by lazy { bang("hanh").associate { it.getString("ten") to NghiaHanh(it.getString("net"), it.getString("nghe"), it.getString("nuoi"), it.getString("vang")) } }
    private val quanHe by lazy { bang("quanHe").associate { it.getString("ma") to NghiaQuanHe(it.getString("ten"), it.getString("nghia")) } }
    val thanSat: Map<String, NghiaThanSat> by lazy {
        bang("thanSat").map { NghiaThanSat(it.getString("ten"), it.getString("han"), it.getString("loai"), it.getString("cachTra"), it.getString("nghia")) }.associateBy { it.ten }
    }
    val tenCach: Set<String> get() = cach.keys

    fun can(c: Can): NghiaCan = can.getValue(c.ten)
    fun than(t: ThapThan): NghiaThan = than.getValue(t.ten)
    fun cach(ten: String): NghiaCach = cach.getValue(ten)
    fun hanh(h: Hanh): NghiaHanh = hanh.getValue(h.ten)
    fun quanHe(l: LoaiQuanHe): NghiaQuanHe = quanHe.getValue(l.name)
    fun truongSinh(ten: String): String = truongSinh.getString(ten)
    fun nen(khoa: String): String = nen.getString(khoa)

    val baiHoc: List<BaiHoc> by lazy {
        JSONArray(kho.doc("bat-tu/bai-hoc.json")).doiTuong().map { o ->
            BaiHoc(
                o.getString("id"), "bat-tu", o.getInt("thuTu"), o.getString("tieuDe"), o.getString("noiDung"),
                o.getJSONArray("cauHoi").doiTuong().map { CauHoi(it.getString("hoi"), it.getJSONArray("phuongAn").chuoi(), it.getInt("dung"), it.getString("giaiThich")) },
                null, null,
            )
        }
    }
}
