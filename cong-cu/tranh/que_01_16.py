"""Tranh nét mảnh của quẻ 1 đến 16."""
from nguoi_vat import *


def rong_bay(t, song_lung, k=1., lat=1):
    """Thân rồng đi theo `song_lung` từ đuôi tới cổ, rồi tới đầu quay về phía `lat`."""
    ds = diem_cong(song_lung, 14)
    a, b = ben(ds, lambda u: (2 + 15 * min(1, u * 2.4) - 3 * max(0, u - .8) * 5) * k)
    n = len(ds)
    vay = ''.join(gap([b[i], (b[i + 3][0] + (b[i + 3][0] - ds[i + 3][0]) * .75, b[i + 3][1] + (b[i + 3][1] - ds[i + 3][1]) * .75), b[i + 5]], False) for i in range(10, n - 14, 6))
    t.vien(gap(a + b[::-1]), DAM).ke(vay, VUA)
    trong = [((p[0] * .62 + q[0] * .38), (p[1] * .62 + q[1] * .38)) for p, q in zip(a, ds)]
    t.ke(cong(trong[8::4]), NHO).ke(''.join(gap([trong[i], a[i]], False) for i in range(12, n - 4, 4)), NHO)
    x, y = ds[-1]
    Q = dat(x, y, k * 1.05, lat)
    t.ke(cong(Q((4, -20), (-14, -36), (-34, -42))) + cong(Q((-12, -35), (-16, -48), (-26, -56))) + cong(Q((-4, 12), (-20, 16), (-32, 10))) + cong(Q((0, 18), (-14, 28), (-28, 26))), DAM)
    t.vien(cong(Q((-12, -14), (4, -24), (18, -20), (32, -13), (46, -18), (56, -12), (56, -3), (40, 0), (24, 3), (38, 8), (48, 9), (44, 17), (26, 18), (8, 17), (-12, 14)), False, .8), DAM)
    t.ke(cong(Q((54, -10), (72, -26), (86, -20), (92, -6))) + cong(Q((30, 18), (32, 28), (26, 36))) + cong(Q((18, 18), (16, 28), (8, 32))), NHO)
    return t.to(tron(*Q((20, -11))[0], 3 * k), 'd').ke(cong(Q((10, -17), (20, -19), (29, -13))), VUA)


def chan_rong(t, x, y, k=1., lat=1):
    Q = dat(x, y, k, lat)
    t.vien(cong(Q((-8, 0), (4, 16), (20, 20), (24, 28), (14, 30), (-4, 26), (-16, 8)), True), VUA)
    return t.ke(''.join(cong(Q((20, 24), *p)) for p in (((32, 18), (38, 22)), ((34, 28), (38, 34)), ((26, 34), (28, 42)))), VUA)


def que_01():
    t = Tranh(); mat_troi(t, 112, 92, 42)
    may(t, 392, 318, 1.05); chan_rong(t, 308, 232, 1.1); chan_rong(t, 160, 244, 1.1, -1)
    rong_bay(t, [(38, 190), (66, 238), (116, 262), (164, 224), (198, 166), (250, 146), (288, 186), (316, 226), (350, 206), (364, 150), (372, 108)], 1.05)
    may(t, 96, 316, 1.1, -1); return may(t, 246, 336, .8)


def que_02():
    t = Tranh(); t.cat('M0 0H480V206H0Z', lambda c: mat_troi(c, 118, 206, 46))
    t.ke('M0 206H480')
    for x0, x1 in ((-150, 96), (-20, 150), (90, 196), (190, 238), (300, 284), (430, 330), (610, 386)): t.ke(cong([(x0, 366), ((x0 + x1) / 2 + (x1 - x0) * .1, 262), (x1, 206)]), VUA)
    ngua(t, 300, 292, 1.35); return co(t, 414, 296, 1.1)


def que_03():
    t = Tranh(); may(t, 250, 122, 1.7)
    t.ke(''.join(f'M{x} {y}l-7 22' for x, y in ((166, 140), (206, 156), (286, 152), (326, 138), (186, 192), (322, 186))), VUA)
    t.to(cong([(214, 322), (222, 306), (240, 300), (256, 308), (260, 322), (248, 336), (226, 336)], True))
    t.ke(cong([(238, 302), (228, 276), (242, 250), (238, 214)]), DAM).ke(cong([(236, 334), (228, 346), (232, 358)]) + cong([(248, 332), (262, 344), (264, 356)]), NHO)
    la(t, 238, 216, 54, 38); la(t, 238, 220, 48, 150)
    return t.ke('M30 262H128L142 252L158 264L176 254L196 260L212 246M264 248L282 260L300 250L318 262L338 254L352 262H450').ke('M196 260L190 276M282 260L290 280M96 262L100 270', NHO)


