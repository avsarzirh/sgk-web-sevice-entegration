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
public class RaporOnayRequest {

    @Valid
    @NotNull(message = "Kullanıcı bilgileri zorunludur")
    private ViziteKullaniciBilgileri kullaniciBilgileri;

    @NotBlank(message = "TC Kimlik Numarası boş olamaz")
    @Pattern(regexp = "^\\d{11}$", message = "TC Kimlik Numarası 11 haneli olmalıdır")
    private String tckNo;

    @NotBlank(message = "Vaka türü boş olamaz")
    @Pattern(regexp = "^[1234]$", message = "Vaka türü 1(İş Kazası), 2(Meslek Hastalığı), 3(Hastalık) veya 4(Analık) olabilir")
    private String vaka;

    @NotBlank(message = "Medula Rapor ID boş olamaz")
    @Pattern(regexp = "^\\d{1,18}$", message = "Medula Rapor ID en fazla 18 haneli bir sayı olmalıdır")
    private String medulaRaporId;

    @NotBlank(message = "Nitelik Durumu boş olamaz")
    @Pattern(regexp = "^[01]$", message = "Nitelik durumu 0(Çalışmamıştır) veya 1(Çalışmıştır) olmalıdır")
    private String nitelikDurumu;

    @NotBlank(message = "Tarih alanı boş bırakılamaz")
    @Pattern(regexp = "^(?:\\d{2}\\.\\d{2}\\.\\d{4}|\\d{4}-\\d{2}-\\d{2}|\\d{2}-\\d{2}-\\d{4})(?:\\s+.*)?$", message = "Tarih formatı dd.mm.yyyy veya yyyy-mm-dd olmalıdır")
    private String tarih;
}
