// Lá số đã lưu: chỉ ghi dữ kiện sinh, lá số được tính lại khi mở. Nằm trong bộ nhớ riêng của app, không gửi đi đâu.
package vn.hockinhdich.model.tuvi

import java.io.File
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject
import vn.hockinhdich.model.doiTuong
import vn.hockinhdich.model.ghiAnToan

class KhoLaSo(private val file: File) {
    /** Mới nhất đứng đầu. */
    var tatCa: List<NguoiSinh> = doc()
        private set

    fun tim(id: Long): NguoiSinh? = tatCa.find { it.id == id }

    /** Thêm mới, hoặc thay lá số cùng id. */
    fun luu(p: NguoiSinh) = ghi((tatCa.filter { it.id != p.id } + p).sortedByDescending { it.id })

    fun xoa(id: Long) = ghi(tatCa.filter { it.id != id })

    fun xuat(): Any = JSONArray(tatCa.map(::thanhJson))

    /** Đọc thử trước, hỏng thì ném lỗi; hàm trả về mới ghi thật. Lá số đã có thì giữ bản trong máy. */
    fun chuanBiGhep(o: JSONObject, khoa: String): () -> Unit {
        val khac = o.getJSONArray(khoa).doiTuong().map(::tuJson).onEach { require(it.gio in 0..12 && it.ngay.year in 1900..2100) }
        return { ghi((tatCa + khac).distinctBy { it.id }.sortedByDescending { it.id }) }
    }

    private fun ghi(ds: List<NguoiSinh>) {
        file.ghiAnToan(JSONArray(ds.map(::thanhJson)).toString())
        tatCa = ds
    }

    private fun doc(): List<NguoiSinh> {
        if (!file.exists()) return emptyList()
        return try {
            JSONArray(file.readText()).doiTuong().map(::tuJson)
        } catch (e: Exception) {
            file.copyTo(File(file.path + ".loi"), overwrite = true)
            emptyList()
        }
    }

    private fun thanhJson(p: NguoiSinh) = JSONObject()
        .put("id", p.id).put("ten", p.ten).put("nam", if (p.nam) 1 else 0).put("ngay", p.ngay.toString()).put("gio", p.gio)
        .put("nhuanChiaDoi", if (p.tuyChon.nhuanChiaDoi) 1 else 0).put("canhAmKy", if (p.tuyChon.canhAmKy) 1 else 0)

    private fun tuJson(o: JSONObject) = NguoiSinh(
        o.getLong("id"), o.getString("ten"), o.getInt("nam") == 1, LocalDate.parse(o.getString("ngay")), o.getInt("gio"),
        TuyChon(o.getInt("nhuanChiaDoi") == 1, o.getInt("canhAmKy") == 1),
    )
}
