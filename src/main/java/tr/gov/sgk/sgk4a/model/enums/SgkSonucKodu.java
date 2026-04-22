package tr.gov.sgk.sgk4a.model.enums;

import lombok.Getter;

/**
 * SGK servislerinden dönen sonuç kodları.
 * Hata kodları:
 * -1 : Hata oluştu (hata açıklamasına bakınız)
 * 0 : İşlem başarılı / Kayıt bulundu
 * 1 : Kayıt bulunamadı (hata yok)
 * -101 : Sistem hatası oluştu, soap mesajını kuruma bildirin
 */
@Getter
public enum SgkSonucKodu {

    BASARILI(0, "İşlem başarılı / Kayıt bulundu"),
    KAYIT_YOK(1, "Kayıt bulunamadı"),
    HATA(-1, "Hata oluştu — hata açıklamasına bakınız"),
    SISTEM_HATASI(-101, "Sistem hatası oluştu, soap mesajını kuruma bildirin");

    private final int kod;
    private final String aciklama;

    SgkSonucKodu(int kod, String aciklama) {
        this.kod = kod;
        this.aciklama = aciklama;
    }

    /**
     * Gelen integer kod değerini enum karşılığına çevirir.
     * Bilinmeyen kodlar için HATA döner.
     */
    public static SgkSonucKodu fromKod(int kod) {
        for (SgkSonucKodu sonuc : values()) {
            if (sonuc.kod == kod) {
                return sonuc;
            }
        }
        return HATA;
    }

    /**
     * İşlemin başarılı olup olmadığını döner.
     */
    public boolean isBasarili() {
        return this == BASARILI;
    }

    /**
     * İşlemin gerçek bir hata içerip içermediğini döner (kayıt yok gerçek hata
     * sayılmaz).
     */
    public boolean isHata() {
        return this == HATA || this == SISTEM_HATASI;
    }
}
