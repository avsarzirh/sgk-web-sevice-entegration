import { state } from './state.js';
import { callApi } from './api.js';

export function initUI() {
    // Tom Select Başlatma
    document.querySelectorAll('select').forEach((el) => {
        new TomSelect(el, {
            create: false,
            sortField: {
                field: "text",
                direction: "asc"
            },
            maxOptions: null // Limit koymuyoruz, kütüphane scroll bar ile hallediyor
        });
    });

    // Flatpickr (Calendar Date Picker) Başlatma
    flatpickr(".date-picker", {
        dateFormat: "d.m.Y",
        allowInput: true,
        locale: "tr",
        disableMobile: true
    });

    // Otomatik Tarih Formatlayıcı (Noktaları otomatik ekleme)
    document.querySelectorAll('.date-picker').forEach((el) => {
        el.addEventListener('input', (e) => {
            let val = e.target.value;
            let cleanVal = val.replace(/[^0-9.]/g, '');
            let digits = cleanVal.replace(/\./g, '');
            if (digits.length > 8) {
                digits = digits.substring(0, 8);
            }
            
            let formatted = '';
            if (digits.length > 0) {
                formatted += digits.substring(0, 2);
            }
            if (digits.length > 2) {
                formatted += '.' + digits.substring(2, 4);
            }
            if (digits.length > 4) {
                formatted += '.' + digits.substring(4, 8);
            }
            
            if (e.target.value !== formatted) {
                e.target.value = formatted;
                
                // Flatpickr takvimini güncelle
                if (el._flatpickr) {
                    el._flatpickr.setDate(formatted, false, "d.m.Y");
                }
            }
        });
    });

    const navLinks = document.querySelectorAll('.nav-link');
    navLinks.forEach(link => {
        link.addEventListener('click', (e) => {
            const section = link.getAttribute('data-section');
            switchSection(section);
        });
    });
}

export function switchSection(sectionId) {
    state.activeSection = sectionId;

    const navLinks = document.querySelectorAll('.nav-link');
    const sections = document.querySelectorAll('.section');
    const sectionTitle = document.getElementById('section-title');
    const sectionDesc = document.getElementById('section-desc');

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
        'vizite': ['Çalışmadı Bildirimi (Vizite)', 'İstirahatli personelin raporlarını onaylayın veya kapatın.'],
        'ayarlar': ['SGK Bağlantı Ayarları', 'SGK Web Servis kullanıcı bilgilerini yapılandırın.']
    };
    sectionTitle.innerText = info[sectionId][0];
    sectionDesc.innerText = info[sectionId][1];
}

export function showToast(message, type = 'info') {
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

export function displayResult(type, response) {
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
                                data-pdf-type="${type}" data-pdf-ref="${item.referansKodu}" id="btn-download-pdf">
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
        
        // PDF download event binding for dynamically created button
        document.getElementById('btn-download-pdf').addEventListener('click', async (e) => {
            const btn = e.currentTarget;
            const pdfType = btn.getAttribute('data-pdf-type');
            const pdfRef = btn.getAttribute('data-pdf-ref');
            await downloadPdf(pdfType, pdfRef);
        });
    } else {
        area.innerHTML = `
            <div class="glass-card" style="border-color: var(--error); background: rgba(244, 63, 94, 0.05);">
                <h3 style="color: var(--error)"><i class="fas fa-exclamation-circle"></i> SGK Hatası</h3>
                <p style="margin-top: 0.5rem; color: var(--text-main);">${response.sonucMesaji || response.sonucMesaj || 'Detaylı hata bilgisi bulunamadı.'}</p>
                <p style="font-size: 0.75rem; color: var(--text-muted); margin-top: 0.5rem;">Hata Kodu: ${response.sonucKodu}</p>
            </div>
        `;
    }
}

