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

  const TODAY_DATE = '2026-12-15';
  const PLACEHOLDER_IMG = 'https://placehold.co/150x150?text=Urun';

  const studentNameEl = document.getElementById('student-name');
  const studentRoomEl = document.getElementById('student-room');
  const studentPresenceBadge = document.getElementById('student-presence-badge');
  const fingerprintToggleBtn = document.getElementById('fingerprint-toggle-btn');
  const studentBalanceEl = document.getElementById('student-balance');
  const logoutBtn = document.getElementById('logout-btn');
  const duyuruList = document.getElementById('duyuru-list');
  const duyuruBandiRefresh = document.getElementById('duyuru-bandi-refresh');
  const tabs = document.querySelectorAll('.portal-tab');
  const panels = {
    kantin: document.getElementById('panel-kantin'),
    yemekhane: document.getElementById('panel-yemekhane'),
    camasir: document.getElementById('panel-camasir'),
    sosyal: document.getElementById('panel-sosyal'),
    asansor: document.getElementById('panel-asansor'),
    izin: document.getElementById('panel-izin'),
    sikayet: document.getElementById('panel-sikayet'),
    teknik: document.getElementById('panel-teknik')
  };

  const kantinSearchInput = document.getElementById('kantin-search');
  const kantinCountEl = document.getElementById('kantin-count');
  const kantinGrid = document.getElementById('kantin-grid');
  const siparisGecmisiList = document.getElementById('siparis-gecmisi-list');
  const siparisRefreshBtn = document.getElementById('siparis-refresh-btn');

  const todayMenuCards = document.getElementById('today-menu-cards');
  const yemekTakvimiTbody = document.getElementById('yemek-takvimi-tbody');
  const yemekhaneRefreshBtn = document.getElementById('yemekhane-refresh-btn');

  const camasirHeading = document.getElementById('camasir-heading');
  const camasirBosCountEl = document.getElementById('camasir-bos-count');
  const camasirDoluCountEl = document.getElementById('camasir-dolu-count');
  const camasirRefreshBtn = document.getElementById('camasir-refresh-btn');
  const camasirGrid = document.getElementById('camasir-grid');
  const laundrySubTabs = document.querySelectorAll('.sub-tab');

  const asansorGrid = document.getElementById('asansor-grid');
  const asansorRefreshBtn = document.getElementById('asansor-refresh-btn');

  const sosyalAlanlarGrid = document.getElementById('sosyal-alanlar-grid');
  const sosyalRefreshBtn = document.getElementById('sosyal-refresh-btn');
  const ogrenciRandevularList = document.getElementById('ogrenci-randevular-list');
  const randevuRefreshBtn = document.getElementById('randevu-refresh-btn');

  const randevuModal = document.getElementById('randevu-modal');
  const randevuModalTitle = document.getElementById('randevu-modal-title');
  const randevuModalClose = document.getElementById('randevu-modal-close');
  const randevuCancelBtn = document.getElementById('randevu-cancel-btn');
  const randevuForm = document.getElementById('randevu-form');
  const randevuAreaInfo = document.getElementById('randevu-area-info');
  const randevuTarihInput = document.getElementById('randevu-tarih');
  const randevuSaatSelect = document.getElementById('randevu-saat');
  const randevuMasajGroup = document.getElementById('randevu-masaj-group');
  const randevuMasajSelect = document.getElementById('randevu-masaj');
  const randevuSubmitBtn = document.getElementById('randevu-submit-btn');

  const izinForm = document.getElementById('izin-form');
  const izinBaslangicInput = document.getElementById('izin-baslangic');
  const izinBitisInput = document.getElementById('izin-bitis');
  const izinYerInput = document.getElementById('izin-yer');
  const izinSubmitBtn = document.getElementById('izin-submit-btn');
  const izinRefreshBtn = document.getElementById('izin-refresh-btn');
  const ogrenciIzinList = document.getElementById('ogrenci-izin-list');

  const sikayetForm = document.getElementById('sikayet-form');
  const sikayetHedefSelect = document.getElementById('sikayet-hedef');
  const sikayetNedenInput = document.getElementById('sikayet-neden');
  const sikayetSubmitBtn = document.getElementById('sikayet-submit-btn');
  const sikayetRefreshBtn = document.getElementById('sikayet-refresh-btn');
  const ogrenciSikayetList = document.getElementById('ogrenci-sikayet-list');

  const camasirModal = document.getElementById('camasir-modal');
  const modalTitle = document.getElementById('modal-title');
  const modalCloseBtn = document.getElementById('modal-close-btn');
  const modalCancelBtn = document.getElementById('modal-cancel-btn');
  const camasirForm = document.getElementById('camasir-form');
  const modalAdInput = document.getElementById('modal-ad');
  const modalOdaInput = document.getElementById('modal-oda');
  const modalSureSelect = document.getElementById('modal-sure');
  const modalSubmitBtn = document.getElementById('modal-submit-btn');

  const openBankModalBtn = document.getElementById('open-bank-modal-btn');
  const bankModal = document.getElementById('bank-modal');
  const bankModalCloseBtn = document.getElementById('bank-modal-close');
  const bankCancelBtn = document.getElementById('bank-cancel-btn');
  const bankNextBtn = document.getElementById('bank-next-btn');
  const bankBackBtn = document.getElementById('bank-back-btn');
  const bankConfirmBtn = document.getElementById('bank-confirm-btn');
  const bankStep1 = document.getElementById('bank-step-1');
  const bankStep2 = document.getElementById('bank-step-2');
  const bankPill1 = document.getElementById('bank-pill-1');
  const bankPill2 = document.getElementById('bank-pill-2');
  const bankHolderInput = document.getElementById('bank-holder');
  const bankCardNoInput = document.getElementById('bank-card-no');
  const bankExpiryInput = document.getElementById('bank-expiry');
  const bankCvvInput = document.getElementById('bank-cvv');
  const bankAmountInput = document.getElementById('bank-amount');
  const bank3dSummary = document.getElementById('bank-3d-summary');
  const bankSmsInput = document.getElementById('bank-sms-code');
  const bankQuickBtns = document.querySelectorAll('.bank-quick-btn');

  const talepForm = document.getElementById('talep-form');
  const talepKategori = document.getElementById('talep-kategori');
  const talepOda = document.getElementById('talep-oda');
  const talepAciklama = document.getElementById('talep-aciklama');
  const talepSubmitBtn = document.getElementById('talep-submit');
  const taleplerList = document.getElementById('talepler-list');

  const menuIcerigiEl = document.getElementById('menu-icerigi');
  const menuTarihEl = document.getElementById('menu-tarih');
  const toastContainer = document.getElementById('toast-container');

  let kantinItems = [];
  let laundryItems = [];
  let activeLaundryType = 'YIKAMA';
  let selectedMachine = null;
  let sosyalAlanItems = [];
  let selectedSosyalAlan = null;
  let countdownInterval = null;
  let reloadScheduled = false;

  function resolveImgUrl(url) {
    const clean = String(url ?? '').trim();
    if (!clean) return PLACEHOLDER_IMG;
    if (clean.startsWith('/img/') || clean.startsWith('/') || /^https?:\/\//i.test(clean)) {
      return clean;
    }
    return `/img/${clean}`;
  }

  function escapeHtml(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function formatMoney(val) {
    return Number(val || 0).toFixed(2).replace('.', ',');
  }

  function formatDate(isoStr) {
    if (!isoStr) return '';
    const date = new Date(isoStr);
    if (Number.isNaN(date.getTime())) return '';
    return date.toLocaleString('tr-TR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  function formatYemekDate(ymd) {
    if (!ymd) return '';
    const parts = ymd.split('-');
    if (parts.length !== 3) return ymd;
    return `${parts[2]}.${parts[1]}.${parts[0]}`;
  }

  function splitCalorie(text) {
    const str = String(text || '').trim();
    const match = str.match(/\(([^()]*KKAL)\)\s*$/i);
    if (!match) {
      return { body: str, kcal: '' };
    }
    return {
      body: str.slice(0, match.index).trim(),
      kcal: match[1].trim()
    };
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

  function updateBalanceDisplay(val) {
    const num = Number(val ?? 0);
    currentUser.bakiye = num;
    localStorage.setItem('kyk_user', JSON.stringify(currentUser));
    studentBalanceEl.textContent = `Bakiye: ${formatMoney(num)} TL`;
  }

  function updatePresenceDisplay(yurttaMi) {
    const inDorm = yurttaMi !== false;
    currentUser.yurtta_mi = inDorm;
    localStorage.setItem('kyk_user', JSON.stringify(currentUser));
    studentPresenceBadge.textContent = inDorm ? 'Yurtta' : 'Dışarıda';
    studentPresenceBadge.classList.toggle('in-dorm', inDorm);
    studentPresenceBadge.classList.toggle('outside', !inDorm);
  }

  studentNameEl.textContent = currentUser.ad_soyad || 'Öğrenci';
  studentRoomEl.textContent = currentUser.oda_no ? `Oda ${currentUser.oda_no}` : 'Oda -';
  updateBalanceDisplay(currentUser.bakiye ?? 0);
  updatePresenceDisplay(currentUser.yurtta_mi !== false);
  talepOda.value = currentUser.oda_no || '';

  logoutBtn.addEventListener('click', () => {
    localStorage.removeItem('kyk_user');
    window.location.href = 'index.html';
  });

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

      if (target === 'kantin') {
        loadKantin();
        loadSiparisGecmisi();
      }
      if (target === 'yemekhane') loadYemekhane();
      if (target === 'camasir') loadCamasir();
      if (target === 'sosyal') Promise.all([loadSosyalAlanlar(), loadOgrenciRandevular()]);
      if (target === 'asansor') loadAsansorler();
      if (target === 'izin') loadOgrenciIzinler();
      if (target === 'sikayet') Promise.all([loadSikayetHedefler(), loadSikayetler()]);
      if (target === 'teknik') loadTalepler();
    });
  });

  /* Kantin */
  async function loadKantin() {
    try {
      const res = await fetch('/api/kantin');
      if (!res.ok) throw new Error();
      kantinItems = await res.json();
      renderKantin();
    } catch (err) {
      kantinGrid.innerHTML = '<div class="empty-state">Kantin ürünleri yüklenirken hata oluştu.</div>';
    }
  }

  function renderKantin() {
    const term = kantinSearchInput.value.trim().toLocaleLowerCase('tr-TR');
    const filtered = term
      ? kantinItems.filter((item) => (item.isim || '').toLocaleLowerCase('tr-TR').includes(term))
      : kantinItems;

    kantinCountEl.textContent = `${filtered.length} ürün`;

    if (filtered.length === 0) {
      kantinGrid.innerHTML = '<div class="empty-state">Aramanıza uygun kantin ürünü bulunamadı.</div>';
      return;
    }

    kantinGrid.innerHTML = filtered.map((item) => {
      const fiyat = formatMoney(item.fiyat);
      const stok = Number(item.stok || 0);
      const stokClass = stok > 0 ? 'stock-badge' : 'stock-badge out';
      const stokText = stok > 0 ? `Stok: ${stok}` : 'Tükendi';
      const imgUrl = escapeHtml(resolveImgUrl(item.gorsel_url));
      const disabledAttr = stok <= 0 ? 'disabled' : '';
      const btnText = stok > 0 ? 'Satın Al' : 'Tükendi';

      return `
        <article class="product-card">
          <img class="product-img" src="${imgUrl}" alt="${escapeHtml(item.isim)}" loading="lazy" onerror="this.onerror=null;this.src='https://placehold.co/150x150?text=Urun'">
          <div class="product-body">
            <h3 class="product-name">${escapeHtml(item.isim)}</h3>
            <div class="product-meta">
              <span class="product-price">${fiyat} TL</span>
              <span class="${stokClass}">${stokText}</span>
            </div>
            <button type="button" class="btn btn-primary btn-block buy-btn" data-id="${item.id}" ${disabledAttr}>
              ${btnText}
            </button>
          </div>
        </article>
      `;
    }).join('');

    kantinGrid.querySelectorAll('.buy-btn').forEach((btn) => {
      btn.addEventListener('click', () => handleBuyProduct(Number(btn.dataset.id), btn));
    });
  }

  async function handleBuyProduct(urunId, btn) {
    const originalText = btn.textContent;
    btn.disabled = true;
    btn.textContent = 'İşleniyor...';

    try {
      const res = await fetch('/api/kantin/satin-al', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ogrenciId: currentUser.id,
          urunId: urunId
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Satın alma işlemi başarısız.', 'error');
        btn.disabled = false;
        btn.textContent = originalText;
        return;
      }

      updateBalanceDisplay(data.yeni_bakiye);
      const targetItem = kantinItems.find((i) => i.id === urunId);
      if (targetItem) {
        targetItem.stok = Number(data.yeni_stok);
      }
      renderKantin();
      showToast(`${data.urun_adi} satın alındı! Kalan bakiye: ${formatMoney(data.yeni_bakiye)} TL`);
      await loadSiparisGecmisi();
    } catch (err) {
      showToast('Bağlantı hatası nedeniyle satın alma tamamlanamadı.', 'error');
      btn.disabled = false;
      btn.textContent = originalText;
    }
  }

  async function loadSiparisGecmisi() {
    try {
      const res = await fetch(`/api/siparisler?ogrenciId=${encodeURIComponent(currentUser.id)}`);
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        siparisGecmisiList.innerHTML = '<div class="empty-state">Henüz kantin alışverişiniz bulunmuyor.</div>';
        return;
      }
      siparisGecmisiList.innerHTML = list.map((s) => `
        <div class="purchase-item">
          <div class="purchase-item-top">
            <span>${escapeHtml(s.urun_adi)}</span>
            <span class="purchase-price">${formatMoney(s.fiyat)} TL</span>
          </div>
          <div class="purchase-date">#${s.id} • ${escapeHtml(formatDate(s.tarih))}</div>
        </div>
      `).join('');
    } catch (e) {
      siparisGecmisiList.innerHTML = '<div class="empty-state">Satın alma geçmişi yüklenemedi.</div>';
    }
  }

  kantinSearchInput.addEventListener('input', renderKantin);
  siparisRefreshBtn.addEventListener('click', loadSiparisGecmisi);

  /* Yemekhane (Parmak İzi Sistemi) */
  async function loadYemekhane() {
    try {
      const res = await fetch('/api/yemekhane/takvim');
      if (!res.ok) throw new Error();
      const days = await res.json();
      renderYemekhane(days);
    } catch (e) {
      todayMenuCards.innerHTML = '<div class="empty-state">Yemekhane takvimi yüklenemedi.</div>';
      yemekTakvimiTbody.innerHTML = '<tr><td colspan="3" style="text-align:center;color:#991B1B;">Menü listesi alınamadı.</td></tr>';
    }
  }

  function renderYemekhane(days) {
    if (!days || days.length === 0) {
      todayMenuCards.innerHTML = '<div class="empty-state">Kayıtlı yemek menüsü bulunamadı.</div>';
      yemekTakvimiTbody.innerHTML = '';
      return;
    }

    const todayItem = days.find((d) => d.tarih === TODAY_DATE) || days[0];
    const kahvaltiParts = splitCalorie(todayItem.kahvalti);
    const aksamParts = splitCalorie(todayItem.aksam_yemegi);

    todayMenuCards.innerHTML = `
      <article class="meal-card">
        <div class="meal-card-head">
          <span class="meal-title">Kahvaltı</span>
          ${kahvaltiParts.kcal ? `<span class="kcal-badge">${escapeHtml(kahvaltiParts.kcal)}</span>` : ''}
        </div>
        <p class="meal-items">${escapeHtml(kahvaltiParts.body)}</p>
      </article>
      <article class="meal-card dinner">
        <div class="meal-card-head">
          <span class="meal-title">Akşam Yemeği</span>
          ${aksamParts.kcal ? `<span class="kcal-badge">${escapeHtml(aksamParts.kcal)}</span>` : ''}
        </div>
        <p class="meal-items">${escapeHtml(aksamParts.body)}</p>
      </article>
    `;

    menuIcerigiEl.textContent = `Kahvaltı: ${kahvaltiParts.body} | Akşam: ${aksamParts.body}`;
    menuTarihEl.textContent = formatYemekDate(todayItem.tarih);

    yemekTakvimiTbody.innerHTML = days.map((d) => {
      const isToday = d.tarih === TODAY_DATE;
      return `
        <tr class="${isToday ? 'today-row' : ''}">
          <td style="white-space:nowrap;">
            ${escapeHtml(formatYemekDate(d.tarih))}
            ${isToday ? '<span class="today-pill">BUGÜN</span>' : ''}
          </td>
          <td>${escapeHtml(d.kahvalti)}</td>
          <td>${escapeHtml(d.aksam_yemegi)}</td>
        </tr>
      `;
    }).join('');
  }

  yemekhaneRefreshBtn.addEventListener('click', loadYemekhane);

  /* Çamaşırhane & Kurutma */
  laundrySubTabs.forEach((btn) => {
    btn.addEventListener('click', () => {
      activeLaundryType = btn.dataset.type || 'YIKAMA';
      laundrySubTabs.forEach((t) => {
        const active = t === btn;
        t.classList.toggle('active', active);
        t.setAttribute('aria-selected', String(active));
      });
      camasirHeading.textContent = activeLaundryType === 'KURUTMA'
        ? 'Kurutma Makineleri (K-1 - K-10)'
        : 'Çamaşır Makineleri (M-1 - M-25)';
      renderCamasir();
    });
  });

  async function loadCamasir() {
    try {
      const res = await fetch('/api/camasir');
      if (!res.ok) throw new Error();
      laundryItems = await res.json();
      reloadScheduled = false;
      renderCamasir();
    } catch (err) {
      camasirGrid.innerHTML = '<div class="empty-state">Makineler yüklenirken hata oluştu.</div>';
    }
  }

  function formatRemaining(bitisIso, fallbackMinutes) {
    if (bitisIso) {
      const diffMs = new Date(bitisIso).getTime() - Date.now();
      if (diffMs <= 0) return 'Süre doldu';
      const totalSec = Math.ceil(diffMs / 1000);
      const mins = Math.floor(totalSec / 60);
      const secs = totalSec % 60;
      return `${mins} dk ${String(secs).padStart(2, '0')} sn`;
    }
    return fallbackMinutes > 0 ? `${fallbackMinutes} dk kaldı` : 'Çalışıyor';
  }

  function renderCamasir() {
    const filtered = laundryItems.filter(
      (m) => (m.makine_tipi || 'YIKAMA').toUpperCase() === activeLaundryType
    );
    const bosCount = filtered.filter((m) => (m.durum || '').toUpperCase() === 'BOS').length;
    const doluCount = filtered.length - bosCount;
    camasirBosCountEl.textContent = `Boş: ${bosCount}`;
    camasirDoluCountEl.textContent = `Dolu: ${doluCount}`;

    if (filtered.length === 0) {
      camasirGrid.innerHTML = '<div class="empty-state">Bu kategoride makine bulunamadı.</div>';
      return;
    }

    camasirGrid.innerHTML = filtered.map((m) => {
      const isDolu = (m.durum || '').toUpperCase() === 'DOLU';
      if (isDolu) {
        const kalanText = formatRemaining(m.bitis_zamani, m.kalan_dakika);
        return `
          <div class="machine-card dolu" data-id="${m.id}">
            <div class="machine-top">
              <span class="machine-no">${escapeHtml(m.makine_no)}</span>
              <span class="machine-status">DOLU</span>
            </div>
            <div class="machine-info">
              <div><strong>${escapeHtml(m.kullanan_ad || 'Öğrenci')}</strong></div>
              <div>Oda: ${escapeHtml(m.oda_no || '-')}</div>
            </div>
            <div class="machine-timer" data-bitis="${escapeHtml(m.bitis_zamani || '')}">
              Kalan: ${escapeHtml(kalanText)}
            </div>
          </div>
        `;
      }

      return `
        <button type="button" class="machine-card bos" data-id="${m.id}">
          <div class="machine-top">
            <span class="machine-no">${escapeHtml(m.makine_no)}</span>
            <span class="machine-status">BOŞ</span>
          </div>
          <div class="machine-info">Kullanıma hazır</div>
          <div class="machine-cta">Başlatmak için tıkla &rarr;</div>
        </button>
      `;
    }).join('');

    camasirGrid.querySelectorAll('.machine-card.bos').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = Number(btn.dataset.id);
        const machine = laundryItems.find((m) => m.id === id);
        if (machine) openLaundryModal(machine);
      });
    });

    startCountdownLoop();
  }

  function startCountdownLoop() {
    if (countdownInterval) {
      clearInterval(countdownInterval);
    }
    countdownInterval = setInterval(() => {
      const timerEls = camasirGrid.querySelectorAll('.machine-timer[data-bitis]');
      let anyExpired = false;
      timerEls.forEach((el) => {
        const bitis = el.dataset.bitis;
        if (!bitis) return;
        const diffMs = new Date(bitis).getTime() - Date.now();
        if (diffMs <= 0) {
          el.textContent = 'Süre doldu';
          anyExpired = true;
        } else {
          el.textContent = `Kalan: ${formatRemaining(bitis, 0)}`;
        }
      });
      if (anyExpired && !reloadScheduled) {
        reloadScheduled = true;
        setTimeout(loadCamasir, 1500);
      }
    }, 1000);
  }

  function openLaundryModal(machine) {
    selectedMachine = machine;
    const tipLabel = (machine.makine_tipi || 'YIKAMA') === 'KURUTMA' ? 'Kurutma' : 'Çamaşır';
    modalTitle.textContent = `${machine.makine_no} (${tipLabel}) Başlat`;
    modalAdInput.value = currentUser.ad_soyad || '';
    modalOdaInput.value = currentUser.oda_no || '';
    modalSureSelect.value = '45';
    camasirModal.classList.remove('hidden');
    modalAdInput.focus();
  }

  function closeLaundryModal() {
    selectedMachine = null;
    camasirModal.classList.add('hidden');
  }

  modalCloseBtn.addEventListener('click', closeLaundryModal);
  modalCancelBtn.addEventListener('click', closeLaundryModal);
  camasirModal.addEventListener('click', (e) => {
    if (e.target === camasirModal) closeLaundryModal();
  });

  camasirForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!selectedMachine) return;

    const kullananAd = modalAdInput.value.trim();
    const odaNo = modalOdaInput.value.trim();
    const sureDakika = Number(modalSureSelect.value || 45);

    if (!kullananAd || !odaNo) {
      showToast('Ad Soyad ve Oda No zorunludur.', 'error');
      return;
    }

    modalSubmitBtn.disabled = true;
    modalSubmitBtn.textContent = 'Başlatılıyor...';

    try {
      const res = await fetch('/api/camasir/baslat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          makine_id: selectedMachine.id,
          makine_no: selectedMachine.makine_no,
          kullanan_ad: kullananAd,
          oda_no: odaNo,
          sure_dakika: sureDakika
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Makine başlatılamadı.', 'error');
        return;
      }
      showToast(`${data.makine_no} makinesi ${sureDakika} dakika başlatıldı.`);
      closeLaundryModal();
      await loadCamasir();
    } catch (err) {
      showToast('Bağlantı hatası nedeniyle makine başlatılamadı.', 'error');
    } finally {
      modalSubmitBtn.disabled = false;
      modalSubmitBtn.textContent = 'Başlat';
    }
  });

  camasirRefreshBtn.addEventListener('click', loadCamasir);

  /* Asansör Durumu */
  async function loadAsansorler() {
    try {
      const res = await fetch('/api/asansorler');
      if (!res.ok) throw new Error();
      const list = await res.json();
      renderAsansorler(list);
    } catch (e) {
      asansorGrid.innerHTML = '<div class="empty-state">Asansör durumu yüklenemedi.</div>';
    }
  }

  function renderAsansorler(list) {
    if (!list || list.length === 0) {
      asansorGrid.innerHTML = '<div class="empty-state">Kayıtlı asansör bulunmuyor.</div>';
      return;
    }
    asansorGrid.innerHTML = list.map((a) => {
      const working = (a.durum || '').toUpperCase() === 'CALISIYOR';
      const cardClass = working ? 'working' : 'broken';
      const statusText = working ? 'Çalışıyor' : 'Bozuk';
      const noteText = a.aciklama || (working ? 'Sorunsuz çalışıyor' : 'Arıza bildirildi');

      return `
        <article class="elevator-card ${cardClass}">
          <div class="elevator-head">
            <div>
              <div class="elevator-title">${escapeHtml(a.asansor_adi)}</div>
              <div class="elevator-block">${escapeHtml(a.blok)}</div>
            </div>
            <span class="elevator-status-pill">${statusText}</span>
          </div>
          <p class="elevator-note">${escapeHtml(noteText)}</p>
        </article>
      `;
    }).join('');
  }

  asansorRefreshBtn.addEventListener('click', loadAsansorler);

  /* Teknik Destek */
  async function loadTalepler() {
    try {
      const res = await fetch(`/api/talepler?ogrenci_id=${encodeURIComponent(currentUser.id)}`);
      if (!res.ok) throw new Error();
      const items = await res.json();
      renderTalepler(items);
    } catch (err) {
      taleplerList.innerHTML = '<div class="empty-state">Teknik talepler yüklenemedi.</div>';
    }
  }

  function renderTalepler(items) {
    if (!items || items.length === 0) {
      taleplerList.innerHTML = '<div class="empty-state">Henüz oluşturduğunuz bir teknik talep yok.</div>';
      return;
    }

    taleplerList.innerHTML = items.map((t) => {
      const durumUpper = (t.durum || 'BEKLIYOR').toUpperCase();
      const badgeClass = durumUpper === 'COZULDU' ? 'cozuldu' : 'bekliyor';
      const badgeText = durumUpper === 'COZULDU' ? 'Çözüldü' : 'Bekliyor';

      return `
        <article class="request-item">
          <div class="request-head">
            <span class="request-cat">${escapeHtml(t.kategori)} • Oda ${escapeHtml(t.oda_no)}</span>
            <span class="status-badge ${badgeClass}">${badgeText}</span>
          </div>
          <p class="request-desc">${escapeHtml(t.aciklama)}</p>
          <div class="request-foot">
            <span>Talep #${t.id}</span>
            <span>${escapeHtml(formatDate(t.tarih))}</span>
          </div>
        </article>
      `;
    }).join('');
  }

  talepForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const kategori = talepKategori.value;
    const odaNo = talepOda.value.trim();
    const aciklama = talepAciklama.value.trim();

    if (!odaNo || !aciklama) {
      showToast('Oda no ve açıklama alanları zorunludur.', 'error');
      return;
    }

    talepSubmitBtn.disabled = true;
    talepSubmitBtn.textContent = 'Gönderiliyor...';

    try {
      const res = await fetch('/api/talepler', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ogrenci_id: currentUser.id,
          oda_no: odaNo,
          kategori: kategori,
          aciklama: aciklama
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Talep gönderilemedi.', 'error');
        return;
      }
      talepAciklama.value = '';
      showToast('Teknik destek talebiniz başarıyla oluşturuldu.');
      await loadTalepler();
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      talepSubmitBtn.disabled = false;
      talepSubmitBtn.textContent = 'Gönder';
    }
  });

  /* Bankadan Bakiye Yükleme (2 Adımlı Test Modu) */
  function setBankStep(step) {
    const isStep2 = step === 2;
    bankStep1.classList.toggle('hidden', isStep2);
    bankStep2.classList.toggle('hidden', !isStep2);
    bankPill1.classList.toggle('active', !isStep2);
    bankPill2.classList.toggle('active', isStep2);
  }

  function openBankModal() {
    bankHolderInput.value = (currentUser.ad_soyad || 'BARIŞ MANÇO').toLocaleUpperCase('tr-TR');
    bankCardNoInput.value = '4543 6000 1234 5678';
    bankExpiryInput.value = '12/28';
    bankCvvInput.value = '345';
    bankAmountInput.value = '100';
    bankSmsInput.value = '482916';
    setBankStep(1);
    bankModal.classList.remove('hidden');
    bankAmountInput.focus();
  }

  function closeBankModal() {
    bankModal.classList.add('hidden');
  }

  openBankModalBtn.addEventListener('click', openBankModal);
  bankModalCloseBtn.addEventListener('click', closeBankModal);
  bankCancelBtn.addEventListener('click', closeBankModal);
  bankModal.addEventListener('click', (e) => {
    if (e.target === bankModal) closeBankModal();
  });

  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      if (!camasirModal.classList.contains('hidden')) closeLaundryModal();
      if (!bankModal.classList.contains('hidden')) closeBankModal();
      if (!randevuModal.classList.contains('hidden')) closeRandevuModal();
    }
  });

  bankQuickBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      bankAmountInput.value = btn.dataset.amount || '100';
    });
  });

  bankNextBtn.addEventListener('click', () => {
    const tutar = Number(bankAmountInput.value);
    if (!bankHolderInput.value.trim() || !bankCardNoInput.value.trim() || !bankExpiryInput.value.trim() || !bankCvvInput.value.trim()) {
      showToast('Lütfen kart bilgilerini doldurun.', 'error');
      return;
    }
    if (Number.isNaN(tutar) || tutar <= 0) {
      showToast('Lütfen geçerli bir yükleme tutarı girin.', 'error');
      return;
    }
    const cardStr = bankCardNoInput.value.trim();
    const last4 = cardStr.slice(-4);
    bank3dSummary.textContent = `**** ${last4} kartınızdan ${formatMoney(tutar)} TL yükleme işlemi onayınızı bekliyor.`;
    setBankStep(2);
    bankSmsInput.focus();
  });

  bankBackBtn.addEventListener('click', () => setBankStep(1));

  bankStep2.addEventListener('submit', async (e) => {
    e.preventDefault();
    const tutar = Number(bankAmountInput.value);
    const smsCode = bankSmsInput.value.trim();
    if (!smsCode || smsCode.length < 4) {
      showToast('Lütfen 6 haneli doğrulama kodunu girin.', 'error');
      return;
    }

    bankConfirmBtn.disabled = true;
    bankConfirmBtn.textContent = 'Yükleniyor...';

    try {
      const res = await fetch('/api/bakiye/banka-yukle', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ogrenciId: currentUser.id,
          tutar: tutar
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Bakiye yüklenemedi.', 'error');
        return;
      }
      updateBalanceDisplay(data.yeni_bakiye);
      closeBankModal();
      showToast(`Bankadan ${formatMoney(tutar)} TL yüklendi! Güncel bakiye: ${formatMoney(data.yeni_bakiye)} TL`);
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      bankConfirmBtn.disabled = false;
      bankConfirmBtn.textContent = 'Onayla ve Yükle';
    }
  });

  async function syncStudentBalance() {
    try {
      const res = await fetch('/api/ogrenciler');
      if (!res.ok) return;
      const list = await res.json();
      const me = list.find((o) => o.id === currentUser.id);
      if (me) {
        updateBalanceDisplay(me.bakiye);
        updatePresenceDisplay(me.yurtta_mi);
      }
    } catch (e) {
      // ignore silent sync error
    }
  }

  /* Yurt Duyuruları Bandı */
  async function loadDuyuruBandi() {
    try {
      const res = await fetch('/api/duyurular');
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        duyuruList.innerHTML = '<div class="announcement-item"><div class="announcement-item-body">Şu an aktif yurt duyurusu bulunmuyor.</div></div>';
        return;
      }
      duyuruList.innerHTML = list.map((d) => `
        <div class="announcement-item">
          <div class="announcement-item-title">${escapeHtml(d.baslik)}</div>
          <div class="announcement-item-body">${escapeHtml(d.icerik)}</div>
          <div class="announcement-item-date">${escapeHtml(formatDate(d.tarih))}</div>
        </div>
      `).join('');
    } catch (e) {
      duyuruList.innerHTML = '<div class="announcement-item"><div class="announcement-item-body">Duyurular yüklenemedi.</div></div>';
    }
  }

  duyuruBandiRefresh.addEventListener('click', loadDuyuruBandi);

  /* Parmak İzi Turnike Giriş / Çıkış */
  fingerprintToggleBtn.addEventListener('click', async () => {
    const nextTip = currentUser.yurtta_mi === false ? 'GIRIS' : 'CIKIS';
    fingerprintToggleBtn.disabled = true;
    const oldText = fingerprintToggleBtn.textContent;
    fingerprintToggleBtn.textContent = 'Okutuluyor...';

    try {
      const res = await fetch('/api/yoklama/turnike', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ogrenciId: currentUser.id, islemTipi: nextTip })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Turnike işlemi başarısız.', 'error');
        return;
      }
      updatePresenceDisplay(data.yurtta_mi);
      const msg = nextTip === 'GIRIS'
        ? (data.gec_giris ? 'Yurda giriş yapıldı (23:00 sonrası GEÇ GİRİŞ kaydedildi).' : 'Parmak izi doğrulandı: Yurda giriş yapıldı.')
        : 'Parmak izi doğrulandı: Yurttan çıkış yapıldı.';
      showToast(msg, data.gec_giris ? 'error' : 'success');
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      fingerprintToggleBtn.disabled = false;
      fingerprintToggleBtn.textContent = oldText;
    }
  });

  /* İzin Talebi (Evci) */
  async function loadOgrenciIzinler() {
    try {
      const res = await fetch(`/api/izinler?ogrenciId=${encodeURIComponent(currentUser.id)}`);
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        ogrenciIzinList.innerHTML = '<div class="empty-state">Henüz oluşturduğunuz bir evci/izin talebi yok.</div>';
        return;
      }
      ogrenciIzinList.innerHTML = list.map((iz) => {
        const d = (iz.durum || 'BEKLIYOR').toUpperCase();
        let badgeClass = 'bekliyor';
        let badgeText = 'Bekliyor';
        if (d === 'ONAYLANDI') {
          badgeClass = 'onaylandi';
          badgeText = 'Onaylandı';
        } else if (d === 'REDDEDILDI') {
          badgeClass = 'reddedildi';
          badgeText = 'Reddedildi';
        }
        return `
          <article class="request-item">
            <div class="request-head">
              <span class="request-cat">${escapeHtml(iz.gidecegi_yer)}</span>
              <span class="izin-status-badge ${badgeClass}">${badgeText}</span>
            </div>
            <p class="request-desc">${escapeHtml(formatYemekDate(iz.baslangic_tarihi))} &rarr; ${escapeHtml(formatYemekDate(iz.bitis_tarihi))}</p>
            <div class="request-foot">
              <span>İzin #${iz.id}</span>
              <span>${escapeHtml(formatDate(iz.tarih))}</span>
            </div>
          </article>
        `;
      }).join('');
    } catch (e) {
      ogrenciIzinList.innerHTML = '<div class="empty-state">İzin talepleri yüklenemedi.</div>';
    }
  }

  izinForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const baslangic = izinBaslangicInput.value;
    const bitis = izinBitisInput.value;
    const yer = izinYerInput.value.trim();

    if (!baslangic || !bitis || !yer) {
      showToast('Tüm izin alanları zorunludur.', 'error');
      return;
    }

    izinSubmitBtn.disabled = true;
    izinSubmitBtn.textContent = 'Gönderiliyor...';

    try {
      const res = await fetch('/api/izinler', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ogrenciId: currentUser.id,
          baslangicTarihi: baslangic,
          bitisTarihi: bitis,
          gidecegiYer: yer
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'İzin talebi gönderilemedi.', 'error');
        return;
      }
      izinYerInput.value = '';
      showToast('Evci / izin talebiniz idareye iletildi.');
      await loadOgrenciIzinler();
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      izinSubmitBtn.disabled = false;
      izinSubmitBtn.textContent = 'İzin Talebi Gönder';
    }
  });

  izinRefreshBtn.addEventListener('click', loadOgrenciIzinler);

  /* Şikayet & İmza */
  async function loadSikayetHedefler() {
    try {
      const res = await fetch('/api/ogrenciler');
      if (!res.ok) throw new Error();
      const list = await res.json();
      const targets = list.filter(
        (o) => o.id !== currentUser.id && (o.durum || 'AKTIF').toUpperCase() === 'AKTIF'
      );
      if (targets.length === 0) {
        sikayetHedefSelect.innerHTML = '<option value="">Seçilecek aktif öğrenci yok</option>';
        return;
      }
      const prev = sikayetHedefSelect.value;
      sikayetHedefSelect.innerHTML = targets.map((o) =>
        `<option value="${o.id}">${escapeHtml(o.ad_soyad)} (Oda ${escapeHtml(o.oda_no || '-')})</option>`
      ).join('');
      if (prev && targets.some((t) => String(t.id) === prev)) {
        sikayetHedefSelect.value = prev;
      }
    } catch (e) {
      sikayetHedefSelect.innerHTML = '<option value="">Öğrenciler yüklenemedi</option>';
    }
  }

  async function loadSikayetler() {
    try {
      const res = await fetch(`/api/sikayetler?ogrenciId=${encodeURIComponent(currentUser.id)}`);
      if (!res.ok) throw new Error();
      const list = await res.json();
      renderSikayetler(list);
    } catch (e) {
      ogrenciSikayetList.innerHTML = '<div class="empty-state">Şikayetler yüklenemedi.</div>';
    }
  }

  function renderSikayetler(list) {
    if (!list || list.length === 0) {
      ogrenciSikayetList.innerHTML = '<div class="empty-state">Henüz açılmış bir şikayet bulunmuyor.</div>';
      return;
    }
    ogrenciSikayetList.innerHTML = list.map((s) => {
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

      const imza = Number(s.imza_sayisi || 0);
      const pct = Math.min(100, Math.round((imza / 3) * 100));
      const isSelfTarget = s.sikayet_edilen_id === currentUser.id;
      const isClosed = d === 'ISLEM_YAPILDI' || d === 'REDDEDILDI';
      let btnHtml = '';
      if (s.imzaladi_mi) {
        btnHtml = '<button type="button" class="btn btn-secondary btn-sm" disabled>İmzalandı</button>';
      } else if (isSelfTarget) {
        btnHtml = '<button type="button" class="btn btn-secondary btn-sm" disabled>Hakkınızda</button>';
      } else if (isClosed) {
        btnHtml = '<button type="button" class="btn btn-secondary btn-sm" disabled>Kapalı</button>';
      } else {
        btnHtml = `<button type="button" class="btn btn-primary btn-sm sign-sikayet-btn" data-id="${s.id}">İmza Ver</button>`;
      }

      return `
        <article class="request-item">
          <div class="request-head">
            <span class="request-cat">${escapeHtml(s.sikayet_edilen_ad)} • Oda ${escapeHtml(s.oda_no || '-')}</span>
            <span class="sikayet-badge ${badgeClass}">${badgeText}</span>
          </div>
          <p class="request-desc">${escapeHtml(s.neden)}</p>
          <div class="signature-progress">
            <div class="signature-progress-head">
              <span>İmza İlerlemesi</span>
              <span>${imza} / 3 İmza</span>
            </div>
            <div class="signature-bar-track">
              <div class="signature-bar-fill ${imza >= 3 ? 'full' : ''}" style="width: ${pct}%;"></div>
            </div>
          </div>
          <div class="request-foot" style="align-items: center;">
            <span>Başlatan: ${escapeHtml(s.baslatan_ad)} • ${escapeHtml(formatDate(s.tarih))}</span>
            ${btnHtml}
          </div>
        </article>
      `;
    }).join('');

    ogrenciSikayetList.querySelectorAll('.sign-sikayet-btn').forEach((btn) => {
      btn.addEventListener('click', () => handleSignSikayet(Number(btn.dataset.id), btn));
    });
  }

  async function handleSignSikayet(sikayetId, btn) {
    btn.disabled = true;
    btn.textContent = 'İmzalanıyor...';
    try {
      const res = await fetch(`/api/sikayetler/${sikayetId}/imzala`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ogrenciId: currentUser.id })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'İmza verilemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'İmza Ver';
        return;
      }
      const msg = data.durum === 'IDAREYE_ILETILDI'
        ? '3. imza tamamlandı! Şikayet idareye iletildi.'
        : `İmzanız kaydedildi (${data.imza_sayisi} / 3 İmza).`;
      showToast(msg);
      await loadSikayetler();
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'İmza Ver';
    }
  }

  sikayetForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const hedefId = Number(sikayetHedefSelect.value);
    const neden = sikayetNedenInput.value.trim();
    if (!hedefId || !neden) {
      showToast('Lütfen öğrenci ve şikayet nedenini girin.', 'error');
      return;
    }

    sikayetSubmitBtn.disabled = true;
    sikayetSubmitBtn.textContent = 'Gönderiliyor...';

    try {
      const res = await fetch('/api/sikayetler', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          baslatanId: currentUser.id,
          sikayetEdilenId: hedefId,
          neden: neden
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Şikayet başlatılamadı.', 'error');
        return;
      }
      sikayetNedenInput.value = '';
      showToast('Şikayet başlatıldı ve 1. imzanız atıldı (1 / 3 İmza).');
      await loadSikayetler();
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      sikayetSubmitBtn.disabled = false;
      sikayetSubmitBtn.textContent = 'Şikayet Başlat (1. İmzayı At)';
    }
  });

  sikayetRefreshBtn.addEventListener('click', loadSikayetler);

  /* Sosyal Alanlar & Randevu Sistemi */
  function getSosyalAlanIcon(alanAdi) {
    const lower = (alanAdi || '').toLocaleLowerCase('tr-TR');
    if (lower.includes('spor')) return '🏋️';
    if (lower.includes('tenis')) return '🏓';
    if (lower.includes('spa') || lower.includes('masaj')) return '💆';
    if (lower.includes('parti')) return '🎉';
    if (lower.includes('etüt')) return '📚';
    return '🏛️';
  }

  function isSpaAlan(alanAdi) {
    return (alanAdi || '').toLocaleLowerCase('tr-TR').includes('spa');
  }

  async function loadSosyalAlanlar() {
    try {
      const res = await fetch('/api/sosyal-alanlar');
      if (!res.ok) throw new Error();
      sosyalAlanItems = await res.json();
      renderSosyalAlanlar();
    } catch (e) {
      sosyalAlanlarGrid.innerHTML = '<div class="empty-state">Sosyal alanlar yüklenemedi.</div>';
    }
  }

  function renderSosyalAlanlar() {
    if (!sosyalAlanItems || sosyalAlanItems.length === 0) {
      sosyalAlanlarGrid.innerHTML = '<div class="empty-state">Kayıtlı sosyal alan bulunmuyor.</div>';
      return;
    }

    sosyalAlanlarGrid.innerHTML = sosyalAlanItems.map((alan) => {
      const isOpen = (alan.durum || 'ACIK').toUpperCase() === 'ACIK';
      const cardClass = isOpen ? 'open' : 'maintenance';
      const badgeClass = isOpen ? 'acik' : 'bakimda';
      const badgeText = isOpen ? 'Açık' : 'Bakımda';
      const icon = getSosyalAlanIcon(alan.alan_adi);
      const spaBadge = isSpaAlan(alan.alan_adi)
        ? '<span class="service-detail-badge">Masaj Çeşidi Seçmeli</span>'
        : '';

      return `
        <article class="social-area-card ${cardClass}">
          <div>
            <div class="social-area-top">
              <div class="social-area-title-wrap">
                <span class="social-area-icon" aria-hidden="true">${icon}</span>
                <div>
                  <div class="social-area-title">${escapeHtml(alan.alan_adi)}</div>
                  ${spaBadge}
                </div>
              </div>
              <span class="area-status-badge ${badgeClass}">${badgeText}</span>
            </div>
            <p class="social-area-desc" style="margin-top: 10px;">${escapeHtml(alan.aciklama || '')}</p>
          </div>
          <div class="social-area-foot">
            <span class="capacity-pill">Kapasite: ${alan.kapasite} kişi</span>
            <button
              type="button"
              class="btn btn-primary btn-sm book-sosyal-btn"
              data-id="${alan.id}"
              ${isOpen ? '' : 'disabled'}
            >
              ${isOpen ? 'Randevu Al' : 'Bakımda'}
            </button>
          </div>
        </article>
      `;
    }).join('');

    sosyalAlanlarGrid.querySelectorAll('.book-sosyal-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        const area = sosyalAlanItems.find((a) => a.id === Number(btn.dataset.id));
        if (area) openRandevuModal(area);
      });
    });
  }

  function openRandevuModal(alan) {
    selectedSosyalAlan = alan;
    const isSpa = isSpaAlan(alan.alan_adi);
    randevuModalTitle.textContent = `${alan.alan_adi} — Randevu Al`;
    randevuAreaInfo.textContent = `Kapasite: ${alan.kapasite} kişi • ${alan.aciklama || ''}`;
    randevuTarihInput.value = TODAY_DATE;
    randevuSaatSelect.value = '18:00-19:00';
    randevuMasajGroup.classList.toggle('hidden', !isSpa);
    if (isSpa) {
      randevuMasajSelect.selectedIndex = 0;
    }
    randevuModal.classList.remove('hidden');
  }

  function closeRandevuModal() {
    selectedSosyalAlan = null;
    randevuModal.classList.add('hidden');
  }

  randevuModalClose.addEventListener('click', closeRandevuModal);
  randevuCancelBtn.addEventListener('click', closeRandevuModal);
  randevuModal.addEventListener('click', (e) => {
    if (e.target === randevuModal) closeRandevuModal();
  });

  randevuForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!selectedSosyalAlan) return;
    const tarih = randevuTarihInput.value;
    const saatDilimi = randevuSaatSelect.value;
    const isSpa = isSpaAlan(selectedSosyalAlan.alan_adi);
    const hizmetDetayi = isSpa ? randevuMasajSelect.value : null;

    if (!tarih || !saatDilimi) {
      showToast('Lütfen tarih ve saat dilimi seçin.', 'error');
      return;
    }

    randevuSubmitBtn.disabled = true;
    randevuSubmitBtn.textContent = 'Kaydediliyor...';

    try {
      const res = await fetch('/api/randevular', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ogrenciId: currentUser.id,
          alanId: selectedSosyalAlan.id,
          tarih: tarih,
          saatDilimi: saatDilimi,
          hizmetDetayi: hizmetDetayi
        })
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Randevu oluşturulamadı.', 'error');
        return;
      }
      const extra = data.hizmet_detayi ? ` (${data.hizmet_detayi})` : '';
      showToast(`${data.alan_adi} randevunuz oluşturuldu: ${data.tarih} ${data.saat_dilimi}${extra}`);
      closeRandevuModal();
      await loadOgrenciRandevular();
    } catch (err) {
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      randevuSubmitBtn.disabled = false;
      randevuSubmitBtn.textContent = 'Randevuyu Onayla';
    }
  });

  async function loadOgrenciRandevular() {
    try {
      const res = await fetch(`/api/randevular?ogrenciId=${encodeURIComponent(currentUser.id)}`);
      if (!res.ok) throw new Error();
      const list = await res.json();
      if (!list || list.length === 0) {
        ogrenciRandevularList.innerHTML = '<div class="empty-state">Henüz aktif sosyal alan randevunuz bulunmuyor.</div>';
        return;
      }

      ogrenciRandevularList.innerHTML = list.map((r) => {
        const icon = getSosyalAlanIcon(r.alan_adi);
        const detailBadge = r.hizmet_detayi
          ? `<span class="service-detail-badge">${escapeHtml(r.hizmet_detayi)}</span>`
          : '';
        return `
          <article class="request-item">
            <div class="request-head">
              <span class="request-cat">${icon} ${escapeHtml(r.alan_adi)}</span>
              <span class="area-status-badge acik">Aktif</span>
            </div>
            <div class="reservation-meta-row">
              <span class="capacity-pill">${escapeHtml(formatYemekDate(r.tarih))} • ${escapeHtml(r.saat_dilimi)}</span>
              ${detailBadge}
            </div>
            <div class="request-foot" style="align-items: center;">
              <span>Randevu #${r.id}</span>
              <button type="button" class="btn btn-danger btn-sm cancel-randevu-btn" data-id="${r.id}">
                İptal Et
              </button>
            </div>
          </article>
        `;
      }).join('');

      ogrenciRandevularList.querySelectorAll('.cancel-randevu-btn').forEach((btn) => {
        btn.addEventListener('click', () => handleCancelRandevu(Number(btn.dataset.id), btn));
      });
    } catch (e) {
      ogrenciRandevularList.innerHTML = '<div class="empty-state">Randevular yüklenemedi.</div>';
    }
  }

  async function handleCancelRandevu(randevuId, btn) {
    btn.disabled = true;
    btn.textContent = 'İptal ediliyor...';
    try {
      const res = await fetch(`/api/randevular/${randevuId}`, { method: 'DELETE' });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || 'Randevu iptal edilemedi.', 'error');
        btn.disabled = false;
        btn.textContent = 'İptal Et';
        return;
      }
      showToast(`${data.alan_adi} randevunuz iptal edildi.`);
      await loadOgrenciRandevular();
    } catch (e) {
      showToast('Sunucuya bağlanılamadı.', 'error');
      btn.disabled = false;
      btn.textContent = 'İptal Et';
    }
  }

  sosyalRefreshBtn.addEventListener('click', loadSosyalAlanlar);
  randevuRefreshBtn.addEventListener('click', loadOgrenciRandevular);

  /* Initial Load */
  syncStudentBalance();
  loadDuyuruBandi();
  loadKantin();
  loadSiparisGecmisi();
  loadYemekhane();
  loadSosyalAlanlar();
  loadOgrenciRandevular();
  loadOgrenciIzinler();
  loadSikayetHedefler();
  loadSikayetler();
})();
