package tr.gov.sgk.sgk4a.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.gov.sgk.sgk4a.model.dto.KullaniciBilgileri;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIseGirisParametre;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIstenCikisParametre;
import tr.gov.sgk.sgk4a.model.dto.SgkApiResponse;
import tr.gov.sgk.sgk4a.model.dto.response.IseGirisListesi;
import tr.gov.sgk.sgk4a.model.dto.response.IstenCikisListesi;
import tr.gov.sgk.sgk4a.model.dto.response.IstenCikisDonemHesaplamaSonucu;
import tr.gov.sgk.sgk4a.model.dto.response.SigortaliIseGirisIslemSonuclari;
import tr.gov.sgk.sgk4a.model.dto.response.SigortaliIstenCikisIslemSonuclari;
import tr.gov.sgk.sgk4a.service.SgkService;
import tr.gov.sgk.sgk4a.util.PdfUtil;

import java.nio.file.Path;

@Slf4j
@RestController
@RequestMapping("/api/sgk")
@RequiredArgsConstructor
public class SgkController {

    private final SgkService sgkService;
    private final PdfUtil pdfUtil;

    // ==========================================
    // İŞE GİRİŞ METOTLARI
    // ==========================================

    @PostMapping("/ise-giris")
    public ResponseEntity<SgkApiResponse<SigortaliIseGirisIslemSonuclari>> iseGirisKaydet(
            @Valid @RequestBody Sgk4aIseGirisParametre parametre) {
        log.info("iseGirisKaydet API çağrısı alındı.");
        SigortaliIseGirisIslemSonuclari sonuc = sgkService.iseGirisKaydet(parametre);
        return okResponseOrError(sonuc.getHataKodu(), sonuc.getHataAciklamasi(), sonuc);
    }

    @PostMapping("/ise-giris/sorgula/{tcKimlikNo}")
    public ResponseEntity<SgkApiResponse<IseGirisListesi>> tckimlikNoileiseGirisSorgula(
            @PathVariable long tcKimlikNo,
            @Valid @RequestBody KullaniciBilgileri kullaniciBilgileri) {
        log.info("tckimlikNoileiseGirisSorgula API çağrısı alındı (TC: {})", tcKimlikNo);
        IseGirisListesi sonuc = sgkService.tckimlikNoileiseGirisSorgula(kullaniciBilgileri, tcKimlikNo);
        return okResponseOrError(sonuc.getHatakodu(), sonuc.getHataAciklama(), sonuc);
    }

    @PostMapping("/ise-giris/pdf/{referansKodu}")
    public ResponseEntity<ByteArrayResource> iseGirisPdfDokum(
            @PathVariable long referansKodu,
            @Valid @RequestBody KullaniciBilgileri kullaniciBilgileri) {
        log.info("iseGirisPdfDokum API çağrısı alındı (Ref: {})", referansKodu);

        byte[] pdfBytes = sgkService.iseGirisPdfDokum(kullaniciBilgileri, referansKodu);
        Path savedFile = pdfUtil.savePdfToFileSystem(pdfBytes, "IseGiris", referansKodu);

        return buildPdfResponse(pdfBytes, savedFile.getFileName().toString());
    }

    // ==========================================
    // İŞTEN ÇIKIŞ METOTLARI
    // ==========================================

    @PostMapping("/isten-cikis")
    public ResponseEntity<SgkApiResponse<SigortaliIstenCikisIslemSonuclari>> istenCikisKaydet(
            @Valid @RequestBody Sgk4aIstenCikisParametre parametre) {
        log.info("istenCikisKaydet API çağrısı alındı.");
        SigortaliIstenCikisIslemSonuclari sonuc = sgkService.istenCikisKaydet(parametre);
        return okResponseOrError(sonuc.getHataKodu(), sonuc.getHataAciklamasi(), sonuc);
    }

    @PostMapping("/isten-cikis/sorgula/{tcKimlikNo}")
    public ResponseEntity<SgkApiResponse<IstenCikisListesi>> tckimlikNoileistenCikisSorgula(
            @PathVariable long tcKimlikNo,
            @Valid @RequestBody KullaniciBilgileri kullaniciBilgileri) {
        log.info("tckimlikNoileistenCikisSorgula API çağrısı alındı (TC: {})", tcKimlikNo);
        IstenCikisListesi sonuc = sgkService.tckimlikNoileistenCikisSorgula(kullaniciBilgileri, tcKimlikNo);
        return okResponseOrError(sonuc.getHatakodu(), sonuc.getHataAciklama(), sonuc);
    }

    @PostMapping("/isten-cikis/pdf/{referansKodu}")
    public ResponseEntity<ByteArrayResource> istenCikisPdfDokum(
            @PathVariable long referansKodu,
            @Valid @RequestBody KullaniciBilgileri kullaniciBilgileri) {
        log.info("istenCikisPdfDokum API çağrısı alındı (Ref: {})", referansKodu);

        byte[] pdfBytes = sgkService.istenCikisPdfDokum(kullaniciBilgileri, referansKodu);
        Path savedFile = pdfUtil.savePdfToFileSystem(pdfBytes, "IstenCikis", referansKodu);

        return buildPdfResponse(pdfBytes, savedFile.getFileName().toString());
    }

    @PostMapping("/isten-cikis/hesapla/{tcKimlikNo}")
    public ResponseEntity<SgkApiResponse<IstenCikisDonemHesaplamaSonucu>> istenCikisDonemVeGunSayisiBul(
            @PathVariable long tcKimlikNo,
            @RequestParam String istenCikisTarihi,
            @Valid @RequestBody KullaniciBilgileri kullaniciBilgileri) {
        log.info("istenCikisDonemVeGunSayisiBul API çağrısı alındı (TC: {}, Tarih: {})", tcKimlikNo, istenCikisTarihi);
        IstenCikisDonemHesaplamaSonucu sonuc = sgkService.istenCikisDonemVeGunSayisiBul(kullaniciBilgileri, tcKimlikNo,
                istenCikisTarihi);
        // IstenCikisDonemHesaplamaSonucu holds islemSonucu, which we check
        return okResponseOrError(sonuc.getIslemSonucu(), sonuc.getIslemSonucAciklamasi(), sonuc);
    }

    // ==========================================
    // YARDIMCI METOTLAR
    // ==========================================

    private <T> ResponseEntity<SgkApiResponse<T>> okResponseOrError(int hataKodu, String hataAciklamasi, T data) {
        // SGK Sonuçları: 0 (Başarılı), 1 (Kayıt Yok), -1 (Hata), -101 (Sistem Hatası)
        if (hataKodu == 0) {
            return ResponseEntity.ok(SgkApiResponse.success(data));
        } else if (hataKodu == 1) {
            return ResponseEntity.ok(SgkApiResponse.notFound());
        } else {
            String mesaj = (hataAciklamasi != null && !hataAciklamasi.isEmpty()) 
                    ? hataAciklamasi 
                    : "İşlem sırasında bilinmeyen bir SGK hatası oluştu.";
            return ResponseEntity.badRequest().body(SgkApiResponse.error(hataKodu, mesaj));
        }
    }

    private ResponseEntity<ByteArrayResource> buildPdfResponse(byte[] pdfBytes, String fileName) {
        ByteArrayResource resource = new ByteArrayResource(pdfBytes);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(resource);
    }
}
