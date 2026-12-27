---
agent: agent
description: "BookControllerTest / createListFilterUpdateAndDeleteBook testini yaz"
---

# createListFilterUpdateAndDeleteBook

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`createListFilterUpdateAndDeleteBook` davranışını doğrula (create List Filter Update And Delete Book).

- Konum: `BookControllerTest`
- Dosya: [BookControllerTest.java](../../../src/test/java/com/libraguard/controller/BookControllerTest.java)
- Metot: `void createListFilterUpdateAndDeleteBook()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [BookController.java](../../../src/main/java/com/libraguard/controller/BookController.java)
- [BookService.java](../../../src/main/java/com/libraguard/service/BookService.java)
- [BookRequest.java](../../../src/main/java/com/libraguard/dto/BookRequest.java)
- [OpenApiConfig.java](../../../src/main/java/com/libraguard/config/OpenApiConfig.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, `@WithMockUser(roles = "ADMIN")`, H2.

## Senaryo

### Given (ön koşul)
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/books"`.
- HTTP isteği gönderilir: `GET "/api/books"`.
- HTTP isteği gönderilir: `PUT "/api/books/{id}", id`.
- HTTP isteği gönderilir: `DELETE "/api/books/{id}", id`.
- HTTP isteği gönderilir: `GET "/api/books/{id}", id`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `200 OK`.
- Yanıt durumu: HTTP `204 No Content`.
- Yanıt durumu: HTTP `404 Not Found`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `createListFilterUpdateAndDeleteBook`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Repository/Servis mock'lama; gerçek veritabanı ve controller katmanı üzerinden doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='BookControllerTest#createListFilterUpdateAndDeleteBook'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
