// Luận riêng cho từng việc: quan hệ với Thế, Thế và Ứng, lục thân giữ Thế, và điểm cần xem của mỗi loại câu hỏi.
package vn.hockinhdich.model

import vn.hockinhdich.model.LuanLucHao.DungThanDaChon
import vn.hockinhdich.model.LucThan.HUYNH_DE
import vn.hockinhdich.model.LucThan.PHU_MAU
import vn.hockinhdich.model.LucThan.QUAN_QUY
import vn.hockinhdich.model.LucThan.THE_TAI
import vn.hockinhdich.model.LucThan.TU_TON

object LuanTheoViec {
    fun xet(b: BangLucHao, d: DungThan, c: DungThanDaChon, viec: Viec): List<YLuan> = Xet(b, d, c, viec).ketQua()

    /** Hào Ứng đóng vai ai trong mỗi việc; null là không cần xem Ứng. */
    private fun vaiUng(v: Viec): String? = when (v) {
        Viec.HIEN_TAI, Viec.TUONG_LAI -> "hoàn cảnh bên ngoài"
        Viec.SU_NGHIEP -> "nơi làm hoặc đối tác"
        Viec.TIEN_BAC -> "bên mua hoặc bên bán"
        Viec.TINH_CAM -> "người kia"
        Viec.DI_LAI -> "nơi sẽ đến"
        Viec.TRANH_CHAP -> "phía bên kia"
        Viec.NHA_CUA -> "chủ nhà hoặc bên bán"
        Viec.GIAY_TO -> "nơi nhận giấy tờ"
        Viec.HOC_TAP, Viec.CON_CAI, Viec.SUC_KHOE, Viec.TIM_DO -> null
    }

    private class Xet(val b: BangLucHao, val d: DungThan, val c: DungThanDaChon, val viec: Viec) {
        val the = b.haoThe
        val ung = b.haoUng
        val ds = mutableListOf<YLuan>()

        fun them(diem: Int, chu: String, nhom: Nhom = Nhom.VIEC) { ds += YLuan(diem, chu, nhom) }

        fun theLa(vararg t: LucThan) = the.lucThan in t

        /** Hào động hoặc ám động thuộc lục thân này mà đủ lực. */
        fun dong(t: LucThan): HaoLucHao? =
            b.cacHao.firstOrNull { it.lucThan == t && (it.dong || SucHao.amDong(b, it)) && SucHao.conLuc(b, it) }

        /** Sức của lục thân trên quẻ, lấy hào mạnh nhất; không hiện trên quẻ thì coi là yếu. */
        fun suc(t: LucThan): Int = b.cacHao.filter { it.lucThan == t }.maxOfOrNull { SucHao.suc(b, it.chi, it.dong) } ?: -2

        fun ketQua(): List<YLuan> {
            if (d != DungThan.THE) voiThe()
            theUng()
            when (viec) {
                Viec.HIEN_TAI, Viec.TUONG_LAI -> chung()
                Viec.SU_NGHIEP -> suNghiep()
                Viec.HOC_TAP -> hocTap()
                Viec.TIEN_BAC -> tienBac()
                Viec.TINH_CAM -> tinhCam()
                Viec.CON_CAI -> conCai()
                Viec.SUC_KHOE -> sucKhoe()
                Viec.DI_LAI -> diLai()
                Viec.TRANH_CHAP -> tranhChap()
                Viec.NHA_CUA -> nhaCua()
                Viec.TIM_DO -> ds += TimDo.xet(b, c, dong(QUAN_QUY) != null)
                Viec.GIAY_TO -> giayTo()
            }
            return ds
        }

