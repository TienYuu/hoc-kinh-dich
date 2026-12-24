// Lập bảng Lục Hào: họ quẻ, thế ứng, nạp giáp, lục thân, lục thú, tuần không, vượng suy, phục thần.
package vn.hockinhdich.model

enum class LucThan(val ten: String) {
    PHU_MAU("Phụ Mẫu"), HUYNH_DE("Huynh Đệ"), TU_TON("Tử Tôn"), THE_TAI("Thê Tài"), QUAN_QUY("Quan Quỷ");

    companion object {
        fun xet(hanhHo: Hanh, hanhHao: Hanh): LucThan = when (hanhHao) {
            hanhHo -> HUYNH_DE
            hanhHo.sinh -> TU_TON
            hanhHo.khac -> THE_TAI
            hanhHo.me -> PHU_MAU
            else -> QUAN_QUY
        }
    }
}

enum class LucThu(val ten: String, val nghia: String) {
    THANH_LONG("Thanh Long", "vui, chính đáng"), CHU_TUOC("Chu Tước", "lời nói, tin tức"),
    CAU_TRAN("Câu Trần", "chậm, vướng mắc"), DANG_XA("Đằng Xà", "lo lắng, quanh co"),
    BACH_HO("Bạch Hổ", "mạnh, gấp"), HUYEN_VU("Huyền Vũ", "kín đáo, mập mờ");

    companion object {
        /** Con vật ở hào 1..6 theo can ngày. */
        fun xet(can: Can, viTri: Int): LucThu {
            val dau = when (can) {
                Can.GIAP, Can.AT -> 0
                Can.BINH, Can.DINH -> 1
                Can.MAU -> 2
                Can.KY -> 3
                Can.CANH, Can.TAN -> 4
                Can.NHAM, Can.QUY -> 5
            }
            return entries[(dau + viTri - 1) % 6]
        }
    }
}

data class HaoBien(val canChi: CanChi, val lucThan: LucThan)

data class HaoLucHao(
    val viTri: Int, val duong: Boolean, val canChi: CanChi, val lucThan: LucThan, val lucThu: LucThu,
    val vuongSuy: VuongSuy, val tuanKhong: Boolean, val nguyetPha: Boolean, val bien: HaoBien?,
) {
    val chi: Chi get() = canChi.chi
    val hanh: Hanh get() = canChi.chi.hanh
    val dong: Boolean get() = bien != null
}

data class PhucThan(val viTri: Int, val canChi: CanChi, val lucThan: LucThan)

data class BangLucHao(
    val hao: String, val queBien: String, val ho: Quai, val theHe: String, val the: Int, val ung: Int,
    val ngay: CanChi, val chiThang: Chi, val cacHao: List<HaoLucHao>, val phucThan: List<PhucThan>,
) {
    val haoThe: HaoLucHao get() = cacHao[the - 1]
    val haoUng: HaoLucHao get() = cacHao[ung - 1]
}

object LucHao {
    private class TheHe(val doi: List<Int>, val the: Int, val ten: String)

    private val cacTheHe = listOf(
        TheHe(listOf(), 6, "Bát thuần"), TheHe(listOf(1), 1, "Nhất thế"), TheHe(listOf(1, 2), 2, "Nhị thế"),
        TheHe(listOf(1, 2, 3), 3, "Tam thế"), TheHe(listOf(1, 2, 3, 4), 4, "Tứ thế"),
        TheHe(listOf(1, 2, 3, 4, 5), 5, "Ngũ thế"), TheHe(listOf(1, 2, 3, 5), 4, "Du hồn"), TheHe(listOf(5), 3, "Quy hồn"),
    )

    /** Can và chi khởi đầu khi ở dưới, khi ở trên. Quẻ dương đi xuôi, quẻ âm đi ngược, mỗi bước cách một chi. */
    private class NapGiap(val canDuoi: Can, val chiDuoi: Chi, val canTren: Can, val chiTren: Chi, val buoc: Int)

    private val bangNapGiap = mapOf(
        Quai.CAN to NapGiap(Can.GIAP, Chi.TY, Can.NHAM, Chi.NGO, 2),
        Quai.KHAM to NapGiap(Can.MAU, Chi.DAN, Can.MAU, Chi.THAN, 2),
        Quai.CAN_NUI to NapGiap(Can.BINH, Chi.THIN, Can.BINH, Chi.TUAT, 2),
        Quai.CHAN to NapGiap(Can.CANH, Chi.TY, Can.CANH, Chi.NGO, 2),
        Quai.TON to NapGiap(Can.TAN, Chi.SUU, Can.TAN, Chi.MUI, -2),
        Quai.LY to NapGiap(Can.KY, Chi.MAO, Can.KY, Chi.DAU, -2),
        Quai.KHON to NapGiap(Can.AT, Chi.MUI, Can.QUY, Chi.SUU, -2),
        Quai.DOAI to NapGiap(Can.DINH, Chi.TI, Can.DINH, Chi.HOI, -2),
    )

    fun napGiap(hao: String): List<CanChi> {
        val duoi = bangNapGiap.getValue(TinhQue.quaiDuoi(hao))
        val tren = bangNapGiap.getValue(TinhQue.quaiTren(hao))
        fun ba(can: Can, chi: Chi, buoc: Int) = List(3) { CanChi(can, Chi.entries[(chi.ordinal + buoc * it).mod(12)]) }
        return ba(duoi.canDuoi, duoi.chiDuoi, duoi.buoc) + ba(tren.canTren, tren.chiTren, tren.buoc)
    }

    private fun timHo(hao: String): Pair<Quai, TheHe> {
        for (q in Quai.entries) for (t in cacTheHe)
            if (TinhQue.doiHao(q.hao + q.hao, t.doi) == hao) return q to t
        error("Chuỗi hào không hợp lệ: $hao")
    }

    fun lap(hao: String, dong: List<Int>, ngay: CanChi, chiThang: Chi): BangLucHao {
        val (ho, theHe) = timHo(hao)
        val queBien = TinhQue.doiHao(hao, dong)
        val giapBien = napGiap(queBien)
        val khong = ngay.tuanKhong
        val cacHao = napGiap(hao).mapIndexed { i, cc ->
            HaoLucHao(
                viTri = i + 1, duong = hao[i] == '1', canChi = cc,
                lucThan = LucThan.xet(ho.hanh, cc.chi.hanh), lucThu = LucThu.xet(ngay.can, i + 1),
                vuongSuy = VuongSuy.xet(cc.chi.hanh, chiThang.hanh), tuanKhong = cc.chi in khong,
                nguyetPha = cc.chi.xung == chiThang,
                bien = if (i + 1 in dong) HaoBien(giapBien[i], LucThan.xet(ho.hanh, giapBien[i].chi.hanh)) else null,
            )
        }
        val daCo = cacHao.map { it.lucThan }.toSet()
        val phuc = napGiap(ho.hao + ho.hao).mapIndexed { i, cc -> PhucThan(i + 1, cc, LucThan.xet(ho.hanh, cc.chi.hanh)) }
            .filter { it.lucThan !in daCo }
        return BangLucHao(hao, queBien, ho, theHe.ten, theHe.the, (theHe.the + 2) % 6 + 1, ngay, chiThang, cacHao, phuc)
    }
}
