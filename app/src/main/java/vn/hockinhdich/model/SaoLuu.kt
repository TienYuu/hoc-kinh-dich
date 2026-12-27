// Gói nhật ký và tiến độ học thành một file JSON để giữ lại hoặc chuyển sang máy khác, và đọc file đó về.
package vn.hockinhdich.model

import java.time.LocalDateTime
import org.json.JSONArray
import org.json.JSONObject

class GoiSaoLuu(val nhatKy: List<LuotGieo>, val tienDo: TienDo)

object SaoLuu {
    private const val TEN_APP = "hoc-kinh-dich"
    private const val PHIEN_BAN = 1

    fun ghi(g: GoiSaoLuu, luc: LocalDateTime): String = JSONObject()
        .put("app", TEN_APP).put("phienBan", PHIEN_BAN).put("luc", luc.withNano(0).toString())
        .put("nhatKy", JSONArray(g.nhatKy.map { it.thanhJson() })).put("tienDo", g.tienDo.thanhJson()).toString()

    /** null khi file không phải bản sao lưu của app, hoặc bị hỏng. Đọc trọn rồi mới trả về, nên không bao giờ nhận một nửa. */
    fun doc(chu: String): GoiSaoLuu? = try {
        val o = JSONObject(chu)
        if (o.optString("app") != TEN_APP || o.getInt("phienBan") > PHIEN_BAN) null
        else GoiSaoLuu(o.getJSONArray("nhatKy").doiTuong().map(::luotTuJson).onEach(::kiem), TienDo.tuJson(o.getJSONObject("tienDo")))
    } catch (e: Exception) {
        null
    }

    private fun kiem(l: LuotGieo) {
        require(l.hao.length == 6 && l.hao.all { it in "01" })
        require(l.dong.all { it in 1..6 } && l.dong == l.dong.distinct().sorted())
        require(!l.cach.laMaiHoa || l.dong.size == 1)
    }
}
