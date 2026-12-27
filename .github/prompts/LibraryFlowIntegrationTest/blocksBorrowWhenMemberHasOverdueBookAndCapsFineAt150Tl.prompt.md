---
agent: agent
description: "LibraryFlowIntegrationTest / blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl testini yaz"
---

# blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl

## Rol
Spring Boot uçtan uca entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl` davranışını doğrula (blocks Borrow When Member Has Overdue Book And Caps Fine At150 Tl).

- Konum: `LibraryFlowIntegrationTest`
- Dosya: [LibraryFlowIntegrationTest.java](../../../src/test/java/com/libraguard/integration/LibraryFlowIntegrationTest.java)
- Metot: `void blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl()`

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
- Girdi nesnesi: `new BorrowRequest(b1, memberId, oldBorrowDate)))) .andExpect(status().isCreated()) .andReturn()`.
- Girdi nesnesi: `new BorrowRequest(b2, memberId, LocalDate.of(2026, 1, 20))))) .andExpect(status().isBadRequest())`.
- Girdi nesnesi: `new ReturnRequest(LocalDate.of(2026, 3, 6))))) .andExpect(status().isOk())`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/loans/borrow"`.
- HTTP isteği gönderilir: `POST "/api/loans/{id}/return", loanId`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `400 Bad Request`.
- Yanıt durumu: HTTP `200 OK`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl`.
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
   mvn test -Dtest='LibraryFlowIntegrationTest#blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
