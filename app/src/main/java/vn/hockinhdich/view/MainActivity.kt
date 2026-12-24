// Điểm vào của app Android.
package vn.hockinhdich.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import vn.hockinhdich.controller.UngDung

class MainActivity : ComponentActivity() {
    private val ungDung: UngDung by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Đầu mọi màn hình là nền đỏ, nên biểu tượng thanh trạng thái luôn màu sáng.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent { ChuDe { GiaoDien(ungDung.bo) } }
    }
}
