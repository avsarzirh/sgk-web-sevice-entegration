package tr.gov.sgk.vizite.model;

import lombok.Getter;

@Getter
public enum RaporDurumu {
    CALISIR("1", "Çalışır"),
    KONTROL("2", "Kontrol"),
    DEVAMI_VERILDI("3", "Devamı Verildi"),
    SEVKLI("4", "Sevkli"),
    HASTANE_KAPATTI("5", "Hastane Kapattı"),
    CALISIR_OLUP_CAKISMA_VAR("6", "Çalışır Olup Çakışma Var"),
    KONTROL_OLUP_CAKISMA_VAR("7", "Kontrol olup çakışma var"),
    MALULIYET_AZALTILABILIR_CALISIR("8", "Maluliyet Azaltılabilir çalışır"),
    MALULIYET_SEVK_CALISIR("9", "Maluliyet Sevk Çalışır"),
    ANALIK_DOGUM_ONCESI_CALISIR("10", "Analık Doğum Öncesi Çalışır"),
    ANALIK_DOGUM_ONCESI_CALISAMAZ("11", "Analık Doğum Öncesi Çalışamaz"),
    ANALIK_DOGUM_SONRASI("12", "Analık Doğum Sonrası"),
    MALULIYET_AZALTILIR_KONTROL("13", "Maluliyet Azaltılır Kontrol"),
    MALULIYET_SEVK_KONTROL("14", "Maluliyet Sevk Kontrol"),
    MALULIYET_AZALTILIR_KONTROL_DEVAM_VERILDI("15", "Maluliyet Azaltılır Kontrol Devam Verildi"),
    MALULIYET_SEVK_KONTROL_DEVAM_VERILDI("16", "Maluliyet Sevk Kontrol Devam Verildi");

    private final String kod;
    private final String aciklama;

    RaporDurumu(String kod, String aciklama) {
        this.kod = kod;
        this.aciklama = aciklama;
    }

    public static String getAciklamaByKod(String kod) {
        if (kod == null) {
            return null;
        }
        for (RaporDurumu r : values()) {
            if (r.getKod().equals(kod.trim())) {
                return r.getAciklama();
            }
        }
        return kod;
    }
}
