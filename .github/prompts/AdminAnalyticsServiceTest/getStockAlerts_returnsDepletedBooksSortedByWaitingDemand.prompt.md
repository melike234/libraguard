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
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `getStockAlerts_returnsDepletedBooksSortedByWaitingDemand` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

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
