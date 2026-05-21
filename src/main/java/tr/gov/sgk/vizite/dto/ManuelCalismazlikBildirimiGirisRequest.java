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
public class ManuelCalismazlikBildirimiGirisRequest {

    @Valid
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    private ViziteKullaniciBilgileri kullaniciBilgileri;

    @NotBlank(message = "TC Kimlik Numarası boş olamaz")
    @Pattern(regexp = "^\\d{11}$", message = "TC Kimlik Numarası 11 haneli bir sayı olmalıdır")
    private String tckNo;

    @NotBlank(message = "Rapor Başlangıç Tarihi boş olamaz")
    @Pattern(regexp = "^(?:\\d{2}\\.\\d{2}\\.\\d{4}|\\d{4}-\\d{2}-\\d{2}|\\d{2}-\\d{2}-\\d{4})(?:\\s+.*)?$", message = "Rapor Başlangıç Tarihi formatı dd.mm.yyyy veya yyyy-mm-dd olmalıdır")
    private String raporBaslangicTarihi;

    @NotBlank(message = "İşe Başlama Tarihi boş olamaz")
    @Pattern(regexp = "^(?:\\d{2}\\.\\d{2}\\.\\d{4}|\\d{4}-\\d{2}-\\d{2}|\\d{2}-\\d{2}-\\d{4})(?:\\s+.*)?$", message = "İşe Başlama Tarihi formatı dd.mm.yyyy veya yyyy-mm-dd olmalıdır")
    private String iseBaslamaTarihi;

    @NotBlank(message = "Nitelik durumu boş olamaz")
    @Pattern(regexp = "^[EH]$", message = "Nitelik durumu E(Evet - Çalıştı) veya H(Hayır - Çalışmadı) olmalıdır")
    private String nitelikDurumu;
}
