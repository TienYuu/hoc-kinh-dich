"""Xuất tranh các quẻ ra JSON cho app (assets/noi-dung/tranh/NN.json). Chạy: python3 cong-cu/tranh/xuat.py"""
import json
from pathlib import Path
import que_01_16, que_17_32, que_33_48, que_49_64

RA = Path(__file__).resolve().parents[2] / 'app/src/main/assets/noi-dung/tranh'
CAC_TRANH = {k: v for m in (que_01_16, que_17_32, que_33_48, que_49_64) for k, v in m.TRANH.items()}


def chay():
    RA.mkdir(exist_ok=True)
    tong = 0
    for so, (ve, mo_ta) in sorted(CAC_TRANH.items()):
        s = json.dumps(dict(moTa=mo_ta, hinh=ve().ds), ensure_ascii=False, separators=(',', ':'))
        (RA / f'{so:02d}.json').write_text(s, 'utf-8')
        tong += len(s)
    print(f'Đã xuất {len(CAC_TRANH)} tranh, {tong // 1024} KB')


if __name__ == '__main__':
    chay()
