package tr.gov.sgk.vizite.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViziteKullaniciBilgileri {
    
    @NotBlank(message = "Kullanıcı Adı boş olamaz")
    @Size(min = 11, max = 11, message = "Kullanıcı adı 11 haneli olmalıdır")
    private String kullaniciAdi;
    
    @NotBlank(message = "İşyeri Kodu boş olamaz")
    @Size(min = 1, max = 4, message = "İşyeri kodu en fazla 4 haneli olmalıdır")
    private String isyeriKodu;
    
    @NotBlank(message = "İşyeri Şifresi boş olamaz")
    @Size(min = 1, max = 36, message = "Şifre en fazla 36 karakter olabilir")
    @ToString.Exclude
    private String isyeriSifre;
}
