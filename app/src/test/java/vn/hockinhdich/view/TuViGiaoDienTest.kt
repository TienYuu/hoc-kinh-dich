// Chạy tab Tử Vi trên Robolectric: học bài, lập lá số, đọc tổng luận, từng cung, vận hạn; chụp ảnh vào app/build/anh/.
package vn.hockinhdich.view

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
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
class TuViGiaoDienTest {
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
    private fun moTab() = r.onAllNodesWithText("Tử Vi").onFirst().performClick()

    @Test
    fun `lap la so roi doc luan`() {
        moTab(); chup("tuvi-0")
        bam("Lập lá số")
        r.onNodeWithText("Chọn giới tính").performScrollTo().assertIsNotEnabled()
        go("Tên để nhớ, có thể bỏ trống", "Lá số thử")
        bamCuon("Nam"); go("Ngày", "24"); go("Tháng", "8"); go("Năm", "2000")
        r.onNodeWithText("âm lịch 25/7 năm Canh Thìn", substring = true).assertExists()
        bamCuon("Tuất, 19 đến 21 giờ"); chup("tuvi-nhap")
        r.onNodeWithText("Âm Khoa, Đồng Kỵ").assertExists() // tuổi Canh thì hỏi thêm
        bamCuon("Xem lá số"); chup("tuvi-laso")
        r.onNodeWithText("Thổ ngũ cục").assertIsDisplayed()
        r.onNodeWithText("Con người").performScrollTo(); chup("tuvi-tong-1")
        r.onNodeWithText("Bốn dấu Hóa").performScrollTo(); chup("tuvi-tong-2")
        r.onNodeWithText("Gói lại").performScrollTo(); chup("tuvi-tong-3")
        r.onNodeWithContentDescription("Cung Tài Bạch").performScrollTo().performClick(); chup("tuvi-cung-0")
        r.onNodeWithText("Cung Tài Bạch, ở Ngọ").performScrollTo(); chup("tuvi-cung-1")
        r.onNodeWithText("Vì sao chấm", substring = true).performScrollTo(); chup("tuvi-cung-2")
        bamCuon("Vận hạn"); bamCuon("Năm sau"); chup("tuvi-van-1")
        r.onNodeWithText("Đại vận 25 đến 34 tuổi, ở Phúc Đức").performScrollTo(); chup("tuvi-van-2")
        // Sửa giờ sinh rồi quay lại: không về màn hình nhập, lá số không bị nhân đôi
        bamCuon("Sửa ngày giờ sinh"); bamCuon("Hợi, 21 đến 23 giờ"); bamCuon("Xem lá số")
        r.onNodeWithText("Giờ Hợi").assertExists()
        r.onNodeWithText("← Quay lại").performScrollTo().performClick()
        if (r.onAllNodesWithText("Lá số đã lưu").fetchSemanticsNodes().isEmpty()) bam("← Quay lại")
        r.onNodeWithText("Nam, 24/8/2000, Hợi, 21 đến 23 giờ").assertIsDisplayed(); chup("tuvi-luu")
        bam("Xóa"); bam("Hoàn tác"); r.onNodeWithText("Lá số thử").assertIsDisplayed()
    }

    @Test
    fun `nhap ngay am, ngay sai va thang nhuan`() {
        moTab(); bam("Lập lá số"); bamCuon("Nữ"); bamCuon("Dương lịch")
        go("Ngày", "31"); go("Tháng", "2"); go("Năm", "2001")
        r.onNodeWithText("Không có ngày này").performScrollTo().assertIsNotEnabled()
        r.onNodeWithText("← Quay lại").performScrollTo().performClick(); bam("Lập lá số"); bamCuon("Nữ"); bamCuon("Âm lịch")
        go("Ngày", "17"); go("Tháng", "6"); go("Năm", "2025"); bamCuon("Tháng nhuận")
        r.onNodeWithText("Dương lịch 10/8/2025", substring = true).assertExists()
        r.onNodeWithText("Tính như tháng chính").assertExists()
        bamCuon("Tý, 23 đến 24 giờ")
        r.onNodeWithText("âm lịch 18/6 nhuận", substring = true).assertExists(); chup("tuvi-nhuan")
    }

    @Test
    fun `doc bai hoc co khung va la so mau`() {
        moTab()
        fun moBai(ten: String) { r.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(ten)); bam(ten) }
        moBai("Mười hai cung trên lá số"); chup("tuvi-bai-khung")
        r.onNodeWithText("Đi theo chiều\nkim đồng hồ").assertExists()
        bamCuon("Địa chi như Tý, Sửu, Dần"); bamCuon("Quan Lộc"); bamCuon("Một trong sáu cung, ví dụ Tài Bạch hay Phu Thê")
        r.onNodeWithText("← Quay lại").performScrollTo().performClick()
        r.onNodeWithText("Đã xong").assertIsDisplayed()
        moBai("Đọc một lá số từ đầu tới cuối"); chup("tuvi-bai-mau")
        r.onNodeWithText("Lá số mẫu").performScrollTo().assertIsDisplayed()
    }
}
