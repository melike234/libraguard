---
agent: agent
description: "AuditLogServiceTest / listRecent_usesFilterWhenProvidedOrTop100Otherwise testini yaz"
---

# listRecent_usesFilterWhenProvidedOrTop100Otherwise

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`listRecent_usesFilterWhenProvidedOrTop100Otherwise` davranışını doğrula (list Recent uses Filter When Provided Or Top100 Otherwise).

- Konum: `AuditLogServiceTest`
- Dosya: [AuditLogServiceTest.java](../../../src/test/java/com/libraguard/service/AuditLogServiceTest.java)
- Metot: `void listRecent_usesFilterWhenProvidedOrTop100Otherwise()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [AuditLogService.java](../../../src/main/java/com/libraguard/service/AuditLogService.java)
- [AuditLog.java](../../../src/main/java/com/libraguard/model/AuditLog.java)
- [AuditLogRepository.java](../../../src/main/java/com/libraguard/repository/AuditLogRepository.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`AuditLogRepository` mock, `AuditLogService` gerçek).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(auditLogRepository.findTop100ByOrderByCreatedAtDesc()).thenReturn(List.of())`.
- Mock tanımı: `when(auditLogRepository.findByActionIgnoreCaseOrderByCreatedAtDesc("STOK...).thenReturn(List.of())`.

### When (eylem)
- `auditLogService.listRecent(null)` çağrılır.
- `auditLogService.listRecent("STOK_ARTIRIM")` çağrılır.

### Then (beklenen sonuç)
- Etkileşim kontrolü: `verify(auditLogRepository).findTop100ByOrderByCreatedAtDesc()`.
- Etkileşim kontrolü: `verify(auditLogRepository).findByActionIgnoreCaseOrderByCreatedAtDesc("STOK_ARTIRIM")`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `listRecent_usesFilterWhenProvidedOrTop100Otherwise`.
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
   mvn test -Dtest='AuditLogServiceTest#listRecent_usesFilterWhenProvidedOrTop100Otherwise'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
