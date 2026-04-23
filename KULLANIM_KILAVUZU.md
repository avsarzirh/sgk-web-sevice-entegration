# 📖 SGK 4A Entegrasyon Modülü - Kullanım Kılavuzu

Bu belge, projeyi bilgisayarınıza nasıl indirip çalıştıracağınızı, SGK uç noktalarını nasıl test edeceğinizi ve entegrasyon prensiplerini açıklamaktadır.

---

## 1️⃣ Projeyi İndirme ve Çalıştırma

Projeyi bilgisayarınıza klonlamak (indirmek) için komut satırını (Terminal / CMD) açarak aşağıdaki komutları girin:

```bash
git clone https://github.com/KULLANICI_ADINIZ/sgk-4a-integration.git
cd sgk-4a-integration
```

Projeyi derlemek ve başlatmak için klasör içerisinde barınan Maven Wrapper (`mvnw`) aracını kullanın:

**Windows Kullanıcıları İçin:**
```cmd
.\mvnw clean install
.\mvnw spring-boot:run
```

**Mac / Linux Kullanıcıları İçin:**
```bash
./mvnw clean install
./mvnw spring-boot:run
```

Terminalde uygulamanın **8080** portunda (standart port) ayağa kalktığını gösteren `Started SgkWebServerApplication` yazısını göreceksiniz. Uygulamanın hangi modda kalktığını `The following 1 profile is active:` şeklinde beliren logdan görebilirsiniz.

---

## 2️⃣ Modlar Arası Geçiş (Demo ve Gerçek SGK Modları)

Uygulamanız iki farklı profilde (modda) çalışmaktadır. İlgili yapılandırmayı `src/main/resources/application.yml` dosyasından seçebilirsiniz.

### A. Demo Modu (Kurulum ve Portfolyo Test Kapsamı İçin Önerilen)
Gerçek SGK sunucularına asla istek atılmaz; tamamen "demo ve portfolyo sunumu" maksatlıdır. İnsanlar, hiçbir geçerli şifre olmadan sistemin saniyesinde JSON üretmesini veya sahte **demo pdf** damgalı belgeler dökmesini sıfır riskle test edebilirler.
> **Aktif Etmek İçin:** `active: demo`

### B. Test Modu (Gerçek Test Sunucuları)
Uygulamanın SGK tarafından sağlanan **gerçek test ortamına (`sgkt.sgk.gov.tr`)** bağlandığı moddur. Gerçek bir web servisine istek atılır ancak işlemler test sunucularında gerçekleşir.
> **Aktif Etmek İçin:** `active: test`

### C. Gerçek (Prod) Modu (Canlı Sistem Kullanımı)
Uygulamanın resmi olarak SGK'nın canlı sunucularına (`uyg.sgk.gov.tr`) bağlanacağı asıl moddur.
> **Aktif Etmek İçin:** `active: prod` veya satırı boş bırakın. Gerçek hata mesajları ve gerçek işlemler devreye girecektir.

---

## 3️⃣ Şifre Mimarisi ve Dış Sistem (ERP) Entegrasyonu

Bu proje, güçlü bir **Multi-Tenant (Çoklu Şirket) Mikroservis Ara Katmanı** prensibine dayanır. Bu yüzden şifre yönetimi noktasında oldukça dinamiktir; sadece kendi ihtiyaç sınırlarınıza değil kurumsal ölçekte dış yazılımlara da mükemmel cevap verebilir.

Ana dizinde referans olarak bir `.env.example` dosyası bulunur, ancak tek kullanımlık olmak zorunda değilsiniz:

* **Senaryo A (Merkezi/Sabit Şifre Kullanımı):** 
Uygulamayı tek bir firmanın sunucusunda kuracaksanız, `.env.example` adını sıfırdan `.env` olarak değiştirerek sabit kurum şifrelerini içerisine işleyebilirsiniz. Dosya `.gitignore` korumalı olduğundan şifreler asla GitHub'a sızmaz.
* **Senaryo B (Dinamik ERP/API Entegrasyon Kullanımı - Önerilen):** 
Sistemi farklı firmalar için barındırıyorsanız `.env` dosyasına ihtiyacınız yoktur. Kendi ERP/İK yazılımlarınızı bu servise bağlarken (Örn: İşe giriş isteği atarken) yazılımınız, `KullaniciBilgileri` objesine o ana ait istenen SGK kurum şifrelerini paketler ve HTTP İsteği içerisine gömerek postalar. Uygulamamız kendisine dışarıdan gelen bu farklı şifreleri alarak sadece o anki işleme mahsus kullanıp SGK'ya köprü vazifesi görür (şifreler sisteme yazılmaz/tutulmaz).

