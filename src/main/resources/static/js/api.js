import { state } from './state.js';

export async function callApi(endpoint, payload) {
    // HTTP başlıklarında Türkçe (non-ISO-8859-1) karakter hatasını önlemek için apiKey'i encode ediyoruz
    const apiKeyHeader = encodeURIComponent(state.config.apiKey || '');
    
    const res = await fetch(endpoint, {
        method: 'POST',
        headers: { 
            'Content-Type': 'application/json',
            'X-API-KEY': apiKeyHeader 
        },
        body: JSON.stringify(payload)
    });
    
    // Check for PDF content type
    const contentType = res.headers.get('content-type');
    if (contentType && contentType.includes('application/pdf')) {
        return res.blob();
    }

    if (contentType && contentType.includes('application/json')) {
        const json = await res.json();
        if (!res.ok) {
            const errorMsg = json.sonucMesaji || json.sonucMesaj || json.message || 'Bilinmeyen bir hata oluştu';
            throw new Error(errorMsg);
        }
        return json;
    } else {
        const text = await res.text();
        if (!res.ok) {
            throw new Error(text || `Sunucu hatası: ${res.status}`);
        }
        return text;
    }
}
