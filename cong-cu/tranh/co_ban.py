"""Bút vẽ nét mảnh cho tranh minh họa: đường cong, lớp Tranh và các hình thiên nhiên dùng lại (mây, núi, nước, cây, lửa)."""
import math, random

RONG, CAO = 480, 360
# Khóa màu: n là giấy, d là nét, s là điểm màu cam. App đổi khóa thành màu thật.
MAU = dict(n='#FBF8F1', d='#2F3B45', s='#D9583B')
DAM, VUA, NHO = 2.3, 1.8, 1.4                                 # ba cỡ nét


def so(x): return f'{x:.1f}'.rstrip('0').rstrip('.')
def gap(ds, kin=True): return 'M' + 'L'.join(f'{so(x)} {so(y)}' for x, y in ds) + ('Z' if kin else '')
def thang(*cap): return ''.join(f'M{so(a)} {so(b)}L{so(c)} {so(d)}' for a, b, c, d in cap)
def dat(x, y, k=1., lat=1, goc=0):
    """Hàm đổi tọa độ riêng của một hình (gốc 0, 0) sang tọa độ tranh: phóng `k`, lật ngang khi `lat` = -1, xoay `goc` độ."""
    c, s = math.cos(math.radians(goc)), math.sin(math.radians(goc))
    return lambda *ds: [(x + (a * c - b * s) * k * lat, y + (a * s + b * c) * k) for a, b in ds]


def cong(ds, kin=False, cang=.5):
    """Đường cong mềm đi qua mọi điểm (Catmull-Rom đổi sang Bezier)."""
    n = len(ds)
    lay = (lambda i: ds[i % n]) if kin else (lambda i: ds[min(max(i, 0), n - 1)])
    s, k = f'M{so(ds[0][0])} {so(ds[0][1])}', cang / 3
    for i in range(n if kin else n - 1):
        a, b, c, d = lay(i - 1), lay(i), lay(i + 1), lay(i + 2)
        s += (f'C{so(b[0] + (c[0] - a[0]) * k)} {so(b[1] + (c[1] - a[1]) * k)} '
              f'{so(c[0] - (d[0] - b[0]) * k)} {so(c[1] - (d[1] - b[1]) * k)} {so(c[0])} {so(c[1])}')
    return s + ('Z' if kin else '')


def diem_cong(ds, buoc=8):
    """Các điểm nằm trên đường cong đi qua `ds`."""
    kq = []
    for i in range(len(ds) - 1):
        a, b, c, d = ds[max(i - 1, 0)], ds[i], ds[i + 1], ds[min(i + 2, len(ds) - 1)]
        for j in range(buoc):
            t = j / buoc
            kq.append(tuple(.5 * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t ** 3) for k in (0, 1)))
    return kq + [ds[-1]]


def ben(ds, day):
    """Hai mép trái, phải của một dải đi theo `ds`; `day(t)` là nửa bề rộng ở vị trí t từ 0 đến 1."""
    n, trai, phai = len(ds), [], []
    for i, (x, y) in enumerate(ds):
        a, b = ds[max(i - 1, 0)], ds[min(i + 1, n - 1)]
        dx, dy = b[0] - a[0], b[1] - a[1]
        l, w = math.hypot(dx, dy) or 1, day(i / (n - 1))
        trai.append((x - dy / l * w, y + dx / l * w)); phai.append((x + dy / l * w, y - dx / l * w))
    return trai, phai


def tron(x, y, r, ry=None):
    ry = ry or r
    return f'M{so(x - r)} {so(y)}A{so(r)} {so(ry)} 0 1 0 {so(x + r)} {so(y)}A{so(r)} {so(ry)} 0 1 0 {so(x - r)} {so(y)}Z'
def tiep(d): return 'L' + d[1:]                              # nối đường `d` vào đường đang vẽ
def hop(x, y, w, h): return f'M{so(x)} {so(y)}h{so(w)}v{so(h)}h{so(-w)}Z'


