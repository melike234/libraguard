---
agent: agent
description: "LibraryFlowIntegrationTest / actuatorHealthReportsUp testini yaz"
---

# actuatorHealthReportsUp

## Rol
Spring Boot uçtan uca entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`actuatorHealthReportsUp` davranışını doğrula (actuator Health Reports Up).

- Konum: `LibraryFlowIntegrationTest`
- Dosya: [LibraryFlowIntegrationTest.java](../../../src/test/java/com/libraguard/integration/LibraryFlowIntegrationTest.java)
- Metot: `void actuatorHealthReportsUp()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [BookController.java](../../../src/main/java/com/libraguard/controller/BookController.java)
- [MemberController.java](../../../src/main/java/com/libraguard/controller/MemberController.java)
- [LoanController.java](../../../src/main/java/com/libraguard/controller/LoanController.java)
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, H2, `@WithMockUser(roles = "ADMIN")`.

## Senaryo

### Given (ön koşul)
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- HTTP isteği gönderilir: `GET "/actuator/health"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `200 OK`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `actuatorHealthReportsUp`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Hiçbir katmanı mock'lama; tüm iş kuralları gerçek H2 üzerinde doğrulanmalı.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='LibraryFlowIntegrationTest#actuatorHealthReportsUp'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
