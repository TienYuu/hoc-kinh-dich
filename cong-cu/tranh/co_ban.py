"""Bút vẽ cho tranh minh họa: nét khắc gỗ, núi, sóng nước, mây xoắn, lửa, tre; xuất ra SVG và JSON cho app."""
import math, random

RONG, CAO = 480, 360
# Khóa màu dùng trong tranh; app đổi khóa thành màu thật.
MAU = dict(n='#8E1018', c='#6F0A11', s='#BE2A2C', v='#FFD25E', g='#D9942B', t='#FFF0D2', d='#35050A')


def so(x): return f'{x:.1f}'.rstrip('0').rstrip('.')
def gap(ds, kin=True): return 'M' + 'L'.join(f'{so(x)} {so(y)}' for x, y in ds) + ('Z' if kin else '')


def cong(ds, kin=False, cang=.5):
    """Đường cong mềm đi qua mọi điểm (Catmull-Rom đổi sang Bezier)."""
    n = len(ds)
    lay = (lambda i: ds[i % n]) if kin else (lambda i: ds[min(max(i, 0), n - 1)])
    s = f'M{so(ds[0][0])} {so(ds[0][1])}'
    for i in range(n if kin else n - 1):
        a, b, c, d = lay(i - 1), lay(i), lay(i + 1), lay(i + 2)
        k = cang / 3 * 2
        p, q = (b[0] + (c[0] - a[0]) * k / 2, b[1] + (c[1] - a[1]) * k / 2), (c[0] - (d[0] - b[0]) * k / 2, c[1] - (d[1] - b[1]) * k / 2)
        s += f'C{so(p[0])} {so(p[1])} {so(q[0])} {so(q[1])} {so(c[0])} {so(c[1])}'
    return s + ('Z' if kin else '')


def diem_cong(ds, buoc=8):
    """Các điểm nằm trên đường Catmull-Rom, để dựng nét có độ dày thay đổi."""
    kq = []
    for i in range(len(ds) - 1):
        a, b, c, d = ds[max(i - 1, 0)], ds[i], ds[i + 1], ds[min(i + 2, len(ds) - 1)]
        for j in range(buoc):
            t = j / buoc
            kq.append(tuple(.5 * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t ** 3) for k in (0, 1)))
    return kq + [ds[-1]]


def net(ds, day, dau=0., cuoi=0., giua=.45):
    """Nét khắc: thon ở hai đầu, dày nhất ở `giua`. `dau`, `cuoi` là tỉ lệ độ dày còn lại ở hai đầu."""
    p = diem_cong(ds)
    n, trai, phai = len(p), [], []
    for i, (x, y) in enumerate(p):
        a, b = p[max(i - 1, 0)], p[min(i + 1, n - 1)]
        dx, dy = b[0] - a[0], b[1] - a[1]
        l = math.hypot(dx, dy) or 1
        t = i / (n - 1)
        k = dau + (1 - dau) * math.sin(t / giua * math.pi / 2) if t < giua else cuoi + (1 - cuoi) * math.sin((1 - t) / (1 - giua) * math.pi / 2)
        w = day / 2 * k
        trai.append((x - dy / l * w, y + dx / l * w)); phai.append((x + dy / l * w, y - dx / l * w))
    return gap(trai + phai[::-1])


def tron(x, y, r, ry=None):
    ry = ry or r
    return f'M{so(x - r)} {so(y)}A{so(r)} {so(ry)} 0 1 0 {so(x + r)} {so(y)}A{so(r)} {so(ry)} 0 1 0 {so(x - r)} {so(y)}Z'


class Tranh:
    """Danh sách hình vẽ theo thứ tự từ xa đến gần."""

    def __init__(self, nen='n'): self.ds, self.nen = [], nen

    def to(self, d, mau): self.ds.append(dict(d=d, to=mau)); return self
    def ke(self, d, mau, day=3): self.ds.append(dict(d=d, ke=mau, day=day)); return self

    def vien(self, d, mau, vien='d', day=4):
        self.ds.append(dict(d=d, to=mau, ke=vien, day=day)); return self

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
        return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{rong}" viewBox="0 0 {RONG} {CAO}"><path d="M0 0H{RONG}V{CAO}H0Z" fill="{MAU[self.nen]}"/>'
                + ''.join(map(mot, self.ds)) + '</svg>')


# ---- Các hình dùng lại ----
def may(t, x, y, k=1., lat=1, mau='t', vien='d'):
    """Mây xoắn kiểu chạm đình: ba cụm cuộn và một đuôi dài."""
    P = lambda *ds: [(x + a * k * lat, y + b * k) for a, b in ds]
    than = P((-78, 10), (-60, 2), (-52, -14), (-34, -20), (-20, -14), (-10, -32), (12, -36), (28, -22), (44, -22), (56, -8), (52, 6), (84, 10), (120, 14), (84, 17), (20, 18), (-50, 18))
    t.vien(cong(than, True), mau, vien, 3.5 * k ** .5)
    for a, b, r in ((-37, -2, 11), (8, -14, 14), (40, -4, 9)):
        ds = [(x + (a + r * (1 - i / 15) * math.cos(i * .62)) * k * lat, y + (b + r * (1 - i / 15) * math.sin(i * .62)) * k) for i in range(13)]
        t.ke(cong(ds), vien, 2.6 * k ** .5)