def que_04():
    t = Tranh(); mat_troi(t, 322, 84, 34)
    nui(t, [(20, 262), (96, 170), (124, 192), (206, 62), (262, 148), (286, 132), (372, 262)], [[(206, 62), (196, 112), (216, 134), (206, 178)], [(96, 170), (92, 200), (104, 214)], [(286, 132), (292, 164), (284, 184)]])
    t.vien('M178 262Q180 226 204 226T232 262Z', DAM, 'd')
    t.to('M180 256H230L300 360H60Z', 'n').ke(cong([(186, 262), (150, 288), (176, 316), (120, 360)]) + cong([(226, 262), (212, 290), (258, 316), (232, 360)]), DAM).ke(cong([(204, 268), (184, 296), (212, 322), (186, 350)]) + cong([(214, 304), (236, 322), (218, 346)]), NHO)
    nuoc(t, (148, 268, 402), (164, 312, 440), (218, 10, 112), (234, 34, 150)); nguoi(t, 412, 330, .92, -1, True); return nguoi(t, 338, 330, .62, 1, False, False)


def que_05():
    t = Tranh(); may(t, 130, 96, 1.25); may(t, 348, 82, 1.05, -1); nuoc(t, (150, 20, 214, 262, 460), (166, 84, 160, 330, 418), (182, 40, 120, 190, 300))
    t.vien('M70 262H410L436 290H44Z').ke('M44 290V300H436V290M78 300V342M402 300V342M78 324H402', VUA)
    t.vien('M124 218Q126 264 170 266Q214 264 216 218Z').vien(tron(170, 218, 46, 9)).ke('M148 264V272H192V264', VUA)
    t.ke(cong([(150, 204), (142, 190), (152, 178), (146, 164)]) + cong([(172, 202), (164, 186), (174, 172), (168, 156)]) + cong([(194, 204), (186, 190), (196, 178), (190, 166)]), NHO).ke('M206 208L262 172M212 214L268 182', VUA)
    t.to(cong([(318, 196), (296, 214), (294, 246), (308, 270), (352, 270), (366, 246), (364, 214), (342, 196)], True)).vien('M316 186H344V200H316Z', VUA).vien(tron(330, 186, 16, 4), VUA)
    return t.vien('M246 252H274L270 274H250Z', VUA).vien(tron(260, 252, 14, 4), VUA)


def que_06():
    t = Tranh(); t.ke('M20 304H206M276 304H460M206 304L222 316L212 330L232 344L226 360M276 304L262 318L274 332L254 346L258 360')
    nguoi(t, 142, 304, 1.75, -1); nguoi(t, 338, 304, 1.75, 1)
    t.ke('M240 60V150M240 60L228 78M240 60L252 78', DAM).ke('M240 262V176M240 262L228 244M240 262L252 244', DAM)
    return t.to('M184 296Q206 282 222 300Q240 320 262 300Q280 284 300 296L300 306Q280 296 264 312Q240 332 218 312Q204 296 184 306Z')


def que_07():
    t = Tranh(); nui(t, [(0, 196), (70, 128), (112, 160), (176, 96), (250, 176), (310, 134), (390, 188), (430, 160), (480, 196)], [[(176, 96), (170, 126), (184, 142)]], VUA)
    for x in range(56, 460, 52): t.ke(f'M{x + 17} 254V148M{x + 17} 148L{x + 12} 160H{x + 22}Z', VUA); nguoi(t, x, 254, .6)
    for x in range(82, 450, 76): nguoi(t, x, 340, .9)
    t.ke('M20 340H460').ke('M34 340V56', 3)
    return t.to('M34 60Q66 46 96 60T158 60L146 86L158 112Q126 124 96 112T34 112Z')


def que_08():
    t = Tranh(); t.ke(tron(240, 262, 206, 78), VUA)
    t.vien(cong([(200, 116), (160, 150), (154, 208), (186, 256), (294, 256), (326, 208), (320, 150), (280, 116)], True, .7)).vien('M196 96H284L280 122H200Z').vien(tron(240, 96, 48, 12)).to(tron(240, 98, 39, 8))
    t.ke(cong([(166, 156), (240, 170), (314, 156)]) + cong([(160, 178), (240, 194), (320, 178)]), NHO).ke(cong([(196, 224), (182, 204), (180, 190)]), NHO)
    t.to(cong([(240, 34), (228, 58), (232, 72), (248, 72), (252, 58)], True, .7))
    for x, y in ((78, 252), (138, 304), (240, 322), (342, 304), (402, 252)): t.vien(f'M{x - 24} {y - 16}Q{x - 20} {y + 14} {x} {y + 14}T{x + 24} {y - 16}Z').vien(tron(x, y - 16, 24, 6), VUA)
    return t


