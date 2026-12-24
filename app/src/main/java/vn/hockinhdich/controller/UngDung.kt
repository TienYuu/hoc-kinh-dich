// Giữ bộ điều khiển của bản Android để dữ liệu sống qua lần xoay màn hình.
package vn.hockinhdich.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import vn.hockinhdich.model.KhoNoiDung

class UngDung(app: Application) : AndroidViewModel(app) {
    val bo = BoDieuKhien(
        KhoNoiDung { ten -> app.assets.open("noi-dung/$ten").bufferedReader().use { it.readText() } }, app.filesDir,
    )
}
