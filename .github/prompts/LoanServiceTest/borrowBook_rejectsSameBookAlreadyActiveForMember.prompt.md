---
agent: agent
description: "LoanServiceTest / borrowBook_rejectsSameBookAlreadyActiveForMember testini yaz"
---

# borrowBook_rejectsSameBookAlreadyActiveForMember

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`borrowBook_rejectsSameBookAlreadyActiveForMember` davranışını doğrula (borrow Book rejects Same Book Already Active For Member).

- Konum: `LoanServiceTest`
- Dosya: [LoanServiceTest.java](../../../src/test/java/com/libraguard/service/LoanServiceTest.java)
- Metot: `void borrowBook_rejectsSameBookAlreadyActiveForMember()`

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
- Mock tanımı: `when(bookService.findEntityOrThrow(1L)).thenReturn(sampleBook(2))`.
- Mock tanımı: `when(memberService.findEntityOrThrow(10L)).thenReturn(sampleMember(true))`.
- Mock tanımı: `when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanS...).thenReturn(true)`.
- Girdi nesnesi: `new BorrowRequest(1L, 10L, borrowDate))) .isInstanceOf(BusinessRuleException.class)`.

### When (eylem)
- `loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate)))` çağrılır.

### Then (beklenen sonuç)
- `BusinessRuleException` istisnası fırlatılır.
- İstisna mesajı `"zaten ödünç aldınız"` ifadesini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `borrowBook_rejectsSameBookAlreadyActiveForMember`.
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
   mvn test -Dtest='LoanServiceTest#borrowBook_rejectsSameBookAlreadyActiveForMember'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
