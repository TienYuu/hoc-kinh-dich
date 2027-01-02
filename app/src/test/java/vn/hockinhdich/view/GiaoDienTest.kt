// Chạy app thật trên Robolectric: đi hết các màn hình, gieo quẻ, lưu nhật ký; chụp ảnh vào app/build/anh/.
package vn.hockinhdich.view

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import vn.hockinhdich.controller.UngDung

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xhdpi")
class GiaoDienTest {
    @get:Rule
    val r = createAndroidComposeRule<MainActivity>()

    private fun chup(ten: String) {
        r.waitForIdle()
        val f = File("build/anh/$ten.png").apply { parentFile!!.mkdirs() }
        r.runOnUiThread {
            val v = r.activity.window.decorView
            val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(b))
            f.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun bam(chu: String) = r.onNodeWithText(chu).performClick()
    private fun bamCuon(chu: String) = r.onNodeWithText(chu).performScrollTo().performClick()

    @Test
    fun `gieo dong xu roi xem luan va nhat ky`() {
        chup("gieo-0")
        r.onNode(hasSetTextAction()).performTextInput("Khoản tiền này có thu được không?")
        bamCuon("Tiền bạc")
        bamCuon("Tôi tung xu thật")
        // Thủy Trạch Tiết, hào 2 động: dương, lão dương, âm, âm, dương, âm
        for (n in listOf("1", "3", "2", "2", "1")) bamCuon(n)
        chup("gieo-5")
        bamCuon("2")
        bamCuon("Xem lời luận")
        // Hai thẻ bài ở đầu trang: bản quái và quẻ biến, đều có tranh
        r.onNodeWithText("Thủy Trạch Tiết").assertIsDisplayed()
        r.onNodeWithText("Thủy Lôi Truân").assertIsDisplayed()
        r.onNodeWithContentDescription("Đầm nước có bờ đá giữ", substring = true).assertIsDisplayed()
        r.onNodeWithContentDescription("Mầm cây đội đất nhú lên", substring = true).assertIsDisplayed()
        chup("ket-qua-1")
        r.onNodeWithText("Hai thẻ nói gì").assertExists(); r.onNodeWithText("Quẻ biến, hướng đi tới", substring = true).performScrollTo(); chup("ket-qua-the")
        r.onNodeWithText("Lời cần đọc").performScrollTo(); chup("ket-qua-2")
        r.onNodeWithText("Bảng Lục Hào").performScrollTo(); chup("ket-qua-3")
        // Lời Dịch lâm của đúng cặp Tiết biến Truân, hiện sẵn
        r.onNodeWithText("Lời cho quẻ Tiết biến sang quẻ Truân.").performScrollTo().assertIsDisplayed(); chup("ket-qua-lam")
        r.onNode(hasSetTextAction()).performScrollTo().performTextInput("Đoán là được")
        bamCuon("Lưu ghi chú"); chup("ket-qua-4")
        bamCuon("Thuận lợi"); r.onNodeWithText("App chấm", substring = true).assertExists(); chup("viec-that")
        r.onAllNodesWithText("Quan Quỷ").onFirst().performScrollTo().performClick()
        r.onNodeWithText("Dụng thần là Quan Quỷ", substring = true).assertExists()
        bam("Nhật ký"); chup("nhat-ky")
        r.onNodeWithText("có ghi chú", substring = true).assertIsDisplayed()
        r.onAllNodesWithText("Xóa").onFirst().performClick() // mục mới nhất ở trên cùng
        r.onNodeWithText("Đã xóa một lượt gieo").assertIsDisplayed()
        bam("Hoàn tác"); r.onNodeWithText("Khoản tiền này có thu được không?").assertIsDisplayed()
    }

    @Test
    fun `khong co hao dong thi chi mot the`() {
        bamCuon("Tôi tung xu thật")
        for (n in listOf("1", "1", "2", "2", "1", "2")) bamCuon(n)
        bamCuon("Xem lời luận")
        r.onNodeWithText("Không có hào động, nên không có quẻ biến.").assertIsDisplayed()
        r.onNodeWithText("Thẻ bài nói gì").assertExists(); chup("mot-the")
    }

    /** Quẻ khuyên dừng: phần tính và lời quẻ phải được ghép thành một ý. */
    @Test
    fun `Thuan Can hoi su nghiep co doan doc chung`() {
        bamCuon("Sự nghiệp")
        bamCuon("Tôi tung xu thật")
        for (n in listOf("2", "2", "1", "2", "2", "1")) bamCuon(n)
        bamCuon("Xem lời luận")
        r.onNodeWithText("Quẻ Cấn khuyên dừng đúng lúc", substring = true).assertExists()
        bamCuon("Xem cách đọc trang này")
        r.onNodeWithText("Đọc trang kết quả từng dòng").assertIsDisplayed()
        bam("← Quay lại")
        r.onNodeWithText("Đọc chung với lời quẻ", substring = true).performScrollTo(); chup("ket-qua-can-1")
        r.onNodeWithText("Riêng việc sự nghiệp").performScrollTo(); chup("ket-qua-can-2")
        r.onNodeWithText("Tự hỏi mình", substring = true).performScrollTo(); chup("ket-qua-can-3")
    }

    @Test
    fun `cham thuat ngu roi doc bai va quay lai dung cho`() {
        for (i in 1..6) bamCuon("Tung lần $i trong 6")
        bamCuon("Xem lời luận")
        r.onNodeWithText("Bảng Lục Hào").performScrollTo()
        r.onAllNodesWithText("Bạch Hổ").onFirst().performScrollTo().performClick()
        r.onNodeWithText("mạnh bạo", substring = true).assertIsDisplayed()
        bam("Đọc bài: Lục thú")
        r.onNodeWithText("Bắt đầu từ hào 1", substring = true).assertIsDisplayed()
        bam("← Quay lại")
        r.onAllNodesWithText("Bạch Hổ").onFirst().assertIsDisplayed()
        // Từ nằm giữa câu: chạm vào liên kết trong đoạn chữ
        r.onNodeWithText("Dụng thần là Thế", substring = true).performScrollTo().performFirstLinkClick()
        r.onNodeWithText("Đọc bài: Chọn dụng thần").assertIsDisplayed()
        chup("thuat-ngu")
    }

    @Test
    fun `app tung giup va Mai Hoa`() {
        for (i in 1..6) bamCuon("Tung lần $i trong 6")
        bamCuon("Xem lời luận")
        r.onNodeWithText("Bản quái").assertIsDisplayed()
        bam("Gieo quẻ") // bấm lại tab thì về đầu
        bamCuon("Mai Hoa theo số")
        r.onNode(hasText("Số thứ nhất")).performScrollTo().performTextInput("14")
        r.onNode(hasText("Số thứ hai")).performTextInput("21")
        bamCuon("Lập quẻ")
        r.onNodeWithText("Thủy Phong Tỉnh").assertIsDisplayed()
        chup("mai-hoa")
        r.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        bamCuon("Mai Hoa theo giờ"); chup("mai-hoa-gio")
        bamCuon("Lập quẻ ngay lúc này")
        r.onNodeWithText("Quẻ biến").assertIsDisplayed()
    }

    @Test
    fun `tra cuu va bai hoc`() {
        r.onAllNodesWithText("64 quẻ").onFirst().performClick(); chup("tra-cuu")
        r.onNode(hasSetTextAction()).performTextInput("tiet")
        bam("60. Thủy Trạch Tiết"); chup("chi-tiet")
        r.onNodeWithContentDescription("Đầm nước có bờ đá giữ", substring = true).assertIsDisplayed()
        r.onNodeWithText("Trình Di").assertDoesNotExist()
        r.onAllNodesWithText("Đọc lời chú của Chu Hy và Trình Di").onFirst().performScrollTo().performClick()
        r.onNodeWithText("Trình Di").performScrollTo().assertIsDisplayed(); chup("loi-chu"); bamCuon("Đóng lời chú")
        bamCuon("Đọc 64 lời của quẻ Tiết"); r.onNodeWithText("Biến sang Truân").performScrollTo().assertIsDisplayed(); chup("dich-lam")
        r.onNodeWithText("Biến sang Tiết").assertDoesNotExist(); bamCuon("Đóng 64 lời")
        bamCuon("Quẻ đảo: Phong Thủy Hoán")
        r.onNodeWithText("59. Phong Thủy Hoán").assertIsDisplayed()
        bam("Bài học"); chup("bai-hoc")
        bam("Ôn tập 64 quẻ"); chup("on-tap-hoi"); bam("Xem đáp án"); chup("on-tap"); bam("Đã nhớ")
        r.onNodeWithText("Còn 7 thẻ").assertIsDisplayed()
        bam("← Quay lại"); r.onAllNodesWithText("Âm và dương").onFirst().performClick(); chup("doc-bai")
        bamCuon("Hào âm"); chup("cau-hoi")
        r.onNodeWithText("Hào âm  (đúng)").assertIsDisplayed()
    }

    @Test
    fun `bai vi du doan truoc roi mo loi giai`() {
        bam("Bài học")
        r.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Đọc trang kết quả từng dòng")); bam("Đọc trang kết quả từng dòng"); chup("vi-du-doc")
        r.onNodeWithText("App chấm: thuận").performScrollTo(); chup("vi-du-doc-luan")
        bamCuon("Bài sau: Ví dụ 1: Xin lên vị trí cao hơn"); chup("vi-du-1")
        r.onNodeWithText("Phần kết luận", substring = true).assertDoesNotExist()
        r.onNodeWithText("Kết luận mẫu", substring = true).assertDoesNotExist()
        bamCuon("Kỵ thần, cản việc này"); chup("vi-du-1-cau")
        bamCuon("Mở lời giải")
        r.onNodeWithText("App chấm: khó").performScrollTo(); chup("vi-du-1-giai")
        r.onNodeWithText("Kết luận mẫu", substring = true).assertExists()
        for (ten in listOf("Ví dụ 2: Chờ kết quả hồ sơ", "Ví dụ 3: Tìm cuốn sổ", "Ví dụ 4: Bán một lô hàng", "Ví dụ 5: Chuyến đi ngày mai")) {
            bamCuon("Bài sau: $ten"); bamCuon("Mở lời giải")
        }
        chup("vi-du-5-cuoi")
        r.onNodeWithText("Quẻ hỗ").performScrollTo(); chup("vi-du-5")
    }

    @Test
    fun `hom nay, bo the va sao luu`() {
        r.onAllNodesWithText("64 quẻ").onFirst().performClick(); bam("Thẻ bài"); chup("bo-the")
        bam("Thuần Càn"); r.onNodeWithText("1. Thuần Càn").assertExists(); bam("← Quay lại")
        bam("Bài học"); r.onNodeWithText("Hôm nay").assertIsDisplayed()
        bam("Ôn tập 64 quẻ"); bam("Xem đáp án"); bam("Chưa nhớ"); bam("← Quay lại")
        r.onNodeWithText("Bạn đã học 1 ngày liền.").assertIsDisplayed(); chup("hom-nay")
        bam("Nhật ký"); bam("Sao lưu và chuyển máy"); r.onAllNodesWithText("Lưu ra file").onFirst().assertExists(); chup("sao-luu")
    }

    @Test
    fun `bai nguon goc va chuyen xua mo duoc`() {
        bam("Bài học")
        for ((ten, anh) in listOf("Hà Đồ và Lạc Thư" to "bai-ha-do", "Nam Khoái: quẻ rất tốt, việc rất hỏng" to "bai-chuyen-xua",
            "Chín quẻ cho lúc lo âu" to "bai-he-tu", "Án 1: Bao giờ nhận được văn thư?" to "bai-an-que")) {
            r.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(ten)); bam(ten); chup(anh)
            bamCuon("← Quay lại")
        }
        chup("bai-hoc-cuoi")
    }

