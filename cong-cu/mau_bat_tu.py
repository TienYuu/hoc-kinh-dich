"""Tạo noi-dung/mau-bat-tu.json bằng thư viện lunar_python (6tail, giấy phép MIT) để test Kotlin so từng trụ. Chỉ chạy tay: pip install lunar_python, rồi python3 cong-cu/mau_bat_tu.py"""
import json, random
from datetime import datetime, timedelta
from pathlib import Path

GOC = Path(__file__).resolve().parent.parent
CAN = dict(zip('甲乙丙丁戊己庚辛壬癸', 'Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý'.split()))
CHI = dict(zip('子丑寅卯辰巳午未申酉戌亥', 'Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi'.split()))
THAN = {'比肩': 'Tỷ Kiên', '劫财': 'Kiếp Tài', '食神': 'Thực Thần', '伤官': 'Thương Quan', '偏财': 'Thiên Tài', '正财': 'Chính Tài', '七杀': 'Thất Sát', '正官': 'Chính Quan', '偏印': 'Thiên Ấn', '正印': 'Chính Ấn', '日主': ''}
SINH = {'长生': 'Tràng Sinh', '沐浴': 'Mộc Dục', '冠带': 'Quan Đới', '临官': 'Lâm Quan', '帝旺': 'Đế Vượng', '衰': 'Suy', '病': 'Bệnh', '死': 'Tử', '墓': 'Mộ', '绝': 'Tuyệt', '胎': 'Thai', '养': 'Dưỡng'}


def cc(s): return f'{CAN[s[0]]} {CHI[s[1]]}'


def la_so(t, nam, giu):
    """t là giờ Việt Nam. Thư viện tính tiết theo giờ Trung Quốc (UTC+8), nên năm, tháng, vận lấy ở t cộng một giờ; ngày, giờ lấy ở t."""
    from lunar_python import Solar
    def bat(x):
        b = Solar.fromYmdHms(x.year, x.month, x.day, x.hour, x.minute, 0).getLunar().getEightChar()
        b.setSect(2 if giu else 1)
        return b
    a, b = bat(t + timedelta(hours=1)), bat(t)
    y = a.getYun(1 if nam else 0, 2)
    # Thập thần của can năm, can tháng phải so với can ngày ở giờ Việt Nam, nên chỉ ghi phần thuộc trụ ngày và trụ giờ.
    return dict(
        luc=t.strftime('%Y-%m-%d %H:%M'), nam=int(nam), giu=int(giu), tru=[cc(a.getYear()), cc(a.getMonth()), cc(b.getDay()), cc(b.getTime())],
        tang=[[CAN[c] for c in x] for x in (b.getDayHideGan(), b.getTimeHideGan())],
        than=[THAN[b.getTimeShiShenGan()], *[THAN[x] for x in b.getDayShiShenZhi()], *[THAN[x] for x in b.getTimeShiShenZhi()]],
        sinh=[SINH[b.getDayDiShi()], SINH[b.getTimeDiShi()]], khong=[CHI[c] for c in b.getDayXunKong()],
        khoi=[y.getStartYear(), y.getStartMonth(), y.getStartDay()], van=[cc(d.getGanZhi()) for d in y.getDaYun()[1:9]],
    )


def chay():
    r = random.Random(20270102)
    dau = datetime(1900, 3, 1)
    ds = [la_so(datetime(2000, 8, 24, 20, 0), True, False)]
    for i in range(400):
        t = dau + timedelta(minutes=r.randrange(0, 199 * 365 * 1440))
        if i % 8 == 0: t = t.replace(hour=23)
        ds.append(la_so(t, r.random() < 0.5, i % 16 == 0))
    (GOC / 'noi-dung/mau-bat-tu.json').write_text(json.dumps(ds, ensure_ascii=False, separators=(',', ':')), 'utf-8')
    print(f'{len(ds)} lá số; lá số mẫu: {ds[0]}')


if __name__ == '__main__':
    chay()
