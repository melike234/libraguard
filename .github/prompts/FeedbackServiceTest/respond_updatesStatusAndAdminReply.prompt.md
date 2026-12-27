---
agent: agent
description: "FeedbackServiceTest / respond_updatesStatusAndAdminReply testini yaz"
---

# respond_updatesStatusAndAdminReply

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`respond_updatesStatusAndAdminReply` davranışını doğrula (respond updates Status And Admin Reply).

- Konum: `FeedbackServiceTest`
- Dosya: [FeedbackServiceTest.java](../../../src/test/java/com/libraguard/service/FeedbackServiceTest.java)
- Metot: `void respond_updatesStatusAndAdminReply()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [FeedbackService.java](../../../src/main/java/com/libraguard/service/FeedbackService.java)
- [Feedback.java](../../../src/main/java/com/libraguard/model/Feedback.java)
- [FeedbackType.java](../../../src/main/java/com/libraguard/model/FeedbackType.java)
- [FeedbackStatus.java](../../../src/main/java/com/libraguard/model/FeedbackStatus.java)
- [FeedbackRepository.java](../../../src/main/java/com/libraguard/repository/FeedbackRepository.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`FeedbackRepository` mock, `FeedbackService` gerçek).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(feedbackRepository.findById(5L)).thenReturn(Optional.of(existing))`.
- Mock tanımı: `when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Veritabanı hazırlığı: `feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Girdi nesnesi: `new Feedback(FeedbackType.COMPLAINT, "Stok Yetersizliği", "Başlık", "Mesaj", "Ayşe", "ayse@x.com")`.

### When (eylem)
- `feedbackService.respond(5L, FeedbackStatus.RESOLVED, " +3 kopya eklendi ")` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertEquals(FeedbackStatus.RESOLVED, updated.getStatus())`.
- Doğrulama: `assertEquals("+3 kopya eklendi", updated.getAdminReply())`.
- Doğrulama: `assertNotNull(updated.getUpdatedAt())`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `respond_updatesStatusAndAdminReply`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Yalnızca `FeedbackRepository` mock'lanır; `FeedbackService` iş ve analiz mantığı gerçek çalışır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='FeedbackServiceTest#respond_updatesStatusAndAdminReply'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
