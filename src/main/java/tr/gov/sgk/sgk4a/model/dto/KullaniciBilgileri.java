package tr.gov.sgk.sgk4a.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Her SOAP metod çağrımında zorunlu olarak gönderilmesi gereken kullanıcı bilgileri.
 * Tablo 4.1.1.a.1: KullaniciBilgileri
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KullaniciBilgileri {

    /**
     * 11 haneli kullanıcı adı (işveren TC kimlik no).
     */
    @NotBlank(message = "Kullanıcı adı boş olamaz")
    @Size(min = 11, max = 11, message = "Kullanıcı adı 11 haneli olmalıdır")
    private String kullaniciAdi;

    /**
     * 4 haneli işyeri kodu.
     */
    @NotBlank(message = "İşyeri kodu boş olamaz")
    private String isyeriKodu;

    /**
     * Sistem şifresi.
     */
    @NotBlank(message = "Sistem şifre boş olamaz")
    @ToString.Exclude
    private String sistemSifre;

    /**
     * İşyeri şifresi.
     */
    @NotBlank(message = "İşyeri şifre boş olamaz")
    @ToString.Exclude
    private String isyeriSifre;

    /**
     * 26 haneli işyeri sicil numarası.
     */
    @NotBlank(message = "İşyeri sicil boş olamaz")
    @Size(min = 26, max = 26, message = "İşyeri sicil 26 haneli olmalıdır")
    private String isyeriSicil;
}
