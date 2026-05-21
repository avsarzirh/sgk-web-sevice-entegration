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
public class OnayIptalRequest {

    @Valid
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    private ViziteKullaniciBilgileri kullaniciBilgileri;

    @NotBlank(message = "Medula Rapor ID boş olamaz")
    @Pattern(regexp = "^\\d{1,18}$", message = "Medula Rapor ID en fazla 18 haneli bir sayı olmalıdır")
    private String medulaRaporId;

    private String bildirimId;
}
