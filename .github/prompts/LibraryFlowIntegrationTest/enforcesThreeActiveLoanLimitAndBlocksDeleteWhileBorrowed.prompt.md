---
agent: agent
description: "LibraryFlowIntegrationTest / enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed testini yaz"
---

# enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed

## Rol
Spring Boot uçtan uca entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed` davranışını doğrula (enforces Three Active Loan Limit And Blocks Delete While Borrowed).

- Konum: `LibraryFlowIntegrationTest`
- Dosya: [LibraryFlowIntegrationTest.java](../../../src/test/java/com/libraguard/integration/LibraryFlowIntegrationTest.java)
- Metot: `void enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed()`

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
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed`.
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
   mvn test -Dtest='LibraryFlowIntegrationTest#enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
