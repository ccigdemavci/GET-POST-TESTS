package com.testproject;

import com.testproject.model.CreatePostRequest;
import com.testproject.model.CreatePostResponse;
import com.testproject.model.PostResponse;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Yazılım Test Mühendisliği Proje Ödevi
 * JSONPlaceholder API'si üzerinde Rest Assured ile otomatik regresyon testleri.
 * 
 * Bu sınıf, test otomasyonu best-practice (en iyi uygulama) standartlarına
 * uygun olarak
 * Request/Response Specification'ları ve POJO model (serileştirme/seri
 * dışılaştırma)
 * yapılarını kullanmaktadır.
 */
public class JsonPlaceholderApiTest {

        private static RequestSpecification requestSpec;
        private static ResponseSpecification responseSpec;

        @BeforeAll
        public static void setup() {
                // Hata durumunda hem istek hem de yanıt detaylarının loglanmasını etkinleştir
                RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

                // 1. Ortak İstek Yapılandırması (Request Specification)
                requestSpec = new RequestSpecBuilder()
                                .setBaseUri("https://jsonplaceholder.typicode.com")
                                .setContentType(ContentType.JSON)
                                .setAccept(ContentType.JSON)
                                .log(LogDetail.ALL) // İstek detaylarını logla
                                .build();

                // 2. Ortak Yanıt Yapılandırması (Response Specification)
                responseSpec = new ResponseSpecBuilder()
                                .expectResponseTime(lessThan(2000L)) // 2 saniyenin altında cevap dönmesini zorunlu tut
                                .build();
        }

        @Test
        @DisplayName("GET İsteği: Başarılı Yazı (Post) Getirme Testi (POJO & JSONPath)")
        public void testGetPost_Success() {
                // API çağrısının yapılması
                Response response = given()
                                .spec(requestSpec)
                                .pathParam("postId", 1)
                                .when()
                                .get("/posts/{postId}");

                // Rest Assured Spec Assertions (Status Code & Response Time)
                response.then()
                                .spec(responseSpec)
                                .statusCode(200);

                // A. JSONPath ile Gövde (Body) Doğrulaması (Klasik Yaklaşım)
                response.then()
                                .body("userId", equalTo(1))
                                .body("id", equalTo(1))
                                .body("title", containsString("sunt aut facere repellat"))
                                .body("body", notNullValue());

                // B. POJO (Deserialization) ile Gövde Doğrulaması (İleri Düzey Yaklaşım)
                PostResponse postResponse = response.as(PostResponse.class);

                assertNotNull(postResponse.getBody(), "Post gövdesi boş olamaz!");
                assertEquals(1, postResponse.getUserId(), "Kullanıcı ID eşleşmiyor!");
                assertEquals(1, postResponse.getId(), "Post ID eşleşmiyor!");
                assertEquals("sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
                                postResponse.getTitle(), "Post başlığı eşleşmiyor!");

                System.out.println("GET testindeki yanıt süresi: " + response.getTime() + " ms");
        }

        @Test
        @DisplayName("POST İsteği: Yeni Yazı (Post) Oluşturma Testi (POJO Serialization & Deserialization)")
        public void testCreatePost_Success() {
                // 1. İstek Gövdesini Hazırlama (POJO Serialization - Java -> JSON)
                CreatePostRequest requestPayload = new CreatePostRequest("Yazilim Test Muhendisligi",
                                "Yapay Zeka Destekli Otomasyon Projesi", 1);

                // API çağrısının yapılması
                Response response = given()
                                .spec(requestSpec)
                                .body(requestPayload)
                                .when()
                                .post("/posts");

                // Rest Assured Spec Assertions (Status Code & Response Time)
                response.then()
                                .spec(responseSpec)
                                .statusCode(201);

                // 2. Yanıt Gövdesini Çözümleme (POJO Deserialization - JSON -> Java)
                CreatePostResponse responsePayload = response.as(CreatePostResponse.class);

                // JUnit 5 Assertion'ları ile Doğrulama
                assertEquals(101, responsePayload.getId(),
                                "Oluşturulan post ID'si 101 olmalıdır (mock API standartı)!");
                assertEquals(1, responsePayload.getUserId(), "Kullanıcı ID eşleşmiyor!");
                assertEquals("Yazilim Test Muhendisligi", responsePayload.getTitle(), "Post başlığı eşleşmiyor!");
                assertEquals("Yapay Zeka Destekli Otomasyon Projesi", responsePayload.getBody(),
                                "Post gövdesi eşleşmiyor!");

                // Ekstra JSONPath ile de doğrulama yapıldığını göstermek için:
                response.then()
                                .body("title", equalTo("Yazilim Test Muhendisligi"))
                                .body("body", equalTo("Yapay Zeka Destekli Otomasyon Projesi"))
                                .body("userId", equalTo(1));

                System.out.println("POST testindeki yanıt süresi: " + response.getTime() + " ms");
        }
}
