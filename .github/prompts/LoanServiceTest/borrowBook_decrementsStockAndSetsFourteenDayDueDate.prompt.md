---
agent: agent
description: "LoanServiceTest / borrowBook_decrementsStockAndSetsFourteenDayDueDate testini yaz"
---

# borrowBook_decrementsStockAndSetsFourteenDayDueDate

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`borrowBook_decrementsStockAndSetsFourteenDayDueDate` davranışını doğrula (borrow Book decrements Stock And Sets Fourteen Day Due Date).

- Konum: `LoanServiceTest`
- Dosya: [LoanServiceTest.java](../../../src/test/java/com/libraguard/service/LoanServiceTest.java)
- Metot: `void borrowBook_decrementsStockAndSetsFourteenDayDueDate()`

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
- Mock tanımı: `when(bookService.findEntityOrThrow(1L)).thenReturn(book)`.
- Mock tanımı: `when(memberService.findEntityOrThrow(10L)).thenReturn(member)`.
- Mock tanımı: `when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanS...).thenReturn(1L)`.
- Mock tanımı: `when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> { Loan saved = inv.getArgument(0)`.
- Veritabanı hazırlığı: `loanRepository.save(any(Loan.class))).thenAnswer(inv -> { Loan saved = inv.getArgument(0)`.
- Girdi nesnesi: `new BorrowRequest(1L, 10L, borrowDate))`.

### When (eylem)
- `loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate))` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(res.id()).isEqualTo(100L)`.
- Doğrulama: `assertThat(res.status()).isEqualTo(LoanStatus.ACTIVE)`.
- Doğrulama: `assertThat(res.dueDate()).isEqualTo(LocalDate.of(2026, 3, 15))`.
- Doğrulama: `assertThat(res.fineAmount()).isZero()`.
- Doğrulama: `assertThat(book.getAvailableCopies()).isEqualTo(1)`.
- Etkileşim kontrolü: `verify(bookRepository).save(book)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `borrowBook_decrementsStockAndSetsFourteenDayDueDate`.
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
   mvn test -Dtest='LoanServiceTest#borrowBook_decrementsStockAndSetsFourteenDayDueDate'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
