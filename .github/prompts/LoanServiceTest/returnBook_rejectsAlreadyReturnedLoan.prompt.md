---
agent: agent
description: "LoanServiceTest / returnBook_rejectsAlreadyReturnedLoan testini yaz"
---

# returnBook_rejectsAlreadyReturnedLoan

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`returnBook_rejectsAlreadyReturnedLoan` davranışını doğrula (return Book rejects Already Returned Loan).

- Konum: `LoanServiceTest`
- Dosya: [LoanServiceTest.java](../../../src/test/java/com/libraguard/service/LoanServiceTest.java)
- Metot: `void returnBook_rejectsAlreadyReturnedLoan()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LoanService.java](../../../src/main/java/com/libraguard/service/LoanService.java)
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)
- [Loan.java](../../../src/main/java/com/libraguard/model/Loan.java)
- [LoanStatus.java](../../../src/main/java/com/libraguard/model/LoanStatus.java)
- [BorrowRequest.java](../../../src/main/java/com/libraguard/dto/BorrowRequest.java)
- [ReturnRequest.java](../../../src/main/java/com/libraguard/dto/ReturnRequest.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`LoanRepository`, `BookRepository`, `BookService`, `MemberService` mock).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(loanRepository.findById(51L)).thenReturn(Optional.of(loan))`.
- Girdi nesnesi: `new Loan(sampleBook(2), sampleMember(true), LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3,...)`.
- Girdi nesnesi: `new ReturnRequest(LocalDate.of(2026, 3, 20)))) .isInstanceOf(BusinessRuleException.class)`.

### When (eylem)
- `loanService.returnBook(51L, new ReturnRequest(LocalDate.of(2026, 3, 20))))` çağrılır.

### Then (beklenen sonuç)
- `BusinessRuleException` istisnası fırlatılır.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `returnBook_rejectsAlreadyReturnedLoan`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Bağımlı servis/repository'ler mock'lanır; `LoanService` ve `LibraryPolicy` gerçek çalışır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='LoanServiceTest#returnBook_rejectsAlreadyReturnedLoan'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
