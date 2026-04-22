package tr.gov.sgk.sgk4a.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import tr.gov.sgk.sgk4a.model.dto.KullaniciBilgileri;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIseGirisParametre;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIstenCikisParametre;
import tr.gov.sgk.sgk4a.model.dto.response.*;
import tr.gov.sgk.sgk4a.service.SgkService;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SGK Servisi Demo (Sahte) İmplementasyonu.
 * Gerçek SGK API'sine istek atmadan, test ve entegrasyon süreçleri için
 * daima başarılı ("S" durumlu) veya iş kurallarına uygun sahte yanıtlar döner.
 */
@Slf4j
@Service
@Profile("demo")
public class SgkServiceDemoImpl implements SgkService {

    @Override
    public SigortaliIseGirisIslemSonuclari iseGirisKaydet(Sgk4aIseGirisParametre parametre) {
        log.info("[DEMO MODE] İşe Giriş Bildirgesi alındı, simüle ediliyor...");

        List<SigortaliIseGirisIslemSonuclari.SigortaliIseGirisSonuc> sonuclar = parametre.getSigortaliIseGirisListesi().stream()
                .map(s -> SigortaliIseGirisIslemSonuclari.SigortaliIseGirisSonuc.builder()
                        .islemSonucu(1L) // 1: Success
                        .islemAciklamasi("İŞLEM BAŞARILI [DEMO]")
                        .adSoyad(s.getAd() + " " + s.getSoyad())
                        .giristarihi(s.getGiristarihi())
                        .referansKodu((long) (Math.random() * 10000000000L))
                        .sicilno(9999999999999L)
                        .tckimlikNo(s.getTckimlikNo())
                        .build())
                .collect(Collectors.toList());

        return SigortaliIseGirisIslemSonuclari.builder()
                .hataKodu(0)
                .hataAciklamasi("BAŞARILI [DEMO]")
                .sigortaliIseGirisSonuc(sonuclar)
                .build();
    }

    @Override
    public IseGirisListesi tckimlikNoileiseGirisSorgula(KullaniciBilgileri kullaniciBilgileri, long tcKimlikNo) {
        log.info("[DEMO MODE] TC No ile İşe Giriş Sorgulama yapılıyor: {}", tcKimlikNo);

        var kayit = IseGirisListesi.SgkIseGirisKaydi.builder()
                .girisTarihi("01.01.2024")
                .idariParaCezasi(0.0)
                .islemTarihi("01.01.2024 10:00:00")
                .istisnaKodu("00")
                .sicilno(9999999999999L)
                .sigortaTuru("1")
                .tckimlikNo(tcKimlikNo)
                .build();

        return IseGirisListesi.builder()
                .hatakodu(0)
                .hataAciklama("BAŞARILI [DEMO]")
                .iseGirisKayitlari(List.of(kayit))
                .build();
    }

    @Override
    public SigortaliIstenCikisIslemSonuclari istenCikisKaydet(Sgk4aIstenCikisParametre parametre) {
        log.info("[DEMO MODE] İşten Çıkış Bildirgesi alındı, simüle ediliyor...");

        List<SigortaliIstenCikisIslemSonuclari.SigortaliIstenCikisSonuc> sonuclar = parametre.getSigortaliIstenCikisListesi().stream()
                .map(s -> SigortaliIstenCikisIslemSonuclari.SigortaliIstenCikisSonuc.builder()
                        .adSoyad(s.getAd() + " " + s.getSoyad())
                        .islemAciklamasi("İŞLEM BAŞARILI [DEMO]")
                        .islemSonucu(1L) // 1: Success
                        .istenCikisTarihi(s.getIstenCikisTarihi())
                        .isyeriSicil("9999999999999")
                        .referansKodu((long) (Math.random() * 10000000000L))
                        .sicilno("9999999999")
                        .tckimlikNo(s.getTckimlikNo())
                        .build())
                .collect(Collectors.toList());

        return SigortaliIstenCikisIslemSonuclari.builder()
                .hataKodu(0)
                .hataAciklamasi("BAŞARILI [DEMO]")
                .sigortaliIstenCikisSonuc(sonuclar)
                .build();
    }

