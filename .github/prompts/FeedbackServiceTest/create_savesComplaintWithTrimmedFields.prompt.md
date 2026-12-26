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
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `create_savesComplaintWithTrimmedFields` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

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