        fun voiThe() {
            val h = c.chi.hanh
            val tim = viec == Viec.TIM_DO
            val (diem, chu) = when {
                c.phuc == null && c.hao.viTri == b.the -> 1 to "Dụng thần giữ Thế: việc gắn liền với bạn, bạn chủ động được."
                h.sinh == the.hanh -> 1 to "Dụng thần sinh Thế: ${if (tim) "đồ có duyên quay về với bạn" else "việc hoặc người kia hướng về bạn"}."
                h == the.hanh -> 1 to "Dụng thần cùng hành với Thế: hai bên hợp nhau."
                the.hanh.sinh == h -> 0 to "Thế sinh dụng thần: bạn là bên phải bỏ công nhiều hơn."
                the.hanh.khac == h -> if (tim) -1 to "Thế khắc dụng thần: đồ rời xa bạn, khó tìm." else 0 to "Thế khắc dụng thần: bạn nắm được, nhưng phải tốn sức."
                tim -> 1 to "Dụng thần khắc Thế: riêng việc tìm đồ, đây là dấu hiệu dễ tìm lại."
                viec == Viec.TIEN_BAC && d == DungThan.THE_TAI && !the.tuanKhong && !the.nguyetPha -> 1 to "Thê Tài khắc Thế: riêng hỏi tiền, đây là tiền tự tìm đến bạn."
                viec == Viec.SU_NGHIEP && d == DungThan.QUAN_QUY -> -1 to "Dụng thần khắc Thế: công việc gây áp lực, hoặc cấp trên khắt khe với bạn."
                else -> -1 to "Dụng thần khắc Thế: việc này tạo áp lực lên bạn."
            }
            them(diem, chu, Nhom.CA_QUE)
        }

        fun theUng() {
            val vai = vaiUng(viec)
            if (vai != null && d != DungThan.UNG) {
                val (diem, chu) = when {
                    the.chi.hop == ung.chi -> 1 to "Thế và Ứng hợp nhau: bạn và $vai dễ thuận theo nhau."
                    ung.hanh.sinh == the.hanh -> 1 to "Ứng sinh Thế: $vai có lợi cho bạn."
                    the.chi.xung == ung.chi -> -1 to "Thế và Ứng xung nhau: bạn và $vai khó chung ý."
                    ung.hanh.khac == the.hanh -> -1 to "Ứng khắc Thế: $vai gây khó cho bạn."
                    the.hanh == ung.hanh -> 0 to "Thế và Ứng cùng hành: bạn và $vai ngang nhau, không lấn át nhau."
                    the.hanh.sinh == ung.hanh -> 0 to "Thế sinh Ứng: bạn phải chiều $vai nhiều hơn."
                    else -> 0 to "Thế khắc Ứng: bạn ở thế lấn lướt $vai, nên giữ chừng mực."
                }
                them(diem, chu, Nhom.CA_QUE)
            } else if (d == DungThan.UNG) {
                if (the.chi.hop == ung.chi) them(1, "Thế và Ứng hợp nhau: hai bên muốn gần nhau.", Nhom.CA_QUE)
                if (the.chi.xung == ung.chi) them(-1, "Thế và Ứng xung nhau: hai bên dễ va chạm, khó ở yên một chỗ.", Nhom.CA_QUE)
            }
            when {
                vai != null && the.tuanKhong && ung.tuanKhong -> them(-1, "Thế và Ứng cùng gặp tuần không: hai bên đều chưa thật lòng, việc dễ bỏ dở.", Nhom.CA_QUE)
                vai != null && ung.tuanKhong && d != DungThan.UNG -> them(0, "Hào Ứng gặp tuần không: $vai chưa sẵn sàng hoặc chưa thật lòng.", Nhom.CA_QUE)
                the.tuanKhong && d != DungThan.THE -> them(0, "Hào Thế gặp tuần không: chính bạn còn do dự, chưa thật để tâm.", Nhom.CA_QUE)
            }
        }

        fun chung() = when (the.lucThan) {
            TU_TON -> them(1, "Tử Tôn giữ Thế: lòng nhẹ, ít lo, có niềm vui riêng.")
            HUYNH_DE -> them(0, "Huynh Đệ giữ Thế: bạn bè nhiều, nhưng dễ tốn tiền và bị cạnh tranh.")
            PHU_MAU -> them(0, "Phụ Mẫu giữ Thế: đang vất vả, lo toan chuyện nhà, giấy tờ hoặc học hành.")
            THE_TAI -> them(0, "Thê Tài giữ Thế: tâm trí đang đặt ở tiền bạc và chuyện mưu sinh.")
            QUAN_QUY -> them(0, "Quan Quỷ giữ Thế: đang mang trách nhiệm hoặc nỗi lo trong người.")
        }

        fun suNghiep() {
            if (theLa(TU_TON)) them(-1, "Tử Tôn giữ Thế: Tử Tôn khắc Quan Quỷ, nên bạn không thật lòng với việc này, hoặc khó hợp cấp trên.")
            dong(HUYNH_DE)?.let { them(-1, "Huynh Đệ động: có người cạnh tranh, hoặc thu nhập dễ bị giảm.") }
            val luong = if (suc(THE_TAI) > 0) "Thê Tài có lực, tiền công khá" else "Thê Tài yếu, tiền công chưa cao"
            val cho = if (suc(PHU_MAU) > 0) "Phụ Mẫu có lực, nơi làm vững" else "Phụ Mẫu yếu, nơi làm chưa vững"
            them(0, "$luong. $cho.")
        }

