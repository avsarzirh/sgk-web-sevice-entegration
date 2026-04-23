# SGK 4A Entegrasyon Modülü

## 📌 Projenin Amacı

Bu proje, Sosyal Güvenlik Kurumu'nun (SGK) sunduğu karmaşık yapılı SOAP tabanlı **4A Sigortalı İşe Giriş ve İşten Ayrılış Web Servisleri**'ni modern, güvenli ve kullanımı kolay bir **REST API**'ye (JSON tabanlı) dönüştürmeyi amaçlayan bir ara katman (middleware) uygulamasıdır. 

Şirketlerin İnsan Kaynakları (İK) ve Bordro yazılımlarının SGK sistemleriyle kolayca iletişim kurabilmesini sağlamak üzere Spring Boot ile geliştirilmiştir. Projenin temel hedefi; hassas SGK şifrelerini (Kullanıcı Adı, Sistem Şifresi, İşyeri Şifresi vb.) güvenli kurallarla yönetmek ve kurumların manuel SGK veri girişi operasyonlarını otomatikleştirerek insan hatası riskini sıfıra indirmektir.

---

## 🚀 Neler Yapılabilir?

Bu servis sayesinde kurumlarınızın HR süreçlerine dahil edebileceğiniz yetenekler aşağıda listelenmiştir:

### 1. SGK İşe Giriş Bildirgesi İşlemleri
- Çalışanların **İşe Giriş Bildirgelerinin** sistem üzerinden SGK'ya dijital olarak ve anında iletilmesi.
- SGK sisteminden dönen onay veya hata mesajlarının JSON formatında, anında arayüzlerinize (veya başka bir yazılıma) yansıtılması.
- İşe giriş referans numaralarının elde edilerek veritabanlarınıza kaydedilebilmesi.

### 2. SGK İşten Ayrılış Bildirgesi İşlemleri
- Personel işten ayrıldığında, ayrılış neden kodları ve tarihleri belirtilerek **İşten Ayrılış Bildirgesi** işlemlerinin anlık olarak yapılması.
- İşten çıkış işlemlerinin başarılı/başarısız durumlarının izlenmesi.

### 3. PDF Doküman Üretimi ve Yönetimi
- Başarılı olan işe giriş ve işten ayrılış bildirgelerinin resmi **PDF belgelerinin** sistem üzerinden indirilmesi.
- PDF belgelerinin belirlenen dizine (`sgk-pdf-output`) otomatik olarak kaydedilmesi ve gerektiğinde arşivlenebilmesi.

### 4. Güvenli Entegrasyon (Hardcoded Şifrelerden Arındırılmış)
- Açık kaynak kod içerisinde hassas SGK şifreleri (TCKN, işyeri kodu, vb.) barındırılmaz. Tüm kimlik bilgileri ortam değişkenleri (Environment Variables) yoluyla uygulama dışından projeye aktarılır.
- Dış sistemlerin (sizin diğer yazılımlarınızın) bu API'ye erişirken `X-API-KEY` doğrulaması üzerinden geçmesi sağlanır.

### 5. Swagger/OpenAPI ile Kolay Keşif ve Test
- Modern `Swagger UI` arayüzü sayesinde tüm uç noktaların (endpoints) dış dünyadan veya frontend (Örn: React, Vue, Angular) geliştiricileri tarafından bir tıkla test edilebilmesi.

---

## 🛠 Kullanılan Teknolojiler

- **Java 17 & Spring Boot 3.x:** Uygulamanın iskeleti ve REST servislerin sunulması.
- **Apache CXF JAX-WS:** SGK'nın SOAP web servislerine HTTP üzerinden güvenli çağrı yapmak ve WSDL belgelerinden Java sınıflarını (stub) otomatik oluşturmak için.
- **Spring Security:** API uç noktalarını (endpoints) yetkilendirmek için.
- **Lombok:** Boilerplate kodlardan kurtulmak için.
- **Swagger / OpenAPI 3:** API dokümantasyonu için.

## 🔗 Potansiyel Kullanım Senaryoları
- Kendi iç ERP (Kurumsal Kaynak Planlama) yazılımınız içinden tek butona basarak SGK işe giriş veya çıkış yapılması.
- Onboarding süreçlerinde yeni işe başlayan bir personelin ilgili bilgileri onaylandığında doğrudan arka planda bu servisin çağrılması ve sürecin insan müdahalesi olmadan tamamlanması.
- **Güvenli Test ve Portfolyo Gösterimi:** 
  - **Demo Modu (`active=demo`):** Gerçek SGK şifrelerine sahip olmayan geliştiricilerin gerçek sistemlere hiç dokunmadan; sahte JSON yanıtları ve "DEMO" damgalı PDF üretimleri ile mimariyi test edebilmelerini sağlar.
  - **Test Modu (`active=test`):** SGK'nın sağladığı **gerçek test sunucularına (`sgkt.sgk.gov.tr`)** istek atar. Kodun doğruluğunu gerçek servislerle ama test ortamında denemek için kullanılır.
  - **Canlı Mod (`active=prod`):** Doğrudan SGK'nın resmi üretim sunucularına bağlanır.

---
**Not:** Bu projenin geliştirilmesi için gerekli olan bilgiler ve kaynaklar "e.sgk.gov.tr" adresinden alınmıştır.
