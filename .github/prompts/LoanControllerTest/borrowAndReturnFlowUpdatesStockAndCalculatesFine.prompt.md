---
agent: agent
description: "LoanControllerTest / borrowAndReturnFlowUpdatesStockAndCalculatesFine testini yaz"
---

# borrowAndReturnFlowUpdatesStockAndCalculatesFine

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`borrowAndReturnFlowUpdatesStockAndCalculatesFine` davranışını doğrula (borrow And Return Flow Updates Stock And Calculates Fine).

- Konum: `LoanControllerTest`
- Dosya: [LoanControllerTest.java](../../../src/test/java/com/libraguard/controller/LoanControllerTest.java)
- Metot: `void borrowAndReturnFlowUpdatesStockAndCalculatesFine()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LoanController.java](../../../src/main/java/com/libraguard/controller/LoanController.java)
- [LoanService.java](../../../src/main/java/com/libraguard/service/LoanService.java)
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)
- [BorrowRequest.java](../../../src/main/java/com/libraguard/dto/BorrowRequest.java)
- [ReturnRequest.java](../../../src/main/java/com/libraguard/dto/ReturnRequest.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, `@WithMockUser(roles = "ADMIN")`, H2.

## Senaryo

### Given (ön koşul)
- Veritabanı hazırlığı: `bookRepository.save(new Book("Clean Code", "Robert Martin", "9780132350884", "Yazilim", 1, 1))`.
- Veritabanı hazırlığı: `memberRepository.save(new Member("Melike Test", "melike.loan@example.com", true))`.
- Girdi nesnesi: `new Book("Clean Code", "Robert Martin", "9780132350884", "Yazilim", 1, 1))`.
- Girdi nesnesi: `new Member("Melike Test", "melike.loan@example.com", true))`.
- Girdi nesnesi: `new BorrowRequest(book.getId(), member.getId(), borrowDate)`.
- Girdi nesnesi: `new ReturnRequest(LocalDate.of(2026, 2, 18))))) .andExpect(status().isOk())`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/loans/borrow"`.
- HTTP isteği gönderilir: `GET "/api/loans"`.
- HTTP isteği gönderilir: `POST "/api/loans/{id}/return", loanId`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `200 OK`.
- Yanıt durumu: HTTP `400 Bad Request`.
- Doğrulama: `assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isZero()`.
- Doğrulama: `assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isEqualTo(1)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `borrowAndReturnFlowUpdatesStockAndCalculatesFine`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Repository/Servis mock'lama; stok değişimini ve ceza hesabını gerçek H2 üzerinde doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='LoanControllerTest#borrowAndReturnFlowUpdatesStockAndCalculatesFine'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
