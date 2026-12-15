(function () {
  const tabs = document.querySelectorAll('.auth-tab');
  const subtitle = document.getElementById('login-subtitle');
  const form = document.getElementById('login-form');
  const tcInput = document.getElementById('tc-no');
  const sifreInput = document.getElementById('sifre');
  const errorBox = document.getElementById('login-error');
  const submitBtn = document.getElementById('login-submit');
  const toastContainer = document.getElementById('toast-container');
  const demoFillBtns = document.querySelectorAll('.demo-fill-btn');

  let selectedRole = 'OGRENCI';

  function showToast(message, type = 'success') {
    if (!toastContainer) return;
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    const icon = document.createElement('span');
    icon.className = 'toast-icon';
    icon.textContent = type === 'error' ? '!' : '✓';

    const msg = document.createElement('span');
    msg.className = 'toast-msg';
    msg.textContent = message;

    toast.append(icon, msg);
    toastContainer.appendChild(toast);

    setTimeout(() => {
      toast.classList.add('toast-hide');
      setTimeout(() => toast.remove(), 220);
    }, 2500);
  }

  tabs.forEach((tab) => {
    tab.addEventListener('click', () => {
      tabs.forEach((t) => {
        t.classList.remove('active');
        t.setAttribute('aria-selected', 'false');
      });
      tab.classList.add('active');
      tab.setAttribute('aria-selected', 'true');
      selectedRole = tab.dataset.role || 'OGRENCI';
      subtitle.textContent = selectedRole === 'IDARE'
        ? 'Yurt idare yönetim paneline erişmek için giriş yapın'
        : 'Öğrenci paneline erişmek için giriş yapın';
      hideError();
    });
  });

  demoFillBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      const targetRole = btn.dataset.role || 'OGRENCI';
      const matchingTab = Array.from(tabs).find((t) => t.dataset.role === targetRole);
      if (matchingTab) {
        matchingTab.click();
      }
      tcInput.value = btn.dataset.tc || '';
      sifreInput.value = btn.dataset.pass || '';
      hideError();
      submitBtn.focus();
      showToast(targetRole === 'IDARE' ? 'İdare demo bilgileri dolduruldu.' : 'Öğrenci demo bilgileri dolduruldu.');
    });
  });

  function showError(message) {
    errorBox.textContent = message;
    errorBox.classList.remove('hidden');
  }

  function hideError() {
    errorBox.textContent = '';
    errorBox.classList.add('hidden');
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    hideError();

    const tcNo = tcInput.value.trim();
    const sifre = sifreInput.value.trim();

    if (!tcNo || !sifre) {
      showError('TC Kimlik No ve şifre alanları zorunludur.');
      return;
    }

    submitBtn.disabled = true;
    submitBtn.textContent = 'Giriş Yapılıyor...';

    try {
      const response = await fetch('/api/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ tc_no: tcNo, sifre: sifre })
      });

      const data = await response.json();
      if (!response.ok) {
        const errMsg = data.error || 'Giriş başarısız. Bilgilerinizi kontrol edin.';
        showError(errMsg);
        showToast(errMsg, 'error');
        return;
      }

      localStorage.setItem('kyk_user', JSON.stringify(data));
      showToast(`Hoş geldiniz, ${data.ad_soyad || ''}! Yönlendiriliyorsunuz...`);
      setTimeout(() => {
        if (data.rol === 'IDARE') {
          window.location.href = 'idare.html';
        } else {
          window.location.href = 'ogrenci.html';
        }
      }, 350);
    } catch (err) {
      showError('Sunucuya bağlanılamadı. Lütfen bağlantınızı kontrol edin.');
      showToast('Sunucuya bağlanılamadı.', 'error');
    } finally {
      submitBtn.disabled = false;
      submitBtn.textContent = 'Giriş Yap';
    }
  });
})();
