package tr.gov.sgk.sgk4a.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API'den dönen genel sarmalayıcı response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SgkApiResponse<T> {

    private int sonucKodu;
    private String sonucMesaj;
    private T data;

    public static <T> SgkApiResponse<T> success(T data) {
        return SgkApiResponse.<T>builder()
                .sonucKodu(0)
                .sonucMesaj("İşlem başarılı")
                .data(data)
                .build();
    }

    public static <T> SgkApiResponse<T> notFound() {
        return SgkApiResponse.<T>builder()
                .sonucKodu(1)
                .sonucMesaj("Kayıt bulunamadı")
                .build();
    }

    public static <T> SgkApiResponse<T> error(int kod, String mesaj) {
        return SgkApiResponse.<T>builder()
                .sonucKodu(kod)
                .sonucMesaj(mesaj)
                .build();
    }
}