> 💡 **DİKKAT (API GÜVENLİĞİ): Kendi API Anahtarınızı Belirleyebilirsiniz!**
> Bu mikroservise dışarıdan yetkisiz kişilerin istek atmasını engellemek için, sistemi kurarken bilgisayarınızın ortam değişkenlerine veya `.env` içerisine **`SGK_API_KEY=benim-özel-şifrem`** şeklinde bir değer atayabilirsiniz. O saatten sonra, HTTP yetkilendirme başlığında (Header) `X-API-KEY: benim-özel-şifrem` taşımayan hiçbir yazılım uygulamanıza dokunamaz. (Atanmazsa `sgk-api-key-default-123` varsayılır).

---

## 4️⃣ Uygulamayı Kullanma ve Test Etme

Sistemi dışarıdan çağırmadan test etmenin **iki** farklı yolu bulunmaktadır:

### Yöntem 1: Projeye Entegre Kendi Web Arayüzümüz (Önerilen)
Uygulamayı çalıştırdıktan sonra doğrudan kendi geliştirdiğimiz hazır web arayüzüne (Frontend) erişerek işlemleri test edebilirsiniz. Swagger veya Postman gibi teknik detaylarda boğulmadan doğrudan kullanıma hazır ekranı açmak için tarayıcınızda şu adrese gidin:

> 🌐 **Uygulama Arayüzü:** [http://localhost:8080/](http://localhost:8080/) VEYA [http://localhost:8080/index.html](http://localhost:8080/index.html)

Bu ekranda İşe Giriş, İşten Çıkış ve form doldurma işlemlerini görsel bir şekilde yapabilir, arka plandaki servisimizin hızını bizzat test edebilirsiniz. Ayrıca işlem sonucunda oluşan PDF'leri de doğrudan bu ekrandan indirebilirsiniz. Test kuralları için bulunduğunuz Moda (Demo/Prod) lütfen dikkat ediniz (Bkz: Aşağıdaki Dikkat Edilecekler kısmı).

### Yöntem 2: Geliştiriciler İçin API Test Ekranı (Swagger)
Eğer sistemin sadece arka plandaki uç noktalarını (Endpoints) test etmek ve JSON kod yapılarını incelemek isteyen bir yazılımcı iseniz, uygulamaya gömülü gelen **Swagger UI** arabirimini kullanabilirsiniz:

> 🌐 **Swagger Arayüzü:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### İstek Gönderirken Dikkat Edilecekler
Swagger içeresindeki menülerden dilediğiniz Endpoint'i (Örn: `/api/sgk/ise-giris`) genişletip sağ üstteki **Try it out** butonuna basarak JSON test edebilirsiniz. Test sonuçları bulunduğunuz moda göre devasa bir fark gösterir:

🔸 **Demo Modundayken:**
Göndereceğiniz TC numarası, isim listesi ya da SGK şifresi parametrelerinin içinin **hiçbir önemi yoktur**. İşlemi yormamak için rastgele doldurarak `Execute` yapabilirsiniz. Sistem her zaman size SGK kalitesinde geçerli başarılı JSON'lar (`S`) üretecektir.

🔸 **Test Modundayken:**
SGK'nın test sunucularına gerçek istekler gider. Belirttiğiniz şifrelerin SGK test ortamında geçerli olması gerekir.

🔸 **Gerçek (Prod) Modundayken:**
> [!CAUTION]
> Gerçek moddayken, `KullaniciBilgileri` json kalıbına gerçek bir kurum şifresi girmek ve sigortalı alanlarına (TC vs.) birebir gerçek iş değerleri doldurmak **ZORUNDASINIZ**. Girdiğiniz o değerler doğrudan Sosyal Güvenlik Kurumu onay sistemine **iletişime sokulur**. Yanlış girerseniz `Geçersiz Kimlik Bilgileri` hataları alırsınız!

### PDF Dökümü Elde Etme
- `/api/sgk/ise-giris/pdf/{referansKodu}` Endpoint'ini denediğinizde `Execute` işleminin ardından tarayıcınıza anında geçerli bir `.pdf` dosyası düşecektir.
- Ek olarak makineniz üzerinden de indirmeler yedeklenmektedir. O dökümleri yerel/sunucu bilgisayarınızın ana dizinindeki `sgk-pdf-output` içerisine otomatik atılmış halde bulabilirsiniz.
  - **Demo:** Rastgele referans no yazsanız da damgalı "SAHTE" bir belge indirilir.
  - **Gerçek:** Sadece az evvel işe aldığınız ve devlette onaylanan referans kodlarına ait "BARKODLU/RESMİ" evraklar indirilir.

💡 **İyi Geliştirmeler ve Testler Dileriz!** 
Uygulamayı dilediğiniz ERP veya İK yazılımlarınıza JSON tabanlı bu hafif mikroservis sayesinde hızlıca dahil edebilirsiniz.

---
**Not:** Bu projenin geliştirilmesi için gerekli olan bilgiler ve kaynaklar "e.sgk.gov.tr" adresinden alınmıştır.
