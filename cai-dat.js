// Đăng ký phần chạy không cần mạng (sw.js), và hiện một thanh trên cùng: đã lưu xong, mời cài app, có bản mới. Có cả hai hàm lưu và mở file sao lưu.
window.kinhDichTaiXuong = (ten, chu) => {
  try {
    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob([chu], { type: 'application/json' }));
    a.download = ten;
    document.body.append(a);
    a.click();
    a.remove();
    setTimeout(() => URL.revokeObjectURL(a.href), 60000);
    return true;
  } catch (e) {
    console.warn(e);
    return false;
  }
};
window.kinhDichChonFile = xong => {
  const o = document.createElement('input');
  o.type = 'file';
  o.hidden = true;
  o.addEventListener('change', () => {
    const f = o.files[0];
    o.remove();
    if (!f) return;
    if (f.size > 20000000) xong(null); else f.text().then(t => xong(t), () => xong(null));
  });
  o.addEventListener('cancel', () => o.remove());
  document.body.append(o);
  o.click();
};
(() => {
  const nho = { doc: k => { try { return localStorage.getItem(k); } catch { return null; } }, ghi: k => { try { localStorage.setItem(k, '1'); } catch { /* chế độ riêng tư */ } } };
  const DA_BAO = 'web/da-bao-luu', DA_TU_CHOI = 'web/khong-cai';
  const daCai = matchMedia('(display-mode: standalone)').matches || navigator.standalone === true;
  const laIOS = /iPhone|iPad|iPod/.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);
  let loiMoi = null, dangKy = null, daLuu = false, coBanMoi = false;

  // Compose chỉ đo lại khung khi cửa sổ báo đổi cỡ.
  function datTop(app, cao) {
    if (app.offsetTop === cao) return;
    app.style.top = cao + 'px';
    dispatchEvent(new Event('resize'));
  }

  function thanh(chu, cacNut) {
    document.getElementById('thanh')?.remove();
    const app = document.getElementById('app');
    datTop(app, 0);
    if (!chu) return;
    const t = document.createElement('div');
    t.id = 'thanh';
    t.setAttribute('role', 'status');
    t.append(Object.assign(document.createElement('span'), { textContent: chu }));
    for (const [ten, lam] of cacNut) {
      const n = Object.assign(document.createElement('button'), { textContent: ten });
      n.addEventListener('click', lam);
      t.append(n);
    }
    document.body.append(t);
    datTop(app, t.offsetHeight);
  }

  function ve() {
    // Màn hình chờ còn đang hiện thì chưa vẽ gì.
    if (document.getElementById('cho')) return;
    if (coBanMoi) return thanh('Đã có bản mới.', [['Mở bản mới', () => location.reload()], ['Để sau', () => { coBanMoi = false; ve(); }]]);
    if (!daLuu) return thanh();
    if (loiMoi && !daCai && !nho.doc(DA_TU_CHOI)) return thanh('Dùng được cả khi không có mạng.', [['Cài vào máy', cai], ['Để sau', () => { nho.ghi(DA_TU_CHOI); nho.ghi(DA_BAO); ve(); }]]);
    if (nho.doc(DA_BAO)) return thanh();
    const them = laIOS && !daCai ? ' Để cài: bấm nút Chia sẻ, rồi chọn Thêm vào MH chính.' : '';
    thanh('App đã lưu sẵn, dùng được khi không có mạng.' + them, [['Đã hiểu', () => { nho.ghi(DA_BAO); ve(); }]]);
  }

  async function cai() {
    const m = loiMoi;
    loiMoi = null;
    await m.prompt();
    if ((await m.userChoice).outcome === 'accepted') nho.ghi(DA_BAO);
    ve();
  }

  // Trang này đã nạp đủ file của bản cũ, nên đổi sang bản mới ngay được. Trang vẫn chạy tiếp, lần mở sau là bản mới.
  function doiSangBanMoi() {
    dangKy.waiting?.postMessage('dung-ban-moi');
  }

  addEventListener('beforeinstallprompt', e => { e.preventDefault(); loiMoi = e; ve(); });
  if (!('serviceWorker' in navigator)) return;
  // Lần đầu lưu cũng báo controllerchange, nhưng khi đó chưa có bản cũ nào.
  let dangCoBan = !!navigator.serviceWorker.controller;
  navigator.serviceWorker.addEventListener('controllerchange', () => {
    coBanMoi = dangCoBan;
    dangCoBan = true;
    ve();
  });

  /** Gọi khi app đã hiện lên, để việc lưu không tranh mạng với lần tải đầu. */
  window.kinhDichLuu = async () => {
    try {
      const ban = document.querySelector('script[src="originWasmWeb.js"]') ? 'wasm' : 'js';
      dangKy = await navigator.serviceWorker.register('sw.js?ban=' + ban);
      dangKy.addEventListener('updatefound', () => dangKy.installing?.addEventListener('statechange', doiSangBanMoi));
      doiSangBanMoi();
      document.addEventListener('visibilitychange', () => { if (!document.hidden) dangKy.update().catch(() => {}); });
      if (daCai) navigator.storage?.persist?.();
      await navigator.serviceWorker.ready;
      daLuu = true;
      ve();
    } catch (e) {
      console.warn('Chưa lưu được app để dùng khi không có mạng', e);
    }
  };
})();
