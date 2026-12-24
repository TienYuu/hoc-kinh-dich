#!/bin/sh
# Dựng bản web và đẩy lên nhánh gh-pages (trang github.io). Chạy ở thư mục gốc: sh cong-cu/dong_goi_web.sh [--day]
set -e
./gradlew :web:composeCompatibilityBrowserDistribution
ra=$(mktemp -d)
cp -r web/build/dist/composeWebCompatibility/productionExecutable/. "$ra"
python3 cong-cu/goi_web.py "$ra"
touch "$ra/.nojekyll"
echo "Đã dựng ở $ra"
[ "$1" = "--day" ] || exit 0
url=$(git remote get-url origin)
ten=$(git config user.name); mail=$(git config user.email)
cd "$ra"
git init -q -b gh-pages
git add -A
git -c user.name="$ten" -c user.email="$mail" commit -q -m "Bản web"
# Nhánh này chỉ chứa file dựng ra, nên mỗi lần thay toàn bộ.
git push -f "$url" gh-pages
