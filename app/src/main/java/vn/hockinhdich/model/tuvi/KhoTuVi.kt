// Nội dung chữ của phần Tử Vi: nghĩa sao, cung, cách cục, lời khuyên và bài học; đọc từ assets/noi-dung/tu-vi.
package vn.hockinhdich.model.tuvi

import org.json.JSONArray
import org.json.JSONObject
import vn.hockinhdich.model.BaiHoc
import vn.hockinhdich.model.CauHoi
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.chuoi
import vn.hockinhdich.model.doiTuong

/** [cung] là lời đọc khi sao đứng ở từng cung, khóa là tên cung. */
data class NghiaChinhTinh(
    val ten: String, val han: String, val hanh: String, val nhom: String, val gon: String, val tinh: String, val sang: String, val ham: String,
    val cung: Map<String, String>,
)

enum class LoaiPhu { CAT, SAT, KHAC }

data class NghiaPhuTinh(val ten: String, val han: String, val loai: LoaiPhu, val nghia: String)

/** [chuVe] đọc nối sau chữ "chuyện"; [khuyen] theo thứ tự của [MucCung]. */
data class NghiaCung(val ten: String, val han: String, val chuVe: String, val cachDoc: String, val khuyen: List<String>)

data class CachCuc(val ma: String, val ten: String, val han: String, val dieuKien: String, val nghia: String)

class KhoTuVi(private val kho: KhoNoiDung) {
    private val goi by lazy { JSONObject(kho.doc("tu-vi/giai-nghia.json")) }
    private val nen by lazy { goi.getJSONObject("nen") }

    val chinhTinh: Map<String, NghiaChinhTinh> by lazy {
        goi.getJSONArray("chinhTinh").doiTuong().map { o ->
            val c = o.getJSONObject("cung")
            NghiaChinhTinh(
                o.getString("ten"), o.getString("han"), o.getString("hanh"), o.getString("nhom"), o.getString("gon"), o.getString("tinh"),
                o.getString("sang"), o.getString("ham"), ChucNang.entries.associate { it.ten to c.getString(it.ten) },
            )
        }.associateBy { it.ten }
    }
    val phuTinh: Map<String, NghiaPhuTinh> by lazy {
        goi.getJSONArray("phuTinh").doiTuong()
            .map { NghiaPhuTinh(it.getString("ten"), it.getString("han"), LoaiPhu.valueOf(it.getString("loai").uppercase()), it.getString("nghia")) }
            .associateBy { it.ten }
    }
    val trangSinh: Map<String, String> by lazy { goi.getJSONArray("trangSinh").doiTuong().associate { it.getString("ten") to it.getString("nghia") } }
    private val cung by lazy {
        goi.getJSONArray("cung").doiTuong().map {
            NghiaCung(it.getString("ten"), it.getString("han"), it.getString("chuVe"), it.getString("cachDoc"), listOf("thuan", "vua", "gang").map(it::getString))
        }.associateBy { it.ten }
    }
    val cachCuc: Map<String, CachCuc> by lazy {
        goi.getJSONArray("cachCuc").doiTuong()
            .map { CachCuc(it.getString("ma"), it.getString("ten"), it.getString("han"), it.getString("dieuKien"), it.getString("nghia")) }.associateBy { it.ma }
    }

    fun cung(c: ChucNang): NghiaCung = cung.getValue(c.ten)
    fun nen(khoa: String): String = nen.getString(khoa)

    val baiHoc: List<BaiHoc> by lazy {
        JSONArray(kho.doc("tu-vi/bai-hoc.json")).doiTuong().map { o ->
            BaiHoc(
                o.getString("id"), "tu-vi", o.getInt("thuTu"), o.getString("tieuDe"), o.getString("noiDung"),
                o.getJSONArray("cauHoi").doiTuong().map { CauHoi(it.getString("hoi"), it.getJSONArray("phuongAn").chuoi(), it.getInt("dung"), it.getString("giaiThich")) },
                null, null,
            )
        }
    }
}