    @Override
    public IstenCikisListesi tckimlikNoileistenCikisSorgula(KullaniciBilgileri kullaniciBilgileri, long tcKimlikNo) {
        log.info("[DEMO MODE] TC No ile İşten Çıkış Sorgulama yapılıyor: {}", tcKimlikNo);

        var kayit = IstenCikisListesi.SgkIstenCikisKaydi.builder()
                .cikisTarihi("31.01.2024")
                .idariParaCezasi(0.0)
                .islemTarihi("31.01.2024 15:30:00")
                .sicilno(9999999999999L)
                .tckimlikNo(tcKimlikNo)
                .build();

        return IstenCikisListesi.builder()
                .hatakodu(0)
                .hataAciklama("BAŞARILI [DEMO]")
                .istenCikisKayitlari(List.of(kayit))
                .build();
    }

    @Override
    public byte[] iseGirisPdfDokum(KullaniciBilgileri kullaniciBilgileri, long referansKodu) {
        log.info("[DEMO MODE] İşe Giriş PDF Döküm isteniyor, sahte PDF üretiliyor... ReferansKodu={}", referansKodu);
        return createDummyPdfData("SGK İse Giris Bildirgesi", "Bu belge Demo ortaminda", "islem gormus olup test amaclidir.", referansKodu);
    }

    @Override
    public byte[] istenCikisPdfDokum(KullaniciBilgileri kullaniciBilgileri, long referansKodu) {
        log.info("[DEMO MODE] İşten Çıkış PDF Döküm isteniyor, sahte PDF üretiliyor... ReferansKodu={}", referansKodu);
        return createDummyPdfData("SGK Isten Cikis Bildirgesi", "Bu belge Demo ortaminda", "islem gormus olup test amaclidir.", referansKodu);
    }

    @Override
    public IstenCikisDonemHesaplamaSonucu istenCikisDonemVeGunSayisiBul(KullaniciBilgileri kullaniciBilgileri,
                                                                          long tcKimlikNo, String istenCikisTarihi) {
        log.info("[DEMO MODE] Gün/Dönem hesaplama yapılıyor: {}", tcKimlikNo);
        return IstenCikisDonemHesaplamaSonucu.builder()
                .tckimlikNo(tcKimlikNo)
                .islemSonucu(1)
                .islemSonucAciklamasi("BAŞARILI [DEMO]")
                .istenCikisTarihi(istenCikisTarihi)
                .iseGirisTarihi("01.01.2020")
                .bulundugumuzDonemBaslangicTarihi("01.01.2024")
                .bulundugumuzDonemBitisTarihi("31.01.2024")
                .bulundugumuzDonemGunSayisi((short) 30)
                .oncekiDonemBaslangicTarihi("01.12.2023")
                .oncekiDonemBitisTarihi("31.12.2023")
                .oncekiDonemGunSayisi((short) 30)
                .build();
    }

    /**
     * Asgari düzeyde geçerli bir PDF (1.4 formatında) byte dizisi üretir.
     */
    private byte[] createDummyPdfData(String title, String line1, String line2, long referansKodu) {
        String pdfContent = "%PDF-1.4\n" +
                "1 0 obj\n" +
                "<< /Type /Catalog /Pages 2 0 R >>\n" +
                "endobj\n" +
                "2 0 obj\n" +
                "<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n" +
                "endobj\n" +
                "3 0 obj\n" +
                "<< /Type /Page /Parent 2 0 R /Resources << /Font << /F1 4 0 R >> >> /MediaBox [0 0 612 792] /Contents 5 0 R >>\n" +
                "endobj\n" +
                "4 0 obj\n" +
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\n" +
                "endobj\n" +
                "5 0 obj\n" +
                "<< /Length 200 >>\n" +
                "stream\n" +
                "BT\n" +
                "/F1 18 Tf\n" +
                "100 700 Td\n" +
                "(" + title + ") Tj\n" +
                "0 -30 Td\n" +
                "/F1 12 Tf\n" +
                "(" + line1 + ") Tj\n" +
                "0 -15 Td\n" +
                "(" + line2 + ") Tj\n" +
                "0 -30 Td\n" +
                "(Referans Kodu: " + referansKodu + ") Tj\n" +
                "ET\n" +
                "endstream\n" +
                "endobj\n" +
                "xref\n" +
                "0 6\n" +
                "0000000000 65535 f \n" +
                "0000000009 00000 n \n" +
                "0000000058 00000 n \n" +
                "0000000115 00000 n \n" +
                "0000000244 00000 n \n" +
                "0000000332 00000 n \n" +
                "trailer\n" +
                "<< /Size 6 /Root 1 0 R >>\n" +
                "startxref\n" +
                "600\n" +
                "%%EOF";
        
        return pdfContent.getBytes(StandardCharsets.UTF_8);
    }
}