    @Test
    fun `quiz tu chon chu de den bang diem`() {
        bam("Bài học")
        bam("Quiz"); chup("quiz-0")
        bam("5 câu"); bam("Nhận mặt 64 quẻ")
        for (i in 1..5) {
            r.onNodeWithText("Câu $i trong 5").assertIsDisplayed()
            if (i == 2) { bam("← Quay lại"); r.onNodeWithText("Đang làm dở: câu 2 trong 5").assertIsDisplayed(); bam("Quiz") }
            chup("quiz-$i")
            // Chọn phương án đầu tiên, đúng hay sai đều được.
            r.runOnUiThread { ViewModelProvider(r.activity)[UngDung::class.java].bo.quiz.chon(0) }
            if (i == 5) chup("quiz-5-dap-an")
            bamCuon(if (i < 5) "Câu tiếp" else "Xem điểm")
        }
        r.onNodeWithText("Bộ mới cùng chủ đề").assertIsDisplayed(); chup("quiz-diem")
        bamCuon("Đổi chủ đề")
        r.onNodeWithText("cao nhất, 1 lần").assertIsDisplayed()
        bam("Trộn tất cả"); r.onNodeWithText("Câu 1 trong 5").assertIsDisplayed()
    }

    @Test
    fun `bai nho que co tranh va mo duoc que`() {
        bam("Bài học")
        val ten = "Nhớ 64 quẻ: ghép hai hình thành một cảnh"
        r.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(ten)); bam(ten)
        r.onNodeWithText("Thủy Trạch Tiết").performScrollTo(); chup("nho-que")
        bam("Thủy Trạch Tiết")
        r.onNodeWithText("Biết giới hạn", substring = true).assertIsDisplayed()
    }
}
