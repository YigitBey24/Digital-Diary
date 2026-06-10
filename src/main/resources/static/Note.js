// --- SEKME VE GÖRÜNÜM YÖNETİMİ ---

function getNotes() {
    window.location.href = "notes.html";
}

function addNote() {
    window.location.href = "addnote.html";
}

function cikis() {
    localStorage.removeItem('isLoggedIn');
    localStorage.removeItem('token');
    window.location.href = 'login.html';
}

function switchTab(tab) {
  const isLogin = tab === 'login';
  document.getElementById('tab-login').className = 'tab-btn ' + (isLogin ? 'active' : 'inactive');
  document.getElementById('tab-register').className = 'tab-btn ' + (!isLogin ? 'active' : 'inactive');
  document.getElementById('form-login').style.display = isLogin ? 'block' : 'none';
  document.getElementById('form-register').style.display = !isLogin ? 'block' : 'none';
  setStatus('', '');
}

function togglePass(id, btn) {
  const inp = document.getElementById(id);
  const isPass = inp.type === 'password';
  inp.type = isPass ? 'text' : 'password';
  btn.querySelector('i').className = isPass ? 'ti ti-eye-off' : 'ti ti-eye';
}

function setStatus(msg, type) {
  const el = document.getElementById('status-msg');
  if (el) {
    el.textContent = msg;
    el.className = 'status-msg ' + (type || '');
  }
}

// --- KULLANICI İŞLEMLERİ (AUTH) ---

async function doLogin() {
  const username = document.getElementById('login-username').value.trim();
  const password = document.getElementById('login-password').value;
  if (!username || !password) { setStatus('Tüm alanları doldur', 'error'); return; }
  setStatus('Giriş yapılıyor...', '');
  
  try {
    const res = await fetch('/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    
    const text = await res.text();
    
    if (res.ok && text !== 'Hatalı giriş') {
      localStorage.setItem('isLoggedIn', 'true');
      localStorage.setItem('token', text);
      
      setStatus('Giriş başarılı ✓', 'success');
      setTimeout(() => window.location.href = 'index.html', 1000);
    } else {
      setStatus('Hatalı kullanıcı adı veya şifre', 'error');
    }
  } catch (e) {
    setStatus('Sunucuya ulaşılamıyor', 'error');
  }
}

async function doRegister() {
  const username = document.getElementById('reg-username').value.trim();
  const password = document.getElementById('reg-password').value;
  const confirm = document.getElementById('reg-confirm').value;
  if (!username || !password) { setStatus('Tüm alanları doldur', 'error'); return; }
  if (password !== confirm) { setStatus('Şifreler eşleşmiyor', 'error'); return; }
  setStatus('Hesap oluşturuluyor...', '');
  try {
    const res = await fetch('/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    if (res.ok) {
      setStatus('Hesap oluşturuldu — giriş yapabilirsiniz', 'success');
      setTimeout(() => switchTab('login'), 1500);
    } else {
      const err = await res.json().catch(() => ({}));
      setStatus(err.message || 'Kayıt başarısız', 'error');
    }
  } catch (e) {
    setStatus('Sunucuya ulaşılamıyor', 'error');
  }
}

// --- DOSYA YÜKLEME İŞLEMLERİ ---

function triggerFileSelect() {
    document.getElementById('fileInput').click();
}

function handleFileSelect(event) {
    const selectedFile = event.target.files[0];
    const fileInfo = document.getElementById('fileInfo');
    const uploadBtn = document.getElementById('uploadBtn');

    if (selectedFile) {
        fileInfo.innerText = "Seçilen Dosya: " + selectedFile.name;
        uploadBtn.classList.add('aktif');
    } else {
        fileInfo.innerText = "Henüz bir dosya seçilmedi.";
        uploadBtn.classList.remove('aktif');
    }
}

async function uploadSelectedFile() {
    const fileInput = document.getElementById('fileInput');
    const selectedFile = fileInput.files[0];
    const fileInfo = document.getElementById('fileInfo');
    const uploadBtn = document.getElementById('uploadBtn');

    if (!selectedFile) return;

    const formData = new FormData();
    formData.append('file', selectedFile);

    const token = localStorage.getItem('token');

    try {
        const response = await fetch('/files/upload', {
            method: 'POST',
            headers: {
                'Authorization': 'Bearer ' + token
            },
            body: formData
        });

        if (response.ok) {
            const data = await response.json();
            console.log('Başarılı:', data);
            alert('Dosya başarıyla yüklendi!\nID: ' + data.id + '\nDosya Adı: ' + data.fileName);
            
            fileInput.value = '';
            fileInfo.innerText = "Henüz bir dosya seçilmedi.";
            uploadBtn.classList.remove('aktif');
        } else {
            alert('Yükleme başarısız oldu. Yetki hatası veya sunucu problemi (Kod: ' + response.status + ')');
        }
    } catch (e) {
        console.error('Hata:', e);
        alert('Sunucuya ulaşılamıyor. Dosya yüklenemedi.');
    }
}