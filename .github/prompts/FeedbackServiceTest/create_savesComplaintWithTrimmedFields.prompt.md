---
agent: agent
description: "FeedbackServiceTest / create_savesComplaintWithTrimmedFields testini yaz"
---

# create_savesComplaintWithTrimmedFields

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`create_savesComplaintWithTrimmedFields` davranışını doğrula (create saves Complaint With Trimmed Fields).

- Konum: `FeedbackServiceTest`
- Dosya: [FeedbackServiceTest.java](../../../src/test/java/com/libraguard/service/FeedbackServiceTest.java)
- Metot: `void create_savesComplaintWithTrimmedFields()`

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
- Mock tanımı: `when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Veritabanı hazırlığı: `feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> inv.getArgument(0))`.

### When (eylem)
- `create_savesComplaintWithTrimmedFields` içindeki ana işlem/istek çalıştırılır.

### Then (beklenen sonuç)
- Doğrulama: `assertEquals(FeedbackType.COMPLAINT, saved.getType())`.
- Doğrulama: `assertEquals(FeedbackStatus.OPEN, saved.getStatus())`.
- Doğrulama: `assertEquals("Stok Yetersizliği", saved.getCategory())`.
- Doğrulama: `assertEquals("1984 tükendi", saved.getSubject())`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `create_savesComplaintWithTrimmedFields`.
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
   mvn test -Dtest='FeedbackServiceTest#create_savesComplaintWithTrimmedFields'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
