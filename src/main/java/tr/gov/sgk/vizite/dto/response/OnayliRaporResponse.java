package tr.gov.sgk.vizite.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnayliRaporResponse {
    private String tckimlikno;
    private String ad;
    private String soyad;
    private String medularaporid;
    private String raportakipno;
    private String raporsirano;
    private String polikliniktar;
    private String isbaskonttar;
    private String iskazasitarihi;
    private String vaka;
    private String vakaadi;
    private String vakaAciklama;
}
