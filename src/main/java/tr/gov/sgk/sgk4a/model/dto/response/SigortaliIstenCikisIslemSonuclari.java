package tr.gov.sgk.sgk4a.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * istenCikisKaydet metodunun cevap nesnesi.
 * Tablo 4.1.7.b: SigortaliIstenCikisIslemSonuclari
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SigortaliIstenCikisIslemSonuclari {

    /**
     * Hata kodu: 0 (değerlendirmeye alındı), -1 (yapılamadı), -101 (sistem hatası).
     */
    private int hataKodu;

    /**
     * Hata kodu -1 olduğunda dikkate alınır.
     */
    private String hataAciklamasi;

    /**
     * Her sigortalı için ayrı işlem sonucu.
     * Tablo 4.1.7.b.1: SigortaliIstenCikisSonuc[]
     */
    private List<SigortaliIstenCikisSonuc> sigortaliIstenCikisSonuc;

    // ========================= İç Sınıf =========================

    /**
     * Tek bir sigortalı için işten ayrılış işlem sonucu.
     * Tablo 4.1.7.b.1: SigortaliIstenCikisSonuc
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SigortaliIstenCikisSonuc {

        /** 0=Başarılı, -1=Yapılamadı, -101=Sistem hatası */
        private long islemSonucu;

        /** Hata kodu -1 ise açıklamaya bakılmalıdır. */
        private String islemAciklamasi;

        /** Sigortalının TC kimlik numarası. */
        private long tckimlikNo;

        /** Sigortalının 4A sicil numarası. */
        private String sicilno;

        /** Sigortalının adı soyadı (kurum kayıtları). */
        private String adSoyad;

        /** Başarılı (0) olduğunda üretilen referans kodu — saklanmalıdır. */
        private long referansKodu;

        /** İşten ayrılış tarihi (dd.MM.yyyy). */
        private String istenCikisTarihi;

        /** İşlem yapan işyeri sicil. */
        private String isyeriSicil;
    }
}
