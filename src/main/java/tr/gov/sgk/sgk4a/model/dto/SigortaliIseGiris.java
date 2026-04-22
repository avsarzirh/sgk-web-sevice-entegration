package tr.gov.sgk.sgk4a.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tek bir sigortalının işe giriş bilgileri.
 * Tablo 4.1.5.a.1: SigortaliIseGiris
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SigortaliIseGiris {

    /**
     * Sigortalının TC Kimlik Numarası (11 haneli, long).
     */
    @NotNull(message = "TC Kimlik No zorunludur")
    @Min(value = 10000000000L, message = "TC Kimlik No 11 haneli olmalıdır")
    @Max(value = 99999999999L, message = "TC Kimlik No 11 haneli olmalıdır")
    private Long tckimlikNo;

    /**
     * Sigortalının adı (kurum kayıtları dikkate alınır, maks 18 karakter).
     */
    @NotBlank(message = "Ad zorunludur")
    @Size(max = 18, message = "Ad en fazla 18 karakter olabilir")
    private String ad;

    /**
     * Sigortalının soyadı (kurum kayıtları dikkate alınır, maks 18 karakter).
     */
    @NotBlank(message = "Soyad zorunludur")
    @Size(max = 18, message = "Soyad en fazla 18 karakter olabilir")
    private String soyad;

    /**
     * İşe giriş tarihi (dd.MM.yyyy formatında).
     */
    @NotBlank(message = "Giriş tarihi zorunludur")
    @Pattern(regexp = "\\d{2}\\.\\d{2}\\.\\d{4}", message = "Giriş tarihi dd.MM.yyyy formatında olmalıdır")
    private String giristarihi;

    /**
     * Sigorta kolu türü.
     * 0=Zorunlu, 7=Çırak, 8=SGDP, 12=Yab.Uyrk., 14=Cezaevi, 16=İŞKUR, 17=İş Kaybı,
     * 18=YÖK/ÖSYM, 19=Stajyer, 24=İntörn, 25=Harp/Vazife, 32=Bursiyer,
     * 33=Güvenlik Korucusu, 34=Geçici 20 Zorunlu, 35=Geçici 20 SGDP, 37=Tamamlayıcı
     */
    @NotNull(message = "Sigortalı türü zorunludur")
    private Short sigortaliTuru;

    /**
     * Görev kodu. 01=İşveren/vekil, 02=İşçi, 03=657/4b, 04=657/4c,
     * 05=Çırak/Stajyer, 06=Diğer
     */
    @NotBlank(message = "Görev kodu zorunludur")
    @Size(min = 2, max = 2, message = "Görev kodu 2 haneli olmalıdır")
    private String gorevkodu;

    /**
     * İŞKUR meslek kodu (9999.99 veya 9999.999 formatı).
     */
    @Size(max = 8, message = "Meslek kodu en fazla 8 karakter olabilir")
    private String meslekkodu;

    /**
     * Çalışma ve Sosyal Güvenlik Bakanlığı işkolu kodu (01-20).
     */
    @Size(min = 2, max = 2, message = "ÇSGB işkolu kodu 2 haneli olmalıdır")
    private String csgbiskolu;

    /**
     * Eski hükümlü. 'E': Evet, 'H': Hayır (varsayılan: H).
     */
    @Pattern(regexp = "[EH]", message = "eskihukumlu değeri 'E' veya 'H' olmalıdır")
    @Builder.Default
    private String eskihukumlu = "H";

    /**
     * Engelli. 'E': Evet, 'H': Hayır (varsayılan: H).
     */
    @Pattern(regexp = "[EH]", message = "ozurlu değeri 'E' veya 'H' olmalıdır")
    @Builder.Default
    private String ozurlu = "H";

    /**
     * Öğrenim kodu. 0=Bilinmiyor, 1=Okuma-yazma yok, 2=İlkokul, 3=Ortaokul,
     * 4=Lise, 5=Üniversite, 6=Yüksek lisans, 7=Doktora.
     */
    @Size(min = 1, max = 1, message = "Öğrenim kodu 1 haneli olmalıdır")
    private String ogrenimkodu;

    /**
     * Mezuniyet bölümü (en fazla 100 karakter, boş geçilebilir).
     */
    @Size(max = 100, message = "Mezuniyet bölümü en fazla 100 karakter olabilir")
    private String mezuniyetbolumu;

    /**
     * Mezuniyet yılı (0 ile mevcut yıl arasında).
     */
    @Min(value = 0, message = "Mezuniyet yılı geçersiz")
    private Short mezuniyetyili;

    /**
     * Kısmi süreli çalışma durumu. 'E': Evet, 'H': Hayır (varsayılan: H).
     */
    @Pattern(regexp = "[EH]", message = "kismiSureliCalisiyormu değeri 'E' veya 'H' olmalıdır")
    @Builder.Default
    private String kismiSureliCalisiyormu = "H";

    /**
     * Kısmi süreli çalışma gün sayısı (1-29 arası).
     * Zorunlu: kismiSureliCalisiyormu = 'E' ise.
     */
    @Min(value = 1, message = "Kısmi çalışma gün sayısı en az 1 olmalıdır")
    @Max(value = 29, message = "Kısmi çalışma gün sayısı en fazla 29 olabilir")
    private Short kismiSureliCalismaGunSayisi;
}
