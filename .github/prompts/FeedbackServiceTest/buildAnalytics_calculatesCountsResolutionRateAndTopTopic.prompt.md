---
agent: agent
description: "FeedbackServiceTest / buildAnalytics_calculatesCountsResolutionRateAndTopTopic testini yaz"
---

# buildAnalytics_calculatesCountsResolutionRateAndTopTopic

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`buildAnalytics_calculatesCountsResolutionRateAndTopTopic` davranışını doğrula (build Analytics calculates Counts Resolution Rate And Top Topic).

- Konum: `FeedbackServiceTest`
- Dosya: [FeedbackServiceTest.java](../../../src/test/java/com/libraguard/service/FeedbackServiceTest.java)
- Metot: `void buildAnalytics_calculatesCountsResolutionRateAndTopTopic()`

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
- Mock tanımı: `when(feedbackRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(f1, f2, f3))`.
- Girdi nesnesi: `new Feedback(FeedbackType.COMPLAINT, "Stok Yetersizliği", "A", "M", "U1", "u1@x.com")`.
- Girdi nesnesi: `new Feedback(FeedbackType.SUGGESTION, "Stok Yetersizliği", "B", "M", "U2", "u2@x.com")`.
- Girdi nesnesi: `new Feedback(FeedbackType.SUGGESTION, "Arayüz", "C", "M", "U3", "u3@x.com")`.

### When (eylem)
- `feedbackService.buildAnalytics()` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertEquals(3L, analytics.get("total"))`.
- Doğrulama: `assertEquals(1L, analytics.get("complaints"))`.
- Doğrulama: `assertEquals(2L, analytics.get("suggestions"))`.
- Doğrulama: `assertEquals(1L, analytics.get("openComplaints"))`.
- Doğrulama: `assertEquals(1L, analytics.get("openSuggestions"))`.
- Doğrulama: `assertEquals(1L, analytics.get("resolved"))`.
- Doğrulama: `assertEquals(33, analytics.get("resolutionRate"))`.
- Doğrulama: `assertEquals("Stok Yetersizliği", analytics.get("topTopic"))`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `buildAnalytics_calculatesCountsResolutionRateAndTopTopic`.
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
   mvn test -Dtest='FeedbackServiceTest#buildAnalytics_calculatesCountsResolutionRateAndTopTopic'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
