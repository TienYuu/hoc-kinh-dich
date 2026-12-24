"""Quét file mã, ghi mục lục lớp và hàm vào MUC_LUC_DU_AN.md. Chạy sau mỗi lần thêm hoặc sửa mã; thêm --kiem để chỉ kiểm tra."""
import ast, re, sys
from pathlib import Path

GOC = Path(__file__).resolve().parent.parent
MD = GOC / 'MUC_LUC_DU_AN.md'
DAU, CUOI = '<!-- MUC-LUC:BAT-DAU -->', '<!-- MUC-LUC:KET-THUC -->'
BO = {'build', '.gradle', '.idea', '__pycache__'}


def quet_python(ma):
    """Trả về (mô tả, [(dòng, chữ ký)])."""
    cay, ds = ast.parse(ma), []
    for n in cay.body:
        if isinstance(n, ast.ClassDef): ds.append((n.lineno, f'class {n.name}'))
        if isinstance(n, ast.FunctionDef): ds.append((n.lineno, f'{n.name}({ast.unparse(n.args)})'))
    return (ast.get_docstring(cay) or '').split('\n')[0], ds


def quet_kotlin(ma):
    """Dòng đầu file phải là '// mô tả'. Bỏ qua khai báo private."""
    ds, dong = [], ma.splitlines()
    mau = re.compile(r'^(\s*)((?:@\w+(?:\([^)]*\))?\s+)*)((?:(?:data|sealed|enum|abstract|open|internal|suspend|override|inline|value|const|annotation)\s+)*(?:class|interface|object|fun|val|var|typealias)\s+.*)$')
    for i, d in enumerate(dong, 1):
        m = mau.match(d)
        if not m or len(m[1]) > 4 or (m[1] and re.match(r'(override\s+)?(val|var)\b', m[3])) or 'private ' in d: continue
        k = i
        s = m[3]
        while s.count('(') > s.count(')') and k < len(dong): s += ' ' + dong[k].strip(); k += 1
        s = re.sub(r'\s+', ' ', re.split(r'\s*\{|\)\s*=\s|(?<=\w)\s=\s(?=[^,)]*$)', s)[0])
        if s.count('(') > s.count(')'): s += ')'
        ds.append((i, ('· ' if m[1] else '') + s.strip()))
    return dong[0].lstrip('/ ').strip() if dong and dong[0].startswith('//') else '', ds


def tao():
    ra = []
    for f in sorted(p for p in GOC.rglob('*') if p.suffix in ('.py', '.kt') and not BO & set(p.parts)):
        ma = f.read_text('utf-8')
        mo_ta, ds = (quet_python if f.suffix == '.py' else quet_kotlin)(ma)
        ten = f.relative_to(GOC).as_posix()
        if not mo_ta: sys.exit(f'{ten}: thiếu dòng mô tả ở đầu file')
        ra.append(f'### `{ten}` ({len(ma.splitlines())} dòng)\n{mo_ta}\n' + ''.join(f'- {n}: `{s}`\n' for n, s in ds))
    return '\n'.join(ra)


def chay():
    s = MD.read_text('utf-8')
    a, b = s.index(DAU) + len(DAU), s.index(CUOI)
    moi = s[:a] + '\n' + tao() + '\n' + s[b:]
    if '--kiem' in sys.argv:
        sys.exit(0 if moi == s else 'Mục lục đã cũ, hãy chạy python3 cong-cu/muc_luc.py')
    MD.write_text(moi, 'utf-8')
    print('Đã cập nhật mục lục')


if __name__ == '__main__':
    chay()