def banh(t, x, y, r, rx=None):
    rx = rx or r
    t.vien(tron(x, y, rx, r)).ke(tron(x, y, rx * .8, r * .8), VUA)
    for i in range(8): t.ke(gap([(x + rx * .2 * math.cos(i * math.pi / 4), y + r * .2 * math.sin(i * math.pi / 4)), (x + rx * .8 * math.cos(i * math.pi / 4), y + r * .8 * math.sin(i * math.pi / 4))], False), NHO)
    return t.vien(tron(x, y, rx * .2, r * .2), VUA)


def que_09():
    t = Tranh(); mat_troi(t, 332, 62, 34); may(t, 222, 138, 2.1); may(t, 402, 128, .9, -1)
    gio(t, 40, 176, 190); gio(t, 250, 188, 150)
    t.ke('M20 318H460'); banh(t, 176, 276, 42)
    t.vien('M108 236L300 252L304 274L106 258Z').ke('M128 238V206L292 220V250M168 210V241M210 213V245M252 217V248M300 262L416 316', DAM)
    return banh_nam(t, 350, 306)


def banh_nam(t, x, y):
    """Bánh xe rời, nằm trên mặt đất."""
    t.vien(tron(x, y + 5, 46, 15)).vien(tron(x, y, 46, 15)).ke(tron(x, y, 36, 11), VUA)
    for i in range(8): t.ke(gap([(x + 8 * math.cos(i * math.pi / 4), y + 3 * math.sin(i * math.pi / 4)), (x + 36 * math.cos(i * math.pi / 4), y + 11 * math.sin(i * math.pi / 4))], False), NHO)
    return t.vien(tron(x, y, 8, 3), VUA)


def cop_nam(t, x, y, k=1.):
    """Cọp nằm ngủ, đầu bên phải, đuôi duỗi dài sang trái; `y` là mặt đất."""
    Q = dat(x, y, k)
    a, b = ben(diem_cong(Q((-84, -12), (-116, -6), (-150, -9), (-184, -7), (-206, -22))), lambda u: (6 - 1.5 * u) * k)
    t.vien(gap(a + b[::-1]), DAM)
    for i in (12, 17, 22, 27): t.to(gap([a[i], b[i], b[i + 2], a[i + 2]]))
    t.vien(cong(Q((-92, 0), (-102, -24), (-94, -52), (-70, -70), (-34, -72), (4, -62), (36, -66), (70, -56), (92, -20), (88, 0)), cang=.9) + 'Z')
    for ds in (((-74, -69), (-70, -46), (-76, -30), (-80, -48)), ((-48, -73), (-42, -50), (-50, -34), (-54, -52)), ((-20, -69), (-14, -48), (-22, -34), (-26, -50)), ((8, -62), (14, -44), (6, -30), (2, -46))): t.to(cong(Q(*ds), True, .8))
    t.vien(cong(Q((-88, 0), (-82, -30), (-56, -36), (-36, -20), (-34, -2)), cang=.9), VUA).vien(cong(Q((-50, 0), (-52, -10), (-26, -12), (-16, -6), (-18, 0)), cang=.9) + 'Z', VUA)
    t.vien(cong(Q((60, 0), (62, -12), (100, -14), (122, -8), (122, 0)), cang=.9) + 'Z', VUA)
    t.vien(cong(Q((44, -74), (40, -90), (56, -88), (64, -80)), cang=.9), DAM).vien(cong(Q((92, -80), (102, -88), (116, -88), (112, -72)), cang=.9), DAM)
    t.vien(cong(Q((78, -82), (104, -78), (118, -56), (118, -36), (104, -18), (80, -12), (56, -18), (42, -36), (42, -56), (54, -78)), True, .9))
    t.ke(cong(Q((56, -46), (63, -41), (71, -46))) + cong(Q((90, -46), (98, -41), (105, -46))) + cong(Q((68, -26), (76, -21), (81, -27), (86, -21), (94, -26))), VUA).to(gap(Q((75, -36), (87, -36), (81, -28))), 'd')
    t.to(cong(Q((70, -74), (81, -70), (92, -74), (81, -66)), True)).to(cong(Q((73, -64), (81, -61), (89, -64), (81, -56)), True))
    return t.ke(''.join(gap(Q(p, q), False) for p, q in (((52, -30), (30, -34)), ((52, -26), (30, -24)), ((110, -30), (132, -34)), ((110, -26), (132, -24)))), NHO)


