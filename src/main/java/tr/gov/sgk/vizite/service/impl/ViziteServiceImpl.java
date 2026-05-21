package tr.gov.sgk.vizite.service.impl;

import com.sgk.ws.vizite.model.ArrayOf932239748967665113NillableRaporAramaTarihleBean;
import com.sgk.ws.vizite.model.ArrayOf932239748967665113NillableRaporBean;
import com.sgk.ws.vizite.model.ArrayOf932239748967665113NillableIsverenIletisimBilgiBean;
import com.sgk.ws.vizite.model.ArrayOf932239748967665113NillableOnayliRaporlarTarihleBean;
import com.sgk.ws.vizite.model.ArrayOf932239748967665113NillableManuelCalismazlikBean;
import com.sgk.ws.vizite.bean.RaporAramaTarihleBean;
import com.sgk.ws.vizite.bean.RaporBean;
import com.sgk.ws.vizite.bean.IsverenIletisimBilgiBean;
import com.sgk.ws.vizite.bean.OnayliRaporlarTarihleBean;
import com.sgk.ws.vizite.bean.ManuelCalismazlikBean;
import com.sgk.ws.vizite.model.Cevap;
import com.sgk.ws.vizite.model.CevapLogin;
import com.sgk.ws.vizite.model.CevapRapor;
import com.service.ViziteGonder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tr.gov.sgk.vizite.dto.*;
import tr.gov.sgk.vizite.dto.response.RaporResponse;
import tr.gov.sgk.vizite.dto.response.OnayliRaporResponse;
import tr.gov.sgk.vizite.dto.response.ManuelCalismazlikResponse;
import tr.gov.sgk.vizite.service.ViziteService;
import tr.gov.sgk.vizite.util.ViziteModelMapper;
import tr.gov.sgk.vizite.util.ViziteSonucMapper;
import tr.gov.sgk.vizite.util.DateNormalizer;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ViziteServiceImpl implements ViziteService {

    private final ViziteGonder viziteClient;

    // Basit bir memory-cache: isyeriKodu -> wsToken
    private final Map<String, String> tokenCache = new ConcurrentHashMap<>();

    private String getWsToken(ViziteKullaniciBilgileri kullanici) {
        String isyeriKodu = kullanici.getIsyeriKodu();
        String token = tokenCache.get(isyeriKodu);
        
        if (token == null) {
            token = refreshWsToken(kullanici);
        }
        return token;
    }

    private String refreshWsToken(ViziteKullaniciBilgileri kullanici) {
        log.info("Vizite servisi için wsLogin çağrılıyor: İşyeri Kodu = {}", kullanici.getIsyeriKodu());
        CevapLogin loginResponse = viziteClient.wsLogin(
                kullanici.getKullaniciAdi(),
                kullanici.getIsyeriKodu(),
                kullanici.getIsyeriSifre()
        );

        if (loginResponse.getSonucKod() == 0) {
            String token = loginResponse.getWsToken();
            tokenCache.put(kullanici.getIsyeriKodu(), token);
            log.info("wsToken başarıyla alındı ve cache'lendi. İşyeri Kodu: {}", kullanici.getIsyeriKodu());
            return token;
        } else {
            log.error("wsLogin başarısız: {} - {}", loginResponse.getSonucKod(), loginResponse.getSonucAciklama());
            throw new RuntimeException("SGK wsLogin hatası: " + loginResponse.getSonucAciklama());
        }
    }

    @Override
    public ViziteApiResponse<?> login(ViziteKullaniciBilgileri kullanici) {
        try {
            log.info("Vizite servisi için wsLogin çağrılıyor: İşyeri Kodu = {}", kullanici.getIsyeriKodu());
            CevapLogin loginResponse = viziteClient.wsLogin(
                    kullanici.getKullaniciAdi(),
                    kullanici.getIsyeriKodu(),
                    kullanici.getIsyeriSifre()
            );

            if (loginResponse.getSonucKod() == 0) {
                String token = loginResponse.getWsToken();
                tokenCache.put(kullanici.getIsyeriKodu(), token);
                String successMsg = ViziteSonucMapper.getMesaj("wsLogin", 0, "Login başarılı.");
                return ViziteApiResponse.success(token, successMsg);
            } else {
                String errMsg = ViziteSonucMapper.getMesaj("wsLogin", loginResponse.getSonucKod(), loginResponse.getSonucAciklama());
                return ViziteApiResponse.error(loginResponse.getSonucKod(), errMsg);
            }
        } catch (Exception e) {
            log.error("Manuel wsLogin hatası: {}", e.getMessage());
            return ViziteApiResponse.error(-1, e.getMessage());
        }
    }

    @Override
    public ViziteApiResponse<?> raporAramaTarihile(RaporAramaTarihRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        
        CevapRapor response = callRaporAramaTarihile(request, token);
        
        // 106 Hatası: Token süresi dolmuş veya geçersiz
        if (response.getSonucKod() == 106) {
            log.warn("Token süresi dolmuş (106). Token yenileniyor...");
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callRaporAramaTarihile(request, token);
        }

        if (response.getSonucKod() == 0) {
            ArrayOf932239748967665113NillableRaporAramaTarihleBean array = response.getRaporAramaTarihleBeanArray();
            List<RaporAramaTarihleBean> raporlar = (array != null && array.getRaporAramaTarihleBean() != null) 
                    ? array.getRaporAramaTarihleBean() 
                    : Collections.emptyList();
            List<RaporResponse> mappedList = raporlar.stream()
                    .map(ViziteModelMapper::toResponse)
                    .collect(Collectors.toList());
            String successMsg = ViziteSonucMapper.getMesaj("RaporAramaTarihile", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(mappedList, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("RaporAramaTarihile", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callRaporAramaTarihile(RaporAramaTarihRequest request, String token) {
        return viziteClient.raporAramaTarihile(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                DateNormalizer.normalize(request.getTarih())
        );
    }

    @Override
    public ViziteApiResponse<?> raporAramaKimlikNo(RaporAramaKimlikNoRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        
        CevapRapor response = callRaporAramaKimlikNo(request, token);
        
        // 106 Hatası: Token süresi dolmuş veya geçersiz
        if (response.getSonucKod() == 106) {
            log.warn("Token süresi dolmuş (106). Token yenileniyor...");
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callRaporAramaKimlikNo(request, token);
        }

        if (response.getSonucKod() == 0) {
            ArrayOf932239748967665113NillableRaporBean array = response.getRaporBeanArray();
            List<RaporBean> raporlar = (array != null && array.getRaporBean() != null) 
                    ? array.getRaporBean() 
                    : Collections.emptyList();
            List<RaporResponse> mappedList = raporlar.stream()
                    .map(ViziteModelMapper::toResponse)
                    .collect(Collectors.toList());
            String successMsg = ViziteSonucMapper.getMesaj("RaporAramaKimlikNo", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(mappedList, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("RaporAramaKimlikNo", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callRaporAramaKimlikNo(RaporAramaKimlikNoRequest request, String token) {
        return viziteClient.raporAramaKimlikNo(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getTckNo()
        );
    }

    @Override
    public ViziteApiResponse<?> raporOnay(RaporOnayRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callRaporOnay(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callRaporOnay(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("RaporOnay", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("RaporOnay", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callRaporOnay(RaporOnayRequest request, String token) {
        return viziteClient.raporOnay(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getTckNo(),
                request.getVaka(),
                request.getMedulaRaporId(),
                request.getNitelikDurumu(),
                DateNormalizer.normalize(request.getTarih())
        );
    }

    @Override
    public ViziteApiResponse<?> personelimDegildir(PersonelimDegildirRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callPersonelimDegildir(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callPersonelimDegildir(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("PersonelimDegildir", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("PersonelimDegildir", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callPersonelimDegildir(PersonelimDegildirRequest request, String token) {
        return viziteClient.personelimDegildir(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getTckNo(),
                request.getVaka(),
                request.getMedulaRaporId()
        );
    }

    @Override
    public ViziteApiResponse<?> isverenIletisimBilgileri(IsverenIletisimBilgileriRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        Cevap response = callIsverenIletisimBilgileri(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callIsverenIletisimBilgileri(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("IsverenIletisimBilgileri", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("IsverenIletisimBilgileri", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private Cevap callIsverenIletisimBilgileri(IsverenIletisimBilgileriRequest request, String token) {
        return viziteClient.ısverenIletisimBilgileri(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getCepTel(),
                request.getEposta()
        );
    }

    @Override
    public ViziteApiResponse<?> isverenIletisimBilgileriGoruntu(ViziteKullaniciBilgileri request) {
        String token = getWsToken(request);
        CevapRapor response = callIsverenIletisimBilgileriGoruntu(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request);
            response = callIsverenIletisimBilgileriGoruntu(request, token);
        }

        if (response.getSonucKod() == 0) {
            ArrayOf932239748967665113NillableIsverenIletisimBilgiBean array = response.getIsverenIletisimBilgiBean();
            List<IsverenIletisimBilgiBean> list = (array != null && array.getIsverenIletisimBilgiBean() != null)
                    ? array.getIsverenIletisimBilgiBean()
                    : Collections.emptyList();
            String successMsg = ViziteSonucMapper.getMesaj("IsverenIletisimBilgileriGoruntu", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(list, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("IsverenIletisimBilgileriGoruntu", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callIsverenIletisimBilgileriGoruntu(ViziteKullaniciBilgileri request, String token) {
        return viziteClient.ısverenIletisimBilgileriGoruntu(
                request.getKullaniciAdi(),
                request.getIsyeriKodu(),
                token
        );
    }

    @Override
    public ViziteApiResponse<?> onayliRaporlarTarihile(OnayliRaporlarTarihRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callOnayliRaporlarTarihile(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callOnayliRaporlarTarihile(request, token);
        }

        if (response.getSonucKod() == 0) {
            ArrayOf932239748967665113NillableOnayliRaporlarTarihleBean array = response.getOnayliRaporlarTarihleBeanArray();
            List<OnayliRaporlarTarihleBean> list = (array != null && array.getOnayliRaporlarTarihleBean() != null)
                    ? array.getOnayliRaporlarTarihleBean()
                    : Collections.emptyList();
            List<OnayliRaporResponse> mappedList = list.stream()
                    .map(ViziteModelMapper::toResponse)
                    .collect(Collectors.toList());
            String successMsg = ViziteSonucMapper.getMesaj("OnayliRaporlarTarihile", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(mappedList, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("OnayliRaporlarTarihile", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callOnayliRaporlarTarihile(OnayliRaporlarTarihRequest request, String token) {
        return viziteClient.onayliRaporlarTarihile(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                DateNormalizer.normalize(request.getTarih1()),
                DateNormalizer.normalize(request.getTarih2())
        );
    }

    @Override
    public ViziteApiResponse<?> onaylIptal(OnayIptalRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callOnaylIptal(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callOnaylIptal(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("OnayIptal", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("OnayIptal", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callOnaylIptal(OnayIptalRequest request, String token) {
        return viziteClient.onaylIptal(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getMedulaRaporId(),
                request.getBildirimId() != null ? request.getBildirimId() : ""
        );
    }

    @Override
    public ViziteApiResponse<?> manuelCalismazlikBildirimiGiris(ManuelCalismazlikBildirimiGirisRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callManuelCalismazlikBildirimiGiris(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callManuelCalismazlikBildirimiGiris(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("ManuelCalismazlikBildirimiGiris", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("ManuelCalismazlikBildirimiGiris", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callManuelCalismazlikBildirimiGiris(ManuelCalismazlikBildirimiGirisRequest request, String token) {
        return viziteClient.manuelCalismazlikBildirimiGiris(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getTckNo(),
                DateNormalizer.normalize(request.getRaporBaslangicTarihi()),
                DateNormalizer.normalize(request.getIseBaslamaTarihi()),
                request.getNitelikDurumu()
        );
    }

    @Override
    public ViziteApiResponse<?> manuelCalismazlikBildirimiGoruntu(ManuelCalismazlikBildirimiGoruntuRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callManuelCalismazlikBildirimiGoruntu(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callManuelCalismazlikBildirimiGoruntu(request, token);
        }

        if (response.getSonucKod() == 0) {
            List<ManuelCalismazlikBean> list = new java.util.ArrayList<>();
            if (response.getManuelCalismazlikBean() != null && response.getManuelCalismazlikBean().getManuelCalismazlikBean() != null) {
                list.addAll(response.getManuelCalismazlikBean().getManuelCalismazlikBean());
            }
            List<ManuelCalismazlikResponse> mappedList = list.stream()
                    .map(ViziteModelMapper::toResponse)
                    .collect(Collectors.toList());
            String successMsg = ViziteSonucMapper.getMesaj("ManuelCalismazlikBildirimiGoruntu", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(mappedList, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("ManuelCalismazlikBildirimiGoruntu", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callManuelCalismazlikBildirimiGoruntu(ManuelCalismazlikBildirimiGoruntuRequest request, String token) {
        return viziteClient.manuelCalismazlikBildirimiGoruntu(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getTckNo()
        );
    }

    @Override
    public ViziteApiResponse<?> manuelCalismazlikBildirimiSil(ManuelCalismazlikBildirimiSilRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        CevapRapor response = callManuelCalismazlikBildirimiSil(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callManuelCalismazlikBildirimiSil(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("ManuelCalismazlikBildirimiSil", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("ManuelCalismazlikBildirimiSil", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private CevapRapor callManuelCalismazlikBildirimiSil(ManuelCalismazlikBildirimiSilRequest request, String token) {
        return viziteClient.manuelCalismazlikBildirimiSil(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getId(),
                request.getTckNo()
        );
    }

    @Override
    public ViziteApiResponse<?> raporOkunduKapat(RaporKapatRequest request) {
        String token = getWsToken(request.getKullaniciBilgileri());
        Cevap response = callRaporOkunduKapat(request, token);

        if (response.getSonucKod() == 106) {
            token = refreshWsToken(request.getKullaniciBilgileri());
            response = callRaporOkunduKapat(request, token);
        }

        if (response.getSonucKod() == 0) {
            String successMsg = ViziteSonucMapper.getMesaj("RaporOkunduKapat", 0, response.getSonucAciklama());
            return ViziteApiResponse.success(successMsg, successMsg);
        }

        String errMsg = ViziteSonucMapper.getMesaj("RaporOkunduKapat", response.getSonucKod(), response.getSonucAciklama());
        return ViziteApiResponse.error(response.getSonucKod(), errMsg);
    }

    private Cevap callRaporOkunduKapat(RaporKapatRequest request, String token) {
        return viziteClient.raporOkunduKapat(
                request.getKullaniciBilgileri().getKullaniciAdi(),
                request.getKullaniciBilgileri().getIsyeriKodu(),
                token,
                request.getMedulaRaporId()
        );
    }
}
