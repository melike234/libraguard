---
agent: agent
description: "BookControllerTest / returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload testini yaz"
---

# returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload` davranışını doğrula (returns Conflict On Duplicate Isbn And Bad Request On Invalid Payload).

- Konum: `BookControllerTest`
- Dosya: [BookControllerTest.java](../../../src/test/java/com/libraguard/controller/BookControllerTest.java)
- Metot: `void returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload()`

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
- Girdi nesnesi: `new BookRequest("Ag Guvenligi", "Emre Celik", "1234567890", "Guvenlik", 2, 2)`.
- Girdi nesnesi: `new BookRequest("Hatali Kitap", "Emre Celik", "123", "Guvenlik", 1, 1)`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/books"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `409 Conflict`.
- Yanıt durumu: HTTP `400 Bad Request`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload`.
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
   mvn test -Dtest='BookControllerTest#returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
