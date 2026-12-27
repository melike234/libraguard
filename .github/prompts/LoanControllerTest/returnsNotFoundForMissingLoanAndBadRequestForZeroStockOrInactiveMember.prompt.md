---
agent: agent
description: "LoanControllerTest / returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember testini yaz"
---

# returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember` davranışını doğrula (returns Not Found For Missing Loan And Bad Request For Zero Stock Or Inactive Member).

- Konum: `LoanControllerTest`
- Dosya: [LoanControllerTest.java](../../../src/test/java/com/libraguard/controller/LoanControllerTest.java)
- Metot: `void returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember()`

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
- Veritabanı hazırlığı: `bookRepository.save(new Book("Stoksuz Kitap", "Yazar", "9780000000999", "Roman", 1, 0))`.
- Veritabanı hazırlığı: `memberRepository.save(new Member("Aktif Uye", "aktif@example.com", true))`.
- Veritabanı hazırlığı: `memberRepository.save(new Member("Pasif Uye", "pasif@example.com", false))`.
- Veritabanı hazırlığı: `bookRepository.save(new Book("Stoklu Kitap", "Yazar", "9780000000888", "Roman", 2, 2))`.
- Girdi nesnesi: `new Book("Stoksuz Kitap", "Yazar", "9780000000999", "Roman", 1, 0))`.
- Girdi nesnesi: `new Member("Aktif Uye", "aktif@example.com", true))`.

### When (eylem)
- HTTP isteği gönderilir: `GET "/api/loans/{id}", 99999L`.
- HTTP isteği gönderilir: `POST "/api/loans/borrow"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `404 Not Found`.
- Yanıt durumu: HTTP `400 Bad Request`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember`.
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
   mvn test -Dtest='LoanControllerTest#returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
