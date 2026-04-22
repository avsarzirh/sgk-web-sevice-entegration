document.addEventListener('DOMContentLoaded', () => {
    // === State & Config ===
    const state = {
        activeSection: 'ise-giris',
        config: JSON.parse(localStorage.getItem('sgkConfig')) || {
            kullaniciAdi: '',
            sistemSifre: '',
            isyeriSifre: '',
            isyeriKodu: '',
            isyeriSicil: '',
            apiKey: ''
        }
    };

    // === DOM Elements ===
    const navLinks = document.querySelectorAll('.nav-link');
    const sections = document.querySelectorAll('.section');
    const sectionTitle = document.getElementById('section-title');
    const sectionDesc = document.getElementById('section-desc');

    // Forms
    const formIseGiris = document.getElementById('form-ise-giris');
    const formIstenCikis = document.getElementById('form-isten-cikis');
    const btnSorgula = document.getElementById('btn-sorgula');

    // Config Inputs
    const configInputs = {
        user: document.getElementById('config-user'),
        sysPass: document.getElementById('config-sys-pass'),
        workPass: document.getElementById('config-work-pass'),
        workCode: document.getElementById('config-work-code-short'),
        workSicil: document.getElementById('config-work-sicil'),
        apiKey: document.getElementById('config-api-key')
    };

    // Initialize Config
    configInputs.user.value = state.config.kullaniciAdi;
    configInputs.sysPass.value = state.config.sistemSifre;
    configInputs.workPass.value = state.config.isyeriSifre || '';
    configInputs.workCode.value = state.config.isyeriKodu || '';
    configInputs.workSicil.value = state.config.isyeriSicil || '';
    configInputs.apiKey.value = state.config.apiKey || '';

    // Sicil Counter listener
    const sicilCounter = document.getElementById('sicil-counter');
    configInputs.workSicil.addEventListener('input', () => {
        const len = configInputs.workSicil.value.length;
        sicilCounter.innerText = `${len} / 26`;
        sicilCounter.style.color = len === 26 ? 'var(--success)' : 'var(--text-muted)';
    });
    // Trigger once
    configInputs.workSicil.dispatchEvent(new Event('input'));
 
    // Kısmi çalışma toggle
    const selectKismi = document.getElementById('ise-giris-kismi');
    const groupKismiGun = document.getElementById('group-kismi-gun');
    selectKismi.addEventListener('change', () => {
        groupKismiGun.style.display = selectKismi.value === 'E' ? 'block' : 'none';
    });

    // === Navigation ===
    navLinks.forEach(link => {
        link.addEventListener('click', (e) => {
            const section = link.getAttribute('data-section');
            switchSection(section);
        });
    });

    function switchSection(sectionId) {
        state.activeSection = sectionId;

        // Update Nav
        navLinks.forEach(l => l.classList.remove('active'));
        document.querySelector(`.nav-link[data-section="${sectionId}"]`).classList.add('active');

        // Update Visibility
        sections.forEach(s => s.style.display = 'none');
        document.getElementById(`section-${sectionId}`).style.display = 'block';

        // Update Title/Desc
        const info = {
            'ise-giris': ['İşe Giriş İşlemleri', 'Yeni personel girişi için gerekli bilgileri doldurun.'],
            'isten-cikis': ['İşten Çıkış İşlemleri', 'Personel ayrılışı için gerekli bilgileri doldurun.'],
            'sorgulama': ['SGK Sorgulama Paneli', 'Mevcut kayıtları SGK üzerinden sorgulayın.'],
            'ayarlar': ['SGK Bağlantı Ayarları', 'SGK Web Servis kullanıcı bilgilerini yapılandırın.']
        };
        sectionTitle.innerText = info[sectionId][0];
        sectionDesc.innerText = info[sectionId][1];
    }

    // === Handlers ===

    // Save Config
    document.getElementById('btn-save-config').addEventListener('click', () => {
        state.config = {
            kullaniciAdi: configInputs.user.value,
            sistemSifre: configInputs.sysPass.value,
            isyeriSifre: configInputs.workPass.value,
            isyeriKodu: configInputs.workCode.value,
            isyeriSicil: configInputs.workSicil.value,
            apiKey: configInputs.apiKey.value
        };
        localStorage.setItem('sgkConfig', JSON.stringify(state.config));
        showToast('Ayarlar başarıyla kaydedildi.', 'success');
    });

    // İşe Giriş Kaydet
    formIseGiris.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(formIseGiris);
        const sigortali = Object.fromEntries(formData.entries());
        if (!/^\d{11}$/.test(sigortali.tckimlikNo)) {
            showToast('TC Kimlik No 11 haneli sayı olmalıdır.', 'error');
            return;
        }
        if (!/^\d{2}\.\d{2}\.\d{4}$/.test(sigortali.giristarihi)) {
            showToast('Tarih formatı GG.AA.YYYY olmalıdır.', 'error');
            return;
        }

        const payload = {
            kullaniciBilgileri: state.config,
            sigortaliIseGirisListesi: [{
                ...sigortali,
                sigortaliTuru: parseInt(sigortali.sigortaliTuru),
                mezuniyetyili: sigortali.mezuniyetyili ? parseInt(sigortali.mezuniyetyili) : null,
                kismiSureliCalismaGunSayisi: sigortali.kismiSureliCalismaGunSayisi ? parseInt(sigortali.kismiSureliCalismaGunSayisi) : null
            }],
            ayniIsverenFarkliIsyeriNakil: 'H'
        };

        try {
            const res = await callApi('/api/sgk/ise-giris', payload);
            displayResult('ise-giris', res);
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // İşten Çıkış Kaydet
    formIstenCikis.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(formIstenCikis);
        const data = Object.fromEntries(formData.entries());

        if (!/^\d{11}$/.test(data.tckimlikNo)) {
            showToast('TC Kimlik No 11 haneli sayı olmalıdır.', 'error');
            return;
        }
        if (!/^\d{2}\.\d{2}\.\d{4}$/.test(data.istenCikisTarihi)) {
            showToast('Tarih formatı GG.AA.YYYY olmalıdır.', 'error');
            return;
        }

        const payload = {
            kullaniciBilgileri: state.config,
            sigortaliIstenCikisListesi: [{
                tckimlikNo: data.tckimlikNo,
                ad: data.ad,
                soyad: data.soyad,
                istenCikisTarihi: data.istenCikisTarihi,
                istenCikisNedeni: data.istenCikisNedeni,
                bulundugumuzDonem: {
                    belgeturu: data.belgeturu,
                    hakedilenucret: parseFloat(data.hakedilenucret),
                    eksikgunsayisi: data.eksikgunsayisi ? parseInt(data.eksikgunsayisi) : null,
                    eksikgunnedeni: data.eksikgunnedeni,
                    primikramiye: data.primikramiye ? parseFloat(data.primikramiye) : 0.0
                }
            }]
        };

        try {
            const res = await callApi('/api/sgk/isten-cikis', payload);
            displayResult('isten-cikis', res);
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Sorgulama
    btnSorgula.addEventListener('click', async () => {
        const tckn = document.getElementById('query-tckn').value;
        const type = document.getElementById('query-type').value;
        const endpoint = type === 'giris' ? `/api/sgk/ise-giris/sorgula/${tckn}` : `/api/sgk/isten-cikis/sorgula/${tckn}`;

        try {
            const res = await callApi(endpoint, state.config);
            renderQueryTable(res.data, type);
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // === Helpers ===

    async function callApi(endpoint, payload) {
        const res = await fetch(endpoint, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'X-API-KEY': state.config.apiKey || '' 
            },
            body: JSON.stringify(payload)
        });
        
        // Check for PDF content type
        const contentType = res.headers.get('content-type');
        if (contentType && contentType.includes('application/pdf')) {
            return res.blob();
        }

        const json = await res.json();
        if (!res.ok) {
            // SgkApiResponse uses sonucMesaj
            const errorMsg = json.sonucMesaj || json.message || 'Bilinmeyen bir hata oluştu';
            throw new Error(errorMsg);
        }
        return json;
    }

    async function downloadPdf(type, refCode) {
        const endpoint = `/api/sgk/${type}/pdf/${refCode}`;
        try {
            showToast('PDF hazırlanıyor...', 'info');
            const blob = await callApi(endpoint, state.config);
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `SGK_${type}_${refCode}.pdf`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            showToast('PDF başarıyla indirildi.', 'success');
        } catch (err) {
            showToast('PDF indirilirken hata oluştu: ' + err.message, 'error');
        }
    }

    // Attach download handler to window for inline HTML onclick
    window.downloadPdf = downloadPdf;

    function displayResult(type, response) {
        const area = document.getElementById(`result-${type}`);
        area.style.display = 'block';

        if (response.sonucKodu === 0) {
            const resData = response.data;
            const item = type === 'ise-giris' ? resData.sigortaliIseGirisSonuc[0] : resData.sigortaliIstenCikisSonuc[0];

            area.innerHTML = `
                <div class="glass-card" style="border-color: var(--success); background: rgba(16, 185, 129, 0.05);">
                    <div style="display: flex; align-items: center; justify-content: space-between;">
                        <div>
                            <h3 style="color: var(--success)"><i class="fas fa-check-circle"></i> İşlem Başarılı</h3>
                            <p style="margin-top: 0.5rem; color: var(--text-main);">${item.islemAciklamasi || 'Kayıt SGK sistemine başarıyla iletildi.'}</p>
                            <button class="btn btn-secondary" style="margin-top: 1rem; font-size: 0.8rem;" 
                                    onclick="downloadPdf('${type}', '${item.referansKodu}')">
                                <i class="fas fa-file-pdf"></i> PDF Olarak İndir
                            </button>
                        </div>
                        <div style="text-align: right;">
                            <label>REFERANS KODU</label>
                            <div class="reference-code">${item.referansKodu || 'N/A'}</div>
                        </div>
                    </div>
                </div>
            `;
            showToast('İşlem başarıyla tamamlandı.', 'success');
        } else {
            area.innerHTML = `
                <div class="glass-card" style="border-color: var(--error); background: rgba(244, 63, 94, 0.05);">
                    <h3 style="color: var(--error)"><i class="fas fa-exclamation-circle"></i> SGK Hatası</h3>
                    <p style="margin-top: 0.5rem; color: var(--text-main);">${response.sonucMesaj || 'Detaylı hata bilgisi bulunamadı.'}</p>
                    <p style="font-size: 0.75rem; color: var(--text-muted); margin-top: 0.5rem;">Hata Kodu: ${response.sonucKodu}</p>
                </div>
            `;
        }
    }

    function renderQueryTable(data, type) {
        const area = document.getElementById('result-sorgulama');
        const listName = type === 'giris' ? 'iseGirisKayitlari' : 'istenCikisKayitlari';
        const list = data[listName] || [];

        if (list.length === 0) {
            area.innerHTML = '<p style="text-align: center; color: var(--text-muted);">Kayıt bulunamadı.</p>';
            return;
        }

        let rows = list.map(item => `
            <tr>
                <td style="padding: 1rem; border-bottom: 1px solid var(--border);">${item.tckimlikNo}</td>
                <td style="padding: 1rem; border-bottom: 1px solid var(--border);">${type === 'giris' ? item.girisTarihi : item.cikisTarihi}</td>
                <td style="padding: 1rem; border-bottom: 1px solid var(--border);">${item.sicilno || '-'}</td>
                <td style="padding: 1rem; border-bottom: 1px solid var(--border);">${item.islemTarihi || '-'}</td>
            </tr>
        `).join('');

        area.innerHTML = `
            <table style="width: 100%; border-collapse: collapse; margin-top: 1rem;">
                <thead style="text-align: left; color: var(--text-muted); font-size: 0.8rem; text-transform: uppercase;">
                    <tr>
                        <th style="padding: 1rem;">TCKN</th>
                        <th style="padding: 1rem;">${type === 'giris' ? 'Giriş' : 'Çıkış'} Tar.</th>
                        <th style="padding: 1rem;">Sicil No</th>
                        <th style="padding: 1rem;">İşlem Tar.</th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        `;
    }

    function showToast(message, type = 'info') {
        const container = document.getElementById('toast-container');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        const icon = type === 'success' ? 'fa-check-circle' : 'fa-exclamation-triangle';
        const color = type === 'success' ? 'var(--success)' : 'var(--error)';

        toast.innerHTML = `
            <i class="fas ${icon}" style="color: ${color}"></i>
            <span>${message}</span>
        `;
        container.appendChild(toast);
        setTimeout(() => toast.remove(), 4000);
    }
});
