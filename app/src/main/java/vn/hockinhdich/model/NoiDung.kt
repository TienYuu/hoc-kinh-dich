// Kiểu dữ liệu nội dung (quẻ, bài học) và kho đọc JSON; hàm mở file được truyền vào để không phụ thuộc Android.
package vn.hockinhdich.model

import java.time.LocalDateTime
import org.json.JSONArray
import org.json.JSONObject

data class QueTomTat(
    val so: Int, val ten: String, val tenDayDu: String, val chuHan: String,
    val hao: String, val loai: String, val cauNho: String,
)

/** Một đoạn lời cổ. `han` rỗng khi không có nguyên văn; `chieu` là lời nghiêng về thuận hay khó. `trinhDi`, `chuHy` là lời chú, rỗng khi bản sách bị thiếu. */
data class DoanLoi(
    val han: String, val hanViet: String, val ngoTatTo: String, val giai: String, val chieu: Muc,
    val trinhDi: String = "", val chuHy: String = "",
)

/** Một lời trong Tiêu thị Dịch lâm, ứng với một cặp quẻ gốc và quẻ biến. */
data class LoiLam(val han: String, val dich: String)

data class QueDayDu(
    val tomTat: QueTomTat, val queHo: Int, val queDao: Int, val queDoi: Int, val tuKhoa: List<String>,
    val loiQue: DoanLoi, val tuongHan: String, val tuongGiai: String, val loiHao: List<DoanLoi>, val loiDung: DoanLoi?,
    /** Cách cư xử mà quẻ khuyên, đọc nối sau chữ "khuyên". */
    val cach: String, val trieuHan: String, val trieuTen: String, val trieuNghia: String, val trieuChuyen: String,
    val goiY: Map<String, String>, val tuHoi: String,
    val coTranh: Boolean,
) {
    val so: Int get() = tomTat.so
}

/** `rieng` là câu chỉ hiểu được khi đang đọc bài, nên không đưa vào quiz. */
data class CauHoi(val hoi: String, val phuongAn: List<String>, val dung: Int, val giaiThich: String, val rieng: Boolean = false)

/** Quẻ mẫu của bài có ví dụ; `mongDoi` là kết luận mà lời giảng dựa vào, để test canh khi quy tắc luận đổi. */
data class GieoMau(val luot: LuotGieo, val mongDoi: Muc)

data class BaiHoc(
    val id: String, val nhom: String, val thuTu: Int, val tieuDe: String, val noiDung: String, val cauHoi: List<CauHoi>,
    /** Phần chỉ hiện sau khi người học bấm mở; null là bài không có lời giải riêng. */
    val loiGiai: String?, val gieo: GieoMau?,
)

class KhoNoiDung(internal val doc: (String) -> String) {
    val mucLuc: List<QueTomTat> by lazy { JSONArray(doc("que-muc-luc.json")).doiTuong().map(::docTomTat) }
    val baiHoc: List<BaiHoc> by lazy { JSONArray(doc("bai-hoc.json")).doiTuong().map(::docBai) }
    val thuatNgu: List<ThuatNgu> by lazy {
        JSONArray(doc("thuat-ngu.json")).doiTuong().map {
            ThuatNgu(it.getString("ten"), it.getJSONArray("cachViet").chuoi(), it.getString("nghia"), it.getString("bai"))
        }
    }
    private val theoHao by lazy { mucLuc.associateBy { it.hao } }
    private val daDoc = HashMap<Int, QueDayDu>()
    private val lamDaDoc = HashMap<Int, List<LoiLam>>()

    fun tomTat(so: Int): QueTomTat = mucLuc[so - 1]
    fun theoHao(hao: String): QueTomTat = theoHao.getValue(hao)
    fun bai(id: String): BaiHoc = baiHoc.first { it.id == id }
    fun que(so: Int): QueDayDu = daDoc.getOrPut(so) { docQue(JSONObject(doc("que/${haiSo(so)}.json"))) }

