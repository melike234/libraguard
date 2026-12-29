---
agent: agent
description: "AuditLogServiceTest / record_savesSanitizedAuditLog testini yaz"
---

# record_savesSanitizedAuditLog

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`record_savesSanitizedAuditLog` davranışını doğrula (record saves Sanitized Audit Log).

- Konum: `AuditLogServiceTest`
- Dosya: [AuditLogServiceTest.java](../../../src/test/java/com/libraguard/service/AuditLogServiceTest.java)
- Metot: `void record_savesSanitizedAuditLog()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [AuditLogService.java](../../../src/main/java/com/libraguard/service/AuditLogService.java)
- [AuditLog.java](../../../src/main/java/com/libraguard/model/AuditLog.java)
- [AuditLogRepository.java](../../../src/main/java/com/libraguard/repository/AuditLogRepository.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`AuditLogRepository` mock, `AuditLogService` gerçek).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Veritabanı hazırlığı: `auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0))`.

### When (eylem)
- `auditLogService.record(" admin ", " STOK_ARTIRIM ", " 1984 ", " +3 kopya ")` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertEquals("admin", saved.getActor())`.
- Doğrulama: `assertEquals("STOK_ARTIRIM", saved.getAction())`.
- Doğrulama: `assertEquals("1984", saved.getTarget())`.
- Doğrulama: `assertEquals("+3 kopya", saved.getDetails())`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `record_savesSanitizedAuditLog`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Yalnızca `AuditLogRepository` mock'lanır; `AuditLogService` kayıt ve filtre mantığı gerçek çalışır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AuditLogServiceTest#record_savesSanitizedAuditLog'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