def que_10():
    t = Tranh(); t.ke('M16 300H464'); nui(t, [(200, 300), (290, 120), (330, 164), (392, 84), (520, 300)], [[(290, 120), (284, 150), (298, 168)], [(392, 84), (384, 128), (402, 150)]], VUA)
    t.ke('M16 300H464'); cop_nam(t, 318, 300, 1.05); nguoi(t, 70, 292, 1.45)
    return t.ke(cong([(88, 292), (100, 284), (112, 286)]) + 'M66 292V300M58 300H78', DAM)


def cong_lang(t, mo):
    """Cổng có mái; `mo` là cánh cổng đang mở."""
    if mo: t.cat('M176 190H304V312H176Z', lambda c: (mat_troi(c, 240, 250, 38), c.to('M150 250H330V320H150Z', 'n'), c.ke('M150 250H330'), c.ke('M196 312L230 250M284 312L250 250', VUA)))
    else: t.vien('M176 150H240V312H176ZM240 150H304V312H240Z').ke('M188 162H228V230H188ZM252 162H292V230H252ZM188 244H228V300H188ZM252 244H292V300H252Z', NHO)
    t.vien('M148 134H176V312H148ZM304 134H332V312H304Z').vien('M140 118H340V150H140Z')
    t.vien(cong([(96, 122), (128, 112), (160, 72)], cang=.9) + tiep(cong([(320, 72), (352, 112), (384, 122)], cang=.9)) + 'Z').ke(cong([(150, 62), (160, 72), (240, 74), (320, 72), (330, 62)]) + 'M188 76L176 118M214 76L208 118M240 76V118M266 76L272 118M292 76L304 118', VUA)
    t.vien('M210 124H270V144H210Z', VUA).ke('M20 312H148M332 312H460')
    if mo: t.vien('M176 150V312L122 338V170Z').vien('M304 150V312L358 338V170Z').ke('M164 172L134 184V312L164 300ZM316 172L346 184V312L316 300Z', NHO)
    return t


def que_11():
    t = Tranh(); cong_lang(t, True); chim_xa(t, (64, 96, .9), (96, 66, .7), (420, 80, .8))
    return t.ke('M196 312L150 360M284 312L330 360', VUA)


def que_12():
    t = Tranh(); cong_lang(t, False); t.vien('M164 212H316V228H164Z').to('M222 204H258V240H222Z').to(tron(240, 219, 4.5), 'n').to('M238 220H242V231H238Z', 'n')
    for x, k in ((160, 1.6), (196, 1.2), (290, 1.5), (328, 1.9), (70, 1.3), (412, 1.4)): co(t, x, 312, k, 5)
    return t


def que_13():
    t = Tranh(); nui(t, [(0, 176), (80, 104), (130, 146), (210, 72), (290, 150), (360, 110), (480, 176)], [[(210, 72), (204, 106), (218, 124)]], VUA)
    nguoi(t, 170, 236, 1.05, 1); nguoi(t, 310, 236, 1.05, -1)
    t.ke('M196 306L284 288M196 288L284 306', 5); lua(t, 240, 294, 1.15)
    nguoi(t, 84, 318, 1.55, 1); return nguoi(t, 396, 318, 1.55, -1).ke('M20 318H56M120 318H362M428 318H462', VUA)


def que_14():
    t = Tranh(); mat_troi(t, 176, 122, 78); t.ke('M16 318H464'); trau(t, 366, 318, 1.12)
    t.vien(cong([(40, 236), (44, 188), (84, 152), (140, 140), (196, 152), (236, 190), (240, 236)], cang=.9) + 'Z')
    for i, (x, y) in enumerate(((72, 186), (112, 170), (152, 168), (196, 184), (92, 214), (136, 204), (180, 208), (216, 218))): t.ke(cong([(x - 16, y + 12), (x, y), (x + 14, y + 10)]) + cong([(x - 8, y + 14), (x, y), (x + 4, y + 16)]), NHO)
    t.vien('M28 236H252V254H28Z').ke('M252 246L330 250', DAM); banh(t, 140, 274, 44); return t


