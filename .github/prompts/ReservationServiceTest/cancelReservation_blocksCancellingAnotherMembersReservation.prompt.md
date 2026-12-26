---
agent: agent
description: "ReservationServiceTest / cancelReservation_blocksCancellingAnotherMembersReservation testini yaz"
---

# cancelReservation_blocksCancellingAnotherMembersReservation

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`cancelReservation_blocksCancellingAnotherMembersReservation` davranışını doğrula (cancel Reservation blocks Cancelling Another Members Reservation).

- Konum: `ReservationServiceTest`
- Dosya: [ReservationServiceTest.java](../../../src/test/java/com/libraguard/service/ReservationServiceTest.java)
- Metot: `void cancelReservation_blocksCancellingAnotherMembersReservation()`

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
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `cancelReservation_blocksCancellingAnotherMembersReservation` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `cancelReservation_blocksCancellingAnotherMembersReservation`.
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
   mvn test -Dtest='ReservationServiceTest#cancelReservation_blocksCancellingAnotherMembersReservation'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
