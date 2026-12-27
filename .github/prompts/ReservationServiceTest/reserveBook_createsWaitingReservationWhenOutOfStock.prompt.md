---
agent: agent
description: "ReservationServiceTest / reserveBook_createsWaitingReservationWhenOutOfStock testini yaz"
---

# reserveBook_createsWaitingReservationWhenOutOfStock

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`reserveBook_createsWaitingReservationWhenOutOfStock` davranışını doğrula (reserve Book creates Waiting Reservation When Out Of Stock).

- Konum: `ReservationServiceTest`
- Dosya: [ReservationServiceTest.java](../../../src/test/java/com/libraguard/service/ReservationServiceTest.java)
- Metot: `void reserveBook_createsWaitingReservationWhenOutOfStock()`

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
- Mock tanımı: `when(bookService.findEntityOrThrow(1L)).thenReturn(book(0))`.
- Mock tanımı: `when(memberService.findEntityOrThrow(2L)).thenReturn(member(true))`.
- Mock tanımı: `when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatu...).thenReturn(false)`.
- Mock tanımı: `when(reservationRepository.existsByBookIdAndMemberIdAndStatus(1L, 2L, Re...).thenReturn(false)`.
- Mock tanımı: `when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> { Reservation r = inv.getArgument(0)`.
- Veritabanı hazırlığı: `reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> { Reservation r = inv.getArgument(0)`.

### When (eylem)
- `reservationService.reserveBook(1L, 2L)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(res.id()).isEqualTo(10L)`.
- Doğrulama: `assertThat(res.status()).isEqualTo(ReservationStatus.WAITING)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `reserveBook_createsWaitingReservationWhenOutOfStock`.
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
   mvn test -Dtest='ReservationServiceTest#reserveBook_createsWaitingReservationWhenOutOfStock'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
