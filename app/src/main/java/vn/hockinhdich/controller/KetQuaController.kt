// Màn hình kết quả: từ một lượt gieo đã lưu, tính quẻ, lời cần đọc và lời luận để View hiển thị.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import vn.hockinhdich.model.BangLucHao
import vn.hockinhdich.model.DoanLoi
import vn.hockinhdich.model.DungThan
import vn.hockinhdich.model.KetLuan
import vn.hockinhdich.model.KhoNhatKy
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.model.LichAm
import vn.hockinhdich.model.LoiCanDoc
import vn.hockinhdich.model.LuanLucHao
import vn.hockinhdich.model.LuanMaiHoa
import vn.hockinhdich.model.LucHao
import vn.hockinhdich.model.LuotGieo
import vn.hockinhdich.model.QueDayDu
import vn.hockinhdich.model.QueMaiHoa
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.ThoiDiem
import vn.hockinhdich.model.TinhQue
import vn.hockinhdich.model.TongHop
import vn.hockinhdich.model.Tranh
import vn.hockinhdich.model.Viec

data class LoiDaChon(val tieuDe: String, val chinh: Boolean, val loi: DoanLoi)

/** Mọi thứ View cần để vẽ một kết quả. `bang` có khi gieo xu, `maiHoa` có khi lập Mai Hoa. */
data class KetQua(
    val luot: LuotGieo, val thoiDiem: ThoiDiem, val ban: QueDayDu, val bien: QueDayDu?, val ho: QueTomTat,
    val cacLoi: List<LoiDaChon>, val goiY: String, val bang: BangLucHao?, val maiHoa: QueMaiHoa?, val luan: KetLuan,
    val tongHop: String, val tranh: Tranh?,
)

class KetQuaController(private val kho: KhoNoiDung, private val nhatKy: KhoNhatKy) {
    private var phienBan by mutableIntStateOf(0)
    private var dem: Pair<Int, KetQua>? = null

    /** Ghi chú đang gõ, chưa lưu; null là chưa sửa. */
    private var nhap by mutableStateOf<Pair<Long, String>?>(null)

    fun xem(id: Long): KetQua? {
        val v = phienBan
        dem?.let { (cu, kq) -> if (cu == v && kq.luot.id == id) return kq }
        return nhatKy.tim(id)?.let(::tinh)?.also { dem = v to it }
    }

    fun chonDungThan(id: Long, d: DungThan) = sua(id) { it.copy(dungThan = d) }

    fun ghiChu(l: LuotGieo): String = nhap?.takeIf { it.first == l.id }?.second ?: l.ghiChu

    fun daSuaGhiChu(l: LuotGieo): Boolean = ghiChu(l) != l.ghiChu

    fun goGhiChu(id: Long, chu: String) {
        nhap = id to chu
    }

    fun luuGhiChu(id: Long) {
        val (cua, chu) = nhap ?: return
        if (cua == id) sua(id) { it.copy(ghiChu = chu.trim()) }
        nhap = null
    }

    private fun sua(id: Long, doi: (LuotGieo) -> LuotGieo) {
        nhatKy.tim(id)?.let { nhatKy.sua(doi(it)) }
        phienBan++
    }

    private fun tinh(l: LuotGieo): KetQua {
        val td = LichAm.thoiDiem(l.luc)
        val ban = kho.que(kho.theoHao(l.hao).so)
        val bien = if (l.dong.isEmpty()) null else kho.que(kho.theoHao(TinhQue.doiHao(l.hao, l.dong)).so)
        val bang = if (l.cach.laMaiHoa) null else LucHao.lap(l.hao, l.dong, td.canChiNgay, td.chiThangTiet)
        val maiHoa = if (l.cach.laMaiHoa) QueMaiHoa(l.hao, l.dong.single()) else null
        val luan = bang?.let { LuanLucHao.luan(it, l.dungThan, l.viec) } ?: LuanMaiHoa.luan(maiHoa!!, td.chiThangTiet, l.viec)
        // Tương lai thì xem quẻ biến, các việc khác xem bản quái.
        val queGoiY = if (l.viec == Viec.TUONG_LAI && bien != null) bien else ban
        val canDoc = TinhQue.chonLoi(l.hao, l.dong)
        val cacLoi = canDoc.map { thanhLoi(it, if (it.oQueBien) bien!! else ban) }
        val queLoi = if (canDoc.first().oQueBien) bien!! else ban
        val tongHop = TongHop.viet(if (bang == null) "Mai Hoa" else "Lục Hào", luan.muc, canDoc.first().ten, cacLoi.first().loi.chieu, queLoi.tomTat.ten, queLoi.cach)
        return KetQua(
            l, td, ban, bien, kho.theoHao(TinhQue.queHo(l.hao)),
            cacLoi, queGoiY.goiY.getValue(l.viec.ten), bang, maiHoa, luan, tongHop, kho.tranh(queLoi.so),
        )
    }

    private fun thanhLoi(c: LoiCanDoc, q: QueDayDu): LoiDaChon {
        val ten = q.tomTat.ten
        val tieuDe = when (val v = c.viTri) {
            null -> "Lời quẻ $ten"
            LoiCanDoc.DUNG -> if (q.tomTat.hao == "111111") "Lời Dụng Cửu, quẻ $ten" else "Lời Dụng Lục, quẻ $ten"
            else -> "Hào $v, quẻ $ten"
        }
        return LoiDaChon(tieuDe, c.chinh, kho.loi(q, c.viTri))
    }
}
