// Nhật ký gieo quẻ: chỉ lưu dữ kiện gốc, lời luận được tính lại khi mở. Ghi JSON vào bộ nhớ riêng của app.
package vn.hockinhdich.model

import java.io.File
import java.time.LocalDateTime
import org.json.JSONArray
import org.json.JSONObject

enum class CachGieo(val ten: String) {
    DONG_XU("Ba đồng xu"), MAI_HOA_GIO("Mai Hoa theo giờ"), MAI_HOA_SO("Mai Hoa theo số");

    val laMaiHoa: Boolean get() = this != DONG_XU
}

/** `thucTe` là việc về sau diễn ra thế nào, do người dùng ghi; null là chưa ghi. */
data class LuotGieo(
    val id: Long, val luc: LocalDateTime, val cach: CachGieo, val cauHoi: String, val viec: Viec,
    val hao: String, val dong: List<Int>, val dungThan: DungThan, val ghiChu: String = "",
    val thucTe: Muc? = null,
)

/** Ghi qua file tạm rồi đổi tên, để app bị tắt giữa chừng không làm hỏng dữ liệu cũ. */
internal fun File.ghiAnToan(chu: String) {
    parentFile?.mkdirs()
    val tam = File(path + ".tam")
    tam.writeText(chu)
    if (!tam.renameTo(this)) { writeText(chu); tam.delete() }
}

class KhoNhatKy(private val file: File) {
    /** Mới nhất đứng đầu. */
    var tatCa: List<LuotGieo> = docFile()
        private set

    fun tim(id: Long): LuotGieo? = tatCa.find { it.id == id }

    fun them(l: LuotGieo) = luu(listOf(l) + tatCa)

    fun sua(l: LuotGieo) = luu(tatCa.map { if (it.id == l.id) l else it })

    fun xoa(id: Long) = luu(tatCa.filter { it.id != id })

    /** Đưa lại mục vừa xóa vào đúng thứ tự thời gian. */
    fun khoiPhuc(l: LuotGieo) = luu((tatCa + l).sortedByDescending { it.id })

    /** Nhận thêm nhật ký của máy khác. Lượt đã có thì chỉ bù phần ghi chú và kết quả còn trống. */
    fun ghep(khac: List<LuotGieo>) {
        val cu = tatCa.associateBy { it.id }
        val moi = khac.associate { k ->
            k.id to (cu[k.id]?.let { it.copy(ghiChu = it.ghiChu.ifEmpty { k.ghiChu }, thucTe = it.thucTe ?: k.thucTe) } ?: k)
        }
        luu((cu + moi).values.sortedByDescending { it.id })
    }

    private fun luu(ds: List<LuotGieo>) {
        file.ghiAnToan(JSONArray(ds.map { it.thanhJson() }).toString())
        tatCa = ds
    }

    private fun docFile(): List<LuotGieo> {
        if (!file.exists()) return emptyList()
        return try {
            JSONArray(file.readText()).doiTuong().map(::luotTuJson)
        } catch (e: Exception) {
            // Giữ lại file lỗi để còn cứu được, không ghi đè.
            file.copyTo(File(file.path + ".loi"), overwrite = true)
            emptyList()
        }
    }
}

internal fun LuotGieo.thanhJson(): JSONObject = JSONObject()
    .put("id", id).put("luc", luc.toString()).put("cach", cach.name).put("cauHoi", cauHoi)
    .put("viec", viec.name).put("hao", hao).put("dong", JSONArray(dong))
    .put("dungThan", dungThan.name).put("ghiChu", ghiChu).put("thucTe", thucTe?.name.orEmpty())

internal fun luotTuJson(o: JSONObject) = LuotGieo(
    o.getLong("id"), LocalDateTime.parse(o.getString("luc")), CachGieo.valueOf(o.getString("cach")),
    o.getString("cauHoi"), Viec.valueOf(o.getString("viec")), o.getString("hao"),
    o.getJSONArray("dong").let { a -> List(a.length()) { a.getInt(it) } },
    DungThan.valueOf(o.getString("dungThan")), o.optString("ghiChu"),
    // Có từ bản 0.8.
    o.optString("thucTe").takeIf { it.isNotEmpty() }?.let(Muc::valueOf),
)
