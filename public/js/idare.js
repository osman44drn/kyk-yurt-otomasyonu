(function () {
  const rawUser = localStorage.getItem('kyk_user');
  if (!rawUser) {
    window.location.href = 'index.html';
    return;
  }

  let currentUser;
  try {
    currentUser = JSON.parse(rawUser);
  } catch (e) {
    localStorage.removeItem('kyk_user');
    window.location.href = 'index.html';
    return;
  }

  if (!currentUser || !currentUser.id) {
    window.location.href = 'index.html';
    return;
  }

  if ((currentUser.rol || '').toUpperCase() !== 'IDARE') {
    window.location.href = 'ogrenci.html';
    return;
  }

  const adminNameEl = document.getElementById('admin-name');
  const logoutBtn = document.getElementById('logout-btn');
  const tabs = document.querySelectorAll('.portal-tab');
  const panels = {
    talepler: document.getElementById('panel-talepler'),
    yoklama: document.getElementById('panel-yoklama'),
    izinler: document.getElementById('panel-izinler'),
    ogrenciler: document.getElementById('panel-ogrenciler'),
    sikayetler: document.getElementById('panel-sikayetler'),
    kantin: document.getElementById('panel-kantin'),
    satislar: document.getElementById('panel-satislar'),
    asansor: document.getElementById('panel-asansor'),
    sosyal: document.getElementById('panel-sosyal'),
    menu: document.getElementById('panel-menu'),
    duyurular: document.getElementById('panel-duyurular'),
    rapor: document.getElementById('panel-rapor'),
    loglar: document.getElementById('panel-loglar')
  };

  const statAktifCamasirEl = document.getElementById('stat-aktif-camasir');
  const statCamasirSubEl = document.getElementById('stat-camasir-sub');
  const statBekleyenTalepEl = document.getElementById('stat-bekleyen-talep');
  const statTalepSubEl = document.getElementById('stat-talep-sub');
  const statToplamUrunEl = document.getElementById('stat-toplam-urun');
  const statUrunSubEl = document.getElementById('stat-urun-sub');
  const statKantinCiroEl = document.getElementById('stat-kantin-ciro');
  const statSatisSubEl = document.getElementById('stat-satis-sub');

  const taleplerRefreshBtn = document.getElementById('talepler-refresh-btn');
  const taleplerTbody = document.getElementById('talepler-tbody');

  const kantinAddForm = document.getElementById('kantin-add-form');
  const urunIsimInput = document.getElementById('urun-isim');
  const urunFiyatInput = document.getElementById('urun-fiyat');
  const urunStokInput = document.getElementById('urun-stok');
  const urunGorselInput = document.getElementById('urun-gorsel');
  const urunEkleBtn = document.getElementById('urun-ekle-btn');
  const kantinTbody = document.getElementById('kantin-tbody');

  const satislarRefreshBtn = document.getElementById('satislar-refresh-btn');
  const satislarTbody = document.getElementById('satislar-tbody');
  const bakiyeForm = document.getElementById('bakiye-form');
  const bakiyeOgrenciSelect = document.getElementById('bakiye-ogrenci');
  const bakiyeTutarInput = document.getElementById('bakiye-tutar');
  const bakiyeSubmitBtn = document.getElementById('bakiye-submit-btn');
  const quickTopupBtns = document.querySelectorAll('.quick-topup');

  const asansorRefreshBtn = document.getElementById('asansor-refresh-btn');
  const adminAsansorGrid = document.getElementById('admin-asansor-grid');

  const sosyalRefreshBtn = document.getElementById('sosyal-refresh-btn');
  const randevularRefreshBtn = document.getElementById('randevular-refresh-btn');
  const adminSosyalGrid = document.getElementById('admin-sosyal-grid');
  const adminRandevularTbody = document.getElementById('admin-randevular-tbody');

  const yemekRefreshBtn = document.getElementById('yemek-refresh-btn');
  const yemekForm = document.getElementById('yemek-form');
  const yemekTarihSelect = document.getElementById('yemek-tarih-select');
  const yemekKahvaltiInput = document.getElementById('yemek-kahvalti');
  const yemekAksamInput = document.getElementById('yemek-aksam');
  const yemekSubmitBtn = document.getElementById('yemek-submit-btn');
  const adminYemekTbody = document.getElementById('admin-yemek-tbody');

  const yoklamaRefreshBtn = document.getElementById('yoklama-refresh-btn');
  const yokToplamEl = document.getElementById('yok-toplam');
  const yokYurttaEl = document.getElementById('yok-yurtta');
  const yokDisaridaEl = document.getElementById('yok-disarida');
  const yokIzinliEl = document.getElementById('yok-izinli');
  const yoklamaOgrencilerTbody = document.getElementById('yoklama-ogrenciler-tbody');
  const yoklamaHareketlerTbody = document.getElementById('yoklama-hareketler-tbody');

  const izinlerRefreshBtn = document.getElementById('izinler-refresh-btn');
  const izinlerTbody = document.getElementById('izinler-tbody');

  const duyuruRefreshBtn = document.getElementById('duyuru-refresh-btn');
  const duyuruForm = document.getElementById('duyuru-form');
  const duyuruBaslikInput = document.getElementById('duyuru-baslik');
  const duyuruIcerikInput = document.getElementById('duyuru-icerik');
  const duyuruSubmitBtn = document.getElementById('duyuru-submit-btn');
  const adminDuyurularList = document.getElementById('admin-duyurular-list');

  const ogrencilerRefreshBtn = document.getElementById('ogrenciler-refresh-btn');
  const ogrenciEkleForm = document.getElementById('ogrenci-ekle-form');
  const ogrAdInput = document.getElementById('ogr-ad');
  const ogrTcInput = document.getElementById('ogr-tc');
  const ogrSifreInput = document.getElementById('ogr-sifre');
  const ogrOdaInput = document.getElementById('ogr-oda');
  const ogrBakiyeInput = document.getElementById('ogr-bakiye');
  const ogrKaydetBtn = document.getElementById('ogr-kaydet-btn');
  const adminOgrencilerTbody = document.getElementById('admin-ogrenciler-tbody');

  const sikayetlerRefreshBtn = document.getElementById('sikayetler-refresh-btn');
  const adminSikayetlerTbody = document.getElementById('admin-sikayetler-tbody');

  const expelModal = document.getElementById('expel-modal');
  const expelCloseBtn = document.getElementById('expel-close-btn');
  const expelCancelBtn = document.getElementById('expel-cancel-btn');
  const expelForm = document.getElementById('expel-form');
  const expelTargetInfo = document.getElementById('expel-target-info');
  const expelReasonInput = document.getElementById('expel-reason-input');
  const expelSubmitBtn = document.getElementById('expel-submit-btn');

  const loglarRefreshBtn = document.getElementById('loglar-refresh-btn');
  const loglarTbody = document.getElementById('loglar-tbody');

  const raporRefreshBtn = document.getElementById('rapor-refresh-btn');
  const raporPrintBtn = document.getElementById('rapor-print-btn');
  const raporKantinCiroEl = document.getElementById('rapor-kantin-ciro');
  const raporIzinAlanEl = document.getElementById('rapor-izin-alan');
  const raporIzinSubEl = document.getElementById('rapor-izin-sub');
  const raporYeniKayitEl = document.getElementById('rapor-yeni-kayit');
  const raporAyrilanEl = document.getElementById('rapor-ayrilan');
  const raporKantinTbody = document.getElementById('rapor-kantin-tbody');
  const raporAktiviteList = document.getElementById('rapor-aktivite-list');
  const raporTopMasajBox = document.getElementById('rapor-top-masaj');
  const raporYeniKayitList = document.getElementById('rapor-yeni-kayit-list');
  const raporAyrilanList = document.getElementById('rapor-ayrilan-list');

  const toastContainer = document.getElementById('toast-container');

  let yemekTakvimDays = [];
  let expelTargetId = null;

  const PLACEHOLDER_IMG = 'https://placehold.co/150x150?text=Urun';

  function resolveImgUrl(url) {
    const clean = String(url ?? '').trim();
    if (!clean) return PLACEHOLDER_IMG;
    if (clean.startsWith('/img/') || clean.startsWith('/') || /^https?:\/\//i.test(clean)) {
      return clean;
    }
    return `/img/${clean}`;
  }

  adminNameEl.textContent = currentUser.ad_soyad || 'İdareci';

  logoutBtn.addEventListener('click', () => {
    localStorage.removeItem('kyk_user');
    window.location.href = 'index.html';
  });

  function escapeHtml(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function formatDate(isoStr) {
    if (!isoStr) return '-';
    const d = new Date(isoStr);
    if (Number.isNaN(d.getTime())) return '-';
    return d.toLocaleString('tr-TR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  function showToast(message, type = 'success') {
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    const icon = document.createElement('span');
    icon.className = 'toast-icon';
    icon.textContent = type === 'error' ? '!' : '✓';

    const msg = document.createElement('span');
    msg.className = 'toast-msg';
    msg.textContent = message;

    const closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'toast-close';
    closeBtn.setAttribute('aria-label', 'Bildirimi kapat');
    closeBtn.textContent = '×';

    const dismiss = () => {
      if (toast.classList.contains('toast-hide')) return;
      toast.classList.add('toast-hide');
      setTimeout(() => toast.remove(), 220);
    };

    closeBtn.addEventListener('click', dismiss);
    toast.append(icon, msg, closeBtn);
    toastContainer.appendChild(toast);
    setTimeout(dismiss, 3600);
  }

  tabs.forEach((tab) => {
    tab.addEventListener('click', () => {
      const target = tab.dataset.tab;
      tabs.forEach((t) => {
        t.classList.remove('active');
        t.setAttribute('aria-selected', 'false');
      });
      tab.classList.add('active');
      tab.setAttribute('aria-selected', 'true');

      Object.keys(panels).forEach((key) => {
        panels[key].classList.toggle('hidden', key !== target);
      });

      if (target === 'talepler') loadTalepler();
      if (target === 'yoklama') loadYoklama();
      if (target === 'izinler') loadIzinler();
      if (target === 'ogrenciler') loadOgrenciler();
      if (target === 'sikayetler') loadSikayetler();
      if (target === 'kantin') loadKantin();
      if (target === 'satislar') Promise.all([loadSatislar(), loadOgrenciler()]);
      if (target === 'asansor') loadAsansorler();
      if (target === 'sosyal') Promise.all([loadSosyalAlanlar(), loadAdminRandevular()]);
      if (target === 'menu') loadMenu();
      if (target === 'duyurular') loadDuyurular();
      if (target === 'rapor') loadAylikRapor();
      if (target === 'loglar') loadLoglar();
    });
  });

  async function loadCamasirSummary() {
    try {
      const res = await fetch('/api/camasir');
      if (!res.ok) throw new Error();
      const machines = await res.json();
      const aktif = machines.filter((m) => (m.durum || '').toUpperCase() === 'DOLU').length;
      statAktifCamasirEl.textContent = String(aktif);
      statCamasirSubEl.textContent = `${machines.length} makineden ${machines.length - aktif} boş`;
    } catch (e) {
      statAktifCamasirEl.textContent = '-';
      statCamasirSubEl.textContent = 'Bilgi alınamadı';
    }
  }

  /* Teknik Talepler */
  async function loadTalepler() {
    try {
      const res = await fetch('/api/talepler');
      if (!res.ok) throw new Error();
      const list = await res.json();

      const bekleyen = list.filter((t) => (t.durum || '').toUpperCase() === 'BEKLIYOR').length;
      statBekleyenTalepEl.textContent = String(bekleyen);
      statTalepSubEl.textContent = `Toplam ${list.length} talep`;

      if (list.length === 0) {
        taleplerTbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#78716C;">Kayıtlı teknik talep bulunmuyor.</td></tr>';
        return;
      }

      taleplerTbody.innerHTML = list.map((t) => {
        const isSolved = (t.durum || '').toUpperCase() === 'COZULDU';
        const badgeClass = isSolved ? 'cozuldu' : 'bekliyor';
        const badgeLabel = isSolved ? 'Çözüldü' : 'Bekliyor';
        const actionHtml = isSolved
          ? '<span class="resolved-label">Çözüldü</span>'
          : `<button type="button" class="btn btn-primary btn-sm solve-btn" data-id="${t.id}">Çözüldü İşaretle</button>`;

        return `
          <tr>
            <td>#${t.id}</td>
            <td>${escapeHtml(t.ogrenci_ad || '-')}</td>
            <td>${escapeHtml(t.oda_no || '-')}</td>
            <td>${escapeHtml(t.kategori || '-')}</td>
            <td>${escapeHtml(t.aciklama || '')}</td>
            <td>${escapeHtml(formatDate(t.tarih))}</td>
            <td><span class="status-badge ${badgeClass}">${badgeLabel}</span></td>
            <td>${actionHtml}</td>
          </tr>
        `;
      }).join('');

      taleplerTbody.querySelectorAll('.solve-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleSolveRequest(Number(btn.dataset.id), btn));
      });
    } catch (e) {
      taleplerTbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#991B1B;">Teknik talepler yüklenemedi.</td></tr>';
    }
  }

  async function handleSolveRequest(talepId, btn) {
    btn.disabled = true;
    btn.textContent = 'İşleniyor...';
    try {
      const res = await fetch(`/api/talepler/${talepId}/coz`, { method: 'PUT' });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Talep güncellenemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'Çözüldü İşaretle';
        return;
      }
      showToast(`#${talepId} numaralı talep çözüldü olarak işaretlendi.`);
      await Promise.all([loadTalepler(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'Çözüldü İşaretle';
    }
  }

  taleplerRefreshBtn.addEventListener('click', loadTalepler);

  /* Kantin Ürün Yönetimi */
  async function loadKantin() {
    try {
      const res = await fetch('/api/kantin');
      if (!res.ok) throw new Error();
      const items = await res.json();

      const toplamStok = items.reduce((acc, u) => acc + Number(u.stok || 0), 0);
      statToplamUrunEl.textContent = String(items.length);
      statUrunSubEl.textContent = `Toplam ${toplamStok} adet stok`;

      if (items.length === 0) {
        kantinTbody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:#78716C;">Kantin ürünü bulunmuyor.</td></tr>';
        return;
      }

      kantinTbody.innerHTML = items.map((u) => {
        const fiyat = Number(u.fiyat || 0).toFixed(2).replace('.', ',');
        const imgUrl = escapeHtml(resolveImgUrl(u.gorsel_url));
        return `
          <tr>
            <td><img class="table-thumb" src="${imgUrl}" alt="${escapeHtml(u.isim)}" onerror="this.onerror=null;this.src='https://placehold.co/150x150?text=Urun'"></td>
            <td><strong>${escapeHtml(u.isim)}</strong></td>
            <td>${fiyat} TL</td>
            <td>${Number(u.stok || 0)}</td>
            <td>
              <button type="button" class="btn btn-danger btn-sm delete-urun-btn" data-id="${u.id}" data-isim="${escapeHtml(u.isim)}">
                Sil
              </button>
            </td>
          </tr>
        `;
      }).join('');

      kantinTbody.querySelectorAll('.delete-urun-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleDeleteProduct(Number(btn.dataset.id), btn.dataset.isim, btn));
      });
    } catch (e) {
      kantinTbody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:#991B1B;">Kantin ürünleri yüklenemedi.</td></tr>';
    }
  }

  kantinAddForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const isim = urunIsimInput.value.trim();
    const fiyat = Number(urunFiyatInput.value);
    const stok = Number(urunStokInput.value);
    const gorselUrl = urunGorselInput.value.trim();

    if (!isim || Number.isNaN(fiyat) || fiyat < 0 || Number.isNaN(stok) || stok < 0) {
      showToast('Lütfen geçerli ürün bilgileri girin.', 'error');
      return;
    }

    urunEkleBtn.disabled = true;
    urunEkleBtn.textContent = 'Ekleniyor...';

    try {
      const res = await fetch('/api/kantin', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          isim: isim,
          fiyat: fiyat,
          stok: stok,
          gorsel_url: gorselUrl
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Ürün eklenemedi.', 'error');
        return;
      }
      kantinAddForm.reset();
      showToast(`"${data.isim}" kantine eklendi.`);
      await Promise.all([loadKantin(), loadLoglar()]);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      urunEkleBtn.disabled = false;
      urunEkleBtn.textContent = 'Ürün Ekle';
    }
  });

  async function handleDeleteProduct(id, isim, btn) {
    if (!confirm(`"${isim}" ürününü silmek istediğinize emin misiniz?`)) {
      return;
    }
    btn.disabled = true;
    btn.textContent = 'Siliniyor...';
    try {
      const res = await fetch(`/api/kantin/${id}`, { method: 'DELETE' });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Ürün silinemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'Sil';
        return;
      }
      showToast(`"${isim}" kantinden silindi.`);
      await Promise.all([loadKantin(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'Sil';
    }
  }

  /* Asansör Yönetimi */
  async function loadAsansorler() {
    try {
      const res = await fetch('/api/asansorler');
      if (!res.ok) throw new Error();
      const list = await res.json();
      renderAdminAsansorler(list);
    } catch (e) {
      adminAsansorGrid.innerHTML = '<div class="empty-state">Asansörler yüklenemedi.</div>';
    }
  }

  function renderAdminAsansorler(list) {
    if (!list || list.length === 0) {
      adminAsansorGrid.innerHTML = '<div class="empty-state">Kayıtlı asansör bulunmuyor.</div>';
      return;
    }
    adminAsansorGrid.innerHTML = list.map((a) => {
      const working = (a.durum || '').toUpperCase() === 'CALISIYOR';
      const cardClass = working ? 'working' : 'broken';
      const statusText = working ? 'Çalışıyor' : 'Bozuk';
      const nextStatus = working ? 'BOZUK' : 'CALISIYOR';
      const toggleLabel = working ? 'Bozuk İşaretle' : 'Çalışıyor İşaretle';
      const toggleBtnClass = working ? 'btn-danger' : 'btn-primary';

      return `
        <article class="elevator-card ${cardClass}">
          <div class="elevator-head">
            <div>
              <div class="elevator-title">${escapeHtml(a.asansor_adi)}</div>
              <div class="elevator-block">${escapeHtml(a.blok)}</div>
            </div>
            <span class="elevator-status-pill">${statusText}</span>
          </div>
          <div class="elevator-admin-controls">
            <input
              type="text"
              class="form-control elevator-note-input"
              data-id="${a.id}"
              value="${escapeHtml(a.aciklama || '')}"
              placeholder="Durum / arıza açıklaması"
            >
            <button
              type="button"
              class="btn btn-sm ${toggleBtnClass} toggle-asansor-btn"
              data-id="${a.id}"
              data-next="${nextStatus}"
            >
              ${toggleLabel}
            </button>
          </div>
        </article>
      `;
    }).join('');

    adminAsansorGrid.querySelectorAll('.toggle-asansor-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = Number(btn.dataset.id);
        const nextDurum = btn.dataset.next;
        const noteInput = adminAsansorGrid.querySelector(`.elevator-note-input[data-id="${id}"]`);
        const aciklama = noteInput ? noteInput.value.trim() : '';
        handleAsansorToggle(id, nextDurum, aciklama, btn);
      });
    });
  }

  async function handleAsansorToggle(id, nextDurum, aciklama, btn) {
    btn.disabled = true;
    btn.textContent = 'Güncelleniyor...';
    const resolvedNote = aciklama || (nextDurum === 'CALISIYOR' ? 'Sorunsuz çalışıyor' : 'Teknik arıza / Bakım');
    try {
      const res = await fetch(`/api/asansorler/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ durum: nextDurum, aciklama: resolvedNote })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Asansör durumu güncellenemedi.', 'error');
        return;
      }
      showToast(`${data.asansor_adi} durumu "${nextDurum === 'CALISIYOR' ? 'Çalışıyor' : 'Bozuk'}" olarak güncellendi.`);
      await Promise.all([loadAsansorler(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    }
  }

  asansorRefreshBtn.addEventListener('click', loadAsansorler);

  /* Yemekhane Yönetimi */
  function selectYemekDay(tarih) {
    const day = yemekTakvimDays.find((d) => d.tarih === tarih);
    if (!day) return;
    yemekTarihSelect.value = day.tarih;
    yemekKahvaltiInput.value = day.kahvalti || '';
    yemekAksamInput.value = day.aksam_yemegi || '';
  }

  async function loadMenu() {
    try {
      const res = await fetch('/api/yemekhane/takvim');
      if (!res.ok) throw new Error();
      yemekTakvimDays = await res.json();

      if (yemekTakvimDays.length === 0) {
        yemekTarihSelect.innerHTML = '<option value="">Kayıtlı gün yok</option>';
        adminYemekTbody.innerHTML = '';
        return;
      }

      const prevSelected = yemekTarihSelect.value;
      yemekTarihSelect.innerHTML = yemekTakvimDays.map((d) =>
        `<option value="${escapeHtml(d.tarih)}">${escapeHtml(d.tarih)}</option>`
      ).join('');

      const targetDate = yemekTakvimDays.some((d) => d.tarih === prevSelected)
        ? prevSelected
        : (yemekTakvimDays.some((d) => d.tarih === '2026-12-15') ? '2026-12-15' : yemekTakvimDays[0].tarih);
      selectYemekDay(targetDate);

      adminYemekTbody.innerHTML = yemekTakvimDays.map((d) => {
        const isToday = d.tarih === '2026-12-15';
        return `
          <tr class="clickable-row ${isToday ? 'today-row' : ''}" data-tarih="${escapeHtml(d.tarih)}">
            <td style="white-space:nowrap;">${escapeHtml(d.tarih)}${isToday ? '<span class="today-pill">BUGÜN</span>' : ''}</td>
            <td>${escapeHtml(d.kahvalti)}</td>
            <td>${escapeHtml(d.aksam_yemegi)}</td>
          </tr>
        `;
      }).join('');

      adminYemekTbody.querySelectorAll('tr.clickable-row').forEach((row) => {
        row.addEventListener('click', () => {
          selectYemekDay(row.dataset.tarih);
          yemekKahvaltiInput.focus();
        });
      });
    } catch (e) {
      adminYemekTbody.innerHTML = '<tr><td colspan="3" style="text-align:center;color:#991B1B;">Yemekhane takvimi yüklenemedi.</td></tr>';
    }
  }

  yemekTarihSelect.addEventListener('change', () => {
    selectYemekDay(yemekTarihSelect.value);
  });

  yemekForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const tarih = yemekTarihSelect.value;
    const kahvalti = yemekKahvaltiInput.value.trim();
    const aksam = yemekAksamInput.value.trim();

    if (!tarih || !kahvalti || !aksam) {
      showToast('Tarih, kahvaltı ve akşam yemeği alanları zorunludur.', 'error');
      return;
    }

    yemekSubmitBtn.disabled = true;
    yemekSubmitBtn.textContent = 'Güncelleniyor...';

    try {
      const res = await fetch('/api/yemekhane/guncelle', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          tarih: tarih,
          kahvalti: kahvalti,
          aksam_yemegi: aksam
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Menü güncellenemedi.', 'error');
        return;
      }
      showToast(`${data.tarih} menüsü güncellendi.`);
      await Promise.all([loadMenu(), loadLoglar()]);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      yemekSubmitBtn.disabled = false;
      yemekSubmitBtn.textContent = 'Günü Güncelle';
    }
  });

  yemekRefreshBtn.addEventListener('click', loadMenu);

  /* Sistem Logları */
  async function loadLoglar() {
    try {
      const res = await fetch('/api/loglar');
      if (!res.ok) throw new Error();
      const logs = await res.json();

      if (logs.length === 0) {
        loglarTbody.innerHTML = '<tr><td colspan="4" style="text-align:center;color:#78716C;">Henüz sistem logu yok.</td></tr>';
        return;
      }

      loglarTbody.innerHTML = logs.map((l) => `
        <tr>
          <td>#${l.id}</td>
          <td><span class="log-badge">${escapeHtml(l.islem)}</span></td>
          <td>${escapeHtml(l.detay || '')}</td>
          <td>${escapeHtml(formatDate(l.tarih))}</td>
        </tr>
      `).join('');
    } catch (e) {
      loglarTbody.innerHTML = '<tr><td colspan="4" style="text-align:center;color:#991B1B;">Sistem logları yüklenemedi.</td></tr>';
    }
  }

  /* Kantin Satışları & Öğrenci Yönetimi */
  async function loadOgrenciler() {
    try {
      const res = await fetch('/api/ogrenciler');
      if (!res.ok) throw new Error();
      const list = await res.json();

      const aktifler = list.filter((o) => (o.durum || 'AKTIF').toUpperCase() === 'AKTIF');
      if (aktifler.length === 0) {
        bakiyeOgrenciSelect.innerHTML = '<option value="">Aktif öğrenci bulunamadı</option>';
      } else {
        const prevVal = bakiyeOgrenciSelect.value;
        bakiyeOgrenciSelect.innerHTML = aktifler.map((o) => {
          const bakiyeStr = Number(o.bakiye || 0).toFixed(2).replace('.', ',');
          return `<option value="${o.id}">${escapeHtml(o.ad_soyad)} (Oda ${escapeHtml(o.oda_no || '-')}) — ${bakiyeStr} TL</option>`;
        }).join('');
        if (prevVal && aktifler.some((a) => String(a.id) === prevVal)) {
          bakiyeOgrenciSelect.value = prevVal;
        }
      }

      renderAdminOgrenciler(list);
    } catch (e) {
      bakiyeOgrenciSelect.innerHTML = '<option value="">Öğrenciler yüklenemedi</option>';
      adminOgrencilerTbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:#991B1B;">Öğrenci listesi yüklenemedi.</td></tr>';
    }
  }

  function renderAdminOgrenciler(list) {
    if (!list || list.length === 0) {
      adminOgrencilerTbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:#78716C;">Kayıtlı öğrenci bulunmuyor.</td></tr>';
      return;
    }
    adminOgrencilerTbody.innerHTML = list.map((o) => {
      const isActive = (o.durum || 'AKTIF').toUpperCase() === 'AKTIF';
      const bakiyeStr = Number(o.bakiye || 0).toFixed(2).replace('.', ',');
      const durumHtml = isActive
        ? '<span class="presence-badge in-dorm">AKTİF</span>'
        : `<span class="izin-status-badge reddedildi">ATILDI</span>
           <div class="expel-reason-text">${escapeHtml(o.atilma_nedeni || '')}</div>`;
      const expelBtn = isActive
        ? `<button type="button" class="btn btn-secondary btn-sm open-expel-btn" data-id="${o.id}" data-ad="${escapeHtml(o.ad_soyad)}" data-oda="${escapeHtml(o.oda_no || '-')}">Yurttan At</button>`
        : '';

      return `
        <tr>
          <td><strong>${escapeHtml(o.ad_soyad)}</strong></td>
          <td>${escapeHtml(o.tc_no)}</td>
          <td>Oda ${escapeHtml(o.oda_no || '-')}</td>
          <td>${bakiyeStr} TL</td>
          <td>${durumHtml}</td>
          <td>
            <div class="action-group">
              ${expelBtn}
              <button type="button" class="btn btn-danger btn-sm delete-ogr-btn" data-id="${o.id}" data-ad="${escapeHtml(o.ad_soyad)}">Kaydı Sil</button>
            </div>
          </td>
        </tr>
      `;
    }).join('');

    adminOgrencilerTbody.querySelectorAll('.open-expel-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        openExpelModal(Number(btn.dataset.id), btn.dataset.ad, btn.dataset.oda);
      });
    });

    adminOgrencilerTbody.querySelectorAll('.delete-ogr-btn').forEach((btn) => {
      btn.addEventListener('click', () => handleDeleteOgrenci(Number(btn.dataset.id), btn.dataset.ad, btn));
    });
  }

  ogrenciEkleForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const adSoyad = ogrAdInput.value.trim();
    const tcNo = ogrTcInput.value.trim();
    const sifre = ogrSifreInput.value.trim();
    const odaNo = ogrOdaInput.value.trim();
    const bakiye = Number(ogrBakiyeInput.value);

    if (!adSoyad || !/^\d{11}$/.test(tcNo) || !sifre || !odaNo || Number.isNaN(bakiye) || bakiye < 0) {
      showToast('Lütfen geçerli öğrenci bilgileri ve 11 haneli TC girin.', 'error');
      return;
    }

    ogrKaydetBtn.disabled = true;
    ogrKaydetBtn.textContent = 'Kaydediliyor...';

    try {
      const res = await fetch('/api/ogrenciler', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ad_soyad: adSoyad,
          tc_no: tcNo,
          sifre: sifre,
          oda_no: odaNo,
          bakiye: bakiye
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Öğrenci kaydedilemedi.', 'error');
        return;
      }
      ogrenciEkleForm.reset();
      ogrSifreInput.value = '1234';
      ogrBakiyeInput.value = '500';
      showToast(`${data.ad_soyad} yurda kaydedildi.`);
      await Promise.all([loadOgrenciler(), loadYoklama(), loadLoglar()]);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      ogrKaydetBtn.disabled = false;
      ogrKaydetBtn.textContent = 'Öğrenciyi Kaydet';
    }
  });

  function openExpelModal(id, adSoyad, odaNo) {
    expelTargetId = id;
    expelTargetInfo.textContent = `${adSoyad} (Oda ${odaNo}) isimli öğrencinin yurttan ilişiği kesilecek ve sisteme girişi engellenecektir.`;
    expelReasonInput.value = '';
    expelModal.classList.remove('hidden');
    expelReasonInput.focus();
  }

  function closeExpelModal() {
    expelTargetId = null;
    expelModal.classList.add('hidden');
  }

  expelCloseBtn.addEventListener('click', closeExpelModal);
  expelCancelBtn.addEventListener('click', closeExpelModal);
  expelModal.addEventListener('click', (e) => {
    if (e.target === expelModal) closeExpelModal();
  });
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && !expelModal.classList.contains('hidden')) {
      closeExpelModal();
    }
  });

  expelForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!expelTargetId) return;
    const neden = expelReasonInput.value.trim();
    if (!neden) {
      showToast('Lütfen atılma nedenini yazın.', 'error');
      return;
    }

    expelSubmitBtn.disabled = true;
    expelSubmitBtn.textContent = 'İşleniyor...';

    try {
      const res = await fetch(`/api/ogrenciler/${expelTargetId}/at`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ neden: neden })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'İşlem başarısız.', 'error');
        return;
      }
      showToast(`${data.ad_soyad} yurttan atıldı.`, 'error');
      closeExpelModal();
      await Promise.all([loadOgrenciler(), loadYoklama(), loadLoglar()]);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      expelSubmitBtn.disabled = false;
      expelSubmitBtn.textContent = 'Yurttan At';
    }
  });

  async function handleDeleteOgrenci(id, adSoyad, btn) {
    if (!confirm(`"${adSoyad}" öğrencisinin tüm kaydını veritabanından silmek istediğinize emin misiniz?`)) {
      return;
    }
    btn.disabled = true;
    btn.textContent = 'Siliniyor...';
    try {
      const res = await fetch(`/api/ogrenciler/${id}`, { method: 'DELETE' });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Öğrenci silinemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'Kaydı Sil';
        return;
      }
      showToast(`${adSoyad} kaydı silindi.`);
      await Promise.all([loadOgrenciler(), loadYoklama(), loadIzinler(), loadSikayetler(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'Kaydı Sil';
    }
  }

  ogrencilerRefreshBtn.addEventListener('click', loadOgrenciler);

  /* Gelen Şikayetler (İmzalı) */
  async function loadSikayetler() {
    try {
      const res = await fetch('/api/sikayetler');
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        adminSikayetlerTbody.innerHTML = '<tr><td colspan="7" style="text-align:center;color:#78716C;">Kayıtlı şikayet bulunmuyor.</td></tr>';
        return;
      }

      adminSikayetlerTbody.innerHTML = list.map((s) => {
        const d = (s.durum || 'IMZA_TOPLANIYOR').toUpperCase();
        let badgeClass = 'imza_toplaniyor';
        let badgeText = 'İmza Toplanıyor';
        if (d === 'IDAREYE_ILETILDI') {
          badgeClass = 'idareye_iletilidi';
          badgeText = 'İdareye İletildi';
        } else if (d === 'ISLEM_YAPILDI') {
          badgeClass = 'islem_yapildi';
          badgeText = 'İşlem Yapıldı';
        } else if (d === 'REDDEDILDI') {
          badgeClass = 'reddedildi';
          badgeText = 'Reddedildi';
        }

        const isClosed = d === 'ISLEM_YAPILDI' || d === 'REDDEDILDI';
        const actions = isClosed
          ? `<span class="resolved-label">${badgeText}</span>`
          : `<div class="action-group">
               <button type="button" class="btn btn-primary btn-sm sikayet-status-btn" data-id="${s.id}" data-durum="ISLEM_YAPILDI">Uyarı Ver / Kapat</button>
               <button type="button" class="btn btn-secondary btn-sm sikayet-status-btn" data-id="${s.id}" data-durum="REDDEDILDI">Reddet</button>
               <button type="button" class="btn btn-danger btn-sm sikayet-expel-btn" data-id="${s.id}" data-ogrid="${s.sikayet_edilen_id}" data-ad="${escapeHtml(s.sikayet_edilen_ad)}" data-neden="${escapeHtml(s.neden)}">Öğrenciyi Yurttan At</button>
             </div>`;

        return `
          <tr class="${d === 'IDAREYE_ILETILDI' ? 'escalated-row' : ''}">
            <td>#${s.id}</td>
            <td><strong>${escapeHtml(s.sikayet_edilen_ad)}</strong></td>
            <td>Oda ${escapeHtml(s.oda_no || '-')}</td>
            <td>${escapeHtml(s.neden)}</td>
            <td><strong>${s.imza_sayisi} / 3</strong></td>
            <td><span class="sikayet-badge ${badgeClass}">${badgeText}</span></td>
            <td>${actions}</td>
          </tr>
        `;
      }).join('');

      adminSikayetlerTbody.querySelectorAll('.sikayet-status-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleSikayetDurum(Number(btn.dataset.id), btn.dataset.durum, btn));
      });

      adminSikayetlerTbody.querySelectorAll('.sikayet-expel-btn').forEach((btn) => {
        btn.addEventListener('click', () =>
          handleSikayetExpel(Number(btn.dataset.id), Number(btn.dataset.ogrid), btn.dataset.ad, btn.dataset.neden, btn)
        );
      });
    } catch (e) {
      adminSikayetlerTbody.innerHTML = '<tr><td colspan="7" style="text-align:center;color:#991B1B;">Şikayetler yüklenemedi.</td></tr>';
    }
  }

  async function handleSikayetDurum(id, durum, btn) {
    btn.disabled = true;
    try {
      const res = await fetch(`/api/sikayetler/${id}/durum`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ durum: durum })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Şikayet güncellenemedi.', 'error');
        return;
      }
      showToast(`#${id} nolu şikayet "${durum === 'ISLEM_YAPILDI' ? 'İşlem Yapıldı' : 'Reddedildi'}" olarak güncellendi.`);
      await Promise.all([loadSikayetler(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    }
  }

  async function handleSikayetExpel(sikayetId, ogrenciId, adSoyad, neden, btn) {
    if (!confirm(`${adSoyad} öğrencisini bu şikayet nedeniyle yurttan atmak istediğinize emin misiniz?`)) {
      return;
    }
    btn.disabled = true;
    btn.textContent = 'İşleniyor...';
    try {
      const expelRes = await fetch(`/api/ogrenciler/${ogrenciId}/at`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ neden: `Şikayet #${sikayetId}: ${neden}` })
      });
      const expelData = await expelRes.json();
      if (!expelRes.ok) {
        showToast(expelData.error || 'Öğrenci yurttan atılamadı.', 'error');
        return;
      }
      await fetch(`/api/sikayetler/${sikayetId}/durum`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ durum: 'ISLEM_YAPILDI' })
      });
      showToast(`${adSoyad} şikayet nedeniyle yurttan atıldı ve şikayet kapatıldı.`, 'error');
      await Promise.all([loadSikayetler(), loadOgrenciler(), loadYoklama(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    }
  }

  sikayetlerRefreshBtn.addEventListener('click', loadSikayetler);

  async function loadSatislar() {
    try {
      const res = await fetch('/api/siparisler');
      if (!res.ok) throw new Error();
      const list = await res.json();

      const ciro = list.reduce((sum, s) => sum + Number(s.fiyat || 0), 0);
      statKantinCiroEl.textContent = `${ciro.toFixed(2).replace('.', ',')} TL`;
      statSatisSubEl.textContent = `Toplam ${list.length} satış`;

      if (list.length === 0) {
        satislarTbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:#78716C;">Henüz kantin satışı yapılmamış.</td></tr>';
        return;
      }

      satislarTbody.innerHTML = list.map((s) => {
        const fiyat = Number(s.fiyat || 0).toFixed(2).replace('.', ',');
        return `
          <tr>
            <td>#${s.id}</td>
            <td>${escapeHtml(s.ogrenci_ad || '-')}</td>
            <td>${escapeHtml(s.oda_no || '-')}</td>
            <td><strong>${escapeHtml(s.urun_adi || '-')}</strong></td>
            <td>${fiyat} TL</td>
            <td>${escapeHtml(formatDate(s.tarih))}</td>
          </tr>
        `;
      }).join('');
    } catch (e) {
      statKantinCiroEl.textContent = '-';
      statSatisSubEl.textContent = 'Bilgi alınamadı';
      satislarTbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:#991B1B;">Kantin satışları yüklenemedi.</td></tr>';
    }
  }

  quickTopupBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      bakiyeTutarInput.value = btn.dataset.amount || '100';
    });
  });

  bakiyeForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const ogrenciId = Number(bakiyeOgrenciSelect.value);
    const tutar = Number(bakiyeTutarInput.value);

    if (!ogrenciId || Number.isNaN(tutar) || tutar <= 0) {
      showToast('Lütfen öğrenci ve geçerli bir tutar seçin.', 'error');
      return;
    }

    bakiyeSubmitBtn.disabled = true;
    bakiyeSubmitBtn.textContent = 'Yükleniyor...';

    try {
      const res = await fetch('/api/bakiye/yukle', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ogrenciId: ogrenciId, tutar: tutar })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Bakiye yüklenemedi.', 'error');
        return;
      }
      bakiyeTutarInput.value = '';
      const yeniBakiye = Number(data.yeni_bakiye || 0).toFixed(2).replace('.', ',');
      showToast(`${data.ad_soyad} hesabına bakiye yüklendi! Güncel: ${yeniBakiye} TL`);
      await Promise.all([loadOgrenciler(), loadLoglar()]);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      bakiyeSubmitBtn.disabled = false;
      bakiyeSubmitBtn.textContent = 'Bakiye Yükle';
    }
  });

  satislarRefreshBtn.addEventListener('click', () => Promise.all([loadSatislar(), loadOgrenciler()]));

  /* Yurt Mevcudu & Turnike Takibi */
  async function loadYoklama() {
    try {
      const res = await fetch('/api/yoklama/ozet');
      if (!res.ok) throw new Error();
      const data = await res.json();

      yokToplamEl.textContent = String(data.toplam_ogrenci ?? 0);
      yokYurttaEl.textContent = String(data.yurtta_sayisi ?? 0);
      yokDisaridaEl.textContent = String(data.disarida_sayisi ?? 0);
      yokIzinliEl.textContent = String(data.izinli_sayisi ?? 0);

      const ogrenciler = data.ogrenciler || [];
      if (ogrenciler.length === 0) {
        yoklamaOgrencilerTbody.innerHTML = '<tr><td colspan="4" style="text-align:center;color:#78716C;">Kayıtlı öğrenci bulunmuyor.</td></tr>';
      } else {
        yoklamaOgrencilerTbody.innerHTML = ogrenciler.map((o) => {
          const d = (o.anlik_durum || 'DISARIDA').toUpperCase();
          let badgeClass = 'outside';
          let badgeText = 'Dışarıda';
          if (d === 'ICERIDE') {
            badgeClass = 'in-dorm';
            badgeText = 'İçeride';
          } else if (d === 'IZINLI') {
            badgeClass = 'on-leave';
            badgeText = 'İzinli';
          }
          const nextAction = o.yurtta_mi ? 'CIKIS' : 'GIRIS';
          const btnText = o.yurtta_mi ? 'Çıkış Yaptır' : 'Giriş Yaptır';
          const btnClass = o.yurtta_mi ? 'btn-secondary' : 'btn-primary';

          return `
            <tr>
              <td><strong>${escapeHtml(o.ad_soyad)}</strong></td>
              <td>Oda ${escapeHtml(o.oda_no || '-')}</td>
              <td><span class="presence-badge ${badgeClass}">${badgeText}</span></td>
              <td>
                <button type="button" class="btn btn-sm ${btnClass} turnike-sim-btn" data-id="${o.id}" data-tip="${nextAction}">
                  ${btnText}
                </button>
              </td>
            </tr>
          `;
        }).join('');

        yoklamaOgrencilerTbody.querySelectorAll('.turnike-sim-btn').forEach((btn) => {
          btn.addEventListener('click', () => handleTurnikeSim(Number(btn.dataset.id), btn.dataset.tip, btn));
        });
      }

      const hareketler = data.son_hareketler || [];
      if (hareketler.length === 0) {
        yoklamaHareketlerTbody.innerHTML = '<tr><td colspan="4" style="text-align:center;color:#78716C;">Turnike hareketi bulunmuyor.</td></tr>';
      } else {
        yoklamaHareketlerTbody.innerHTML = hareketler.map((h) => {
          const isGiris = (h.islem_tipi || '').toUpperCase() === 'GIRIS';
          const tipBadge = isGiris
            ? '<span class="presence-badge in-dorm">GİRİŞ</span>'
            : '<span class="presence-badge outside">ÇIKIŞ</span>';
          const lateBadge = h.gec_giris ? '<span class="late-entry-badge">GEÇ GİRİŞ</span>' : '';
          return `
            <tr>
              <td>${escapeHtml(formatDate(h.tarih))}</td>
              <td><strong>${escapeHtml(h.ad_soyad)}</strong></td>
              <td>Oda ${escapeHtml(h.oda_no || '-')}</td>
              <td>${tipBadge}${lateBadge}</td>
            </tr>
          `;
        }).join('');
      }
    } catch (e) {
      yoklamaOgrencilerTbody.innerHTML = '<tr><td colspan="4" style="text-align:center;color:#991B1B;">Yoklama verileri yüklenemedi.</td></tr>';
    }
  }

  async function handleTurnikeSim(ogrenciId, islemTipi, btn) {
    btn.disabled = true;
    btn.textContent = 'İşleniyor...';
    try {
      const res = await fetch('/api/yoklama/turnike', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ogrenciId: ogrenciId, islemTipi: islemTipi })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Turnike işlemi başarısız.', 'error');
        return;
      }
      const msg = `${data.ad_soyad} için ${islemTipi === 'GIRIS' ? 'GİRİŞ' : 'ÇIKIŞ'} kaydedildi.`
        + (data.gec_giris ? ' (GEÇ GİRİŞ)' : '');
      showToast(msg, data.gec_giris ? 'error' : 'success');
      await Promise.all([loadYoklama(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    }
  }

  yoklamaRefreshBtn.addEventListener('click', loadYoklama);

  /* İzin Talepleri */
  async function loadIzinler() {
    try {
      const res = await fetch('/api/izinler');
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        izinlerTbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#78716C;">Kayıtlı izin talebi bulunmuyor.</td></tr>';
        return;
      }

      izinlerTbody.innerHTML = list.map((iz) => {
        const d = (iz.durum || 'BEKLIYOR').toUpperCase();
        let badgeClass = 'bekliyor';
        let badgeLabel = 'Bekliyor';
        if (d === 'ONAYLANDI') {
          badgeClass = 'onaylandi';
          badgeLabel = 'Onaylandı';
        } else if (d === 'REDDEDILDI') {
          badgeClass = 'reddedildi';
          badgeLabel = 'Reddedildi';
        }
        const actions = d === 'BEKLIYOR'
          ? `<div class="action-group">
               <button type="button" class="btn btn-sm btn-success-sm izin-action-btn" data-id="${iz.id}" data-durum="ONAYLANDI">Onayla</button>
               <button type="button" class="btn btn-sm btn-danger izin-action-btn" data-id="${iz.id}" data-durum="REDDEDILDI">Reddet</button>
             </div>`
          : `<span class="resolved-label">${badgeLabel}</span>`;

        return `
          <tr>
            <td>#${iz.id}</td>
            <td><strong>${escapeHtml(iz.ad_soyad)}</strong></td>
            <td>Oda ${escapeHtml(iz.oda_no || '-')}</td>
            <td>${escapeHtml(iz.baslangic_tarihi)}</td>
            <td>${escapeHtml(iz.bitis_tarihi)}</td>
            <td>${escapeHtml(iz.gidecegi_yer)}</td>
            <td><span class="izin-status-badge ${badgeClass}">${badgeLabel}</span></td>
            <td>${actions}</td>
          </tr>
        `;
      }).join('');

      izinlerTbody.querySelectorAll('.izin-action-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleIzinAction(Number(btn.dataset.id), btn.dataset.durum, btn));
      });
    } catch (e) {
      izinlerTbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#991B1B;">İzin talepleri yüklenemedi.</td></tr>';
    }
  }

  async function handleIzinAction(id, durum, btn) {
    btn.disabled = true;
    try {
      const res = await fetch(`/api/izinler/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ durum: durum })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'İzin durumu güncellenemedi.', 'error');
        return;
      }
      showToast(`#${id} nolu izin talebi ${durum === 'ONAYLANDI' ? 'onaylandı' : 'reddedildi'}.`);
      await Promise.all([loadIzinler(), loadYoklama(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    }
  }

  izinlerRefreshBtn.addEventListener('click', loadIzinler);

  /* Duyuru Yönetimi */
  async function loadDuyurular() {
    try {
      const res = await fetch('/api/duyurular');
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        adminDuyurularList.innerHTML = '<div class="empty-state">Yayınlanmış yurt duyurusu bulunmuyor.</div>';
        return;
      }
      adminDuyurularList.innerHTML = list.map((d) => `
        <article class="duyuru-card">
          <div>
            <div class="duyuru-card-title">${escapeHtml(d.baslik)}</div>
            <div class="duyuru-card-body">${escapeHtml(d.icerik)}</div>
            <div class="duyuru-card-date">${escapeHtml(formatDate(d.tarih))}</div>
          </div>
          <button type="button" class="btn btn-danger btn-sm delete-duyuru-btn" data-id="${d.id}">Sil</button>
        </article>
      `).join('');

      adminDuyurularList.querySelectorAll('.delete-duyuru-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleDeleteDuyuru(Number(btn.dataset.id), btn));
      });
    } catch (e) {
      adminDuyurularList.innerHTML = '<div class="empty-state">Duyurular yüklenemedi.</div>';
    }
  }

  duyuruForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const baslik = duyuruBaslikInput.value.trim();
    const icerik = duyuruIcerikInput.value.trim();
    if (!baslik || !icerik) {
      showToast('Başlık ve içerik alanları zorunludur.', 'error');
      return;
    }

    duyuruSubmitBtn.disabled = true;
    duyuruSubmitBtn.textContent = 'Yayınlanıyor...';

    try {
      const res = await fetch('/api/duyurular', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ baslik: baslik, icerik: icerik })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Duyuru yayınlanamadı.', 'error');
        return;
      }
      duyuruForm.reset();
      showToast(`"${data.baslik}" duyurusu yayınlandı.`);
      await Promise.all([loadDuyurular(), loadLoglar()]);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      duyuruSubmitBtn.disabled = false;
      duyuruSubmitBtn.textContent = 'Duyuru Yayınla';
    }
  });

  async function handleDeleteDuyuru(id, btn) {
    btn.disabled = true;
    btn.textContent = 'Siliniyor...';
    try {
      const res = await fetch(`/api/duyurular/${id}`, { method: 'DELETE' });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Duyuru silinemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'Sil';
        return;
      }
      showToast('Duyuru silindi.');
      await Promise.all([loadDuyurular(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'Sil';
    }
  }

  duyuruRefreshBtn.addEventListener('click', loadDuyurular);

  /* Sosyal Alanlar & Randevu Yönetimi */
  function getSosyalAlanIcon(alanAdi) {
    const lower = (alanAdi || '').toLocaleLowerCase('tr-TR');
    if (lower.includes('spor')) return '🏋️';
    if (lower.includes('tenis')) return '🏓';
    if (lower.includes('spa') || lower.includes('masaj')) return '💆';
    if (lower.includes('parti')) return '🎉';
    if (lower.includes('etüt')) return '📚';
    return '🏛️';
  }

  async function loadSosyalAlanlar() {
    try {
      const res = await fetch('/api/sosyal-alanlar');
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        adminSosyalGrid.innerHTML = '<div class="empty-state">Kayıtlı sosyal alan bulunmuyor.</div>';
        return;
      }

      adminSosyalGrid.innerHTML = list.map((alan) => {
        const isOpen = (alan.durum || 'ACIK').toUpperCase() === 'ACIK';
        const cardClass = isOpen ? 'open' : 'maintenance';
        const badgeClass = isOpen ? 'acik' : 'bakimda';
        const badgeText = isOpen ? 'Açık' : 'Bakımda';
        const nextDurum = isOpen ? 'BAKIMDA' : 'ACIK';
        const btnClass = isOpen ? 'btn-danger' : 'btn-success-sm';
        const btnText = isOpen ? 'Bakıma Al' : 'Açık Yap';
        const icon = getSosyalAlanIcon(alan.alan_adi);

        return `
          <article class="social-area-card ${cardClass}">
            <div>
              <div class="social-area-top">
                <div class="social-area-title-wrap">
                  <span class="social-area-icon" aria-hidden="true">${icon}</span>
                  <div class="social-area-title">${escapeHtml(alan.alan_adi)}</div>
                </div>
                <span class="area-status-badge ${badgeClass}">${badgeText}</span>
              </div>
              <p class="social-area-desc" style="margin-top: 10px;">${escapeHtml(alan.aciklama || '')}</p>
            </div>
            <div class="social-area-foot">
              <span class="capacity-pill">Kapasite: ${alan.kapasite} kişi</span>
              <button
                type="button"
                class="btn btn-sm ${btnClass} toggle-sosyal-btn"
                data-id="${alan.id}"
                data-next="${nextDurum}"
              >
                ${btnText}
              </button>
            </div>
          </article>
        `;
      }).join('');

      adminSosyalGrid.querySelectorAll('.toggle-sosyal-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleSosyalToggle(Number(btn.dataset.id), btn.dataset.next, btn));
      });
    } catch (e) {
      adminSosyalGrid.innerHTML = '<div class="empty-state">Sosyal alanlar yüklenemedi.</div>';
    }
  }

  async function handleSosyalToggle(id, nextDurum, btn) {
    btn.disabled = true;
    btn.textContent = 'Güncelleniyor...';
    try {
      const res = await fetch(`/api/sosyal-alanlar/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ durum: nextDurum })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Sosyal alan güncellenemedi.', 'error');
        return;
      }
      showToast(`${data.alan_adi} durumu "${nextDurum === 'ACIK' ? 'Açık' : 'Bakımda'}" yapıldı.`);
      await Promise.all([loadSosyalAlanlar(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    }
  }

  async function loadAdminRandevular() {
    try {
      const res = await fetch('/api/randevular');
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        adminRandevularTbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#78716C;">Aktif randevu bulunmuyor.</td></tr>';
        return;
      }

      adminRandevularTbody.innerHTML = list.map((r) => {
        const detailHtml = r.hizmet_detayi
          ? `<span class="service-detail-badge">${escapeHtml(r.hizmet_detayi)}</span>`
          : '<span style="color:#A8A29E;">-</span>';
        return `
          <tr>
            <td>#${r.id}</td>
            <td><strong>${escapeHtml(r.ad_soyad)}</strong></td>
            <td>Oda ${escapeHtml(r.oda_no || '-')}</td>
            <td>${escapeHtml(r.alan_adi)}</td>
            <td>${detailHtml}</td>
            <td>${escapeHtml(r.tarih)}</td>
            <td><span class="log-badge">${escapeHtml(r.saat_dilimi)}</span></td>
            <td>
              <button type="button" class="btn btn-danger btn-sm admin-cancel-randevu-btn" data-id="${r.id}">
                İptal Et
              </button>
            </td>
          </tr>
        `;
      }).join('');

      adminRandevularTbody.querySelectorAll('.admin-cancel-randevu-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleAdminCancelRandevu(Number(btn.dataset.id), btn));
      });
    } catch (e) {
      adminRandevularTbody.innerHTML = '<tr><td colspan="8" style="text-align:center;color:#991B1B;">Randevular yüklenemedi.</td></tr>';
    }
  }

  async function handleAdminCancelRandevu(id, btn) {
    btn.disabled = true;
    btn.textContent = 'İptal ediliyor...';
    try {
      const res = await fetch(`/api/randevular/${id}`, { method: 'DELETE' });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Randevu iptal edilemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'İptal Et';
        return;
      }
      showToast(`#${id} nolu ${data.alan_adi} randevusu iptal edildi.`);
      await Promise.all([loadAdminRandevular(), loadLoglar()]);
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'İptal Et';
    }
  }

  sosyalRefreshBtn.addEventListener('click', loadSosyalAlanlar);
  randevularRefreshBtn.addEventListener('click', loadAdminRandevular);

  /* Aylık Rapor & İstatistikler */
  async function loadAylikRapor() {
    try {
      const res = await fetch('/api/rapor/aylik');
      if (!res.ok) throw new Error();
      const data = await res.json();

      const toplamCiro = Number(data.toplamKantinCirosu ?? 0).toFixed(2).replace('.', ',');
      raporKantinCiroEl.textContent = `${toplamCiro} TL`;

      const izin = data.izinOzeti || {};
      raporIzinAlanEl.textContent = String(izin.izin_alan_ogrenci_sayisi ?? 0);
      raporIzinSubEl.textContent = `${izin.onaylanan_izin ?? 0} onaylı • ${izin.bekleyen_izin ?? 0} bekleyen talep`;

      const hareket = data.ogrenciHareketleri || {};
      raporYeniKayitEl.textContent = String(hareket.yeni_kayit_sayisi ?? 0);
      raporAyrilanEl.textContent = String(hareket.ayrilan_sayisi ?? 0);

      const kantinRows = data.kantinSatisAnalizi || [];
      if (kantinRows.length === 0) {
        raporKantinTbody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:#78716C;">Kantin ürün verisi bulunamadı.</td></tr>';
      } else {
        raporKantinTbody.innerHTML = kantinRows.map((item) => {
          const ciroStr = Number(item.toplam_ciro ?? 0).toFixed(2).replace('.', ',');
          const alim = Number(item.onerilen_alim_adedi ?? 0);
          let badgeHtml;
          if (alim > 0) {
            const cls = Number(item.mevcut_stok ?? 0) === 0 ? 'critical' : 'needed';
            badgeHtml = `<span class="restock-badge ${cls}">+${alim} Adet Alınmalı</span>`;
          } else {
            badgeHtml = '<span class="restock-badge ok">Stok Yeterli</span>';
          }
          return `
            <tr>
              <td><strong>${escapeHtml(item.urun_adi)}</strong></td>
              <td>${item.satilan_adet ?? 0} adet</td>
              <td>${ciroStr} TL</td>
              <td>${item.mevcut_stok ?? 0} adet</td>
              <td>${badgeHtml}</td>
            </tr>
          `;
        }).join('');
      }

      const aktivite = data.aktiviteAnalizi || {};
      const alanlar = aktivite.alanlar || [];
      const maxCount = Math.max(1, ...alanlar.map((a) => Number(a.randevu_sayisi ?? 0)));
      if (alanlar.length === 0) {
        raporAktiviteList.innerHTML = '<div class="empty-state">Sosyal alan verisi bulunamadı.</div>';
      } else {
        raporAktiviteList.innerHTML = alanlar.map((a) => {
          const cnt = Number(a.randevu_sayisi ?? 0);
          const pct = Math.round((cnt / maxCount) * 100);
          return `
            <div class="activity-bar-item">
              <div class="activity-bar-head">
                <span>${getSosyalAlanIcon(a.alan_adi)} ${escapeHtml(a.alan_adi)}</span>
                <span class="activity-bar-count">${cnt} randevu</span>
              </div>
              <div class="activity-bar-track">
                <div class="activity-bar-fill" style="width: ${pct}%;"></div>
              </div>
            </div>
          `;
        }).join('');
      }

      if (aktivite.en_cok_tercih_edilen_masaj) {
        raporTopMasajBox.innerHTML = `
          <span><strong>Spa &amp; Masaj Salonu — En Çok Tercih Edilen Masaj:</strong> ${escapeHtml(aktivite.en_cok_tercih_edilen_masaj)}</span>
          <span class="service-detail-badge">${aktivite.en_cok_tercih_edilen_masaj_sayisi ?? 0} kez seçildi</span>
        `;
        raporTopMasajBox.classList.remove('hidden');
      } else {
        raporTopMasajBox.classList.add('hidden');
      }

      const yeniList = hareket.yeni_kayitlar || [];
      if (yeniList.length === 0) {
        raporYeniKayitList.innerHTML = '<div class="empty-state">Son 30 günde yeni öğrenci kaydı bulunmuyor.</div>';
      } else {
        raporYeniKayitList.innerHTML = yeniList.map((o) => `
          <div class="movement-item">
            <div class="movement-item-top">
              <span>${escapeHtml(o.ad_soyad)}</span>
              <span class="status-badge cozuldu">Yeni Kayıt</span>
            </div>
            <div class="request-foot">
              <span>Oda ${escapeHtml(o.oda_no || '-')}</span>
              <span>${escapeHtml(formatDate(o.kayit_tarihi))}</span>
            </div>
          </div>
        `).join('');
      }

      const ayrilanList = hareket.ayrilanlar || [];
      if (ayrilanList.length === 0) {
        raporAyrilanList.innerHTML = '<div class="empty-state">Son 30 günde yurttan ayrılan veya atılan öğrenci yok.</div>';
      } else {
        raporAyrilanList.innerHTML = ayrilanList.map((o) => `
          <div class="movement-item expelled">
            <div class="movement-item-top">
              <span>${escapeHtml(o.ad_soyad)}</span>
              <span class="sikayet-badge idareye_iletilidi">Ayrıldı / Atıldı</span>
            </div>
            <div style="font-size:0.84rem;color:#991B1B;">${escapeHtml(o.atilma_nedeni || 'Yurttan ilişik kesildi')}</div>
            <div class="request-foot">
              <span>Oda ${escapeHtml(o.oda_no || '-')}</span>
              <span>${escapeHtml(formatDate(o.ayrilis_tarihi))}</span>
            </div>
          </div>
        `).join('');
      }
    } catch (e) {
      raporKantinTbody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:#991B1B;">Aylık rapor yüklenemedi.</td></tr>';
      showToast('Aylık rapor verileri alınamadı.', 'error');
    }
  }

  raporRefreshBtn.addEventListener('click', loadAylikRapor);
  raporPrintBtn.addEventListener('click', () => window.print());

  loglarRefreshBtn.addEventListener('click', loadLoglar);

  /* Initial Load */
  Promise.all([
    loadCamasirSummary(),
    loadTalepler(),
    loadYoklama(),
    loadIzinler(),
    loadSikayetler(),
    loadKantin(),
    loadSatislar(),
    loadOgrenciler(),
    loadAsansorler(),
    loadSosyalAlanlar(),
    loadAdminRandevular(),
    loadMenu(),
    loadDuyurular(),
    loadAylikRapor(),
    loadLoglar()
  ]);
})();
