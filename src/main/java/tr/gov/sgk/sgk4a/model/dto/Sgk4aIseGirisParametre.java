package tr.gov.sgk.sgk4a.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * İşe giriş kaydı için üst parametre nesnesi.
 * Tablo 4.1.5.a: Sgk4aIseGirisParametre
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sgk4aIseGirisParametre {

    /**
     * Her metod çağrımında zorunlu kullanıcı bilgileri.
     */
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    @Valid
    private KullaniciBilgileri kullaniciBilgileri;

    /**
     * İşe giriş yapılacak sigortalı listesi (en az 1, en fazla 10).
     * Tablo 4.1.5.a.1: SigortaliIseGiris[]
     */
    @NotNull(message = "Sigortalı listesi zorunludur")
    @Size(min = 1, max = 10, message = "Sigortalı listesi en az 1, en fazla 10 kişi içerebilir")
    @Valid
    private List<SigortaliIseGiris> sigortaliIseGirisListesi;

    /**
     * Aynı işverenin farklı işyerine nakil durumu. 'E': Evet, 'H': Hayır
     * (varsayılan: H).
     */
    @NotBlank(message = "ayniIsverenFarkliIsyeriNakil boş olamaz")
    @Pattern(regexp = "[EH]", message = "ayniIsverenFarkliIsyeriNakil değeri 'E' veya 'H' olmalıdır")
    @Builder.Default
    private String ayniIsverenFarkliIsyeriNakil = "H";

    /**
     * Nakil geldiği işyeri sicil numarası (26 hane).
     * Zorunlu: ayniIsverenFarkliIsyeriNakil = 'E' ise.
     */
    @Size(max = 26, message = "Nakil geldiği işyeri sicil en fazla 26 haneli olabilir")
    private String nakilGeldigiIsyeriSicil;
}
