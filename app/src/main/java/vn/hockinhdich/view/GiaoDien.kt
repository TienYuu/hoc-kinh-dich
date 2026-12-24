// Khung app: thanh bốn tab ở dưới, chọn màn hình theo điều hướng, nút Quay lại.
package vn.hockinhdich.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import vn.hockinhdich.controller.BoDieuKhien
import vn.hockinhdich.controller.Man
import vn.hockinhdich.controller.Tab

@Composable
fun GiaoDien(u: BoDieuKhien) {
    val d = u.dieuHuong
    val cuonQue = rememberLazyListState()
    val cuonBai = rememberLazyListState()
    BackHandler(d.quayLaiDuoc, d::quayLai)
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        d.tab == t, { d.chonTab(t) }, { ChuHan(t.chu, 20) }, label = { Text(t.ten) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = MaterialTheme.colorScheme.primary, unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                }
            }
        },
    ) { le ->
        Box(Modifier.padding(le).consumeWindowInsets(le)) {
            val moQue = { so: Int -> d.mo(Man.ChiTietQue(so)) }
            val moBai = { id: String -> d.mo(Man.DocBai(id)) }
            // key để mỗi màn hình có vị trí cuộn riêng khi mở nối tiếp nhau
            key(d.tab, d.man) {
                when (val m = d.man) {
                    is Man.KetQua -> ManKetQua(u.ketQua, m.id, d::quayLai, moQue)
                    is Man.ChiTietQue -> ManChiTietQue(u.traCuu, m.so, d::quayLai, moQue)
                    is Man.DocBai -> ManDocBai(u.hoc, m.id, d::quayLai, moBai)
                    Man.OnTap -> ManOnTap(u.hoc, d::quayLai)
                    Man.Goc -> when (d.tab) {
                        Tab.GIEO -> ManGieoQue(u.gieoQue)
                        Tab.QUE -> ManTraCuu(u.traCuu, cuonQue, moQue)
                        Tab.HOC -> ManBaiHoc(u.hoc, cuonBai, moBai) { u.hoc.batDauOn(); d.mo(Man.OnTap) }
                        Tab.NHAT_KY -> ManNhatKy(u.nhatKy, { d.mo(Man.KetQua(it)) }) { d.chonTab(Tab.GIEO) }
                    }
                }
            }
        }
    }
}