        fun hocTap() {
            val q = suc(QUAN_QUY)
            when {
                q > 0 -> them(1, "Quan Quỷ là thứ hạng, đang có lực: kết quả xếp hạng khá.")
                q < -1 -> them(-1, "Quan Quỷ là thứ hạng, đang yếu: điểm có thể được mà thứ hạng chưa cao.")
                else -> them(0, "Quan Quỷ là thứ hạng, sức ở mức vừa: xếp hạng trung bình.")
            }
            if (theLa(TU_TON) || dong(TU_TON) != null) them(-1, "Tử Tôn ${if (theLa(TU_TON)) "giữ Thế" else "động"}: tâm trí nghiêng về vui chơi, dễ mất tập trung.")
            else if (theLa(PHU_MAU, QUAN_QUY)) them(1, "${the.lucThan.ten} giữ Thế: việc học gắn với bạn, có lòng thì có kết quả.")
        }

        fun tienBac() {
            if (theLa(HUYNH_DE)) them(if (suc(THE_TAI) > 1) 0 else -1, "Huynh Đệ giữ Thế: tiền vào rồi dễ ra, vì Huynh Đệ khắc Thê Tài.")
            val nguon = suc(TU_TON)
            if (nguon > 0) them(1, "Tử Tôn là nguồn sinh ra tiền, đang có lực: làm ăn được lâu dài.")
            else them(0, "Tử Tôn là nguồn sinh ra tiền, đang yếu: có thể được trước mắt, còn lâu dài chưa chắc.")
            dong(HUYNH_DE)?.let {
                when (it.lucThu) {
                    LucThu.HUYEN_VU -> them(-1, "Huynh Đệ động gặp Huyền Vũ: đề phòng bị lừa hoặc có khoản không rõ ràng.")
                    LucThu.CHU_TUOC -> them(0, "Huynh Đệ động gặp Chu Tước: dễ cãi vã vì tiền, nên ghi rõ trên giấy.")
                    else -> them(0, "Huynh Đệ động: có người chia phần hoặc khoản chi ngoài dự tính.")
                }
            }
        }

        /** Nét người theo lục thú, chỉ tả thêm nên không tính điểm. */
        fun netNguoi(ai: String) {
            if (c.phuc != null) return them(0, "Hào của $ai không hiện trên quẻ: $ai đang giữ kín điều gì đó.")
            val net = when (c.hao.lucThu) {
                LucThu.THANH_LONG -> "hiền, lịch sự, ưa đẹp"
                LucThu.CHU_TUOC -> "hoạt bát, hay nói, dễ cãi"
                LucThu.CAU_TRAN -> "thật thà, chậm và khó lay chuyển"
                LucThu.DANG_XA -> "hay lo nghĩ, khó đoán"
                LucThu.BACH_HO -> "nóng tính, quả quyết"
                LucThu.HUYEN_VU -> "kín đáo, ít nói ra điều trong lòng"
            }
            them(0, "Hào của $ai đi với ${c.hao.lucThu.ten}: lúc này $ai $net.")
        }

        fun tinhCam() {
            if (c.hao.viTri != b.the) netNguoi("người kia")
            val giua = if (b.the < b.ung) b.the + 1..b.the + 2 else b.ung + 1..b.ung + 2
            b.cacHao.firstOrNull { it.viTri in giua && it.dong && SucHao.conLuc(b, it) }?.let {
                if (it.hanh.khac == the.hanh || it.hanh.khac == c.chi.hanh) them(-1, "Hào ${it.viTri} nằm giữa Thế và Ứng đang động và khắc một bên: có người hoặc chuyện chen vào giữa.")
                else if (it.hanh.sinh == the.hanh || it.hanh.sinh == c.chi.hanh) them(1, "Hào ${it.viTri} nằm giữa Thế và Ứng đang động và sinh cho một bên: có người vun vào.")
            }
            if (d == DungThan.THE_TAI && theLa(HUYNH_DE)) them(-1, "Huynh Đệ giữ Thế mà hỏi về vợ hoặc bạn gái: dễ lấn át người kia.")
            if (d == DungThan.QUAN_QUY && theLa(TU_TON)) them(-1, "Tử Tôn giữ Thế mà hỏi về chồng hoặc bạn trai: dễ chê trách người kia.")
            if (c.dong && c.hao.bien!!.canChi.chi.tien == c.hao.chi) them(0, "Người kia động mà hóa thoái: lòng đang lui dần, nên hỏi thẳng hơn là đoán.")
        }

