"""Bốn tranh mẫu để duyệt kiểu vẽ: Tiết, Cấn, Đỉnh, Tiệm."""
import math
from co_ban import *


def que_60():
    """Tiết: đầm nước có bờ đá giữ, bên bờ là tre, thứ cây có đốt đều."""
    t = Tranh()
    t.to(tron(150, 118, 78), 'v')
    may(t, 96, 150, .95); may(t, 262, 74, .62, -1)
    t.to('M0 232Q120 214 240 224T480 218V360H0Z', 'c')
    ngoai, trong = tron(214, 286, 214, 82), tron(214, 280, 172, 56)
    t.vien(ngoai, 't', 'd', 4.5)
    for i in range(30):                                       # mạch đá trên bờ
        a = 2 * math.pi * i / 30 + .06
        t.ke(gap([(214 + 175 * math.cos(a), 280 + 58 * math.sin(a)), (214 + 212 * math.cos(a), 286 + 80 * math.sin(a))], False), 'd', 3)
    t.cat(trong, lambda c: (c.to(trong, 'c'), song(c, 20, 410, 240, 8, 25)))
    t.ke(trong, 'd', 4.5)
    for x, y0, nghieng, lech in ((452, -10, -.03, 10), (420, -10, .02, -18), (386, 20, -.05, 22)): tre(t, x, y0, 380, 26 if x != 386 else 20, 62, nghieng, lech=lech)
    for x, y, d, g in ((398, 112, 70, 205), (398, 112, 62, 236), (404, 108, 60, 172), (426, 56, 74, 200), (428, 54, 60, 232), (390, 196, 52, 214), (392, 194, 46, 184)): la(t, x, y, d, g)
    return t


def que_52():
    """Cấn: hai ngọn núi đứng liền nhau, mây dừng ở lưng núi."""
    t = Tranh()
    t.to(tron(376, 92, 50), 'v')
    nui(t, [(150, 330), (196, 252), (232, 206), (262, 132), (300, 84), (330, 120), (352, 168), (392, 196), (430, 262), (500, 330)], 380, 's', khac='d', so_net=11, hat=4)
    may(t, 392, 226, .9, -1)
    nui(t, [(-30, 340), (24, 268), (58, 214), (92, 176), (118, 92), (150, 42), (184, 84), (204, 150), (244, 196), (270, 250), (330, 340)], 380, 'v', khac='d', so_net=13, hat=9)
    may(t, 86, 262, 1.05); may(t, 292, 306, 1.1, -1)
    t.to('M0 330Q90 316 180 328T360 326T480 330V360H0Z', 'c')
    return t


def que_50():
    """Đỉnh: vạc ba chân đặt trên lửa, hơi bốc lên."""
    t = Tranh()
    t.to(tron(240, 150, 142), 'c')
    for lat in (-1, 1):
        for dx, cao in ((22, 0), (58, 22)):
            x = 240 + lat * dx
            t.to(net([(x, 116), (x + lat * 16, 92), (x - lat * 8, 66), (x + lat * 14, 40), (x, 14 + cao)], 11, .2, 0), 't')
    for x, k in ((166, .72), (314, .72), (240, .95)): lua(t, x, 340, k)
    t.vien('M0 336Q120 330 240 334T480 334V360H0Z', 'c', 'd', 4)
    for x, lat in ((160, -1), (320, 1)):                      # hai chân bên
        t.vien(cong([(x - lat * 2, 226), (x + lat * 24, 262), (x + lat * 22, 306), (x + lat * 34, 338), (x + lat * 6, 338), (x + lat * 2, 300), (x - lat * 22, 262), (x - lat * 40, 240)], True), 'g', 'd', 4.5)
    for x in (142, 338):                                      # hai tai vạc
        t.vien(f'M{x - 22} 116V66Q{x - 22} 48 {x} 48T{x + 22} 66V116Z', 'v', 'd', 4.5).vien(f'M{x - 9} 106V72Q{x - 9} 62 {x} 62T{x + 9} 72V106Z', 'c', 'd', 3.5)
    than = 'M104 128Q96 250 240 256T376 128Z'
    t.vien(than, 'v', 'd', 5)
    def hoa(c):
        c.to('M80 150H400V186H80Z', 'g')
        for x in range(96, 400, 36):                          # hồi văn chữ triện
            c.ke(f'M{x} 182V156H{x + 26}V176H{x + 9}V166H{x + 17}', 'd', 3.6)
        c.to(net([(116, 196), (140, 226), (190, 242), (240, 246)], 6, 0, 0), 'g').to(net([(364, 196), (340, 226), (290, 242), (240, 246)], 6, 0, 0), 'g')
    t.cat(than, hoa).ke('M100 150H380M102 186H378', 'd', 3.5)
    t.vien('M90 108H390Q398 119 390 130H90Q82 119 90 108Z', 'v', 'd', 5)
    t.vien('M226 250Q222 292 214 322H266Q258 292 254 250Z', 'g', 'd', 4.5)
    return t


