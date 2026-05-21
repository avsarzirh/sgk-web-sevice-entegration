import { encryptData, decryptData } from './security-util.js';

const encryptedConfig = localStorage.getItem('sgkConfigEncrypted');
let decryptedConfig = null;

if (encryptedConfig) {
    decryptedConfig = decryptData(encryptedConfig);
    if (!decryptedConfig) {
        // Anahtar silindiği için şifre çözülemediyse, eski şifreli veriyi temizleyebiliriz
        localStorage.removeItem('sgkConfigEncrypted');
    }
}

const defaultConfig = {
    kullaniciAdi: '',
    sistemSifre: '',
    isyeriSifre: '',
    isyeriKodu: '',
    isyeriSicil: '',
    apiKey: ''
};

export const state = {
    activeSection: 'ise-giris',
    config: decryptedConfig || defaultConfig
};

export function saveConfig(newConfig) {
    state.config = { ...state.config, ...newConfig };
    const ciphertext = encryptData(state.config);
    localStorage.setItem('sgkConfigEncrypted', ciphertext);
    // Eski plain-text saklanan veriyi de temizliyoruz
    localStorage.removeItem('sgkConfig');
}
