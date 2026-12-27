---
agent: agent
description: "AiPerformanceAgentTest / burstBookListRequestsStayWithinLatencySla testini yaz"
---

# burstBookListRequestsStayWithinLatencySla

## Rol
Performans testi, yanıt süresi SLA ve eşzamanlılık kararlılığı konusunda deneyimli bir test mühendisisin.

## Görev
`burstBookListRequestsStayWithinLatencySla` davranışını doğrula (burst Book List Requests Stay Within Latency Sla).

- Konum: `AiPerformanceAgentTest`
- Dosya: [AiPerformanceAgentTest.java](../../../src/test/java/com/libraguard/ai/AiPerformanceAgentTest.java)
- Metot: `void burstBookListRequestsStayWithinLatencySla()`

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

### When (eylem)
- HTTP isteği gönderilir: `GET "/api/books"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `200 OK`.
- Doğrulama: `assertTrue(elapsedMs < 5000, "15 ardışık GET /api/books isteği 5 saniyenin altında olmalı, gerçekleşen:...)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `burstBookListRequestsStayWithinLatencySla`.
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
   mvn test -Dtest='AiPerformanceAgentTest#burstBookListRequestsStayWithinLatencySla'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
