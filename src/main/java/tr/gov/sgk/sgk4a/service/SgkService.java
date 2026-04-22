package tr.gov.sgk.sgk4a.service;

import tr.gov.sgk.sgk4a.model.dto.KullaniciBilgileri;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIseGirisParametre;
import tr.gov.sgk.sgk4a.model.dto.Sgk4aIstenCikisParametre;
import tr.gov.sgk.sgk4a.model.dto.response.IseGirisListesi;
import tr.gov.sgk.sgk4a.model.dto.response.IstenCikisDonemHesaplamaSonucu;
import tr.gov.sgk.sgk4a.model.dto.response.IstenCikisListesi;
import tr.gov.sgk.sgk4a.model.dto.response.SigortaliIseGirisIslemSonuclari;
import tr.gov.sgk.sgk4a.model.dto.response.SigortaliIstenCikisIslemSonuclari;

/**
 * SGK Web Servisleri (SOAP) ile haberleşecek temel servis arayüzü.
 */
public interface SgkService {

    /**
     * İşe Giriş Kaydetme (iseGirisKaydet) - En fazla 10 sigortalı
     */
    SigortaliIseGirisIslemSonuclari iseGirisKaydet(Sgk4aIseGirisParametre parametre);

    /**
     * TC Kimlik No ile İşe Giriş Sorgulama (tckimlikNoileiseGirisSorgula)
     */
    IseGirisListesi tckimlikNoileiseGirisSorgula(KullaniciBilgileri kullaniciBilgileri, long tcKimlikNo);

    /**
     * İşten Ayrılış Kaydetme (istenCikisKaydet) - En fazla 10 sigortalı
     */
    SigortaliIstenCikisIslemSonuclari istenCikisKaydet(Sgk4aIstenCikisParametre parametre);

    /**
     * TC Kimlik No ile İşten Ayrılış Sorgulama (tckimlikNoileistenCikisSorgula)
     */
    IstenCikisListesi tckimlikNoileistenCikisSorgula(KullaniciBilgileri kullaniciBilgileri, long tcKimlikNo);

    /**
     * İşe Giriş Yazdırma (iseGirisPdfDokum)
     */
    byte[] iseGirisPdfDokum(KullaniciBilgileri kullaniciBilgileri, long referansKodu);

    /**
     * İşten Ayrılış Yazdırma (istenCikisPdfDokum)
     */
    byte[] istenCikisPdfDokum(KullaniciBilgileri kullaniciBilgileri, long referansKodu);

    /**
     * İşten Ayrılış Dönem ve Gün Sayısı Hesaplama (ıstenCikisDonemVeGunSayisiBul)
     */
    IstenCikisDonemHesaplamaSonucu istenCikisDonemVeGunSayisiBul(KullaniciBilgileri kullaniciBilgileri, long tcKimlikNo,
            String istenCikisTarihi);
}
