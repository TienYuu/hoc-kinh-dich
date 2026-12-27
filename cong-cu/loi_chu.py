"""Đọc lời chú Trình Di, Chu Hy và lời Tiêu thị Dịch lâm cho dong_goi.py, kèm phép kiểm tra."""
import json, re
from pathlib import Path

GOC = Path(__file__).resolve().parent.parent / 'noi-dung'

# Chỗ bản quét sách Ngô Tất Tố bị mất lời chú: (quẻ, hào; 0 là lời quẻ).
THIEU = {'trinhDi': {(6, 2), (7, 4), (33, 1), (58, 2)}, 'chuHy': {(19, 1), (19, 2), (35, 3), (60, 6)}}

# Dị thể trong bản Tứ khố đổi sang dạng chuẩn để dễ tra từ điển và phông có đủ chữ; file nguồn giữ nguyên dạng gốc.
DI_THE = '絶徳禄㑹弑㹠㝠産鳯𤣥剥冦隂㣲屛荆宫秃䲭頼曽慿内録横䕶䑕黒吕没摇㫖曵逹䇿竒别戸髙逺蹰寜虚遥衘鑚髪鐡鼔㓂謡鬛䧺劒頽厯鳬弃䋲昬黙濵册氊臰宼顔隟獹䜟夀緑闗逰静㜸乗䘮邉釡迯壊蘃侣渇聴戱徴娱鬬増𤓰恠縦㛰歩𩔖𢎞褏囘䖟渉鼃舎彛兎隠㢘凖頺勲躃胷㓜薫惬䞇蟇𢃄縁乆宻痩来嘘顚専㕍㷀𤼠𨽻𦵏𫝊𩹊𨂡𪍿𩦞𪙨𪘙𨏈歴楽眞諌嵗葢鷄衆皐臯羣刼卧'
CHUAN = '絕德祿會弒豚冥產鳳玄剝寇陰微屏荊宮禿鴟賴曾憑內錄橫護鼠黑呂沒搖旨曳達策奇別戶高遠躕寧虛遙銜鑽髮鐵鼓寇謠鬣雄劍頹歷鳧棄繩昏默濱冊氈臭寇顏隙盧讖壽綠關遊靜孽乘喪邊釜逃壞蕊侶渴聽戲徵娛鬥增瓜怪縱婚步類弘袖回虻涉蛙舍彝兔隱廉準頹勳躄胸幼薰愜贄蟆帶緣久密瘦來噓顛專雁煢瘯隸葬傳鰌躓麴鬣齦齧轔歷樂真諫歲蓋雞眾皋皋群劫臥'


def doc_chu_giai(can):
    """{(quẻ, hào): {'trinhDi': ..., 'chuHy': ...}}; `can(đúng, tin)` ghi lại lỗi."""
    ds = json.loads((GOC / 'du-lieu/trinh-di-chu-hy.json').read_text('utf-8'))['que']
    kq = {(q['so'], m['hao']): {k: m[k] for k in THIEU} for q in ds for m in q['muc']}
    can(set(kq) == {(q, h) for q in range(1, 65) for h in range(7)}, 'lời chú chưa đủ 64 quẻ, mỗi quẻ 7 mục')
    for k, thieu in THIEU.items():
        co = {noi for noi, m in kq.items() if not m[k]}
        can(co == thieu, f'lời chú {k} trống ở {sorted(co)}, chờ {sorted(thieu)}')
    for noi, m in kq.items():
        can(not re.search(r'[#^（）]|thuviensach', ''.join(m.values())), f'lời chú quẻ {noi[0]} hào {noi[1]} còn ký tự rác')
    return kq


def ngat_cau(han):
    """Đổi dị thể rồi ngắt câu: thơ Dịch lâm mỗi câu bốn chữ; lời nào lẻ chữ thì để nguyên."""
    han = han.translate(str.maketrans(DI_THE, CHUAN))
    return '，'.join(han[i:i + 4] for i in range(0, len(han), 4)) + '。' if len(han) % 4 == 0 else han


def doc_dich_lam(can):
    """64 danh sách, mỗi danh sách 64 lời {han, dich} theo thứ tự quẻ biến."""
    dich = {}
    for d in (GOC / 'nguon/dich-lam.txt').read_text('utf-8').splitlines():
        so, loi = d.split(' ', 1)
        can(int(so) not in dich, f'dich-lam.txt trùng câu {so}')
        can(re.fullmatch(r'[\w ,.?:]+[.?]', loi) and not re.search(r'[\u3400-\u9fff]', loi), f'dich-lam.txt câu {so} có ký tự lạ')
        dich[int(so)] = loi
    que = json.loads((GOC / 'du-lieu/dich-lam-han.json').read_text('utf-8'))['que']
    can(len(que) == 64 and all(len(q) == 64 for q in que), 'Dịch lâm chưa đủ 64 nhân 64 lời')
    can({i for q in que for _, i in q} == set(dich), 'số câu dịch Dịch lâm không khớp bảng chữ Hán')
    can(all(han for q in que for han, _ in q), 'Dịch lâm có lời trống')
    return [[dict(han=ngat_cau(han), dich=dich.get(i, '')) for han, i in q] for q in que]
