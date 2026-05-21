package tr.gov.sgk.vizite.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IsverenIletisimBilgileriRequest {

    @Valid
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    private ViziteKullaniciBilgileri kullaniciBilgileri;

    @NotBlank(message = "Cep telefonu boş olamaz")
    @Pattern(regexp = "^\\d{11}$", message = "Cep telefonu 11 haneli bir sayı olmalıdır")
    private String cepTel;

    @NotBlank(message = "E-posta boş olamaz")
    @Email(message = "Geçersiz e-posta formatı")
    @Size(max = 50, message = "E-posta en fazla 50 karakter olabilir")
    private String eposta;
}
