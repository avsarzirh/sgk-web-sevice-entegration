package tr.gov.sgk.sgk4a.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * iseGirisKaydet metodunun cevap nesnesi.
 * Tablo 4.1.5.b: SigortaliIseGirisIslemSonuclari
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SigortaliIseGirisIslemSonuclari {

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
     * Tablo 4.1.5.b.1: SigortaliIseGirisSonuc[]
     */
    private List<SigortaliIseGirisSonuc> sigortaliIseGirisSonuc;

    // ========================= İç Sınıf =========================

    /**
     * Tek bir sigortalı için işe giriş işlem sonucu.
     * Tablo 4.1.5.b.1: SigortaliIseGirisSonuc
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SigortaliIseGirisSonuc {

        /** 0=Başarılı, -1=Yapılamadı, -101=Sistem hatası */
        private long islemSonucu;

        /** Hata kodu -1 ise açıklamaya bakılmalıdır. */
        private String islemAciklamasi;

        /** Başarılı (0) olduğunda üretilen referans kodu — saklanmalıdır. */
        private long referansKodu;

        /** Sigortalının adı soyadı (kurum kayıtları). */
        private String adSoyad;

        /** İşe giriş tarihi (dd.MM.yyyy). */
        private String giristarihi;

        /** Sigortalının 4A sicil numarası. */
        private long sicilno;

        /** Sigortalının TC kimlik numarası. */
        private long tckimlikNo;
    }
}
