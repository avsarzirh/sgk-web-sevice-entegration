package tr.gov.sgk.vizite.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManuelCalismazlikResponse {
    private String id;
    private String mesaj;
    private String tcKimlikNo;
    private String istenAyrTarih;
    private String iseDonusTarih;
    private String islemTar;
    private String adi;
    private String soyadi;
    private String nitelikDurumu;
    private String nitelikDurumuAciklama;
    private String nitelikBitisTarihi;
}
