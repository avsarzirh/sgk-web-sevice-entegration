package tr.gov.sgk.vizite.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManuelCalismazlikBildirimiSilRequest {

    @Valid
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    private ViziteKullaniciBilgileri kullaniciBilgileri;

    @NotBlank(message = "Silinecek ID boş olamaz")
    @Pattern(regexp = "^\\d{1,18}$", message = "ID en fazla 18 haneli bir sayı olmalıdır")
    private String id;

    @NotBlank(message = "TC Kimlik Numarası boş olamaz")
    @Pattern(regexp = "^\\d{11}$", message = "TC Kimlik Numarası 11 haneli bir sayı olmalıdır")
    private String tckNo;
}
