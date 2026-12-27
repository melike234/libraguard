---
agent: agent
description: "FeedbackServiceTest / create_rejectsBlankSubjectOrMessage testini yaz"
---

# create_rejectsBlankSubjectOrMessage

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`create_rejectsBlankSubjectOrMessage` davranışını doğrula (create rejects Blank Subject Or Message).

- Konum: `FeedbackServiceTest`
- Dosya: [FeedbackServiceTest.java](../../../src/test/java/com/libraguard/service/FeedbackServiceTest.java)
- Metot: `void create_rejectsBlankSubjectOrMessage()`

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
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- `feedbackService.create(FeedbackType.SUGGESTION, "Genel", " ", "Mesaj", "Ayşe", "ayse@x.com"))` çağrılır.
- `feedbackService.create(FeedbackType.SUGGESTION, "Genel", "Başlık", " ", "Ayşe", "ayse@x.com"))` çağrılır.

### Then (beklenen sonuç)
- `BusinessRuleException` istisnası fırlatılır.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `create_rejectsBlankSubjectOrMessage`.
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
   mvn test -Dtest='FeedbackServiceTest#create_rejectsBlankSubjectOrMessage'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
