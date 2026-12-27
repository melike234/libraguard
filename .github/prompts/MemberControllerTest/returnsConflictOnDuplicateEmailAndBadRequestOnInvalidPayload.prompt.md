---
agent: agent
description: "MemberControllerTest / returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload testini yaz"
---

# returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload` davranışını doğrula (returns Conflict On Duplicate Email And Bad Request On Invalid Payload).

- Konum: `MemberControllerTest`
- Dosya: [MemberControllerTest.java](../../../src/test/java/com/libraguard/controller/MemberControllerTest.java)
- Metot: `void returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [MemberController.java](../../../src/main/java/com/libraguard/controller/MemberController.java)
- [MemberService.java](../../../src/main/java/com/libraguard/service/MemberService.java)
- [MemberRequest.java](../../../src/main/java/com/libraguard/dto/MemberRequest.java)
- [MemberStatusRequest.java](../../../src/main/java/com/libraguard/dto/MemberStatusRequest.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, `@WithMockUser(roles = "ADMIN")`, H2.

## Senaryo

### Given (ön koşul)
- Girdi nesnesi: `new MemberRequest("Kaan Oz", "kaan@example.com", true)`.
- Girdi nesnesi: `new MemberRequest("Kaan Oz 2", "KAAN@example.com", true)`.
- Girdi nesnesi: `new MemberRequest("", "gecersiz-eposta", true)`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/members"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `409 Conflict`.
- Yanıt durumu: HTTP `400 Bad Request`.
- JSON alanı `$.fieldErrors.fullName` doğrulanır.
- JSON alanı `$.fieldErrors.email` doğrulanır.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Repository/Servis mock'lama; gerçek H2 veritabanı üzerinden doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='MemberControllerTest#returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
