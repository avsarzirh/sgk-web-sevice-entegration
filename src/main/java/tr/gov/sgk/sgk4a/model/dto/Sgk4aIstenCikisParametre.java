package tr.gov.sgk.sgk4a.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * İşten ayrılış kaydı için üst parametre nesnesi.
 * Tablo 4.1.7.a: Sgk4aIstenCikisParametre
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sgk4aIstenCikisParametre {

    /**
     * Her metod çağrımında zorunlu kullanıcı bilgileri.
     */
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    @Valid
    private KullaniciBilgileri kullaniciBilgileri;

    /**
     * İşten ayrılış yapılacak sigortalı listesi (en az 1, en fazla 10).
     * Tablo 4.1.7.a.1: SigortaliIstenCikis[]
     */
    @NotNull(message = "Sigortalı listesi zorunludur")
    @Size(min = 1, max = 10, message = "Sigortalı listesi en az 1, en fazla 10 kişi içerebilir")
    @Valid
    private List<SigortaliIstenCikis> sigortaliIstenCikisListesi;

    /**
     * İşten ayrılış nedeni 16 olan sigortalı varsa nakil gideceği işyeri sicil
     * numarası (26 hane).
     */
    @Size(max = 26, message = "Nakil gideceği işyeri sicil en fazla 26 haneli olabilir")
    private String nakilGidecegiIsyeriSicil;
}
