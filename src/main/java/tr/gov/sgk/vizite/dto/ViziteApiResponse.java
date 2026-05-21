package tr.gov.sgk.vizite.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViziteApiResponse<T> {
    private boolean basarili;
    private int sonucKodu;
    private String sonucMesaji;
    private T veri;

    public static <T> ViziteApiResponse<T> success(T data) {
        return ViziteApiResponse.<T>builder()
                .basarili(true)
                .sonucKodu(0)
                .sonucMesaji("İşlem Başarılı")
                .veri(data)
                .build();
    }

    public static <T> ViziteApiResponse<T> success(T data, String mesaj) {
        return ViziteApiResponse.<T>builder()
                .basarili(true)
                .sonucKodu(0)
                .sonucMesaji(mesaj)
                .veri(data)
                .build();
    }

    public static <T> ViziteApiResponse<T> error(int sonucKodu, String mesaj) {
        return ViziteApiResponse.<T>builder()
                .basarili(false)
                .sonucKodu(sonucKodu)
                .sonucMesaji(mesaj)
                .veri(null)
                .build();
    }
}
