// Chạy phần Bát Tự trên Robolectric: học bài, lập lá số, đọc tổng luận, từng trụ, vận hạn; chụp ảnh vào app/build/anh/.
package vn.hockinhdich.view

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xhdpi")
class BatTuGiaoDienTest {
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
    private fun go(o: String, chu: String) = r.onNode(hasText(o)).performScrollTo().performTextInput(chu)
    private fun moTab() { bam("Lá số"); bam("Bát Tự") }

    @Test
    fun `lap la so roi doc luan`() {
        moTab(); chup("battu-0")
        bam("Lập lá số Bát Tự")
        r.onNodeWithText("Chọn giới tính").performScrollTo().assertIsNotEnabled()
        go("Tên để nhớ, có thể bỏ trống", "Lá số thử")
        bamCuon("Nữ"); go("Ngày", "17"); go("Tháng", "6"); go("Năm", "1996")
        r.onNodeWithText("Nhập giờ sinh").performScrollTo().assertIsNotEnabled()
        go("Giờ, 0 đến 23", "20"); go("Phút", "30")
        r.onNodeWithText("Giờ Tuất.").assertExists(); chup("battu-nhap")
        bamCuon("Xem lá số"); chup("battu-laso")
        r.onNodeWithText("Ất Mộc").assertExists()
        r.onNodeWithText("Dụng thần").performScrollTo(); chup("battu-tong-1")
        r.onNodeWithText("Các trụ gặp nhau").performScrollTo(); chup("battu-tong-2")
        r.onNodeWithText("Gói lại").performScrollTo(); chup("battu-tong-3")
        r.onNodeWithContentDescription("Trụ tháng").performScrollTo().performClick(); chup("battu-tru-1")
        r.onNodeWithText("Chi tiết thêm").performScrollTo(); chup("battu-tru-2")
        bamCuon("Vận hạn"); r.onNodeWithText("Đại vận").performScrollTo(); chup("battu-van-1")
        r.onNodeWithContentDescription("Vận Mậu Tý, từ 2050").performScrollTo().performClick()
        r.onNodeWithText("Vận Mậu Tý, 2050 đến 2059").assertExists()
        bamCuon("Năm sau"); r.onNodeWithText("Năm 2051, 56 tuổi âm").performScrollTo(); chup("battu-van-2")
        // Sửa sang không rõ giờ rồi quay lại: còn ba trụ, lá số không bị nhân đôi
        bamCuon("Sửa ngày giờ sinh"); bamCuon("Không rõ giờ"); bamCuon("Xem lá số")
        r.onNodeWithContentDescription("Trụ giờ").assertDoesNotExist()
        r.onNodeWithText("← Quay lại").performScrollTo().performClick()
        if (r.onAllNodesWithText("Lá số đã lưu").fetchSemanticsNodes().isEmpty()) bam("← Quay lại")
        r.onNodeWithText("Nữ, 17/6/1996, không rõ giờ").assertIsDisplayed(); chup("battu-luu")
        bam("Xóa"); bam("Hoàn tác"); r.onNodeWithText("Lá số thử").assertIsDisplayed()
    }

    @Test
    fun `nhac gio Ty va gio doi tiet`() {
        moTab(); bam("Lập lá số Bát Tự"); bamCuon("Nam")
        go("Ngày", "4"); go("Tháng", "2"); go("Năm", "2024"); go("Giờ, 0 đến 23", "25")
        r.onNodeWithText("Xem lại giờ sinh").performScrollTo().assertIsNotEnabled()
        r.onNodeWithText("25").performScrollTo().performTextReplacement("15")
        r.onNodeWithText("trước tiết Lập xuân", substring = true).assertExists(); chup("battu-tiet")
        r.onNodeWithText("15").performScrollTo().performTextReplacement("23")
        bamCuon("Giữ trụ ngày hôm ấy"); bamCuon("Không rõ giờ")
        r.onNodeWithText("Ngày này có tiết Lập xuân", substring = true).assertExists()
    }

    @Test
    fun `doc bai hoc co la so mau`() {
        moTab()
        fun moBai(ten: String) { r.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(ten)); bam(ten) }
        moBai("Bốn trụ, tám chữ"); chup("battu-bai-1")
        bamCuon("Can ngày"); bamCuon("Vợ chồng"); bamCuon("Cứ chọn bừa một giờ")
        r.onNodeWithText("← Quay lại").performScrollTo().performClick()
        r.onNodeWithText("Đã xong").assertIsDisplayed()
        moBai("Đọc một lá số từ đầu tới cuối")
        r.onNodeWithText("Gói thành lời:", substring = true).performScrollTo(); r.onNodeWithText("2000 đến 2009").assertExists(); chup("battu-bai-mau")
    }
}
