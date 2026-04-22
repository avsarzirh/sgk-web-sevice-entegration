package tr.gov.sgk.sgk4a.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * TC Kimlik No veya tarih ile işten ayrılış sorgulama metodlarının cevabı.
 * Tablo 4.1.3.b: IstenCikisListesi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IstenCikisListesi {

    /**
     * Hata kodu: -1, 0, 1, -101
     */
    private int hatakodu;

    /**
     * Hata kodu -1 olduğunda dikkate alınır.
     */
    private String hataAciklama;

    /**
     * İşten ayrılış kayıtları listesi.
     * Tablo 4.1.3.b.1: SgkIstenCikisKaydi[]
     */
    private List<SgkIstenCikisKaydi> istenCikisKayitlari;

    // ========================= İç Sınıf =========================

    /**
     * Bir sigortalının işten ayrılış kaydı.
     * Tablo 4.1.3.b.1: SgkIstenCikisKaydi
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SgkIstenCikisKaydi {

        /** Sigortalının TC kimlik numarası (long). */
        private long tckimlikNo;

        /** Sigortalının 4A sicil numarası (long). */
        private long sicilno;

        /** İşten ayrılış tarihi (dd/MM/yyyy). */
        private String cikisTarihi;

        /** İşlem tarihi (dd/MM/yyyy). */
        private String islemTarihi;

        /** İdari para cezası — süresinde verilmediyse işleyen ceza tutarı. */
        private Double idariParaCezasi;
    }
}
