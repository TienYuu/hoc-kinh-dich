// Tranh minh họa một quẻ: danh sách hình (đường SVG, khóa màu) và hàm đọc từ JSON.
package vn.hockinhdich.model

import org.json.JSONArray
import org.json.JSONObject

/** `to` là màu tô, `ke` là màu nét, `day` là độ dày nét. Có `trong` thì `d` là khung cắt, chỉ vẽ phần nằm trong khung. */
class HinhVe(val d: String, val to: Char?, val ke: Char?, val day: Float, val trong: List<HinhVe>?)

/** Khung vẽ rộng [RONG], cao [CAO]. */
class Tranh(val moTa: String, val hinh: List<HinhVe>) {
    companion object {
        const val RONG = 480f
        const val CAO = 360f
    }
}

internal fun docTranh(o: JSONObject) = Tranh(o.getString("moTa"), docHinh(o.getJSONArray("hinh")))

private fun docHinh(a: JSONArray): List<HinhVe> = a.doiTuong().map { h ->
    val trong = h.optJSONArray("trong")?.let(::docHinh)
    HinhVe(
        h.getString(if (trong == null) "d" else "cat"), h.optString("to").firstOrNull(), h.optString("ke").firstOrNull(),
        h.optString("day").toFloatOrNull() ?: 0f, trong,
    )
}