        fun conCai() {
            netNguoi("con")
            if (theLa(PHU_MAU)) them(-1, "Phụ Mẫu giữ Thế: Phụ Mẫu khắc Tử Tôn, bạn lo nhiều và dễ ép con.")
            if (theLa(TU_TON)) them(1, "Tử Tôn giữ Thế: con gần gũi với bạn.")
            dong(QUAN_QUY)?.let { them(0, "Quan Quỷ động: con đang có điều lo hoặc áp lực, nên hỏi han.") }
        }

        fun sucKhoe() {
            if (theLa(QUAN_QUY)) them(-1, "Quan Quỷ giữ Thế: nỗi lo hoặc chỗ yếu đang ở ngay trong người.")
            if (theLa(TU_TON) || dong(TU_TON) != null) them(1, "Tử Tôn chỉ thuốc men và niềm vui, đang ${if (theLa(TU_TON)) "giữ Thế" else "động"}: dễ gặp đúng thầy, đúng cách chữa.")
            val hanhBenh = Hanh.entries.first { it.khac == b.ho.hanh }
            them(0, "Quan Quỷ của quẻ này thuộc ${hanhBenh.ten}, theo sách ứng với ${boPhan(hanhBenh)}. Đây chỉ là chỗ nên để ý, không phải chẩn đoán.")
        }

        fun boPhan(h: Hanh) = when (h) {
            Hanh.MOC -> "gan, gân và thần kinh"
            Hanh.HOA -> "tim, mắt và mạch máu"
            Hanh.THO -> "dạ dày, tiêu hóa và da"
            Hanh.KIM -> "phổi và xương"
            Hanh.THUY -> "thận, bàng quang và tai"
        }

        fun diLai() {
            if (theLa(TU_TON) || dong(TU_TON) != null) them(1, "Tử Tôn ${if (theLa(TU_TON)) "giữ Thế" else "động"}: đi đường vui, ít lo.")
            val duong = b.cacHao[4]
            if (duong.dong && duong.lucThan == QUAN_QUY) them(-1, "Hào 5 là đường đi, lại là Quan Quỷ đang động: đường có trắc trở, nên đi chậm và dư giờ.")
            else them(0, "Hào 5 là đường đi, ${if (duong.dong) "đang động: lộ trình có thể thay đổi" else "đang yên: lộ trình ít thay đổi"}.")
            if (SucHao.biGiu(b, the)) them(-1, "Hào Thế động mà bị hợp: đã muốn đi nhưng có việc giữ chân.")
            if (the.bien?.canChi?.chi?.tien == the.chi) them(0, "Hào Thế hóa thoái: đi rồi dễ quay lại giữa đường.")
            dong(PHU_MAU)?.let { if (it.hanh.khac == the.hanh) them(0, "Phụ Mẫu động khắc Thế: mệt vì xe cộ, hành lý hoặc mưa.") }
        }

        fun tranhChap() {
            val hon = SucHao.suc(b, the.chi, the.dong) - SucHao.suc(b, ung.chi, ung.dong)
            when {
                hon > 1 -> them(2, "So sức Thế và Ứng: bạn mạnh hơn phía bên kia.")
                hon < -1 -> them(-2, "So sức Thế và Ứng: phía bên kia đang mạnh hơn bạn.")
                else -> them(0, "So sức Thế và Ứng: hai bên ngang nhau, nên thương lượng hơn là đấu tới cùng.")
            }
            dong(QUAN_QUY)?.let {
                if (it.hanh.sinh == the.hanh) them(1, "Quan Quỷ là người phân xử, động mà sinh Thế: nghiêng về phía bạn.")
                else if (it.hanh.khac == the.hanh) them(0, "Quan Quỷ là người phân xử, động mà khắc Thế: khó nói lý với họ, cần chứng cứ rõ.")
            }
            dong(HUYNH_DE)?.let { them(0, "Huynh Đệ động: càng kéo dài càng tốn tiền.") }
        }

