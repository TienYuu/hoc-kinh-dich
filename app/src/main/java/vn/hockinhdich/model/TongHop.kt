// Ghép phần tính (Lục Hào hoặc Mai Hoa) với lời quẻ thành một đoạn, để hai bên không nói ngược nhau.
package vn.hockinhdich.model

/** Nguyên tắc: phần tính cho biết việc có lực hay không, lời quẻ cho biết nên làm theo cách nào. */
object TongHop {
    /** `cachTinh` là "Lục Hào" hoặc "Mai Hoa"; `loi` là tên lời chính, như "lời quẻ", "lời hào 2"; `chieu` là chiều của lời chính cần đọc; `cach` là cách cư xử quẻ khuyên. */
    fun viet(cachTinh: String, muc: Muc, loi: String, chieu: Muc, tenQue: String, cach: String): String {
        val nen = "Quẻ $tenQue khuyên $cach."
        return when (muc) {
            Muc.THUAN -> when (chieu) {
                Muc.THUAN -> "$cachTinh và $loi gặp nhau: việc có lực, lời cũng tốt. Bạn có thể tiến hành. $nen"
                Muc.TRUNG -> "$cachTinh thấy việc có lực. ${loi.replaceFirstChar { it.uppercase() }} không khen cũng không chê, chỉ nhắc cách làm. Hiểu là việc được, miễn là làm đúng cách. $nen"
                Muc.KHO -> "$cachTinh thấy việc có lực, còn $loi lại cảnh báo. Hai điều này không trái nhau: một bên nói việc có thể thành, một bên chỉ ra chỗ dễ vấp. Hiểu là làm được, nhưng phải tránh đúng điều $loi nhắc. $nen"
            }
            Muc.TRUNG -> when (chieu) {
                Muc.THUAN -> "$cachTinh thấy lực giúp và lực cản gần ngang nhau, còn $loi thì tốt. Hiểu là hướng đi đúng, được nhiều hay ít tùy công sức của bạn. $nen"
                Muc.TRUNG -> "$cachTinh và $loi đều chưa nghiêng hẳn về bên nào. Hiểu là việc còn mở, cách bạn làm sẽ quyết định. $nen"
                Muc.KHO -> "$cachTinh thấy việc còn giằng co, $loi lại nhắc có chỗ nguy. Hiểu là chưa nên dồn hết sức vào, hãy thử từng phần nhỏ. $nen"
            }
            Muc.KHO -> when (chieu) {
                Muc.THUAN -> "$cachTinh thấy việc đang thiếu lực, còn $loi lại tốt. Hiểu là việc đúng hướng nhưng chưa đúng lúc. Lời tốt ấy dành cho người làm đúng cách và biết chờ, không phải hứa sẽ được ngay. $nen"
                Muc.TRUNG -> "$cachTinh thấy việc đang thiếu lực. ${loi.replaceFirstChar { it.uppercase() }} không báo xấu, nên đây là lúc chuẩn bị hơn là lúc làm lớn. $nen"
                Muc.KHO -> "$cachTinh và $loi đều báo khó. Hiểu là nên dừng lại xem xét trước khi làm tiếp, và giữ những gì đang có. $nen"
            }
        }
    }

    /** Khả năng của việc, chỉ nói được hay khó, không khuyên cách làm để khỏi lấn sang lời quẻ. */
    fun khaNang(viec: Viec, muc: Muc): String {
        val (thuan, trung, kho) = when (viec) {
            Viec.HIEN_TAI -> Triple("bạn đang ở thế vững", "bạn đang ở thế giằng co, có được có mất", "bạn đang ở thế yếu hơn hoàn cảnh")
            Viec.TUONG_LAI -> Triple("thời gian tới nghiêng về thuận lợi", "thời gian tới có cả được lẫn mất", "thời gian tới còn vất vả")
            Viec.SU_NGHIEP -> Triple("việc bạn mong có nhiều khả năng thành", "việc bạn mong có thể được, nhưng chậm hoặc chưa trọn", "việc bạn mong lúc này khó thành")
            Viec.HOC_TAP -> Triple("kết quả học hành, thi cử dễ đạt", "kết quả ở mức vừa, hơn kém nhau ở chỗ ôn kỹ", "kết quả dễ thấp hơn mong đợi")
            Viec.TIEN_BAC -> Triple("tiền có khả năng vào, hoặc giữ được", "có tiền nhưng không nhiều, hoặc phải chờ", "khó có lời, dễ hao")
            Viec.TINH_CAM -> Triple("tình cảm có chiều gần lại", "tình cảm còn lưng chừng", "tình cảm đang xa cách hoặc bị ép")
            Viec.CON_CAI -> Triple("việc của con thuận, ít phải lo", "con ổn, nhưng có chỗ cần để ý", "con đang gặp khó, cần bạn đỡ")
            Viec.SUC_KHOE -> Triple("sức đang tốt, dễ hồi phục", "sức ở mức vừa, cần giữ nếp", "sức đang yếu, cần nghỉ ngơi")
            Viec.DI_LAI -> Triple("chuyến đi ổn", "đi được, nhưng có chậm trễ", "chuyến đi dễ vướng")
            Viec.TRANH_CHAP -> Triple("bạn đang ở thế mạnh hơn", "hai bên ngang nhau, khó bên nào thắng hẳn", "bạn đang ở thế yếu hơn")
            Viec.NHA_CUA -> Triple("việc nhà cửa có khả năng xong", "việc nhà cửa làm được, nhưng tốn công và giấy tờ", "việc nhà cửa đang vướng")
            Viec.TIM_DO -> Triple("có nhiều khả năng tìm lại được", "có thể tìm được nếu tìm sớm và kỹ", "khó tìm lại")
            Viec.GIAY_TO -> Triple("giấy tờ dễ xong", "giấy tờ xong được, nhưng phải bổ sung hoặc chờ", "giấy tờ dễ bị trả lại hoặc kéo dài")
        }
        return when (muc) {
            Muc.THUAN -> thuan
            Muc.TRUNG -> trung
            Muc.KHO -> kho
        }
    }
}
