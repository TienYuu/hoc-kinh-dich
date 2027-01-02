// Cửa ra vào file bên ngoài app: bản Android dùng hộp chọn file của máy, bản web dùng tải xuống và tải lên.
package vn.hockinhdich.view

import androidx.compose.runtime.staticCompositionLocalOf

/** Làm xong thì báo cho SaoLuuController; người dùng bỏ qua giữa chừng thì không báo gì. */
interface TepNgoai {
    fun luu()
    fun mo()
}

val LocalTepNgoai = staticCompositionLocalOf<TepNgoai?> { null }
