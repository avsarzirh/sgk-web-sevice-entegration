package tr.gov.sgk.vizite.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.gov.sgk.vizite.dto.RaporAramaTarihRequest;
import tr.gov.sgk.vizite.dto.RaporAramaKimlikNoRequest;
import tr.gov.sgk.vizite.dto.RaporKapatRequest;
import tr.gov.sgk.vizite.dto.RaporOnayRequest;
import tr.gov.sgk.vizite.dto.PersonelimDegildirRequest;
import tr.gov.sgk.vizite.dto.IsverenIletisimBilgileriRequest;
import tr.gov.sgk.vizite.dto.OnayliRaporlarTarihRequest;
import tr.gov.sgk.vizite.dto.OnayIptalRequest;
import tr.gov.sgk.vizite.dto.ManuelCalismazlikBildirimiGirisRequest;
import tr.gov.sgk.vizite.dto.ManuelCalismazlikBildirimiGoruntuRequest;
import tr.gov.sgk.vizite.dto.ManuelCalismazlikBildirimiSilRequest;
import tr.gov.sgk.vizite.dto.ViziteApiResponse;
import tr.gov.sgk.vizite.dto.ViziteKullaniciBilgileri;
import tr.gov.sgk.vizite.service.ViziteService;

@RestController
@RequestMapping("/api/vizite")
@RequiredArgsConstructor
@Tag(name = "Vizite API", description = "SGK Çalışmadı Bildirim (Vizite) Web Servis Entegrasyonu")
public class ViziteController {

    private final ViziteService viziteService;

    @PostMapping("/login")
    @Operation(summary = "Vizite Web Servis Giriş (wsLogin)", description = "SGK Vizite Web Servisi için oturum açar ve 30 dakika geçerli token döner.")
    public ResponseEntity<ViziteApiResponse<?>> login(@Valid @RequestBody ViziteKullaniciBilgileri request) {
        ViziteApiResponse<?> response = viziteService.login(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/rapor-arama")
    @Operation(summary = "Tarihe Göre Rapor Arama", description = "Girilen tarihten küçük olan ilk 100 raporu getirir.")
    public ResponseEntity<ViziteApiResponse<?>> raporAramaTarihile(@Valid @RequestBody RaporAramaTarihRequest request) {
        ViziteApiResponse<?> response = viziteService.raporAramaTarihile(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/rapor-arama-tc")
    @Operation(summary = "TC Kimlik No ile Rapor Arama", description = "TC Kimlik No girilen sigortalıya ait tüm rapor özet bilgilerini getirir.")
    public ResponseEntity<ViziteApiResponse<?>> raporAramaKimlikNo(@Valid @RequestBody RaporAramaKimlikNoRequest request) {
        ViziteApiResponse<?> response = viziteService.raporAramaKimlikNo(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/rapor-onay")
    @Operation(summary = "Rapor Onaylama", description = "Belirtilen rapora çalışmazlık beyanı ekleyerek onaylar.")
    public ResponseEntity<ViziteApiResponse<?>> raporOnay(@Valid @RequestBody RaporOnayRequest request) {
        ViziteApiResponse<?> response = viziteService.raporOnay(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/personelim-degildir")
    @Operation(summary = "Personelim Değildir Bildirimi", description = "İşyerine ait olmayan bir sigortalı raporunu ilgili işyerine iade/sevk eder.")
    public ResponseEntity<ViziteApiResponse<?>> personelimDegildir(@Valid @RequestBody PersonelimDegildirRequest request) {
        ViziteApiResponse<?> response = viziteService.personelimDegildir(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/isveren-iletisim")
    @Operation(summary = "İşveren İletişim Bilgileri Ekleme", description = "İşverene ait iletişim bilgilerini (cep telefonu, e-posta) kaydeder/günceller.")
    public ResponseEntity<ViziteApiResponse<?>> isverenIletisimBilgileri(@Valid @RequestBody IsverenIletisimBilgileriRequest request) {
        ViziteApiResponse<?> response = viziteService.isverenIletisimBilgileri(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/isveren-iletisim-goruntu")
    @Operation(summary = "İşveren İletişim Bilgileri Görüntüleme", description = "İşverene ait kayıtlı iletişim bilgilerini (cep telefonu, e-posta) getirir.")
    public ResponseEntity<ViziteApiResponse<?>> isverenIletisimBilgileriGoruntu(@Valid @RequestBody ViziteKullaniciBilgileri request) {
        ViziteApiResponse<?> response = viziteService.isverenIletisimBilgileriGoruntu(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/onayli-raporlar")
    @Operation(summary = "Onaylı Raporlar Sorgulama", description = "Belirli bir tarih aralığında onaylanan tüm raporları getirir.")
    public ResponseEntity<ViziteApiResponse<?>> onayliRaporlarTarihile(@Valid @RequestBody OnayliRaporlarTarihRequest request) {
        ViziteApiResponse<?> response = viziteService.onayliRaporlarTarihile(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/onay-iptal")
    @Operation(summary = "Rapor Onay İptali", description = "Onaylanmış bir rapora ait çalışmazlık bildirim onayını iptal eder.")
    public ResponseEntity<ViziteApiResponse<?>> onaylIptal(@Valid @RequestBody OnayIptalRequest request) {
        ViziteApiResponse<?> response = viziteService.onaylIptal(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/manuel-giris")
    @Operation(summary = "Manuel Çalışmazlık Bildirim Girişi", description = "Sigortalı için manuel çalışmazlık bildirim girişi yapar.")
    public ResponseEntity<ViziteApiResponse<?>> manuelCalismazlikBildirimiGiris(@Valid @RequestBody ManuelCalismazlikBildirimiGirisRequest request) {
        ViziteApiResponse<?> response = viziteService.manuelCalismazlikBildirimiGiris(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/manuel-goruntu")
    @Operation(summary = "Manuel Çalışmazlık Bildirimi Görüntüleme", description = "Sigortalı için girilmiş olan manuel çalışmazlık bildirimlerini getirir.")
    public ResponseEntity<ViziteApiResponse<?>> manuelCalismazlikBildirimiGoruntu(@Valid @RequestBody ManuelCalismazlikBildirimiGoruntuRequest request) {
        ViziteApiResponse<?> response = viziteService.manuelCalismazlikBildirimiGoruntu(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/manuel-sil")
    @Operation(summary = "Manuel Çalışmazlık Bildirimi Silme", description = "Sigortalı için girilmiş olan bir manuel çalışmazlık bildirimini siler.")
    public ResponseEntity<ViziteApiResponse<?>> manuelCalismazlikBildirimiSil(@Valid @RequestBody ManuelCalismazlikBildirimiSilRequest request) {
        ViziteApiResponse<?> response = viziteService.manuelCalismazlikBildirimiSil(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/rapor-kapat")
    @Operation(summary = "Rapor Kapatma", description = "Okunan raporu SGK sisteminde kapatarak mükerrer sorguları engeller.")
    public ResponseEntity<ViziteApiResponse<?>> raporOkunduKapat(@Valid @RequestBody RaporKapatRequest request) {
        ViziteApiResponse<?> response = viziteService.raporOkunduKapat(request);
        if (response.isBasarili()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}
