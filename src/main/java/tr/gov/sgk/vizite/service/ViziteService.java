package tr.gov.sgk.vizite.service;

import tr.gov.sgk.vizite.dto.RaporAramaTarihRequest;
import tr.gov.sgk.vizite.dto.RaporAramaKimlikNoRequest;
import tr.gov.sgk.vizite.dto.RaporKapatRequest;
import tr.gov.sgk.vizite.dto.RaporOnayRequest;
import tr.gov.sgk.vizite.dto.PersonelimDegildirRequest;
import tr.gov.sgk.vizite.dto.IsverenIletisimBilgileriRequest;
import tr.gov.sgk.vizite.dto.OnayliRaporlarTarihRequest;
import tr.gov.sgk.vizite.dto.OnayIptalRequest;
import tr.gov.sgk.vizite.dto.ManuelCalismazlikBildirimiGirisRequest;
import tr.gov.sgk.vizite.dto.ManuelCalismazlikBildirimiGoruntuRequest;
import tr.gov.sgk.vizite.dto.ManuelCalismazlikBildirimiSilRequest;
import tr.gov.sgk.vizite.dto.ViziteApiResponse;
import tr.gov.sgk.vizite.dto.ViziteKullaniciBilgileri;

public interface ViziteService {
    
    ViziteApiResponse<?> login(ViziteKullaniciBilgileri kullanici);
    
    ViziteApiResponse<?> raporAramaTarihile(RaporAramaTarihRequest request);
    
    ViziteApiResponse<?> raporAramaKimlikNo(RaporAramaKimlikNoRequest request);
    
    ViziteApiResponse<?> raporOnay(RaporOnayRequest request);
    
    ViziteApiResponse<?> personelimDegildir(PersonelimDegildirRequest request);
    
    ViziteApiResponse<?> isverenIletisimBilgileri(IsverenIletisimBilgileriRequest request);
    
    ViziteApiResponse<?> isverenIletisimBilgileriGoruntu(ViziteKullaniciBilgileri request);
    
    ViziteApiResponse<?> onayliRaporlarTarihile(OnayliRaporlarTarihRequest request);
    
    ViziteApiResponse<?> onaylIptal(OnayIptalRequest request);
    
    ViziteApiResponse<?> manuelCalismazlikBildirimiGiris(ManuelCalismazlikBildirimiGirisRequest request);
    
    ViziteApiResponse<?> manuelCalismazlikBildirimiGoruntu(ManuelCalismazlikBildirimiGoruntuRequest request);
    
    ViziteApiResponse<?> manuelCalismazlikBildirimiSil(ManuelCalismazlikBildirimiSilRequest request);
    
    ViziteApiResponse<?> raporOkunduKapat(RaporKapatRequest request);
}