        fun nhaCua() {
            val nha = b.cacHao[1]
            if (nha.dong && nha.lucThan == QUAN_QUY) them(-1, "Hào 2 là ngôi nhà, lại là Quan Quỷ đang động: nhà có chỗ cần sửa hoặc có chuyện chưa rõ, nên xem kỹ.")
            else if (nha.dong) them(0, "Hào 2 là ngôi nhà, đang động: sắp có thay đổi, sửa sang hoặc dời chỗ.")
            else them(0, "Hào 2 là ngôi nhà, đang yên: trước mắt chưa có thay đổi lớn.")
            if (c.phuc != null || c.hao.tuanKhong) them(0, "Phụ Mẫu ẩn hoặc trống: giấy tờ nhà có thể chưa đủ, nên kiểm tra trước khi trả tiền.")
            if (suc(THE_TAI) > 0) them(0, "Thê Tài có lực: có tiền để lo, nhưng tiền khắc nhà, nên giữ một khoản dự phòng.")
        }

        fun giayTo() {
            val q = suc(QUAN_QUY)
            if (q > 0) them(1, "Quan Quỷ là nơi duyệt giấy tờ, đang có lực và sinh cho Phụ Mẫu: dễ được chấp thuận.")
            else them(0, "Quan Quỷ là nơi duyệt giấy tờ, đang yếu: nơi duyệt chậm, nên hỏi thăm đều.")
            dong(TU_TON)?.let { them(-1, "Tử Tôn động khắc Quan Quỷ: khâu duyệt dễ bị gác lại.") }
            if (c.phuc != null || c.hao.tuanKhong) them(0, "Phụ Mẫu ẩn hoặc trống: hồ sơ còn thiếu, nên rà lại từng loại giấy.")
            if (c.phuc == null && SucHao.biGiu(b, c.hao)) them(0, "Phụ Mẫu động mà bị hợp: giấy tờ đang nằm chờ ở một khâu.")
        }
    }
}

/** Riêng việc tìm đồ: còn gần hay xa, nằm ở đâu, hướng nào. */
private object TimDo {
    fun xet(b: BangLucHao, c: DungThanDaChon, coTrom: Boolean) = buildList {
        val chi = c.chi
        if (b.haoThe.lucThan == TU_TON) add(YLuan(1, "Tử Tôn giữ Thế: nhiều khả năng chính bạn để quên, chưa phải bị lấy.", Nhom.VIEC))
        if (c.phuc == null && c.hao.bien?.lucThan == QUAN_QUY || coTrom && b.haoThe.lucThan != TU_TON)
            add(YLuan(-1, "Quan Quỷ có tác động: có thể có người cầm đi, nên hỏi những người đã qua lại.", Nhom.VIEC))
        if (c.dong) add(YLuan(0, "Dụng thần động: đồ đã bị dời chỗ so với lúc bạn nhớ.", Nhom.VIEC))
        else if (c.phuc != null) add(YLuan(0, "Dụng thần ẩn: đồ bị che khuất, nằm dưới hoặc trong một vật khác.", Nhom.VIEC))
        val gan = if ((c.phuc?.viTri ?: c.hao.viTri) <= 3) "Dụng thần ở quẻ dưới: đồ ở trong nhà hoặc gần" else "Dụng thần ở quẻ trên: đồ ở ngoài hoặc xa hơn"
        add(YLuan(0, "$gan. ${chi.ten} ${chi.hanh.ten}: tìm về hướng ${huong(chi)}, ${cho(chi.hanh)}.", Nhom.VIEC))
    }

    private fun huong(c: Chi) = when (c) {
        Chi.TY -> "bắc"
        Chi.SUU, Chi.DAN -> "đông bắc"
        Chi.MAO -> "đông"
        Chi.THIN, Chi.TI -> "đông nam"
        Chi.NGO -> "nam"
        Chi.MUI, Chi.THAN -> "tây nam"
        Chi.DAU -> "tây"
        Chi.TUAT, Chi.HOI -> "tây bắc"
    }

    private fun cho(h: Hanh) = when (h) {
        Hanh.MOC -> "gần đồ gỗ, cây cối, sách vở"
        Hanh.HOA -> "gần bếp, đèn, chỗ nóng hoặc có điện"
        Hanh.THO -> "sát nền nhà, góc tường, sân đất"
        Hanh.KIM -> "gần đồ kim loại, máy móc, xe"
        Hanh.THUY -> "gần nước, nhà tắm, chỗ ẩm"
    }
}
