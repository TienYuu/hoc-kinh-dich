// Lập bốn trụ từ ngày giờ sinh: năm đổi ở Lập xuân, tháng đổi theo tiết, kèm tàng can, trường sinh, nạp âm và đại vận.
package vn.hockinhdich.model.battu

import java.time.LocalDate
import kotlin.math.roundToLong
import vn.hockinhdich.model.Can
import vn.hockinhdich.model.CanChi
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.LichAm
import vn.hockinhdich.model.tuvi.AnSao

object LapBatTu {
    /** Can tàng trong mười hai chi, bản khí đứng đầu. */
    private val TANG = listOf("Quý", "Kỷ Quý Tân", "Giáp Bính Mậu", "Ất", "Mậu Ất Quý", "Bính Canh Mậu", "Đinh Kỷ", "Kỷ Đinh Ất", "Canh Nhâm Mậu", "Tân", "Mậu Tân Đinh", "Nhâm Giáp")
        .map { it.split(" ").map(Can::theoTen) }
    private val PHAN = listOf(listOf(100), listOf(70, 30), listOf(60, 30, 10))

    /** Chi trường sinh của mười can; can dương đi thuận, can âm đi nghịch. */
    private val SINH = listOf(Chi.HOI, Chi.NGO, Chi.DAN, Chi.DAU, Chi.DAN, Chi.DAU, Chi.TI, Chi.TY, Chi.THAN, Chi.MAO)

    const val PHUT_MOT_NAM = 4320
    private const val SO_VAN = 10

    fun tangCan(c: Chi): List<Can> = TANG[c.ordinal]
    fun canChiNam(nam: Int) = CanChi(Can.entries[(nam + 6).mod(10)], Chi.entries[(nam + 8).mod(12)])

    fun truongSinh(can: Can, chi: Chi): String {
        val buoc = (chi.ordinal - SINH[can.ordinal].ordinal) * if (can.duong) 1 else -1
        return AnSao.TRANG_SINH[buoc.mod(12)]
    }

    fun chiGio(phut: Int): Chi = Chi.entries[(phut / 60 + 1) / 2 % 12]

    /** Dịch [n] bước trong vòng sáu mươi. */
    fun dich(c: CanChi, n: Int) = CanChi(Can.entries[(c.can.ordinal + n).mod(10)], Chi.entries[(c.chi.ordinal + n).mod(12)])

    fun lap(p: SinhBatTu): BatTu {
        // Không rõ giờ thì lấy giữa trưa để xét tiết.
        val jd = TietKhi.jd(p.ngay, p.phut ?: 720)
        val thang = TietKhi.thang(jd)
        // Từ đông chí tới trước Lập xuân đã sang năm dương mới nhưng vẫn thuộc năm can chi cũ.
        val nam = canChiNam(if (p.ngay.monthValue <= 2 && thang >= 10) p.ngay.year - 1 else p.ngay.year)
        val chiThang = (thang + 2) % 12
        val muon = p.phut != null && p.phut >= 23 * 60
        val ngaySau = LichAm.canChiNgay(p.ngay.plusDays(1))
        val ngay = if (muon && !p.giuNgay) ngaySau else LichAm.canChiNgay(p.ngay)
        val cot = buildList {
            add(nam)
            add(CanChi(AnSao.canCung(nam.can, chiThang), Chi.entries[chiThang]))
            add(ngay)
            if (p.phut != null) {
                val g = chiGio(p.phut)
                val goc = if (muon) ngaySau.can else ngay.can
                add(CanChi(Can.entries[(goc.ordinal % 5 * 2 + g.ordinal) % 10], g))
            }
        }
        val tru = cot.mapIndexed { i, c -> tru(ViTri.entries[i], c, ngay.can) }

        val thuan = nam.can.duong == p.nam
        val (truoc, sau) = TietKhi.quanh(jd)
        val phut = TietKhi.phutGiua(jd, if (thuan) sau.jd else truoc.jd)
        val khoi = KhoiVan(phut / PHUT_MOT_NAM, phut % PHUT_MOT_NAM / 360, phut % 360 / 12, p.ngay.plusDays((phut * 365.2425 / PHUT_MOT_NAM).roundToLong()))
        val van = List(SO_VAN) { i -> DaiVan(dich(cot[1], if (thuan) i + 1 else -i - 1), khoi.ngayVao.year + 10 * i) }
        return BatTu(p, tru, thuan, khoi, van, truoc, sau, minOf(TietKhi.phutGiua(jd, truoc.jd), TietKhi.phutGiua(jd, sau.jd)))
    }

    fun tru(v: ViTri, c: CanChi, nhatChu: Can): Tru {
        val tang = TANG[c.chi.ordinal]
        return Tru(
            v, c, if (v == ViTri.NGAY) null else ThapThan.cua(nhatChu, c.can),
            tang.mapIndexed { i, x -> TangCan(x, ThapThan.cua(nhatChu, x), PHAN[tang.size - 1][i]) }, truongSinh(nhatChu, c.chi), AnSao.napAm(c),
        )
    }

    /** Hai tiết giáp ngày sinh có rơi đúng vào ngày ấy không; dùng khi không rõ giờ sinh. */
    fun tietTrongNgay(ngay: LocalDate): Tiet? {
        val dau = TietKhi.jd(ngay, 0)
        return TietKhi.quanh(dau).second.takeIf { it.jd < dau + 1 }
    }
}
