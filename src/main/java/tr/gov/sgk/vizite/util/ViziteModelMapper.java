package tr.gov.sgk.vizite.util;

import com.sgk.ws.vizite.bean.ManuelCalismazlikBean;
import com.sgk.ws.vizite.bean.OnayliRaporlarTarihleBean;
import com.sgk.ws.vizite.bean.RaporBean;
import com.sgk.ws.vizite.bean.RaporAramaTarihleBean;
import tr.gov.sgk.vizite.dto.response.ManuelCalismazlikResponse;
import tr.gov.sgk.vizite.dto.response.OnayliRaporResponse;
import tr.gov.sgk.vizite.dto.response.RaporResponse;
import tr.gov.sgk.vizite.model.RaporDurumu;
import tr.gov.sgk.vizite.model.VakaTuru;

public class ViziteModelMapper {

    public static RaporResponse toResponse(RaporBean bean) {
        if (bean == null) {
            return null;
        }
        return RaporResponse.builder()
                .tckimlikno(bean.getTCKIMLIKNO())
                .ad(bean.getAD())
                .soyad(bean.getSOYAD())
                .medularaporid(bean.getMEDULARAPORID())
                .raportakipno(bean.getRAPORTAKIPNO())
                .raporsirano(bean.getRAPORSIRANO())
                .polikliniktar(bean.getPOLIKLINIKTAR())
                .yatrapbastar(bean.getYATRAPBASTAR())
                .yatrapbittar(bean.getYATRAPBITTAR())
                .abastar(bean.getABASTAR())
                .abittar(bean.getABITTAR())
                .isbaskonttar(bean.getISBASKONTTAR())
                .dogumoncbastar(bean.getDOGUMONCBASTAR())
                .raporbittar(bean.getRAPORBITTAR())
                .iskazasitarihi(bean.getISKAZASITARIHI())
                .isverenebildirildigitarih(bean.getISVERENEBILDIRILDIGITARIH())
                .rapordurumu(bean.getRAPORDURUMU())
                .raporDurumuAciklama(RaporDurumu.getAciklamaByKod(bean.getRAPORDURUMU()))
                .bashekimonaytarihi(bean.getBASHEKIMONAYTARIHI())
                .vaka(bean.getVAKA())
                .vakaadi(bean.getVAKAADI())
                .vakaAciklama(VakaTuru.getAciklamaByKod(bean.getVAKA()))
                .tesiskodu(bean.getTESISKODU())
                .tesisadi(bean.getTESISADI())
                .arsiv(bean.getARSIV())
                .build();
    }

    public static RaporResponse toResponse(RaporAramaTarihleBean bean) {
        if (bean == null) {
            return null;
        }
        return RaporResponse.builder()
                .tckimlikno(bean.getTCKIMLIKNO())
                .ad(bean.getAD())
                .soyad(bean.getSOYAD())
                .medularaporid(bean.getMEDULARAPORID())
                .raportakipno(bean.getRAPORTAKIPNO())
                .raporsirano(bean.getRAPORSIRANO())
                .polikliniktar(bean.getPOLIKLINIKTAR())
                .yatrapbastar(bean.getYATRAPBASTAR())
                .yatrapbittar(bean.getYATRAPBITTAR())
                .abastar(bean.getABASTAR())
                .abittar(bean.getABITTAR())
                .isbaskonttar(bean.getISBASKONTTAR())
                .dogumoncbastar(bean.getDOGUMONCBASTAR())
                .iskazasitarihi(bean.getISKAZASITARIHI())
                .rapordurumu(bean.getRAPORDURUMU())
                .raporDurumuAciklama(RaporDurumu.getAciklamaByKod(bean.getRAPORDURUMU()))
                .vaka(bean.getVAKA())
                .vakaadi(bean.getVAKAADI())
                .vakaAciklama(VakaTuru.getAciklamaByKod(bean.getVAKA()))
                .tesiskodu(bean.getTESISKODU())
                .tesisadi(bean.getTESISADI())
                .arsiv(bean.getARSIV())
                .build();
    }

    public static OnayliRaporResponse toResponse(OnayliRaporlarTarihleBean bean) {
        if (bean == null) {
            return null;
        }
        return OnayliRaporResponse.builder()
                .tckimlikno(bean.getTCKIMLIKNO())
                .ad(bean.getAD())
                .soyad(bean.getSOYAD())
                .medularaporid(bean.getMEDULARAPORID())
                .raportakipno(bean.getRAPORTAKIPNO())
                .raporsirano(bean.getRAPORSIRANO())
                .polikliniktar(bean.getPOLIKLINIKTAR())
                .isbaskonttar(bean.getISBASKONTTAR())
                .iskazasitarihi(bean.getISKAZASITARIHI())
                .vaka(bean.getVAKA())
                .vakaadi(bean.getVAKAADI())
                .vakaAciklama(VakaTuru.getAciklamaByKod(bean.getVAKA()))
                .build();
    }

    public static ManuelCalismazlikResponse toResponse(ManuelCalismazlikBean bean) {
        if (bean == null) {
            return null;
        }
        String nitelikDurumuAciklama = null;
        if ("E".equalsIgnoreCase(bean.getNitelikDurumu())) {
            nitelikDurumuAciklama = "Evet - Çalıştı";
        } else if ("H".equalsIgnoreCase(bean.getNitelikDurumu())) {
            nitelikDurumuAciklama = "Hayır - Çalışmadı";
        }
        
        return ManuelCalismazlikResponse.builder()
                .id(bean.getID())
                .mesaj(bean.getMesaj())
                .tcKimlikNo(bean.getTcKimlikNo())
                .istenAyrTarih(bean.getIstenAyrTarih())
                .iseDonusTarih(bean.getIseDonusTarih())
                .islemTar(bean.getIslemTar())
                .adi(bean.getAdi())
                .soyadi(bean.getSoyadi())
                .nitelikDurumu(bean.getNitelikDurumu())
                .nitelikDurumuAciklama(nitelikDurumuAciklama)
                .nitelikBitisTarihi(bean.getNitelikBitisTarihi())
                .build();
    }
}
