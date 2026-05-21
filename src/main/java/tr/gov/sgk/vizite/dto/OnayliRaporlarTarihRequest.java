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
public class OnayliRaporlarTarihRequest {

    @Valid
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    private ViziteKullaniciBilgileri kullaniciBilgileri;

    @NotBlank(message = "Başlangıç tarihi boş bırakılamaz")
    @Pattern(regexp = "^(?:\\d{2}\\.\\d{2}\\.\\d{4}|\\d{4}-\\d{2}-\\d{2}|\\d{2}-\\d{2}-\\d{4})(?:\\s+.*)?$", message = "Başlangıç tarih formatı dd.mm.yyyy veya yyyy-mm-dd olmalıdır")
    private String tarih1;

    @NotBlank(message = "Bitiş tarihi boş bırakılamaz")
    @Pattern(regexp = "^(?:\\d{2}\\.\\d{2}\\.\\d{4}|\\d{4}-\\d{2}-\\d{2}|\\d{2}-\\d{2}-\\d{4})(?:\\s+.*)?$", message = "Bitiş tarih formatı dd.mm.yyyy veya yyyy-mm-dd olmalıdır")
    private String tarih2;
}
