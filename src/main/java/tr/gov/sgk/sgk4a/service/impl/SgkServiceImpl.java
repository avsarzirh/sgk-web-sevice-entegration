package tr.gov.sgk.sgk4a.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tr.gov.sgk.sgk4a.model.dto.KullaniciBilgileri;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIseGirisParametre;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIstenCikisParametre;
import tr.gov.sgk.sgk4a.model.dto.response.*;
import tr.gov.sgk.sgk4a.service.SgkService;

// WSDL'den Üretilen İşe Giriş Sınıfları
import tr.gov.sgk.isegiris.tescil4a.ws.servisler.WSSgkIseGiris;
import tr.gov.sgk.isegiris.tescil4a.ws.servisler.Sgk4AIseGirisParametre;
import tr.gov.sgk.isegiris.tescil4a.ws.servisler.SigortaliIseGiris;
import tr.gov.sgk.isegiris.tescil4a.ws.servisler.TcKimliktenIseGirisSorParametre;

// WSDL'den Üretilen İşten Çıkış Sınıfları
import tr.gov.sgk.istencikis.tescil4a.ws.servisler.WSSgkIstenCikis;
import tr.gov.sgk.istencikis.tescil4a.ws.servisler.Sgk4AIstenCikisParametre;
import tr.gov.sgk.istencikis.tescil4a.ws.servisler.SigortaliIstenCikis;
import tr.gov.sgk.istencikis.tescil4a.ws.servisler.TcKimliktenIstenCikisSorParametre;

import java.util.stream.Collectors;

