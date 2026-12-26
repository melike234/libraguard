---
agent: agent
description: "AiFunctionalAgentTest / negativeAndBoundaryBookInputsReturn400 testini yaz"
---

# negativeAndBoundaryBookInputsReturn400

## Rol
Spring Boot, OpenAPI ve negatif senaryo test otomasyonu konusunda deneyimli bir test mühendisisin.

## Görev
`negativeAndBoundaryBookInputsReturn400` davranışını doğrula (negative And Boundary Book Inputs Return400).

- Konum: `AiFunctionalAgentTest`
- Dosya: [AiFunctionalAgentTest.java](../../../src/test/java/com/libraguard/ai/AiFunctionalAgentTest.java)
- Metot: `void negativeAndBoundaryBookInputsReturn400()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ai_test_agent.py](../../../ai-agent/ai_test_agent.py)
- [BookController.java](../../../src/main/java/com/libraguard/controller/BookController.java)
- [LoanController.java](../../../src/main/java/com/libraguard/controller/LoanController.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, H2 (`com.libraguard.ai` paketi).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `negativeAndBoundaryBookInputsReturn400` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `negativeAndBoundaryBookInputsReturn400`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Servis/Repository mock'lama; gerçek uygulama katmanları üzerinde 400/404/200 doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AiFunctionalAgentTest#negativeAndBoundaryBookInputsReturn400'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
