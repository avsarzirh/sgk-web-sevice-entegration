/**
 * Kripto Güvenlik Modülü (AES-256)
 * localstorage verilerini şifrelemek ve session-based key yönetimi için kullanılır.
 */

// 1. Oturum Anahtarı Yönetimi
// Her sekme/oturum açılışında sessionStorage üzerinde benzersiz bir anahtar üretilir.
// Sekme kapatıldığında bu anahtar yok olur, böylece localStorage'daki veriler çözülemez hale gelir.
function getOrCreateSessionKey() {
    let key = sessionStorage.getItem('sgk_session_sec_key');
    if (!key) {
        // Tarayıcının güvenli rastgele sayı üretecini kullanarak 256-bit (32 byte) anahtar oluştururuz
        const array = new Uint8Array(32);
        window.crypto.getRandomValues(array);
        key = Array.from(array, byte => byte.toString(16).padStart(2, '0')).join('');
        sessionStorage.setItem('sgk_session_sec_key', key);
    }
    return key;
}

const SESSION_KEY = getOrCreateSessionKey();

/**
 * Gönderilen veriyi (String veya Obje) AES-256 ile şifreler.
 * @param {any} data Şifrelenecek veri
 * @returns {string} Şifreli Base64 metin
 */
export function encryptData(data) {
    if (!data) return '';
    try {
        const text = typeof data === 'object' ? JSON.stringify(data) : String(data);
        return CryptoJS.AES.encrypt(text, SESSION_KEY).toString();
    } catch (error) {
        console.error('Şifreleme hatası:', error);
        return '';
    }
}

/**
 * Şifrelenmiş metni çözer ve obje ise parse eder.
 * @param {string} ciphertext Şifreli metin
 * @returns {any} Çözülmüş veri (orijinal formatında)
 */
export function decryptData(ciphertext) {
    if (!ciphertext) return null;
    try {
        const bytes = CryptoJS.AES.decrypt(ciphertext, SESSION_KEY);
        const decryptedText = bytes.toString(CryptoJS.enc.Utf8);
        if (!decryptedText) {
            // Anahtar uyuşmuyorsa (örneğin yeni sekmede açıldıysa) boş döner
            return null;
        }
        try {
            return JSON.parse(decryptedText);
        } catch {
            return decryptedText;
        }
    } catch (error) {
        console.error('Şifre çözme hatası (Anahtar değişmiş veya geçersiz olabilir):', error);
        return null;
    }
}
