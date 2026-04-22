package tr.gov.sgk.sgk4a.exception;

import lombok.Getter;
import tr.gov.sgk.sgk4a.model.enums.SgkSonucKodu;

/**
 * SGK web servislerinden dönen hataları temsil eden özel exception sınıfı.
 */
@Getter
public class SgkException extends RuntimeException {

    private final SgkSonucKodu sonucKodu;

    public SgkException(SgkSonucKodu sonucKodu, String mesaj) {
        super(mesaj);
        this.sonucKodu = sonucKodu;
    }

    public SgkException(int kod, String mesaj) {
        super(mesaj);
        this.sonucKodu = SgkSonucKodu.fromKod(kod);
    }
}
