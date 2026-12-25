---
agent: agent
description: "AiGeneratedGapTest / policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate testini yaz"
---

# policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate

## Rol
JUnit 5 ve kod kapsama analizi konusunda deneyimli bir test mühendisisin.

## Görev
`policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate` davranışını doğrula (policy Overdue Boundary Handles Before On And After Due Date).

- Konum: `AiGeneratedGapTest`
- Dosya: [AiGeneratedGapTest.java](../../../src/test/java/com/libraguard/ai/AiGeneratedGapTest.java)
- Metot: `void policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ai_gap_test_agent.py](../../../ai-agent/ai_gap_test_agent.py)
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, JUnit 5 (ayrı `com.libraguard.ai` paketi).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate`.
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
   mvn test -Dtest='AiGeneratedGapTest#policyOverdueBoundaryHandlesBeforeOnAndAfterDueDate'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
