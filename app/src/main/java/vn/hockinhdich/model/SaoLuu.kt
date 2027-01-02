// Gói nhật ký và tiến độ học thành một file JSON để giữ lại hoặc chuyển sang máy khác, và đọc file đó về.
package vn.hockinhdich.model

import java.time.LocalDateTime
import org.json.JSONArray
import org.json.JSONObject

/** [ghepThem] là việc ghép của các môn khác, đã đọc thử xong, gọi thì mới ghi. */
class GoiSaoLuu(val nhatKy: List<LuotGieo>, val tienDo: TienDo, val ghepThem: List<() -> Unit> = emptyList())

/** Dữ liệu của một môn trong file sao lưu, nằm ở khóa [khoa]. [chuanBi] đọc thử, hỏng thì ném lỗi, rồi trả về hàm ghi thật. */
class PhanSaoLuu(val khoa: String, val ten: String, val dem: () -> Int, val xuat: () -> Any, val chuanBi: (JSONObject, String) -> () -> Unit)

object SaoLuu {
    private const val TEN_APP = "hoc-kinh-dich"
    private const val PHIEN_BAN = 1

    fun ghi(g: GoiSaoLuu, luc: LocalDateTime, them: List<PhanSaoLuu> = emptyList()): String = JSONObject()
        .put("app", TEN_APP).put("phienBan", PHIEN_BAN).put("luc", luc.withNano(0).toString())
        .put("nhatKy", JSONArray(g.nhatKy.map { it.thanhJson() })).put("tienDo", g.tienDo.thanhJson())
        .also { o -> them.forEach { o.put(it.khoa, it.xuat()) } }.toString()

    /** null khi file không phải bản sao lưu của app, hoặc bị hỏng. Đọc trọn rồi mới trả về, nên không bao giờ nhận một nửa. */
    fun doc(chu: String, them: List<PhanSaoLuu> = emptyList()): GoiSaoLuu? = try {
        val o = JSONObject(chu)
        if (o.optString("app") != TEN_APP || o.getInt("phienBan") > PHIEN_BAN) null
        else GoiSaoLuu(o.getJSONArray("nhatKy").doiTuong().map(::luotTuJson).onEach(::kiem), TienDo.tuJson(o.getJSONObject("tienDo")),
            // Môn chưa có trong file cũ thì bỏ qua.
            them.filter { o.has(it.khoa) }.map { it.chuanBi(o, it.khoa) })
    } catch (e: Exception) {
        null
    }

    private fun kiem(l: LuotGieo) {
        require(l.hao.length == 6 && l.hao.all { it in "01" })
        require(l.dong.all { it in 1..6 } && l.dong == l.dong.distinct().sorted())
        require(!l.cach.laMaiHoa || l.dong.size == 1)
    }
}
