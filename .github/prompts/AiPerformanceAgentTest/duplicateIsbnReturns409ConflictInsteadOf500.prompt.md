---
agent: agent
description: "AiPerformanceAgentTest / duplicateIsbnReturns409ConflictInsteadOf500 testini yaz"
---

# duplicateIsbnReturns409ConflictInsteadOf500

## Rol
Performans testi, yanıt süresi SLA ve eşzamanlılık kararlılığı konusunda deneyimli bir test mühendisisin.

## Görev
`duplicateIsbnReturns409ConflictInsteadOf500` davranışını doğrula (duplicate Isbn Returns409 Conflict Instead Of500).

- Konum: `AiPerformanceAgentTest`
- Dosya: [AiPerformanceAgentTest.java](../../../src/test/java/com/libraguard/ai/AiPerformanceAgentTest.java)
- Metot: `void duplicateIsbnReturns409ConflictInsteadOf500()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ai_performance_agent.py](../../../ai-agent/ai_performance_agent.py)
- [BookController.java](../../../src/main/java/com/libraguard/controller/BookController.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, H2 (`com.libraguard.ai` paketi).

## Senaryo

### Given (ön koşul)
- Oturum kimliği: `@WithMockUser(roles = "ADMIN")`.
- Girdi nesnesi: `new BookRequest("Perf Test Kitap", "Yazar", isbn, "Yazılım", 2, 2)`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/books"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `409 Conflict`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `duplicateIsbnReturns409ConflictInsteadOf500`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Servis/Repository mock'lama; gerçek veritabanı ve `GlobalExceptionHandler` üzerinde SLA ve 409 doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AiPerformanceAgentTest#duplicateIsbnReturns409ConflictInsteadOf500'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
