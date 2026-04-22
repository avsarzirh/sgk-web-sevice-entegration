package tr.gov.sgk.sgk4a.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * İşten çıkış dönem ve gün sayısı hesaplama sonucu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IstenCikisDonemHesaplamaSonucu {

    private long tckimlikNo;
    private int islemSonucu;
    private String islemSonucAciklamasi;
    private String istenCikisTarihi;
    private String iseGirisTarihi;

    private String bulundugumuzDonemBaslangicTarihi;
    private String bulundugumuzDonemBitisTarihi;
    private int bulundugumuzDonemGunSayisi;

    private String oncekiDonemBaslangicTarihi;
    private String oncekiDonemBitisTarihi;
    private int oncekiDonemGunSayisi;
}