/**
 * SGK Servisi Gerçek Entegrasyon İmplementasyonu.
 * 'mvnw generate-sources' komutuyla üretilen WSDL stub sınıfları
 * kullanılmıştır.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@org.springframework.context.annotation.Profile("!demo")
public class SgkServiceImpl implements SgkService {

        // SgkCxfConfig sınıfında üretilen bean'ler inject edilir
        private final WSSgkIseGiris iseGirisPort;
        private final WSSgkIstenCikis istenCikisPort;

        // ==========================================
        // İŞE GİRİŞ METOTLARI
        // ==========================================

        @Override
        public SigortaliIseGirisIslemSonuclari iseGirisKaydet(Sgk4aIseGirisParametre parametre) {
                if (parametre.getSigortaliIseGirisListesi().size() > 10) {
                        throw new tr.gov.sgk.sgk4a.exception.SgkException(
                                        99, "Tek seferde en fazla 10 sigortalı için işe giriş bildirimi yapılabilir.");
                }

                // 1. Bizim DTO'muzu SGK Req Objelerine Mapliyoruz
                Sgk4AIseGirisParametre request = new Sgk4AIseGirisParametre();
                request.setKullaniciBilgileri(mapToIseGirisKullanici(parametre.getKullaniciBilgileri()));
                request.setAyniIsverenFarkliIsyeriNakil(parametre.getAyniIsverenFarkliIsyeriNakil());
                request.setNakilGeldigiIsyeriSicil(parametre.getNakilGeldigiIsyeriSicil());

                for (var s : parametre.getSigortaliIseGirisListesi()) {
                        SigortaliIseGiris sgkSigortali = new SigortaliIseGiris();
                        sgkSigortali.setTckimlikNo(s.getTckimlikNo());
                        sgkSigortali.setAd(s.getAd());
                        sgkSigortali.setSoyad(s.getSoyad());
                        sgkSigortali.setGiristarihi(s.getGiristarihi());
                        sgkSigortali.setSigortaliTuru(toShort(s.getSigortaliTuru()));
                        sgkSigortali.setGorevkodu(s.getGorevkodu());
                        sgkSigortali.setMeslekkodu(s.getMeslekkodu());
                        sgkSigortali.setCsgbiskolu(s.getCsgbiskolu());
                        sgkSigortali.setEskihukumlu(s.getEskihukumlu());
                        sgkSigortali.setOzurlu(s.getOzurlu());
                        sgkSigortali.setOgrenimkodu(s.getOgrenimkodu());
                        sgkSigortali.setMezuniyetbolumu(s.getMezuniyetbolumu());
                        sgkSigortali.setMezuniyetyili(toShort(s.getMezuniyetyili()));
                        sgkSigortali.setKismiSureliCalisiyormu(s.getKismiSureliCalisiyormu());
                        sgkSigortali.setKismiSureliCalismaGunSayisi(toShort(s.getKismiSureliCalismaGunSayisi()));

                        request.getSigortaliIseGirisListesi().add(sgkSigortali);
                }

                // 2. SOAP Çağrısı
                var response = iseGirisPort.ıseGirisKaydet(request);

                // 3. Bizim Response DTO'muza Mapliyoruz
                var sonuclar = response.getSigortaliIseGirisSonuc().stream()
                                .map(r -> SigortaliIseGirisIslemSonuclari.SigortaliIseGirisSonuc.builder()
                                                .islemSonucu(r.getIslemSonucu())
                                                .islemAciklamasi(r.getIslemAciklamasi())
                                                .adSoyad(r.getAdSoyad())
                                                .giristarihi(r.getIseGirisTarihi())
                                                .referansKodu(r.getReferansKodu())
                                                .sicilno(r.getSicilno())
                                                .tckimlikNo(r.getTcKimlikNo())
                                                .build())
                                .collect(Collectors.toList());

                return SigortaliIseGirisIslemSonuclari.builder()
                                .hataKodu(response.getHataKodu())
                                .hataAciklamasi(response.getHataAciklamasi())
                                .sigortaliIseGirisSonuc(sonuclar)
                                .build();
        }

        @Override
        public IseGirisListesi tckimlikNoileiseGirisSorgula(KullaniciBilgileri kullaniciBilgileri, long tcKimlikNo) {
                log.info("SOAP İsteği gönderiliyor: tckimlikNoileiseGirisSorgula TCKN={}", tcKimlikNo);

                // 1. Request Map
                TcKimliktenIseGirisSorParametre req = new TcKimliktenIseGirisSorParametre();
                req.setKullaniciBilgileri(mapToIseGirisKullanici(kullaniciBilgileri));
                req.setTcKimlikNo(tcKimlikNo);

                // 2. SOAP Call
                var response = iseGirisPort.tckimlikNoileiseGirisSorgula(req);

                // 3. Response Map
                var kayitlar = response.getIseGirisKayitlari().stream()
                                .map(r -> IseGirisListesi.SgkIseGirisKaydi.builder()
                                                .girisTarihi(r.getGirisTarihi())
                                                .idariParaCezasi(r.getIdariParaCezasi())
                                                .islemTarihi(r.getIslemTarihi())
                                                .istisnaKodu(r.getIstisnaKodu())
                                                .sicilno(r.getSicilno())
                                                .sigortaTuru(r.getSigortaTuru())
                                                .tckimlikNo(r.getTckimlikNo())
                                                .build())
                                .collect(Collectors.toList());

                return IseGirisListesi.builder()
                                .hatakodu(response.getHatakodu())
                                .hataAciklama(response.getHataAciklama())
                                .iseGirisKayitlari(kayitlar)
                                .build();
        }

        @Override
        public byte[] iseGirisPdfDokum(KullaniciBilgileri kullaniciBilgileri, long referansKodu) {
                log.info("SOAP İsteği gönderiliyor: iseGirisPdfDokum ReferansKodu={}", referansKodu);

                var response = iseGirisPort.ıseGirisPdfDokum(
                                mapToIseGirisKullanici(kullaniciBilgileri),
                                referansKodu);

                return response.getPdfByteArray();
        }

        // ==========================================
        // İŞTEN ÇIKIŞ METOTLARI
        // ==========================================

        @Override
        public SigortaliIstenCikisIslemSonuclari istenCikisKaydet(Sgk4aIstenCikisParametre parametre) {
                if (parametre.getSigortaliIstenCikisListesi().size() > 10) {
                        throw new tr.gov.sgk.sgk4a.exception.SgkException(
                                        99,
                                        "Tek seferde en fazla 10 sigortalı için işten çıkış bildirimi yapılabilir.");
                }

                Sgk4AIstenCikisParametre request = new Sgk4AIstenCikisParametre();
                request.setKullaniciBilgileri(mapToIstenCikisKullanici(parametre.getKullaniciBilgileri()));
                request.setNakilGidecegiIsyeriSicil(parametre.getNakilGidecegiIsyeriSicil());

                for (var s : parametre.getSigortaliIstenCikisListesi()) {
                        SigortaliIstenCikis sgkSigortali = new SigortaliIstenCikis();
                        sgkSigortali.setTckimlikNo(s.getTckimlikNo());
                        sgkSigortali.setAd(s.getAd());
                        sgkSigortali.setSoyad(s.getSoyad());
                        sgkSigortali.setIstenCikisTarihi(s.getIstenCikisTarihi());
                        sgkSigortali.setIstenCikisNedeni(s.getIstenCikisNedeni());
                        sgkSigortali.setMeslekkodu(s.getMeslekkodu());
                        sgkSigortali.setCsgbiskolu(s.getCsgbiskolu());

                        // Bulunduğumuz Dönem Map
                        if (s.getBulundugumuzDonem() != null) {
                                var bDonem = new tr.gov.sgk.istencikis.tescil4a.ws.servisler.BulundugumuzDonem();
                                bDonem.setBelgeturu(toShort(s.getBulundugumuzDonem().getBelgeturu()));
                                bDonem.setHakedilenucret(s.getBulundugumuzDonem().getHakedilenucret() != null
                                                ? s.getBulundugumuzDonem().getHakedilenucret()
                                                : 0.0);
                                bDonem.setPrimikramiye(s.getBulundugumuzDonem().getPrimikramiye() != null
                                                ? s.getBulundugumuzDonem().getPrimikramiye()
                                                : 0.0);
                                bDonem.setEksikgunsayisi(toShort(s.getBulundugumuzDonem().getEksikgunsayisi()));
                                bDonem.setEksikgunnedeni(toShort(s.getBulundugumuzDonem().getEksikgunnedeni()));
                                sgkSigortali.setBulundugumuzDonem(bDonem);
                        }

                        // Önceki Dönem Map
                        if (s.getOncekiDonem() != null) {
                                var oDonem = new tr.gov.sgk.istencikis.tescil4a.ws.servisler.OncekiDonem();
                                oDonem.setBelgeturu(toShort(s.getOncekiDonem().getBelgeturu()));
                                oDonem.setHakedilenucret(s.getOncekiDonem().getHakedilenucret() != null
                                                ? s.getOncekiDonem().getHakedilenucret()
                                                : 0.0);
                                oDonem.setPrimikramiye(s.getOncekiDonem().getPrimikramiye() != null
                                                ? s.getOncekiDonem().getPrimikramiye()
                                                : 0.0);
                                oDonem.setEksikgunsayisi(toShort(s.getOncekiDonem().getEksikgunsayisi()));
                                oDonem.setEksikgunnedeni(toShort(s.getOncekiDonem().getEksikgunnedeni()));
                                sgkSigortali.setOncekiDonem(oDonem);
                        }

                        request.getSigortaliIstenCikisListesi().add(sgkSigortali);
                }

                var response = istenCikisPort.ıstenCikisKaydet(request);

                var sonuclar = response.getSigortaliIstenCikisSonuc().stream()
                                .map(r -> SigortaliIstenCikisIslemSonuclari.SigortaliIstenCikisSonuc.builder()
                                                .adSoyad(r.getAdSoyad())
                                                .islemAciklamasi(r.getIslemAciklamasi())
                                                .islemSonucu(r.getIslemSonucu())
                                                .istenCikisTarihi(r.getIstenCikisTarihi())
                                                .isyeriSicil(r.getIsyeriSicil())
                                                .referansKodu(r.getReferansKodu())
                                                .sicilno(r.getSicilno())
                                                .tckimlikNo(r.getTcKimlikNo())
                                                .build())
                                .collect(Collectors.toList());

                return SigortaliIstenCikisIslemSonuclari.builder()
                                .hataKodu(response.getHataKodu())
                                .hataAciklamasi(response.getHataAciklamasi())
                                .sigortaliIstenCikisSonuc(sonuclar)
                                .build();
        }

        @Override
        public IstenCikisListesi tckimlikNoileistenCikisSorgula(KullaniciBilgileri kullaniciBilgileri,
                        long tcKimlikNo) {
                log.info("SOAP İsteği gönderiliyor: tckimlikNoileistenCikisSorgula TCKN={}", tcKimlikNo);

                TcKimliktenIstenCikisSorParametre req = new TcKimliktenIstenCikisSorParametre();
                req.setKullaniciBilgileri(mapToIstenCikisKullanici(kullaniciBilgileri));
                req.setTcKimlikNo(tcKimlikNo);

                var response = istenCikisPort.tckimlikNoileistenCikisSorgula(req);

                var kayitlar = response.getIstenCikisKayitlari().stream()
                                .map(r -> IstenCikisListesi.SgkIstenCikisKaydi.builder()
                                                .cikisTarihi(r.getCikisTarihi())
                                                .idariParaCezasi(r.getIdariParaCezasi())
                                                .islemTarihi(r.getIslemTarihi())
                                                .sicilno(r.getSicilno())
                                                .tckimlikNo(r.getTckimlikNo())
                                                .build())
                                .collect(Collectors.toList());

                return IstenCikisListesi.builder()
                                .hatakodu(response.getHatakodu())
                                .hataAciklama(response.getHataAciklama())
                                .istenCikisKayitlari(kayitlar)
                                .build();
        }

        @Override
        public byte[] istenCikisPdfDokum(KullaniciBilgileri kullaniciBilgileri, long referansKodu) {
                log.info("SOAP İsteği gönderiliyor: istenCikisPdfDokum ReferansKodu={}", referansKodu);

                var response = istenCikisPort.ıstenCikisPdfDokum(
                                mapToIstenCikisKullanici(kullaniciBilgileri),
                                referansKodu);

                return response.getPdfByteArray();
        }

        @Override
        public IstenCikisDonemHesaplamaSonucu istenCikisDonemVeGunSayisiBul(KullaniciBilgileri kullaniciBilgileri,
                        long tcKimlikNo, String istenCikisTarihi) {
                log.info("SOAP İsteği gönderiliyor: istenCikisDonemVeGunSayisiBul TCKN={}, Tarih={}", tcKimlikNo,
                                istenCikisTarihi);

                var response = istenCikisPort.ıstenCikisDonemVeGunSayisiBul(
                                mapToIstenCikisKullanici(kullaniciBilgileri),
                                tcKimlikNo,
                                istenCikisTarihi);

                return IstenCikisDonemHesaplamaSonucu.builder()
                                .tckimlikNo(response.getTckimlikNo())
                                .islemSonucu(response.getIslemSonucu())
                                .islemSonucAciklamasi(response.getIslemSonucAciklamasi())
                                .istenCikisTarihi(response.getIstenCikisTarihi())
                                .iseGirisTarihi(response.getIseGirisTarihi())
                                .bulundugumuzDonemBaslangicTarihi(response.getBulundugumuzDonemBaslangicTarihi())
                                .bulundugumuzDonemBitisTarihi(response.getBulundugumuzDonemBitisTarihi())
                                .bulundugumuzDonemGunSayisi(response.getBulundugumuzDonemGunSayisi())
                                .oncekiDonemBaslangicTarihi(response.getOncekiDonemBaslangicTarihi())
                                .oncekiDonemBitisTarihi(response.getOncekiDonemBitisTarihi())
                                .oncekiDonemGunSayisi(response.getOncekiDonemGunSayisi())
                                .build();
        }

        // ==========================================
        // Yardımcı Mapper Metotları
        // ==========================================

        private tr.gov.sgk.isegiris.tescil4a.ws.servisler.KullaniciBilgileri mapToIseGirisKullanici(
                        KullaniciBilgileri source) {
                var target = new tr.gov.sgk.isegiris.tescil4a.ws.servisler.KullaniciBilgileri();
                target.setKullaniciAdi(source.getKullaniciAdi());
                target.setIsyeriKodu(source.getIsyeriKodu());
                target.setSistemSifre(source.getSistemSifre());
                target.setIsyeriSifre(source.getIsyeriSifre());
                target.setIsyeriSicil(source.getIsyeriSicil());
                return target;
        }

        private tr.gov.sgk.istencikis.tescil4a.ws.servisler.KullaniciBilgileri mapToIstenCikisKullanici(
                        KullaniciBilgileri source) {
                var target = new tr.gov.sgk.istencikis.tescil4a.ws.servisler.KullaniciBilgileri();
                target.setKullaniciAdi(source.getKullaniciAdi());
                target.setIsyeriKodu(source.getIsyeriKodu());
                target.setSistemSifre(source.getSistemSifre());
                target.setIsyeriSifre(source.getIsyeriSifre());
                target.setIsyeriSicil(source.getIsyeriSicil());
                return target;
        }

        private short toShort(String value) {
                if (value == null || value.trim().isEmpty()) {
                        return 0;
                }
                try {
                        return Short.parseShort(value.trim());
                } catch (NumberFormatException e) {
                        log.warn("Sayı formatı hatalı, 0 varsayıldı: {}", value);
                        return 0;
                }
        }

        private short toShort(Short value) {
                return value != null ? value : 0;
        }
}
