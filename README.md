# Yazılım Test Mühendisliği API Regresyon Testi Projesi

Bu proje, Yazılım Test Mühendisliği dersi proje ödevi için geliştirilmiş; **Java**, **Maven**, **JUnit 5** ve **Rest Assured** kütüphanelerini kullanan, modern yazılım test mühendisliği pratiklerini (best-practices) barındıran otomatik bir API regresyon testi paketidir.

---

## 🚀 Proje Mimarisi ve Uygulanan Test Mühendisliği Pratikleri

Proje, sadece basit API çağrımları yapmak yerine, kurumsal test otomasyon projelerinde uygulanan mimari desenleri sergileyecek şekilde tasarlanmıştır:

1. **Request / Response Specifications (Kapsülleme ve DRY Prensibi):**
   - API'nin Base URI, Header ve Content-Type bilgileri tek bir `RequestSpecification` nesnesinde toplanmıştır.
   - Response süre doğrulaması (Response Time < 2000 ms) gibi ortak kontroller `ResponseSpecification` ile merkezileştirilmiştir. Böylece kod tekrarlarının (DRY - Don't Repeat Yourself) önüne geçilmiştir.
2. **POJO & Serialization/Deserialization (Tip Güvenli Veri Transferi):**
   - API istek ve yanıt gövdeleri (Payload) harita (Map) veya ham metin yerine Java POJO (Plain Old Java Object) sınıfları (`CreatePostRequest`, `CreatePostResponse`, `PostResponse`) ile yönetilmiştir.
   - Bu sayede JSON-Java nesne dönüşümleri Jackson kütüphanesi ile otomatik olarak gerçekleştirilmekte, testlerin bakım maliyeti düşürülmekte ve tip güvenliği sağlanmaktadır.
3. **Rest Assured & JUnit 5 Hibrit Doğrulamaları:**
   - Testlerde hem Rest Assured'un dahili Hamcrest matchers (`equalTo`, `notNullValue`, `lessThan`, `containsString`) doğrulamaları hem de JUnit 5'in `assertEquals` ve `assertNotNull` metodları hibrit olarak kullanılmıştır.
4. **Akıllı Loglama (Conditional & All Logging):**
   - Test koşumunda giden tüm istek detayları terminalde loglanırken, yanıt detayları sadece testin başarısız olması durumunda (`RestAssured.enableLoggingOfRequestAndResponseIfValidationFails()`) detaylıca loglanır. Bu sayede başarılı koşumlarda terminal temiz kalırken, hata durumlarında hata tespiti (root-cause analysis) saniyeler sürer.

---

## 📁 Proje Klasör Yapısı

```text
.
├── pom.xml                                                     # Maven bağımlılıkları ve eklentileri (Rest Assured, JUnit 5, Jackson)
├── Sunum_Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.md      # Ders sunum dosyası (Markdown formatında)
└── src
    └── test
        └── java
            └── com
                └── testproject
                    ├── JsonPlaceholderApiTest.java             # Ana test sınıfı (GET ve POST senaryoları)
                    └── model
                        ├── CreatePostRequest.java              # POST isteği için POJO (Java -> JSON)
                        ├── CreatePostResponse.java             # POST yanıtı için POJO (JSON -> Java)
                        └── PostResponse.java                   # GET yanıtı için POJO (JSON -> Java)
```

---

## 🧪 Test Senaryoları

Testler, herkese açık ücretsiz ve popüler bir mock API servisi olan **[JSONPlaceholder](https://jsonplaceholder.typicode.com/)** üzerinde gerçekleştirilmektedir:

### 1. GET - Yazı Bilgisi Getirme Testi (`/posts/{postId}`)
- **Yol Parametresi (Path Parameter):** `postId = 1` olarak gönderilir.
- **Doğrulamalar (Assertions):**
  - **Status Code:** HTTP 200 OK olmalıdır.
  - **Response Time:** Yanıt süresi 2 saniyenin (2000 ms) altında olmalıdır.
  - **Response Body (JSONPath & POJO):** Dönen `userId` değerinin `1`, `id` değerinin `1` olduğu, `title` içeriğinde beklenen ifadenin geçtiği ve `body` alanının null olmadığı doğrulanır.

### 2. POST - Yeni Yazı Oluşturma Testi (`/posts`)
- **İstek Gövdesi (Request Body):** `CreatePostRequest` nesnesi üzerinden JSON formatında başlık (`Yazilim Test Muhendisligi`), içerik (`Yapay Zeka Destekli Otomasyon Projesi`) ve kullanıcı ID (`1`) bilgileri gönderilir.
- **Doğrulamalar (Assertions):**
  - **Status Code:** HTTP 201 Created olmalıdır.
  - **Response Time:** Yanıt süresi 2 saniyenin altında olmalıdır.
  - **Response Body (POJO):** Dönen yanıtta başlık, içerik ve kullanıcı ID bilgilerinin doğru olduğu, ayrıca sunucu tarafından mock olarak oluşturulan yeni post `id` değerinin `101` olduğu doğrulanır.

---

## 🛠️ Projeyi Derleme ve Testleri Çalıştırma

Projeyi çalıştırmak için bilgisayarınızda **Java JDK 11 veya üzeri** yüklü olmalıdır.

### Terminal üzerinden çalıştırmak için:
Projenin bulunduğu ana klasörde terminali açarak aşağıdaki komutu çalıştırın:

```bash
mvn clean test
```

*Not: Eğer Maven bilgisayarınızda küresel olarak kurulu değilse, bu proje klasöründeki yerel Maven Wrapper veya kurulu olan paketi kullanabilirsiniz:*
```bash
./apache-maven-3.9.6/bin/mvn clean test
```

### IDE (IntelliJ IDEA / Eclipse) üzerinden çalıştırmak için:
1. IDE'nizi açın ve **Open / Import Project** diyerek projenin ana dizinindeki `pom.xml` dosyasını seçin.
2. Maven bağımlılıklarının indirilmesini bekleyin (birkaç saniye sürer).
3. `src/test/java/com/testproject/JsonPlaceholderApiTest.java` dosyasını açın.
4. Sınıf (class) adının veya test metodlarının yanındaki yeşil **"Run" (Oynat)** butonuna tıklayarak testleri koşturun.

---

## 🗂️ Sunum Dosyası
Yazılım Test Mühendisliği ve özellikle **Yapay Zeka Destekli Yazılım Test Mühendisliği (AI-Driven Testing)** hakkındaki sunum içeriğine projenin ana dizininde bulunan **`Sunum_Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.md`** dosyasından erişebilirsiniz.
