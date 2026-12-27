---
agent: agent
description: "AiGeneratedGapTest / policyFineBoundaryAroundDayFourteenAndThirty testini yaz"
---

# policyFineBoundaryAroundDayFourteenAndThirty

## Rol
JUnit 5 ve kod kapsama analizi konusunda deneyimli bir test mühendisisin.

## Görev
`policyFineBoundaryAroundDayFourteenAndThirty` davranışını doğrula (policy Fine Boundary Around Day Fourteen And Thirty).

- Konum: `AiGeneratedGapTest`
- Dosya: [AiGeneratedGapTest.java](../../../src/test/java/com/libraguard/ai/AiGeneratedGapTest.java)
- Metot: `void policyFineBoundaryAroundDayFourteenAndThirty()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ai_gap_test_agent.py](../../../ai-agent/ai_gap_test_agent.py)
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, JUnit 5 (ayrı `com.libraguard.ai` paketi).

## Senaryo

### Given (ön koşul)
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- `LibraryPolicy.calculateFine(due, due)).isZero()` çağrılır.
- `LibraryPolicy.calculateFine(due, due.plusDays(1))).isEqualTo(5)` çağrılır.
- `LibraryPolicy.calculateFine(due, due.plusDays(29))).isEqualTo(145)` çağrılır.
- `LibraryPolicy.calculateFine(due, due.plusDays(30))).isEqualTo(150)` çağrılır.
- `LibraryPolicy.calculateFine(due, due.plusDays(45))).isEqualTo(150)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(due, due)).isZero()`.
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(due, due.plusDays(1))).isEqualTo(5)`.
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(due, due.plusDays(29))).isEqualTo(145)`.
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(due, due.plusDays(30))).isEqualTo(150)`.
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(due, due.plusDays(45))).isEqualTo(150)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `policyFineBoundaryAroundDayFourteenAndThirty`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Mock kullanma; kapsama boşluğunu kapatan deterministik sınır değer doğrulamaları yazılır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AiGeneratedGapTest#policyFineBoundaryAroundDayFourteenAndThirty'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
