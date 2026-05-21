package tr.gov.sgk.vizite.model;

import lombok.Getter;

@Getter
public enum VakaTuru {
    IS_KAZASI("1", "İş Kazası"),
    MESLEK_HASTALIGI("2", "Meslek Hastalığı"),
    HASTALIK("3", "Hastalık"),
    ANALIK("4", "Analık");

    private final String kod;
    private final String aciklama;

    VakaTuru(String kod, String aciklama) {
        this.kod = kod;
        this.aciklama = aciklama;
    }

    public static String getAciklamaByKod(String kod) {
        if (kod == null) {
            return null;
        }
        for (VakaTuru v : values()) {
            if (v.getKod().equals(kod.trim())) {
                return v.getAciklama();
            }
        }
        return kod;
    }
}