export function renderQueryTable(data, type) {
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

export async function downloadPdf(type, refCode) {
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

export function renderViziteTable(raporlar) {
    const area = document.getElementById('result-vizite');
    
    if (!raporlar || raporlar.length === 0) {
        area.innerHTML = '<p style="text-align: center; color: var(--text-muted);">Girilen kriterlere uygun açık rapor bulunamadı.</p>';
        return;
    }

    let rows = raporlar.map(r => `
        <tr style="border-bottom: 1px solid var(--border);">
            <td style="padding: 1rem;">${r.tckimlikno || '-'}</td>
            <td style="padding: 1rem;">${r.ad || ''} ${r.soyad || ''}</td>
            <td style="padding: 1rem;">${r.polikliniktar || '-'}</td>
            <td style="padding: 1rem;">${r.isbaskonttar || '-'}</td>
            <td style="padding: 1rem;">${r.vakaadi || '-'}</td>
            <td style="padding: 1rem; text-align: right;">
                <button class="btn btn-secondary btn-vizite-kapat" data-id="${r.medularaporid}" style="font-size: 0.75rem; padding: 0.4rem 0.8rem; margin-right: 0.5rem;">
                    <i class="fas fa-eye-slash"></i> Kapat
                </button>
                <button class="btn btn-secondary btn-vizite-personelim-degil" 
                        data-tckn="${r.tckimlikno}" 
                        data-id="${r.medularaporid}" 
                        data-vaka="${r.vaka}"
                        style="font-size: 0.75rem; padding: 0.4rem 0.8rem; margin-right: 0.5rem; background-color: #f59e0b; color: white; border: none;">
                    <i class="fas fa-user-times"></i> Personelim Değildir
                </button>
                <button class="btn btn-primary btn-vizite-onay" 
                        data-id="${r.medularaporid}" 
                        data-tckn="${r.tckimlikno}" 
                        data-vaka="${r.vaka}" 
                        data-isbaskonttar="${r.isbaskonttar || ''}"
                        data-abittar="${r.abittar || ''}"
                        data-yatrapbittar="${r.yatrapbittar || ''}"
                        style="font-size: 0.75rem; padding: 0.4rem 0.8rem; background-color: var(--success);">
                    <i class="fas fa-check"></i> Onayla
                </button>
            </td>
        </tr>
    `).join('');

    area.innerHTML = `
        <table style="width: 100%; border-collapse: collapse;">
            <thead style="text-align: left; color: var(--text-muted); font-size: 0.8rem; text-transform: uppercase;">
                <tr>
                    <th style="padding: 1rem;">TCKN</th>
                    <th style="padding: 1rem;">Ad Soyad</th>
                    <th style="padding: 1rem;">Poliklinik</th>
                    <th style="padding: 1rem;">İş Başı</th>
                    <th style="padding: 1rem;">Vaka</th>
                    <th style="padding: 1rem; text-align: right;">İşlem</th>
                </tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>
    `;
}

export function renderViziteOnayliTable(raporlar) {
    const area = document.getElementById('result-vizite-onayli');
    
    if (!raporlar || raporlar.length === 0) {
        area.innerHTML = '<p style="text-align: center; color: var(--text-muted);">Girilen tarih aralığında onaylanmış rapor bulunamadı.</p>';
        return;
    }

    let rows = raporlar.map(r => `
        <tr style="border-bottom: 1px solid var(--border);">
            <td style="padding: 1rem;">${r.tckimlikno || '-'}</td>
            <td style="padding: 1rem;">${r.ad || ''} ${r.soyad || ''}</td>
            <td style="padding: 1rem;">${r.polikliniktar || '-'}</td>
            <td style="padding: 1rem;">${r.isbaskonttar || '-'}</td>
            <td style="padding: 1rem;">${r.vakaadi || '-'}</td>
            <td style="padding: 1rem; text-align: right;">
                <button class="btn btn-secondary btn-vizite-onay-iptal" 
                        data-id="${r.medularaporid}" 
                        data-tckn="${r.tckimlikno}" 
                        data-vaka="${r.vaka}" 
                        data-tarih="${r.isbaskonttar}"
                        style="font-size: 0.75rem; padding: 0.4rem 0.8rem; background-color: var(--error); color: white;">
                    <i class="fas fa-undo"></i> Onay İptal Et
                </button>
            </td>
        </tr>
    `).join('');

    area.innerHTML = `
        <table style="width: 100%; border-collapse: collapse;">
            <thead style="text-align: left; color: var(--text-muted); font-size: 0.8rem; text-transform: uppercase;">
                <tr>
                    <th style="padding: 1rem;">TCKN</th>
                    <th style="padding: 1rem;">Ad Soyad</th>
                    <th style="padding: 1rem;">Poliklinik</th>
                    <th style="padding: 1rem;">İş Başı</th>
                    <th style="padding: 1rem;">Vaka</th>
                    <th style="padding: 1rem; text-align: right;">İşlem</th>
                </tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>
    `;
}

export function renderViziteManuelTable(bildirimler) {
    const area = document.getElementById('result-vizite-manuel');
    
    if (!bildirimler || bildirimler.length === 0) {
        area.innerHTML = '<p style="text-align: center; color: var(--text-muted);">Bu TC Kimlik No için kayıtlı manuel bildirim bulunamadı.</p>';
        return;
    }

    let rows = bildirimler.map(b => `
        <tr style="border-bottom: 1px solid var(--border);">
            <td style="padding: 1rem;">${b.tcKimlikNo || '-'}</td>
            <td style="padding: 1rem;">${b.adi || ''} ${b.soyadi || ''}</td>
            <td style="padding: 1rem;">${b.istenAyrTarih || '-'}</td>
            <td style="padding: 1rem;">${b.iseDonusTarih || '-'}</td>
            <td style="padding: 1rem;">${b.nitelikDurumuAciklama || b.nitelikDurumu || '-'}</td>
            <td style="padding: 1rem; text-align: right;">
                <button class="btn btn-secondary btn-vizite-manuel-sil" 
                        data-id="${b.id}" 
                        data-tckn="${b.tcKimlikNo}" 
                        style="font-size: 0.75rem; padding: 0.4rem 0.8rem; background-color: var(--error); color: white;">
                    <i class="fas fa-trash"></i> Sil
                </button>
            </td>
        </tr>
    `).join('');

    area.innerHTML = `
        <table style="width: 100%; border-collapse: collapse;">
            <thead style="text-align: left; color: var(--text-muted); font-size: 0.8rem; text-transform: uppercase;">
                <tr>
                    <th style="padding: 1rem;">TCKN</th>
                    <th style="padding: 1rem;">Ad Soyad</th>
                    <th style="padding: 1rem;">Rapor Başlangıç</th>
                    <th style="padding: 1rem;">İşe Başlama</th>
                    <th style="padding: 1rem;">Durum</th>
                    <th style="padding: 1rem; text-align: right;">İşlem</th>
                </tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>
    `;
}
