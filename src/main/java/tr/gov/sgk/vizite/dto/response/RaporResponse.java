package tr.gov.sgk.vizite.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RaporResponse {
    private String tckimlikno;
    private String ad;
    private String soyad;
    private String medularaporid;
    private String raportakipno;
    private String raporsirano;
    private String polikliniktar;
    private String yatrapbastar;
    private String yatrapbittar;
    private String abastar;
    private String abittar;
    private String isbaskonttar;
    private String dogumoncbastar;
    private String raporbittar;
    private String iskazasitarihi;
    private String isverenebildirildigitarih;
    private String rapordurumu;
    private String raporDurumuAciklama;
    private String bashekimonaytarihi;
    private String vaka;
    private String vakaadi;
    private String vakaAciklama;
    private String tesiskodu;
    private String tesisadi;
    private String arsiv;
}
