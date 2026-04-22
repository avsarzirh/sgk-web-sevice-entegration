package tr.gov.sgk.sgk4a.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PDF Döküm servislerinden dönen ortak cevap nesnesi.
 * Tablo 4.1.6.a.1: PdfDokumSonuc
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PdfDokumSonuc {

    /**
     * Hata kodu: 0, -1, -101
     */
    private int hatakodu;

    /**
     * Hata kodu -1 olduğunda dikkate alınır.
     */
    private String hataAciklama;

    /**
     * Bayt dizisi (PDF içeriği).
     */
    private byte[] pdfByteArray;
}