    /** 64 lời Dịch lâm của một quẻ gốc, theo thứ tự quẻ biến; quẻ biến trùng quẻ gốc là khi không có hào động. */
    fun dichLam(ban: Int): List<LoiLam> = lamDaDoc.getOrPut(ban) {
        JSONArray(doc("dich-lam/${haiSo(ban)}.json")).doiTuong().map { LoiLam(it.getString("han"), it.getString("dich")) }
    }

    /** Tranh vẽ tượng của quẻ; null khi quẻ chưa có tranh. */
    fun tranh(so: Int): Tranh? = if (que(so).coTranh) docTranh(JSONObject(doc("tranh/${haiSo(so)}.json"))) else null

    private fun haiSo(so: Int) = so.toString().padStart(2, '0')

    /** Lời ứng với quy tắc chọn; `que` là quẻ chứa đoạn đó. */
    fun loi(que: QueDayDu, viTri: Int?): DoanLoi = when (viTri) {
        null -> que.loiQue
        LoiCanDoc.DUNG -> que.loiDung ?: que.loiQue
        else -> que.loiHao[viTri - 1]
    }

    private fun docTomTat(o: JSONObject) = QueTomTat(
        o.getInt("so"), o.getString("ten"), o.getString("tenDayDu"), o.getString("chuHan"),
        o.getString("hao"), o.getString("loai"), o.getString("cauNho"),
    )

    private fun docLoi(o: JSONObject) =
        DoanLoi(
            o.optString("han"), o.optString("hanViet"), o.optString("ngoTatTo"), o.optString("giai"), Muc.valueOf(o.getString("chieu")),
            o.optString("trinhDi"), o.optString("chuHy"),
        )

    private fun docQue(o: JSONObject): QueDayDu {
        val tuong = o.getJSONObject("tuong")
        val trieu = o.getJSONObject("trieu")
        return QueDayDu(
            docTomTat(o), o.getInt("queHo"), o.getInt("queDao"), o.getInt("queDoi"), o.getJSONArray("tuKhoa").chuoi(),
            docLoi(o.getJSONObject("loiQue")), tuong.getString("daiTuongHan"), tuong.getString("giai"),
            o.getJSONArray("loiHao").doiTuong().map(::docLoi), o.optJSONObject("loiDung")?.let(::docLoi),
            o.getString("cach"), trieu.getString("han"), trieu.getString("ten"), trieu.getString("nghia"), trieu.getString("chuyen"),
            o.getJSONArray("goiY").doiTuong().associate { it.getString("viec") to it.getString("noiDung") }, o.getString("tuHoi"),
            o.getBoolean("coTranh"),
        )
    }

    private fun docBai(o: JSONObject) = BaiHoc(
        o.getString("id"), o.getString("nhom"), o.getInt("thuTu"), o.getString("tieuDe"), o.getString("noiDung"),
        o.getJSONArray("cauHoi").doiTuong().map {
            CauHoi(it.getString("hoi"), it.getJSONArray("phuongAn").chuoi(), it.getInt("dung"), it.getString("giaiThich"), it.getBoolean("rieng"))
        },
        o.optString("loiGiai").ifEmpty { null }, o.optJSONObject("gieo")?.let(::docGieo),
    )

    private fun docGieo(o: JSONObject): GieoMau {
        val viec = Viec.valueOf(o.getString("viec"))
        val dong = o.getJSONArray("dong").let { a -> List(a.length()) { a.getInt(it) } }
        val luot = LuotGieo(
            0, LocalDateTime.parse(o.getString("luc")), CachGieo.valueOf(o.getString("cach")), o.getString("cauHoi"), viec,
            tomTat(o.getInt("que")).hao, dong, viec.dungThan,
        )
        return GieoMau(luot, Muc.valueOf(o.getString("mongDoi")))
    }
}

internal fun JSONArray.doiTuong(): List<JSONObject> = List(length()) { getJSONObject(it) }
internal fun JSONArray.chuoi(): List<String> = List(length()) { getString(it) }
