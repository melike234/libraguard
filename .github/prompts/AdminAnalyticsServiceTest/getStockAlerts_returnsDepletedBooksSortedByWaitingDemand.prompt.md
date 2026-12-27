---
agent: agent
description: "AdminAnalyticsServiceTest / getStockAlerts_returnsDepletedBooksSortedByWaitingDemand testini yaz"
---

# getStockAlerts_returnsDepletedBooksSortedByWaitingDemand

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`getStockAlerts_returnsDepletedBooksSortedByWaitingDemand` davranışını doğrula (get Stock Alerts returns Depleted Books Sorted By Waiting Demand).

- Konum: `AdminAnalyticsServiceTest`
- Dosya: [AdminAnalyticsServiceTest.java](../../../src/test/java/com/libraguard/service/AdminAnalyticsServiceTest.java)
- Metot: `void getStockAlerts_returnsDepletedBooksSortedByWaitingDemand()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [AdminAnalyticsService.java](../../../src/main/java/com/libraguard/service/AdminAnalyticsService.java)
- [BookService.java](../../../src/main/java/com/libraguard/service/BookService.java)
- [LoanService.java](../../../src/main/java/com/libraguard/service/LoanService.java)
- [ReservationService.java](../../../src/main/java/com/libraguard/service/ReservationService.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`BookService`, `LoanService`, `ReservationService` mock).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(bookService.listBooks(null, null)).thenReturn(List.of(depleted, plenty))`.
- Mock tanımı: `when(loanService.listLoans(null)).thenReturn(List.of( new LoanResponse(1L, 1L, "1984", "9780...)`.
- Mock tanımı: `when(reservationService.listReservations(ReservationStatus.WAITING)).thenReturn(List.of( new ReservationResponse(1L, 1L, "1984"...)`.

### When (eylem)
- `analyticsService.getStockAlerts()` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertEquals(1, alerts.size())`.
- Doğrulama: `assertEquals("1984", alerts.get(0).title())`.
- Doğrulama: `assertEquals(2L, alerts.get(0).waitingCount())`.
- Doğrulama: `assertEquals(3, alerts.get(0).recommendedAdd())`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `getStockAlerts_returnsDepletedBooksSortedByWaitingDemand`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Bağımlı servisler mock'lanır; `AdminAnalyticsService` hesaplama ve sıralama mantığı gerçek çalışır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AdminAnalyticsServiceTest#getStockAlerts_returnsDepletedBooksSortedByWaitingDemand'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
