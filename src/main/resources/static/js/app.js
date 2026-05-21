import { state, saveConfig } from './state.js';
import { callApi } from './api.js';
import { initUI, showToast, displayResult, renderQueryTable, renderViziteTable, renderViziteOnayliTable, renderViziteManuelTable } from './ui.js';

document.addEventListener('DOMContentLoaded', () => {
    // 1. Initialize UI (TomSelect, Navigation)
    initUI();

    // 2. DOM Elements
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

    // Initialize Config Fields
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

    // 3. Handlers

    // Save Config
    document.getElementById('btn-save-config').addEventListener('click', () => {
        const newConfig = {
            kullaniciAdi: configInputs.user.value,
            sistemSifre: configInputs.sysPass.value,
            isyeriSifre: configInputs.workPass.value,
            isyeriKodu: configInputs.workCode.value,
            isyeriSicil: configInputs.workSicil.value,
            apiKey: configInputs.apiKey.value
        };
        saveConfig(newConfig);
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

    // Vizite Sub-tab Switcher
    document.querySelectorAll('.sub-tab-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const targetId = e.currentTarget.getAttribute('data-target');
            
            // Toggle active class on buttons
            document.querySelectorAll('.sub-tab-btn').forEach(b => b.classList.remove('active'));
            e.currentTarget.classList.add('active');
            
            // Toggle visibility of panels
            document.querySelectorAll('.vizite-sub-content').forEach(panel => panel.style.display = 'none');
            document.getElementById(targetId).style.display = 'block';
        });
    });

    // Toggle Vizite Query Tipi (Tarih vs TCKN)
    const selectSorguTipi = document.getElementById('vizite-sorgu-tipi');
    const groupViziteTarih = document.getElementById('group-vizite-tarih');
    const groupViziteTckn = document.getElementById('group-vizite-tckn');
    
    if (selectSorguTipi) {
        selectSorguTipi.addEventListener('change', () => {
            if (selectSorguTipi.value === 'tarih') {
                groupViziteTarih.style.display = 'block';
                groupViziteTckn.style.display = 'none';
            } else {
                groupViziteTarih.style.display = 'none';
                groupViziteTckn.style.display = 'block';
            }
        });
    }

    // Vizite Sorgulama
    const btnViziteSorgula = document.getElementById('btn-vizite-sorgula');
    btnViziteSorgula.addEventListener('click', async () => {
        const sorguTipi = document.getElementById('vizite-sorgu-tipi').value;
        let endpoint = '';
        let payload = { kullaniciBilgileri: state.config };

        if (sorguTipi === 'tarih') {
            const tarih = document.getElementById('vizite-tarih').value.trim();
            if (!/^\d{2}\.\d{2}\.\d{4}$/.test(tarih)) {
                showToast('Tarih formatı GG.AA.YYYY olmalıdır.', 'error');
                return;
            }
            endpoint = '/api/vizite/rapor-arama';
            payload.tarih = tarih;
        } else {
            const tckNo = document.getElementById('vizite-sorgu-tckn').value.trim();
            if (!/^\d{11}$/.test(tckNo)) {
                showToast('TC Kimlik No 11 haneli bir sayı olmalıdır.', 'error');
                return;
            }
            endpoint = '/api/vizite/rapor-arama-tc';
            payload.tckNo = tckNo;
        }

        try {
            const res = await callApi(endpoint, payload);
            if (res.basarili) {
                renderViziteTable(res.veri);
                attachViziteEvents();
            } else {
                showToast(res.sonucMesaji, 'error');
            }
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Onaylı Raporlar Sorgulama
    const btnViziteOnayliSorgula = document.getElementById('btn-vizite-onayli-sorgula');
    btnViziteOnayliSorgula.addEventListener('click', async () => {
        const tarih1 = document.getElementById('vizite-onayli-tarih1').value.trim();
        const tarih2 = document.getElementById('vizite-onayli-tarih2').value.trim();

        if (!/^\d{2}\.\d{2}\.\d{4}$/.test(tarih1) || !/^\d{2}\.\d{2}\.\d{4}$/.test(tarih2)) {
            showToast('Tarih formatı GG.AA.YYYY olmalıdır.', 'error');
            return;
        }

        const payload = {
            kullaniciBilgileri: state.config,
            tarih1: tarih1,
            tarih2: tarih2
        };

        try {
            const res = await callApi('/api/vizite/onayli-raporlar', payload);
            if (res.basarili) {
                renderViziteOnayliTable(res.veri);
                attachViziteOnayliEvents();
            } else {
                showToast(res.sonucMesaji, 'error');
            }
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Manuel Bildirim Kaydet
    const btnManuelKaydet = document.getElementById('btn-manuel-kaydet');
    btnManuelKaydet.addEventListener('click', async () => {
        const tckNo = document.getElementById('manuel-tckn').value.trim();
        const nitelik = document.getElementById('manuel-nitelik').value.trim();
        const baslangic = document.getElementById('manuel-baslangic').value.trim();
        const iseBaslama = document.getElementById('manuel-ise-baslama').value.trim();

        if (!/^\d{11}$/.test(tckNo)) {
            showToast('TC Kimlik No 11 haneli bir sayı olmalıdır.', 'error');
            return;
        }
        if (!/^\d{2}\.\d{2}\.\d{4}$/.test(baslangic) || !/^\d{2}\.\d{2}\.\d{4}$/.test(iseBaslama)) {
            showToast('Tarih formatı GG.AA.YYYY olmalıdır.', 'error');
            return;
        }

        const payload = {
            kullaniciBilgileri: state.config,
            tckNo: tckNo,
            raporBaslangicTarihi: baslangic,
            iseBaslamaTarihi: iseBaslama,
            nitelikDurumu: nitelik
        };

        try {
            const res = await callApi('/api/vizite/manuel-giris', payload);
            if (res.basarili) {
                showToast(res.sonucMesaji || 'Manuel bildirim başarıyla kaydedildi.', 'success');
                // Temizle
                document.getElementById('manuel-tckn').value = '';
                document.getElementById('manuel-baslangic').value = '';
                document.getElementById('manuel-ise-baslama').value = '';
            } else {
                showToast(res.sonucMesaji, 'error');
            }
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Manuel Bildirim Sorgula
    const btnManuelSorgula = document.getElementById('btn-manuel-sorgula');
    btnManuelSorgula.addEventListener('click', async () => {
        const tckNo = document.getElementById('manuel-sorgu-tckn').value.trim();
        if (!/^\d{11}$/.test(tckNo)) {
            showToast('Sorgulanacak TC Kimlik No 11 haneli bir sayı olmalıdır.', 'error');
            return;
        }

        const payload = {
            kullaniciBilgileri: state.config,
            tckNo: tckNo
        };

        try {
            const res = await callApi('/api/vizite/manuel-goruntu', payload);
            if (res.basarili) {
                renderViziteManuelTable(res.veri);
                attachViziteManuelEvents();
            } else {
                showToast(res.sonucMesaji, 'error');
            }
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // İşveren İletişim Getir
    const btnIletisimGetir = document.getElementById('btn-iletisim-getir');
    btnIletisimGetir.addEventListener('click', async () => {
        try {
            const res = await callApi('/api/vizite/isveren-iletisim-goruntu', state.config);
            if (res.basarili) {
                if (res.veri && res.veri.length > 0) {
                    document.getElementById('iletisim-eposta').value = res.veri[0].eposta || '';
                    document.getElementById('iletisim-ceptel').value = res.veri[0].tel || '';
                    showToast('İletişim bilgileri başarıyla getirildi.', 'success');
                } else {
                    showToast('Kayıtlı iletişim bilgisi bulunamadı.', 'info');
                }
            } else {
                showToast(res.sonucMesaji, 'error');
            }
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // İşveren İletişim Kaydet
    const btnIletisimKaydet = document.getElementById('btn-iletisim-kaydet');
    btnIletisimKaydet.addEventListener('click', async () => {
        const eposta = document.getElementById('iletisim-eposta').value.trim();
        let cepTel = document.getElementById('iletisim-ceptel').value.trim();

        if (!eposta || !cepTel) {
            showToast('E-posta ve cep telefonu alanları zorunludur.', 'error');
            return;
        }

        // 10 haneli girildiyse başına 0 ekle (SGK 11 hane bekler: 05XXXXXXXXX)
        if (cepTel.length === 10 && cepTel.startsWith('5')) {
            cepTel = '0' + cepTel;
        }

        if (!/^\d{11}$/.test(cepTel)) {
            showToast('Cep telefonu 11 haneli bir sayı olmalıdır (Örn: 05XXXXXXXXX).', 'error');
            return;
        }

        const payload = {
            kullaniciBilgileri: state.config,
            eposta: eposta,
            cepTel: cepTel
        };

        try {
            const res = await callApi('/api/vizite/isveren-iletisim', payload);
            if (res.basarili) {
                showToast(res.sonucMesaji || 'İletişim bilgileri başarıyla kaydedildi.', 'success');
            } else {
                showToast(res.sonucMesaji, 'error');
            }
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    function attachViziteEvents() {
        document.querySelectorAll('.btn-vizite-kapat').forEach(btn => {
            btn.addEventListener('click', async (e) => {
                const medulaRaporId = e.currentTarget.getAttribute('data-id');
                try {
                    const res = await callApi('/api/vizite/rapor-kapat', {
                        kullaniciBilgileri: state.config,
                        medulaRaporId: medulaRaporId
                    });
                    if (res.basarili) {
                        showToast('Rapor başarıyla kapatıldı.', 'success');
                        btnViziteSorgula.click(); // Yenile
                    } else {
                        showToast(res.sonucMesaji, 'error');
                    }
                } catch (err) {
                    showToast(err.message, 'error');
                }
            });
        });

        document.querySelectorAll('.btn-vizite-personelim-degil').forEach(btn => {
            btn.addEventListener('click', async (e) => {
                const target = e.currentTarget;
                try {
                    const res = await callApi('/api/vizite/personelim-degildir', {
                        kullaniciBilgileri: state.config,
                        tckNo: target.getAttribute('data-tckn'),
                        vaka: target.getAttribute('data-vaka'),
                        medulaRaporId: target.getAttribute('data-id')
                    });
                    if (res.basarili) {
                        showToast('Personelim değildir bildirimi başarıyla iletildi.', 'success');
                        btnViziteSorgula.click(); // Yenile
                    } else {
                        showToast(res.sonucMesaji, 'error');
                    }
                } catch (err) {
                    showToast(err.message, 'error');
                }
            });
        });

        document.querySelectorAll('.btn-vizite-onay').forEach(btn => {
            btn.addEventListener('click', async (e) => {
                const target = e.currentTarget;
                try {
                    const isbaskonttar = target.getAttribute('data-isbaskonttar');
                    const abittar = target.getAttribute('data-abittar');
                    const yatrapbittar = target.getAttribute('data-yatrapbittar');

                    const parseDate = (dateStr) => {
                        if (!dateStr || !/\d/.test(dateStr)) return null;
                        dateStr = dateStr.trim().split(' ')[0];
                        if (dateStr.includes('.')) {
                            const parts = dateStr.split('.');
                            if (parts.length === 3) {
                                return new Date(parseInt(parts[2]), parseInt(parts[1]) - 1, parseInt(parts[0]));
                            }
                        } else if (dateStr.includes('-')) {
                            const parts = dateStr.split('-');
                            if (parts.length === 3) {
                                if (parts[0].length === 4) {
                                    return new Date(parseInt(parts[0]), parseInt(parts[1]) - 1, parseInt(parts[2]));
                                } else {
                                    return new Date(parseInt(parts[2]), parseInt(parts[1]) - 1, parseInt(parts[0]));
                                }
                            }
                        }
                        return null;
                    };

                    const formatDate = (date) => {
                        const dd = String(date.getDate()).padStart(2, '0');
                        const mm = String(date.getMonth() + 1).padStart(2, '0');
                        const yyyy = date.getFullYear();
                        return `${dd}.${mm}.${yyyy}`;
                    };

                    let cleanTarih = '';

                    // Rapor bitiş tarihini belirle (abittar veya yatrapbittar)
                    let rawEndDate = abittar || yatrapbittar;
                    if (rawEndDate && rawEndDate.trim() && rawEndDate !== 'null' && rawEndDate !== 'undefined' && /\d/.test(rawEndDate)) {
                        cleanTarih = rawEndDate.trim().split(' ')[0];
                    } else if (isbaskonttar && isbaskonttar.trim() && isbaskonttar !== 'null' && isbaskonttar !== 'undefined' && /\d/.test(isbaskonttar)) {
                        // Eğer sadece iş başı tarihi varsa ve SGK tarihi rapor bitişinden büyük istemiyorsa, iş başından 1 gün çıkararak bitişi buluruz
                        const parsed = parseDate(isbaskonttar);
                        if (parsed) {
                            parsed.setDate(parsed.getDate() - 1);
                            cleanTarih = formatDate(parsed);
                        } else {
                            cleanTarih = isbaskonttar.trim().split(' ')[0];
                        }
                    }

                    if (!cleanTarih) {
                        const today = new Date();
                        cleanTarih = formatDate(today);
                    }

                    const res = await callApi('/api/vizite/rapor-onay', {
                        kullaniciBilgileri: state.config,
                        tckNo: target.getAttribute('data-tckn'),
                        vaka: target.getAttribute('data-vaka'),
                        medulaRaporId: target.getAttribute('data-id'),
                        nitelikDurumu: '0', // 0: Çalışmamıştır varsayılan
                        tarih: cleanTarih
                    });
                    if (res.basarili) {
                        showToast('Rapor başarıyla onaylandı.', 'success');
                        btnViziteSorgula.click(); // Yenile
                    } else {
                        showToast(res.sonucMesaji, 'error');
                    }
                } catch (err) {
                    showToast(err.message, 'error');
                }
            });
        });
    }

    function attachViziteOnayliEvents() {
        document.querySelectorAll('.btn-vizite-onay-iptal').forEach(btn => {
            btn.addEventListener('click', async (e) => {
                const target = e.currentTarget;
                try {
                    const res = await callApi('/api/vizite/onay-iptal', {
                        kullaniciBilgileri: state.config,
                        medulaRaporId: target.getAttribute('data-id')
                    });
                    if (res.basarili) {
                        showToast('Rapor onayı başarıyla iptal edildi.', 'success');
                        btnViziteOnayliSorgula.click(); // Yenile
                    } else {
                        showToast(res.sonucMesaji, 'error');
                    }
                } catch (err) {
                    showToast(err.message, 'error');
                }
            });
        });
    }

    function attachViziteManuelEvents() {
        document.querySelectorAll('.btn-vizite-manuel-sil').forEach(btn => {
            btn.addEventListener('click', async (e) => {
                const target = e.currentTarget;
                try {
                    const res = await callApi('/api/vizite/manuel-sil', {
                        kullaniciBilgileri: state.config,
                        id: target.getAttribute('data-id'),
                        tckNo: target.getAttribute('data-tckn')
                    });
                    if (res.basarili) {
                        showToast('Manuel bildirim başarıyla silindi.', 'success');
                        btnManuelSorgula.click(); // Yenile
                    } else {
                        showToast(res.sonucMesaji, 'error');
                    }
                } catch (err) {
                    showToast(err.message, 'error');
                }
            });
        });
    }
});
