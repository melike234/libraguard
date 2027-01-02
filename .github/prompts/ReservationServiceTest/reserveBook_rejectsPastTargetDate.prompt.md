---
agent: agent
description: "ReservationServiceTest / reserveBook_rejectsPastTargetDate testini yaz"
---

# reserveBook_rejectsPastTargetDate

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`reserveBook_rejectsPastTargetDate` davranışını doğrula (reserve Book rejects Past Target Date).

- Konum: `ReservationServiceTest`
- Dosya: [ReservationServiceTest.java](../../../src/test/java/com/libraguard/unit/ReservationServiceTest.java)
- Metot: `void reserveBook_rejectsPastTargetDate()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ReservationService.java](../../../src/main/java/com/libraguard/service/ReservationService.java)
- [Reservation.java](../../../src/main/java/com/libraguard/model/Reservation.java)
- [ReservationStatus.java](../../../src/main/java/com/libraguard/model/ReservationStatus.java)
- [ReservationRepository.java](../../../src/main/java/com/libraguard/repository/ReservationRepository.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`ReservationRepository`, `LoanRepository`, `BookService`, `MemberService` mock).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(bookService.findEntityOrThrow(1L)).thenReturn(book(2))`.
- Mock tanımı: `when(memberService.findEntityOrThrow(2L)).thenReturn(member(true))`.
- Mock tanımı: `when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatu...).thenReturn(false)`.

### When (eylem)
- `reservationService.reserveBook(1L, 2L, java.time.LocalDate.now().minusDays(1)))` çağrılır.

### Then (beklenen sonuç)
- `BusinessRuleException` istisnası fırlatılır.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `reserveBook_rejectsPastTargetDate`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Bağımlı repository ve servisler mock'lanır; `ReservationService` gerçek çalışır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='ReservationServiceTest#reserveBook_rejectsPastTargetDate'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