class Tranh:
    """Danh sách hình vẽ theo thứ tự từ xa đến gần."""

    def __init__(self): self.ds = []
    def to(self, d, mau='s'): self.ds.append(dict(d=d, to=mau)); return self
    def ke(self, d, day=DAM, mau='d'): self.ds.append(dict(d=d, ke=mau, day=day)); return self
    def vien(self, d, day=DAM, mau='n', net='d'): self.ds.append(dict(d=d, to=mau, ke=net, day=day)); return self

    def cat(self, d, ve):
        """Vẽ bằng `ve(tranh con)` nhưng chỉ giữ phần nằm trong hình `d`."""
        con = Tranh(); ve(con)
        self.ds.append(dict(cat=d, trong=con.ds)); return self

    def svg(self, rong=RONG):
        dem = [0]
        def mot(h):
            if 'cat' in h:
                dem[0] += 1; i = dem[0]
                return f'<clipPath id="k{i}"><path d="{h["cat"]}"/></clipPath><g clip-path="url(#k{i})">' + ''.join(map(mot, h['trong'])) + '</g>'
            ke = f' stroke="{MAU[h["ke"]]}" stroke-width="{h["day"]}" stroke-linejoin="round" stroke-linecap="round"' if 'ke' in h else ''
            return f'<path d="{h["d"]}" fill="{MAU[h["to"]] if "to" in h else "none"}"{ke}/>'
        return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{rong}" viewBox="0 0 {RONG} {CAO}"><path d="M0 0H{RONG}V{CAO}H0Z" fill="{MAU["n"]}"/>'
                + ''.join(map(mot, self.ds)) + '</svg>')


# ---- Thiên nhiên ----
def mat_troi(t, x, y, r=40): return t.to(tron(x, y, r))


def trang_khuyet(t, x, y): return t.vien(f'M{x} {y - 34}a34 34 0 1 0 32 48a28 28 0 1 1 -32 -48Z')


def nuoc(t, *hang, day=VUA):
    """Mặt nước lặng: mỗi hàng là (y, x0, x1, x0, x1, ...)."""
    return t.ke(''.join(thang((h[i], h[0], h[i + 1], h[0])) for h in hang for i in range(1, len(h), 2)), day)


def song(t, x0, x1, y, dai=48, cao=9, day=DAM, lech=0):
    """Một hàng sóng lượn từ `x0` đến `x1`."""
    x, s = x0 + lech, f'M{so(x0 + lech)} {so(y)}'
    while x + dai <= x1 + 1:
        s += f'q{so(dai / 4)} {so(-cao)} {so(dai / 2)} 0t{so(dai / 2)} 0'; x += dai
    return t.ke(s, day)


def may(t, x, y, k=1., lat=1, day=DAM, mau='n'):
    """Mây có đáy phẳng, `x, y` là giữa đáy, rộng khoảng 130."""
    Q = dat(x, y, k, lat)
    d = [Q((-62, 0)), Q((-66, -24), (-38, -24)), Q((-36, -52), (2, -48)), Q((16, -66), (44, -36)), Q((70, -36), (66, 0))]
    s = f'M{so(d[0][0][0])} {so(d[0][0][1])}' + ''.join(f'Q{so(a[0])} {so(a[1])} {so(b[0])} {so(b[1])}' for a, b in d[1:])
    return t.vien(s + 'Z', day, mau)


def gio(t, x, y, dai=110, k=1., lat=1, day=VUA):
    """Một luồng gió thổi về phía `lat`, đuôi cuộn lại."""
    Q = dat(x, y, k, lat)
    return t.ke(cong(Q((0, 0), (dai * .4, -4), (dai * .8, 0), (dai, -10), (dai - 3, -24), (dai - 15, -25), (dai - 18, -15), (dai - 10, -12)), cang=.8), day)


def nui(t, ds, nep=(), day=DAM):
    """Dãy núi nét gãy; `nep` là các nếp gấp, mỗi nếp là một danh sách điểm."""
    y = max(p[1] for p in ds)
    t.to(gap(ds + [(ds[-1][0], y), (ds[0][0], y)]), 'n').ke(gap(ds, False), day)
    for n in nep: t.ke(gap(n, False), NHO)
    return t


