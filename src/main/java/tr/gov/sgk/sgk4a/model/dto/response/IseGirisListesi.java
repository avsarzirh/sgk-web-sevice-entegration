package tr.gov.sgk.sgk4a.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * TC Kimlik No veya tarih ile işe giriş sorgulama metodlarının cevabı.
 * Tablo 4.1.1.b: IseGirisListesi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IseGirisListesi {

    /**
     * Hata kodu:
     * -1 = Hata oluştu (hata açıklamasına bakınız)
     * 0 = Kayıt bulundu, hata yok
     * 1 = Kayıt bulunamadı, hata yok
     * -101 = Sistem hatası
     */
    private int hatakodu;

    /**
     * Hata kodu -1 olduğunda dikkate alınır.
     */
    private String hataAciklama;

    /**
     * İşe giriş kayıtları listesi.
     * Tablo 4.1.1.b.1: SgkIseGirisKaydi[]
     */
    private List<SgkIseGirisKaydi> iseGirisKayitlari;

    // ========================= İç Sınıf =========================

    /**
     * Bir sigortalının işe giriş kaydı.
     * Tablo 4.1.1.b.1: SgkIseGirisKaydi
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SgkIseGirisKaydi {

        /** Sigortalının TC kimlik numarası (long). */
        private long tckimlikNo;

        /** Sigortalının 4A sicil numarası (long). */
        private long sicilno;

        /** İşe giriş tarihi (dd/MM/yyyy). */
        private String girisTarihi;

        /**
         * Sigorta türü kodu ve açıklaması.
         * 0=Tüm Sigorta Kolları, 2=Yurtdışı işçi, 7=Çırak, 8=SGDP, 12=Yab.Uyrk., vb.
         */
        private String sigortaTuru;

        /** İstisna kodu (kullanıldıysa). */
        private String istisnaKodu;

        /** İşlem tarihi (dd/MM/yyyy). */
        private String islemTarihi;

        /** İdari para cezası — süresinde verilmediyse işleyen ceza tutarı. */
        private Double idariParaCezasi;
    }
}
