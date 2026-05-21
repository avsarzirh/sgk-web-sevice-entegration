package tr.gov.sgk.vizite.util;

import java.util.HashMap;
import java.util.Map;

public class ViziteSonucMapper {

    private static final Map<String, String> MAPPINGS = new HashMap<>();

    static {
        // wsLogin (Giriş)
        MAPPINGS.put("wsLogin_0", "Login başarılı. 30 dakikalık token oluşturuldu.");
        MAPPINGS.put("wsLogin_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("wsLogin_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("wsLogin_103", "Şifre Boş Olamaz");
        MAPPINGS.put("wsLogin_105", "Kullanıcı Adı, Kullanıcı Kodu veya Şifre hatalı. Tekrar deneyin");

        // IsverenIletisimBilgileri
        MAPPINGS.put("IsverenIletisimBilgileri_0", "İşveren iletişim bilgileri başarıyla kaydedilmiştir.");
        MAPPINGS.put("IsverenIletisimBilgileri_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileri_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileri_104", "Token Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileri_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("IsverenIletisimBilgileri_201", "Cep Telefonu Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileri_202", "Eposta Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileri_210", "TC Kimlik Numarası Boş Olamaz");

        // IsverenIletisimBilgileriGoruntu
        MAPPINGS.put("IsverenIletisimBilgileriGoruntu_0", "Başarılı");
        MAPPINGS.put("IsverenIletisimBilgileriGoruntu_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileriGoruntu_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileriGoruntu_104", "Token Boş Olamaz");
        MAPPINGS.put("IsverenIletisimBilgileriGoruntu_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("IsverenIletisimBilgileriGoruntu_501", "Kayıt Bulunamadı.");

        // ManuelCalismazlikBildirimiGoruntu
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_0", "Başarılı");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_104", "Token Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_210", "TC Kimlik Numarası Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_501", "Kayıt Bulunamadı.");
        MAPPINGS.put("ManuelCalismazlikBildirimiGoruntu_901", "Girilen sigortalı bilgisi ilgili işyerinde çalışır görünmüyor.");

        // ManuelCalismazlikBildirimiSil
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_0", "Başarıyla Silinmiştir.");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_104", "Token Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_203", "ID Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_901", "Girilen sigortalı bilgisi ilgili işyerinde çalışır görünmüyor.");
        MAPPINGS.put("ManuelCalismazlikBildirimiSil_909", "Silinememiştir.");

        // ManuelCalismazlikBildirimiGiris
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_0", "Başarılı");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_104", "Token Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_204", "İşeBaşlamaTarihi Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_206", "NitelikDurumu Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_207", "RaporBaşlangıçTarihi Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_210", "TC Kimlik Numarası Boş Olamaz");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_301", "İşeBaşlamaTarihi formatınız doğru değil. Format (dd.mm.yyyy) olmalı");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_302", "RaporBaşlangıçTarihi formatınız doğru değil. Format (dd.mm.yyyy) olmalı");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_901", "Girilen sigortalı bilgisi ilgili işyerinde çalışır görünmüyor.");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_906", "Sigortalıya ait girilen tarih aralığında bildirim bulunmaktadır.");
        MAPPINGS.put("ManuelCalismazlikBildirimiGiris_907", "Başarısız");

        // OnayIptal
        MAPPINGS.put("OnayIptal_0", "Rapor Onayı İptal Edildi.");
        MAPPINGS.put("OnayIptal_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("OnayIptal_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("OnayIptal_104", "Token Boş Olamaz");
        MAPPINGS.put("OnayIptal_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("OnayIptal_205", "MedulaRaporId Boş Olamaz");
        MAPPINGS.put("OnayIptal_502", "Rapor bulunamadı");
        MAPPINGS.put("OnayIptal_904", "Rapor zaten onaylı değil");
        MAPPINGS.put("OnayIptal_905", "Raporun Ödemesi Yapılmış, Onay İptal Edilemez.");
        MAPPINGS.put("OnayIptal_908", "İşlem Tamamlanamadı");

        // OnayliRaporlarTarihile
        MAPPINGS.put("OnayliRaporlarTarihile_0", "Başarılı");
        MAPPINGS.put("OnayliRaporlarTarihile_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("OnayliRaporlarTarihile_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("OnayliRaporlarTarihile_104", "Token Boş Olamaz");
        MAPPINGS.put("OnayliRaporlarTarihile_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("OnayliRaporlarTarihile_208", "Tarih Boş Olamaz");
        MAPPINGS.put("OnayliRaporlarTarihile_209", "Tarih2 Boş Olamaz");
        MAPPINGS.put("OnayliRaporlarTarihile_303", "Tarih formatınız doğru değil. Format (dd.mm.yyyy) olmalı");
        MAPPINGS.put("OnayliRaporlarTarihile_304", "Tarih2 formatınız doğru değil. Format (dd.mm.yyyy) olmalı");
        MAPPINGS.put("OnayliRaporlarTarihile_503", "Sorguladığınız Tarih Aralığında Kayıt Bulunamadı.");

        // PersonelimDegildir
        MAPPINGS.put("PersonelimDegildir_0", "Başarılı");
        MAPPINGS.put("PersonelimDegildir_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("PersonelimDegildir_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("PersonelimDegildir_104", "Token Boş Olamaz");
        MAPPINGS.put("PersonelimDegildir_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("PersonelimDegildir_205", "MedulaRaporId Boş Olamaz");
        MAPPINGS.put("PersonelimDegildir_210", "TC Kimlik Numarası Boş Olamaz");
        MAPPINGS.put("PersonelimDegildir_211", "Vaka Boş Olamaz");
        MAPPINGS.put("PersonelimDegildir_402", "TC Kimlik Numarası Uzunluk Hatası.");
        MAPPINGS.put("PersonelimDegildir_403", "Vaka türü 1,2,3,4 olabilir");
        MAPPINGS.put("PersonelimDegildir_502", "Rapor bulunamadı");

        // RaporAramaKimlikNo
        MAPPINGS.put("RaporAramaKimlikNo_0", "Başarılı");
        MAPPINGS.put("RaporAramaKimlikNo_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("RaporAramaKimlikNo_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("RaporAramaKimlikNo_104", "Token Boş Olamaz");
        MAPPINGS.put("RaporAramaKimlikNo_105", "Kullanıcı Adı, Kullanıcı Kodu veya Şifre hatalı. Tekrar deneyin");
        MAPPINGS.put("RaporAramaKimlikNo_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("RaporAramaKimlikNo_210", "TC Kimlik Numarası Boş Olamaz");
        MAPPINGS.put("RaporAramaKimlikNo_910", "TC Kimlik Numaralı sigortalı bu işyerinde çalışmıyor");

        // RaporAramaTarihile
        MAPPINGS.put("RaporAramaTarihile_0", "Başarılı");
        MAPPINGS.put("RaporAramaTarihile_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("RaporAramaTarihile_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("RaporAramaTarihile_104", "Token Boş Olamaz");
        MAPPINGS.put("RaporAramaTarihile_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("RaporAramaTarihile_208", "Tarih Boş Olamaz");
        MAPPINGS.put("RaporAramaTarihile_303", "Tarih formatınız doğru değil. Format (dd.mm.yyyy) olmalı");

        // RaporOkunduKapat
        MAPPINGS.put("RaporOkunduKapat_0", "Rapor Başarıyla Kapatılmıştır.");
        MAPPINGS.put("RaporOkunduKapat_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("RaporOkunduKapat_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("RaporOkunduKapat_104", "Token Boş Olamaz");
        MAPPINGS.put("RaporOkunduKapat_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("RaporOkunduKapat_205", "MedulaRaporId Boş Olamaz");
        MAPPINGS.put("RaporOkunduKapat_902", "Rapor işyerine ait gözükmüyor.");
        MAPPINGS.put("RaporOkunduKapat_911", "Rapor Kapatılamamıştır.");

        // RaporOnay
        MAPPINGS.put("RaporOnay_0", "Başarılı");
        MAPPINGS.put("RaporOnay_101", "Kullanıcı Adı Boş Olamaz");
        MAPPINGS.put("RaporOnay_102", "Kullanıcı Kodu Boş Olamaz");
        MAPPINGS.put("RaporOnay_104", "Token Boş Olamaz");
        MAPPINGS.put("RaporOnay_106", "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.");
        MAPPINGS.put("RaporOnay_205", "MedulaRaporId Boş Olamaz");
        MAPPINGS.put("RaporOnay_206", "NitelikDurumu Boş Olamaz");
        MAPPINGS.put("RaporOnay_208", "Tarih Boş Olamaz");
        MAPPINGS.put("RaporOnay_210", "TC Kimlik Numarası Boş Olamaz");
        MAPPINGS.put("RaporOnay_211", "Vaka Boş Olamaz");
        MAPPINGS.put("RaporOnay_303", "Tarih formatınız doğru değil. Format (dd.mm.yyyy) olmalı");
        MAPPINGS.put("RaporOnay_401", "NitelikDurumu 0 veya 1 olmalıdır");
        MAPPINGS.put("RaporOnay_403", "Vaka türü 1,2,3,4 olabilir");
        MAPPINGS.put("RaporOnay_502", "Rapor bulunamadı");
        MAPPINGS.put("RaporOnay_601", "Girilen TC Kimlik Numarası Raporla Uyuşmuyor.");
        MAPPINGS.put("RaporOnay_801", "Girdiğiniz Tarih Günün Tarihinden Büyük Olamaz.");
        MAPPINGS.put("RaporOnay_802", "Girdiğiniz Tarih, Rapor Bitiş Tarihinden Büyük Olamaz.");
        MAPPINGS.put("RaporOnay_803", "Girdiğiniz Tarih, Poliklinik Tarihinden Küçük olamaz.");
        MAPPINGS.put("RaporOnay_804", "10 gün ve daha kısa süreli raporları tek seferde onaylanabilir.");
        MAPPINGS.put("RaporOnay_805", "Tarih Araligi En az 10 Gün Olmalıdır.");
        MAPPINGS.put("RaporOnay_806", "Raporun Kalan Suresi En Az 10 Gün Olmalıdır.");
    }

    public static String getMesaj(String metod, int sonucKodu, String varsayilanMesaj) {
        String key = metod + "_" + sonucKodu;
        String mesaj = MAPPINGS.get(key);
        if (mesaj != null) {
            return mesaj;
        }

        // Genel ortak hata kodları için fallback
        switch (sonucKodu) {
            case 101: return "Kullanıcı Adı Boş Olamaz";
            case 102: return "Kullanıcı Kodu Boş Olamaz";
            case 104: return "Token Boş Olamaz";
            case 106: return "Kullanıcı Adı, Kullanıcı Kodu, Token hatalı veya Token süresi dolmuştur. Tekrar token alınız.";
            case 205: return "MedulaRaporId Boş Olamaz";
            case 210: return "TC Kimlik Numarası Boş Olamaz";
            case 502: return "Rapor bulunamadı";
            case 901: return "Girilen sigortalı bilgisi ilgili işyerinde çalışır görünmüyor.";
        }

        return (varsayilanMesaj != null && !varsayilanMesaj.trim().isEmpty()) ? varsayilanMesaj : "Bilinmeyen Hata (Kod: " + sonucKodu + ")";
    }
}