def co(t, x, y, k=1., n=3, day=VUA):
    """Bụi cỏ nhỏ mọc từ `x, y`."""
    s = ''
    for i in range(n):
        f = (i - (n - 1) / 2) * 9 * k
        s += f'M{so(x + f * .4)} {so(y)}q{so(f * .2)} {so(-9 * k)} {so(f)} {so(-(16 - abs(f) * .25) * k)}'
    return t.ke(s, day)


def cay(t, x, y, k=1., day=DAM, mau='n'):
    """Cây tán tròn, `x, y` là gốc cây."""
    Q = dat(x, y, k)
    t.ke(cong(Q((-3, 0), (-2, -24), (-4, -46))) + cong(Q((4, 0), (3, -24), (5, -46))) + cong(Q((1, -34), (14, -48), (20, -56))), VUA)
    return t.vien(cong(Q((-30, -46), (-38, -62), (-26, -76), (-20, -94), (0, -102), (18, -94), (30, -80), (38, -62), (28, -46), (8, -44), (-10, -44)), True), day, mau)


def thong(t, x, y, k=1., lat=1):
    """Cây thông thế: thân uốn, ba tầng lá dẹt."""
    Q = dat(x, y, k, lat)
    t.ke(cong(Q((-5, 0), (-8, -26), (2, -50), (-4, -78))) + cong(Q((6, 0), (0, -26), (10, -50), (4, -78))) + cong(Q((6, -44), (22, -52), (34, -58))), VUA)
    for a, b, r in ((36, -58, 26), (-14, -72, 24), (4, -94, 28)):
        t.vien(cong(Q((a - r, b), (a - r * .7, b - 9), (a - r * .2, b - 14), (a + r * .3, b - 13), (a + r * .8, b - 8), (a + r, b), (a, b + 3)), True), VUA)
    return t


def lua(t, x, y, k=1., ruot=True):
    """Ngọn lửa màu cam, `x, y` là giữa chân lửa; cao khoảng 100."""
    Q = dat(x, y, k)
    t.to(cong(Q((-18, 0), (-34, -18), (-30, -42), (-18, -54), (-14, -76), (2, -102), (8, -76), (20, -62), (24, -74), (34, -44), (32, -16), (16, 0)), True, .8))
    if ruot: t.to(cong(Q((-9, -1), (-14, -14), (-4, -30), (1, -46), (10, -28), (15, -14), (8, -1)), True, .8), 'n')
    return t


def tre(t, x, y0, y1, day=13, dot=54, nghieng=0., lech=0):
    """Thân tre có đốt, từ gốc `y1` lên `y0`, uốn cong theo `nghieng`."""
    X = lambda y: x + nghieng * ((y1 - y) / 100) ** 2 * 10
    ys = [y1 - i * (y1 - y0) / 24 for i in range(25)]
    a, b = ben([(X(y), y) for y in ys], lambda _: day / 2)
    t.to(gap(a + b[::-1]), 'n').ke(cong(a[::3]) + cong(b[::3]), VUA)
    s, y = '', y1 - dot + lech
    while y > y0:
        s += thang((X(y) - day / 2 - 2, y, X(y) + day / 2 + 2, y)); y -= dot
    return t.ke(s, DAM)


def la(t, x, y, dai, goc, mau='n', day=VUA, beo=.2):
    """Một chiếc lá nhọn; 0 độ là sang phải, 90 là lên trên."""
    Q = dat(x, y, dai, 1, -goc)
    a, b, c, d = Q((0, 0), (.4, -beo), (1, 0), (.4, beo))
    s = f'M{so(a[0])} {so(a[1])}Q{so(b[0])} {so(b[1])} {so(c[0])} {so(c[1])}Q{so(d[0])} {so(d[1])} {so(a[0])} {so(a[1])}Z'
    return t.to(s, mau) if mau == 's' else t.vien(s, day, mau)
