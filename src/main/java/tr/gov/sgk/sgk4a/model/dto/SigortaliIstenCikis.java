package tr.gov.sgk.sgk4a.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tek bir sigortalının işten ayrılış bilgileri.
 * Tablo 4.1.7.a.1: SigortaliIstenCikis
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SigortaliIstenCikis {

    /**
     * Sigortalının TC Kimlik Numarası (11 haneli, long).
     */
    @NotNull(message = "TC Kimlik No zorunludur")
    @Min(value = 10000000000L, message = "TC Kimlik No 11 haneli olmalıdır")
    @Max(value = 99999999999L, message = "TC Kimlik No 11 haneli olmalıdır")
    private Long tckimlikNo;

    /**
     * Sigortalının adı (maks 18 karakter).
     */
    @NotBlank(message = "Ad zorunludur")
    @Size(max = 18, message = "Ad en fazla 18 karakter olabilir")
    private String ad;

    /**
     * Sigortalının soyadı (maks 18 karakter).
     */
    @NotBlank(message = "Soyad zorunludur")
    @Size(max = 18, message = "Soyad en fazla 18 karakter olabilir")
    private String soyad;

    /**
     * İşten ayrılış tarihi (dd.MM.yyyy formatında).
     */
    @NotBlank(message = "İşten çıkış tarihi zorunludur")
    @Pattern(regexp = "\\d{2}\\.\\d{2}\\.\\d{4}", message = "İşten çıkış tarihi dd.MM.yyyy formatında olmalıdır")
    private String istenCikisTarihi;

    /**
     * İşten ayrılış nedeni (2 haneli kod, 01-37 arası).
     * 01=Deneme süresinde fesih (işveren), 02=Deneme süresinde fesih (işçi),
     * 03=Belirsiz iş sözleşmesi (işçi feshi), 04=Belirsiz iş sözleşmesi (işveren -
     * haklı sebepsiz),
     * 05=Belirli süreli sözleşme sonu, 08=Emeklilik, 09=Malulen emeklilik,
     * 10=Ölüm, 11=İş kazası ölüm, 12=Askerlik, 13=Kadın evlenmesi,
     * 14=Emeklilik yaş dışı şartlar, 15=Toplu işçi çıkarma,
     * 16=Aynı işverene nakil, 17=İşyeri kapanma, 18=İş sona erme,
     * 19=Mevsim bitimi, 20=Kampanya bitimi, 21=Statü değişikliği,
     * 22=Diğer, 23-37=Çeşitli fesih nedenleri
     */
    @NotBlank(message = "İşten çıkış nedeni zorunludur")
    @Size(min = 2, max = 2, message = "İşten çıkış nedeni 2 haneli kod olmalıdır")
    private String istenCikisNedeni;

    /**
     * İŞKUR meslek kodu.
     */
    @Size(max = 8, message = "Meslek kodu en fazla 8 karakter olabilir")
    private String meslekkodu;

    /**
     * ÇSGB işkolu kodu (01-20).
     */
    @Size(min = 2, max = 2, message = "ÇSGB işkolu kodu 2 haneli olmalıdır")
    private String csgbiskolu;

    /**
     * Bulunduğumuz dönem bilgileri (zorunlu).
     * Tablo 4.1.7.a.1.1: BulundugumuzDonem
     */
    @NotNull(message = "Bulunduğumuz dönem bilgileri zorunludur")
    @Valid
    private BulundugumuzDonem bulundugumuzDonem;

    /**
     * Önceki dönem bilgileri (opsiyonel).
     * Tablo 4.1.7.a.1.2: OncekiDonem
     */
    @Valid
    private OncekiDonem oncekiDonem;

    // ========================= İç Sınıflar =========================

    /**
     * Bulunduğumuz dönem bilgileri.
     * Tablo 4.1.7.a.1.1: BulundugumuzDonem
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulundugumuzDonem {

        /**
         * Belge türü (zorunlu, 2 haneli).
         * 1=Tüm sigorta kolları, 2=SGDP, 4=Yer altı sürekli, 5=Yer altı gruplu, ...
         */
        @NotNull(message = "Belge türü zorunludur")
        private String belgeturu;

        /**
         * Hakedilen ücret (zorunlu).
         */
        @NotNull(message = "Hakedilen ücret zorunludur")
        @DecimalMin(value = "0.0", message = "Hakedilen ücret negatif olamaz")
        private Double hakedilenucret;

        /**
         * Prim ve ikramiye tutarı (opsiyonel).
         */
        @DecimalMin(value = "0.0", message = "Prim ikramiye tutarı negatif olamaz")
        private Double primikramiye;

        /**
         * Eksik gün sayısı (1-31 arası, opsiyonel).
         */
        @Min(value = 1, message = "Eksik gün sayısı en az 1 olmalıdır")
        @Max(value = 31, message = "Eksik gün sayısı en fazla 31 olabilir")
        private Short eksikgunsayisi;

        /**
         * Eksik gün nedeni (2 haneli kod, opsiyonel).
         * 00=Bildirme yok, 01=İstirahat, 02=Ücretsiz izin, ..., 24=Yarım çalışma ve
         * diğer
         */
        private String eksikgunnedeni;
    }

    /**
     * Önceki dönem bilgileri.
     * Tablo 4.1.7.a.1.2: OncekiDonem
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OncekiDonem {

        /**
         * Belge türü (opsiyonel).
         */
        private String belgeturu;

        /**
         * Hakedilen ücret (opsiyonel).
         */
        @DecimalMin(value = "0.0", message = "Hakedilen ücret negatif olamaz")
        private Double hakedilenucret;

        /**
         * Prim ve ikramiye tutarı (opsiyonel).
         */
        @DecimalMin(value = "0.0", message = "Prim ikramiye tutarı negatif olamaz")
        private Double primikramiye;

        /**
         * Eksik gün sayısı (1-31 arası, opsiyonel).
         */
        @Min(value = 1, message = "Eksik gün sayısı en az 1 olmalıdır")
        @Max(value = 31, message = "Eksik gün sayısı en fazla 31 olabilir")
        private Short eksikgunsayisi;

        /**
         * Eksik gün nedeni (2 haneli kod, opsiyonel).
         */
        private String eksikgunnedeni;
    }
}
