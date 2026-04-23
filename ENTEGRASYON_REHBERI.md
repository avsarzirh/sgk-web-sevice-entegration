# 🔌 3. Parti Yazılım (ERP/HR) Entegrasyon Rehberi

Dış sistemlerin (SAP, Logo, yerel İK yazılımları, özel CRM'ler vb.) bu mikroservise nasıl bağlanacağını, hangi prensipleri takip etmesi gerektiğini açıklayan teknik entegrasyon dokümanıdır.

---

## 1. Mimari Prensipler

Bu uygulama "Statik" değil, **"Dinamik ve Multi-Tenant"** bir yapıya sahiptir.
Bu ne demektir? Uygulama sizin yerinize şifre saklamaz (isteme bağlı olarak sabit `.env` ile çalıştırabilirsiniz ancak mecburi değildir). Diğer İK yazılımınız, SGK sunucularına bir bildirge atacağı zaman;
1. Şirketin geçerli SGK kurum şifrelerini anlık olarak kendi veritabanından çeker.
2. Bu şifreleri işe girecek personelin verileri ile birlikte tek bir **JSON Gövdesi (Body)** içerisinde paketleyerek bizim uygulamamıza (`POST /api/sgk/ise-giris`) fırlatır.
3. Uygulamamız o şifreleri alıp devlete iletir, işlemi yapar ve size standartlaştırılmış taze bir JSON sonucu (veya referans numarasını) geri döner.

> ℹ️ **Ortam Bilgisi:** Uygulama `demo` (sahte veri), `test` (SGK test sunucuları) veya `prod` (canlı ortam) modlarında çalışabilir. Entegrasyon aşamasında `test` modunun kullanılması önerilir.

---

## 2. API Güvenliği (X-API-KEY)

İnsan Kaynakları (İK) yazılımınızın bizim uygulamamız ile haberleşebilmesi için, gönderdiği **HER** HTTP isteğinin başlığında (Header) şifre olmak zorundadır.

* **Header Adı:** `X-API-KEY`
* **Değeri:** Kurulum esnasında kendi belirlediğiniz ve uygulamanıza atadığınız şifredir. 

> 💡 **Kendi API Anahtarınızı Oluşturun!**
> Bu mikroservisi kendi sunucunuza kurarken `.env` dosyanızda veya sistem ortam değişkenlerinizde (Environment Variables) **`SGK_API_KEY=kendi-super-gizli-sifreniz-12345`** şeklinde kendi karmaşık güvenlik anahtarınızı tanımlayabilirsiniz. Böylece arayüzünüz veya İK yazılımınız aynı `X-API-KEY` değerini göndermediği sürece sizin sunucunuzdaki uygulamaya **hiç kimse erişemez**. (Herhangi bir ayar yapmazsanız varsayılan değer olan `sgk-api-key-default-123` kabul edilir).

Eğer bu şifre gönderilmezse sistem gelen isteği SGK'ya hiç ulaştırmadan `401 Unauthorized` mantığıyla reddedecektir.

---

## 3. Örnek Entegrasyon (İşe Giriş Bildirgesi)

Dış yazılımınızdan bizim sistemimize atılacak standart bir HTTP Post (cURL) örneği şu şekildedir:

### Endpoint
`POST http://sunucu-ipadresiniz:8080/api/sgk/ise-giris`

### Giden İstek Örneği (Request)
Dış yazılımın (sizin İK programınızın) hazırlayacağı JSON paketi:

```json
{
  "kullaniciBilgileri": {
    "kullaniciAdi": "123456",
    "isyeriKodu": "7890",
    "sistemSifre": "Sifre123",
    "isyeriSifre": "Isy123",
    "isyeriSicil": "3412345678900001"
  },
  "ayniIsverenFarkliIsyeriNakil": "H",
  "nakilGeldigiIsyeriSicil": "",
  "sigortaliIseGirisListesi": [
    {
      "tckimlikNo": 11111111111,
      "ad": "AHMET",
      "soyad": "YILMAZ",
      "giristarihi": "01.01.2024",
      "sigortaliTuru": "1",
      "meslekkodu": "1111.00",
      "kismiSureliCalisiyormu": "H"
    }
  ]
}
```

### Dönen Yanıt Örneği (Response)
Uygulamamız dış İK yazılımınıza SGK'nın kompleks SOAP mesajlarını aşağıdaki gibi modern bir JSON olarak geri çevirir:

```json
{
  "success": true,
  "data": {
    "hataKodu": 0,
    "hataAciklamasi": "İşlem Başarılı",
    "sigortaliIseGirisSonuc": [
      {
        "islemSonucu": 1,
        "islemAciklamasi": "BAŞARILI",
        "referansKodu": 8274389274,
        "adSoyad": "AHMET YILMAZ",
        "giristarihi": "01.01.2024",
        "sicilno": 9999999999999,
        "tckimlikNo": 11111111111
      }
    ]
  },
  "error": null
}
```
> İK yazılımınız yukarıdaki yanıtı aldığında `referansKodu` değerini çalışan veritabanına kaydetmelidir (ileride PDF dökümü bu numarayla alınacaktır).

---

## 4. PDF (Resmi Döküm) Belgelerinin Alınması

Sistem, işe giriş/çıkış sonrası barkodlu SGK evraklarını Byte dizisi (Binary) olarak iletme özelliğine sahiptir. İK yazılımlarınız, yöneticinin "Belgeyi İndir" butonuna bastığını algıladığında yine sistemimize bir istek atar.

### Endpoint
`POST http://sunucu-ipadresiniz:8080/api/sgk/ise-giris/pdf/{referansKodu}`

Gövdeye yine `kullaniciBilgileri`'ni barındıran basit bir JSON atılır. Karşılığında bizim sunucumuz, tarayıcıda doğrudan indirmeyi tetikleyecek (`application/pdf`) byte uzantısını dış yazılıma geri teslim eder.

---

## Özet Olarak Yazılımcılara Tavsiye
Her işleme başlarken bir HTTP Client kütüphanesi (Örn: Axios, OkHttp, Guzzle) ayarlayın. Bütün isteklere standart Header olarak `X-API-KEY`'i gömün ve atacağınız POST verilerinizin gövdesine (body) her daim `kullaniciBilgileri` ağacını dahil edin. Gerisini SGK uygulamamız kusursuzca halledecektir.

---
**Not:** Bu projenin geliştirilmesi için gerekli olan bilgiler ve kaynaklar "e.sgk.gov.tr" adresinden alınmıştır.