def ngong_troi(t, x, y, k=1., lat=1):
    """Chim hồng đang bay nghiêng, cổ duỗi về trước."""
    P = lambda *ds: [(x + a * k * lat, y + b * k) for a, b in ds]
    xa = P((-6, -4), (-26, -40), (-34, -84), (-20, -122), (-6, -92), (6, -62), (22, -34), (30, -8))
    t.vien(cong(xa, True), 'g', 'd', 4)
    than = P((-104, 8), (-74, -2), (-40, -12), (4, -16), (44, -12), (72, -22), (102, -32), (118, -40), (132, -38), (138, -29), (126, -23), (108, -18), (82, -4), (54, 14), (14, 26), (-34, 22), (-70, 16), (-108, 20))
    t.vien(cong(than, True), 't', 'd', 4)
    t.vien(gap(P((134, -37), (160, -30), (135, -26))), 'v', 'd', 3).to(tron(*P((122, -33))[0], 3 * k), 'd')
    t.to(net(P((62, 4), (92, -16), (118, -25)), 5 * k, 0, 0), 'g')
    gan = P((34, -4), (22, -44), (-6, -84), (-52, -118), (-96, -136), (-86, -114), (-104, -112), (-84, -92), (-98, -84), (-72, -66), (-84, -54), (-54, -38), (-58, -24), (-26, -8), (6, 4))
    t.vien(cong(gan, True, .35), 'v', 'd', 4)
    for a, b, c, d in ((12, -36, -80, -112), (6, -26, -84, -90), (0, -17, -74, -64), (-6, -9, -56, -38)): t.to(net(P((a, b), ((a + c) / 2 + 6, (b + d) / 2 - 7), (c, d)), 6 * k, 0, .2), 'd')
    t.to(net(P((-70, 9), (-96, 12)), 5 * k, .2, 0), 'd')


def que_53():
    """Tiệm: chim hồng bay dần từ bờ nước lên núi, trên núi có cây."""
    t = Tranh()
    t.to(tron(226, 86, 46), 'v')
    nui(t, [(196, 340), (250, 282), (300, 232), (330, 196), (372, 176), (416, 196), (450, 238), (520, 300)], 380, 'v', so_net=10, hat=3)
    t.to(net([(372, 188), (366, 150), (380, 112), (370, 74)], 17, 1, .5), 'd')
    t.to(net([(374, 136), (400, 116), (426, 108)], 9, 1, .3), 'd').to(net([(372, 118), (346, 100), (322, 96)], 9, 1, .3), 'd')
    for x, y, r in ((322, 92, 1.), (428, 102, 1.05), (372, 60, 1.25)):   # tán cây xếp tầng
        for dy, w in ((14, 48), (0, 40), (-13, 27)):
            d = cong([(x - w * r, y + dy * r), (x - w * .6 * r, y + (dy - 13) * r), (x, y + (dy - 18) * r), (x + w * .6 * r, y + (dy - 13) * r), (x + w * r, y + dy * r), (x, y + (dy + 5) * r)], True)
            t.vien(d, 's' if dy else 'g', 'd', 3.5)
            for i in (-2, -1, 0, 1, 2): t.ke(gap([(x + i * w * .26 * r, y + (dy - 1) * r), (x + i * w * .2 * r, y + (dy - 9) * r)], False), 'd', 2.2)
    ngong_troi(t, 138, 214, 1.02)
    may(t, 236, 112, .55)
    t.cat('M0 290Q120 276 240 292T480 296V360H0Z', lambda c: (c.to('M0 270H480V360H0Z', 'c'), song(c, 0, 480, 312, 4, 28)))
    t.ke('M0 290Q120 276 240 292T480 296', 'd', 4)
    return t


TRANH = {
    60: (que_60, 'Đầm nước có bờ đá giữ. Bên bờ là tre, thứ cây mọc theo từng đốt đều.'),
    52: (que_52, 'Hai ngọn núi đứng liền nhau, mây dừng lại ở lưng núi.'),
    50: (que_50, 'Cái vạc ba chân đặt trên lửa, đang nấu.'),
    53: (que_53, 'Chim hồng bay từ mặt nước lên núi, nơi có cây lớn dần.'),
}
