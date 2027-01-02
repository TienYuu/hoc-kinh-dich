// Lá số Bát Tự đã lưu: chỉ ghi dữ kiện sinh, lá số được tính lại khi mở. Nằm trong bộ nhớ riêng của app, không gửi đi đâu.
package vn.hockinhdich.model.battu

import java.io.File
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import vn.hockinhdich.model.doiTuong
import vn.hockinhdich.model.ghiAnToan

class KhoSinhBatTu(private val file: File) {
    /** Mới nhất đứng đầu. */
    var tatCa: List<SinhBatTu> = doc()
        private set

    fun tim(id: Long): SinhBatTu? = tatCa.find { it.id == id }

    /** Thêm mới, hoặc thay lá số cùng id. */
    fun luu(p: SinhBatTu) = ghi((tatCa.filter { it.id != p.id } + p).sortedByDescending { it.id })

    fun xoa(id: Long) = ghi(tatCa.filter { it.id != id })

    fun xuat(): Any = JSONArray(tatCa.map(::thanhJson))

    /** Đọc thử trước, hỏng thì ném lỗi; hàm trả về mới ghi thật. Lá số đã có thì giữ bản trong máy. */
    fun chuanBiGhep(o: JSONObject, khoa: String): () -> Unit {
        val khac = o.getJSONArray(khoa).doiTuong().map(::tuJson).onEach { require((it.phut ?: 0) < 1440 && it.ngay.year in 1900..2100) }
        return { ghi((tatCa + khac).distinctBy { it.id }.sortedByDescending { it.id }) }
    }

    private fun ghi(ds: List<SinhBatTu>) {
        file.ghiAnToan(JSONArray(ds.map(::thanhJson)).toString())
        tatCa = ds
    }

    private fun doc(): List<SinhBatTu> {
        if (!file.exists()) return emptyList()
        return try {
            JSONArray(file.readText()).doiTuong().map(::tuJson)
        } catch (e: Exception) {
            file.copyTo(File(file.path + ".loi"), overwrite = true)
            emptyList()
        }
    }

    /** Phút −1 là không rõ giờ sinh. */
    private fun thanhJson(p: SinhBatTu) = JSONObject()
        .put("id", p.id).put("ten", p.ten).put("nam", if (p.nam) 1 else 0).put("ngay", p.ngay.toString()).put("phut", p.phut ?: -1).put("giuNgay", if (p.giuNgay) 1 else 0)

    private fun tuJson(o: JSONObject) = SinhBatTu(
        o.getLong("id"), o.getString("ten"), o.getInt("nam") == 1, LocalDate.parse(o.getString("ngay")), o.getInt("phut").takeIf { it >= 0 }, o.getInt("giuNgay") == 1,
    )
}