def song(t, x0, x1, y0, hang, r=26, nen='c', net_='v', day=2.6, lech=0.):
    """Sóng vảy cá như trên áo thêu: mỗi vảy ba vòng cung, hàng sau đè hàng trước."""
    for h in range(hang):
        y = y0 + h * r * .62
        x, vay, vong = x0 - r * 2 + (r if h % 2 else 0) + lech, '', ''
        while x < x1 + r * 2:
            vay += f'M{so(x - r)} {so(y)}A{r} {r} 0 0 1 {so(x + r)} {so(y)}Z'
            for q in (.66, .33): vong += f'M{so(x - r * q)} {so(y)}A{so(r * q)} {so(r * q)} 0 0 1 {so(x + r * q)} {so(y)}'
            x += 2 * r
        t.vien(vay, nen, net_, day).ke(vong, net_, round(day * .8, 1))


def nui(t, song_nui, day_y, mau='v', vien='d', khac='d', so_net=9, sau=.55, hat=1, day=4.5, net_day=6.):
    """Núi: `song_nui` là các điểm sống núi từ trái sang phải; nét khắc đổ từ sống núi xuống."""
    xs = [p[0] for p in song_nui]
    hinh = cong(song_nui) + f'L{so(xs[-1])} {day_y}L{so(xs[0])} {day_y}Z'
    t.vien(hinh, mau, vien, day)
    dinh = min(song_nui, key=lambda p: p[1])
    duong, rd = diem_cong(song_nui, 24), random.Random(hat)
    def ve(c):
        for i in range(1, so_net + 1):
            f = i / (so_net + 1)
            p = duong[int(f * (len(duong) - 1))]
            ben = -1 if p[0] < dinh[0] else 1
            dai = (day_y - p[1]) * sau * rd.uniform(.7, 1.1)
            lech = ben * dai * .28
            c.to(net([(p[0], p[1] + 5), (p[0] - ben * 5, p[1] + dai * .35), (p[0] + lech * .4, p[1] + dai * .7), (p[0] + lech, p[1] + dai)], net_day * rd.uniform(.75, 1.15), .7, 0, .2), khac)
    t.cat(hinh, ve)


def lua(t, x, y, k=1., mau=('s', 'v', 't'), vien='d'):
    """Ngọn lửa ba lớp, `x, y` là giữa chân lửa."""
    lop = [((-46, 0), (-52, -30), (-34, -52), (-38, -80), (-18, -62), (-10, -96), (2, -128), (12, -88), (22, -66), (38, -88), (36, -54), (52, -30), (46, 0)),
           ((-30, 0), (-34, -22), (-20, -38), (-18, -54), (-6, -44), (2, -84), (12, -48), (22, -52), (24, -34), (34, -20), (30, 0)),
           ((-14, 0), (-17, -14), (-8, -24), (1, -48), (9, -24), (17, -13), (14, 0))]
    for i, (ds, m) in enumerate(zip(lop, mau)):
        d = cong([(x + a * k, y + b * k) for a, b in ds], cang=.62) + 'Z'
        t.vien(d, m, vien, 4 * k ** .5) if i == 0 else t.to(d, m)


def tre(t, x, y0, y1, day=22, dot=64, nghieng=0., mau='v', lech=0):
    """Thân tre có đốt, từ `y1` (gốc) lên `y0`."""
    X = lambda y: x + (y1 - y) * nghieng
    w, y = day / 2, y1 + lech
    while y > y0:
        tr = y - dot
        t.vien(f'M{so(X(y) - w)} {so(y)}Q{so(X(y - dot / 2) - w * .86)} {so(y - dot / 2)} {so(X(tr) - w)} {so(tr + 5)}'
               f'L{so(X(tr) + w)} {so(tr + 5)}Q{so(X(y - dot / 2) + w * .86)} {so(y - dot / 2)} {so(X(y) + w)} {so(y)}Z', mau, 'd', 3.5)
        t.to(net([(X(y) + w * .35, y - 8), (X(tr) + w * .35, tr + 16)], day * .28, .3, .3), 'g')
        t.vien(f'M{so(X(y) - w - 3)} {so(y - 2)}h{so(day + 6)}v5h-{so(day + 6)}Z', 't', 'd', 2.6)
        y = tr


def la(t, x, y, dai, goc, mau='v', day=.24, vien='d'):
    """Một chiếc lá nhọn, gốc tính bằng độ, 0 là sang phải, 90 là lên trên."""
    a = math.radians(goc)
    P = lambda u, v: (x + u * dai * math.cos(a) - v * dai * math.sin(a), y - u * dai * math.sin(a) - v * dai * math.cos(a))
    b, c, d1, d2 = P(0, 0), P(1, 0), P(.35, day), P(.35, -day)
    t.vien(f'M{so(b[0])} {so(b[1])}Q{so(d1[0])} {so(d1[1])} {so(c[0])} {so(c[1])}Q{so(d2[0])} {so(d2[1])} {so(b[0])} {so(b[1])}Z', mau, vien, 2.6)
    t.ke(gap([P(.08, 0), P(.8, 0)], False), vien, 1.6)
