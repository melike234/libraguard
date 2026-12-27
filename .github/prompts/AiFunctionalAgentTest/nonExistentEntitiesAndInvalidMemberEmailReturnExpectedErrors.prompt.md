---
agent: agent
description: "AiFunctionalAgentTest / nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors testini yaz"
---

# nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors

## Rol
Spring Boot, OpenAPI ve negatif senaryo test otomasyonu konusunda deneyimli bir test mühendisisin.

## Görev
`nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors` davranışını doğrula (non Existent Entities And Invalid Member Email Return Expected Errors).

- Konum: `AiFunctionalAgentTest`
- Dosya: [AiFunctionalAgentTest.java](../../../src/test/java/com/libraguard/ai/AiFunctionalAgentTest.java)
- Metot: `void nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ai_test_agent.py](../../../ai-agent/ai_test_agent.py)
- [BookController.java](../../../src/main/java/com/libraguard/controller/BookController.java)
- [LoanController.java](../../../src/main/java/com/libraguard/controller/LoanController.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, H2 (`com.libraguard.ai` paketi).

## Senaryo

### Given (ön koşul)
- Oturum kimliği: `@WithMockUser(roles = "ADMIN")`.
- Girdi nesnesi: `new MemberRequest("Hatali Eposta", "not-an-email", true)`.
- Girdi nesnesi: `new BorrowRequest(999999L, 999999L, LocalDate.now())`.

### When (eylem)
- HTTP isteği gönderilir: `GET "/api/books/999999"`.
- HTTP isteği gönderilir: `POST "/api/members"`.
- HTTP isteği gönderilir: `POST "/api/loans/borrow"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `404 Not Found`.
- Yanıt durumu: HTTP `400 Bad Request`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Servis/Repository mock'lama; gerçek uygulama katmanları üzerinde 400/404/200 doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AiFunctionalAgentTest#nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