def bong_lua(t, x, y, cao, nga):
    """Một khóm lúa có bông trĩu cúi về phía `nga` (+1 phải, -1 trái)."""
    p = [(x, y), (x + nga * 4, y - cao * .6), (x + nga * 18, y - cao), (x + nga * 46, y - cao * .92), (x + nga * 62, y - cao * .6)]
    t.ke(cong(p), VUA); d = diem_cong(p, 10)
    for i in range(23, 40, 3):
        for b in (-1, 1): t.vien(cong([(d[i][0], d[i][1]), (d[i][0] + b * 7 + nga * 2, d[i][1] + 3), (d[i][0] + b * 5 + nga * 4, d[i][1] + 13)], True, .9), NHO)
    return t.ke(cong([(x, y - cao * .2), (x - nga * 16, y - cao * .62), (x - nga * 34, y - cao * .5)]) + cong([(x + nga * 2, y - cao * .3), (x + nga * 26, y - cao * .5), (x + nga * 34, y - cao * .2)]), VUA)


def que_15():
    t = Tranh(); mat_troi(t, 104, 96, 38)
    for x, c, n in ((150, 116, 1), (208, 146, 1), (276, 128, 1), (330, 150, 1), (72, 84, 1)): bong_lua(t, x, 206, c, n)
    t.ke('M16 206H464'); nui(t, [(70, 344), (170, 262), (196, 280), (250, 226), (300, 284), (322, 270), (410, 344)], [[(250, 226), (244, 258), (258, 276), (250, 302)], [(170, 262), (166, 288), (178, 300)], [(322, 270), (326, 294)]])
    return t.ke('M40 226H60M92 236H112M400 230H420M430 250H446M30 262H44M360 224H374', NHO)


def que_16():
    t = Tranh(); t.ke('M148 336L196 238M332 336L284 238M168 296H312M30 336H450')
    t.vien(cong([(150, 96), (132, 168), (150, 240)], cang=.9) + tiep(cong([(330, 240), (348, 168), (330, 96)], cang=.9)) + 'Z').vien(tron(240, 168, 82, 82)).ke(tron(240, 168, 70, 70), VUA).to(tron(240, 168, 34))
    for i in range(20): a = i * math.pi / 10; t.to(tron(240 + 76 * math.cos(a), 168 + 76 * math.sin(a), 2.2), 'd')
    t.ke(''.join(f'M{240 + s * (118 + 24 * i)} {126 - 10 * i}Q{240 + s * (134 + 28 * i)} 168 {240 + s * (118 + 24 * i)} {210 + 10 * i}' for s in (-1, 1) for i in range(3)), VUA)
    return t.ke('M300 40L262 118M330 52L276 128', 3).to(tron(262, 120, 8), 'd').to(tron(276, 130, 8), 'd')


TRANH = {
    1: (que_01, 'Rồng bay giữa mây, hình ảnh của hào 5: bay trên trời, thấy bậc tài đức.'),
    2: (que_02, 'Con ngựa cái đứng trên cánh đồng rộng: hiền hòa mà đi được xa.'),
    3: (que_03, 'Mầm cây đội đất nhú lên dưới cơn mưa: lúc mới sinh bao giờ cũng khó.'),
    4: (que_04, 'Suối mới chảy ra dưới chân núi mờ sương, đứa trẻ tìm thầy hỏi đường.'),
    5: (que_05, 'Mây đã lên trời mà chưa mưa. Người biết chờ thì vẫn ăn uống thong thả.'),
    6: (que_06, 'Hai người quay lưng đi hai ngả, trời lên cao còn nước chảy xuống. Dải lụa thắng kiện rơi xuống khe nứt.'),
    7: (que_07, 'Đoàn quân đứng thành hàng dưới một lá cờ: đông người thì cần kỷ luật.'),
    8: (que_08, 'Chậu sành đầy nước ở giữa, năm cái chén quây quanh, như năm hào âm quanh một hào dương.'),
    9: (que_09, 'Mây dày mà chưa mưa, xe rơi mất bánh nên phải dừng lại sửa.'),
    10: (que_10, 'Người đi nhẹ bước qua đuôi cọp, cọp vẫn ngủ yên.'),
    11: (que_11, 'Cổng mở rộng, đường thông tới chân trời: trên dưới qua lại được với nhau.'),
    12: (que_12, 'Cổng đóng then cài, cỏ mọc trước cửa: trong ngoài không thông.'),
    13: (que_13, 'Mọi người cùng quây quanh một đống lửa giữa đồng rộng.'),
    14: (que_14, 'Xe chở đầy lúa đi dưới mặt trời lớn: có nhiều, và đi được đường xa.'),
    15: (que_15, 'Núi cao mà nằm dưới đất, bông lúa chín thì cúi đầu.'),
    16: (que_16, 'Trống vang như sấm trên mặt đất, lòng người phấn chấn.'),
}
