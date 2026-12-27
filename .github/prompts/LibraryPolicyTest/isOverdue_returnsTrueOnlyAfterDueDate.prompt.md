---
agent: agent
description: "LibraryPolicyTest / isOverdue_returnsTrueOnlyAfterDueDate testini yaz"
---

# isOverdue_returnsTrueOnlyAfterDueDate

## Rol
JUnit 5 ve sınır değer analizi konusunda deneyimli bir test mühendisisin.

## Görev
`isOverdue_returnsTrueOnlyAfterDueDate` davranışını doğrula (is Overdue returns True Only After Due Date).

- Konum: `LibraryPolicyTest`
- Dosya: [LibraryPolicyTest.java](../../../src/test/java/com/libraguard/service/LibraryPolicyTest.java)
- Metot: `void isOverdue_returnsTrueOnlyAfterDueDate()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, JUnit 5 (saf birim testleri, Spring context gerekmez).

## Senaryo

### Given (ön koşul)
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- `LibraryPolicy.isOverdue(dueDate, dueDate)).isFalse()` çağrılır.
- `LibraryPolicy.isOverdue(dueDate, dueDate.plusDays(1))).isTrue()` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(LibraryPolicy.isOverdue(dueDate, dueDate)).isFalse()`.
- Doğrulama: `assertThat(LibraryPolicy.isOverdue(dueDate, dueDate.plusDays(1))).isTrue()`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `isOverdue_returnsTrueOnlyAfterDueDate`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Mock kullanma; `LibraryPolicy` saf statik metotları doğrudan çağrılır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='LibraryPolicyTest#isOverdue_returnsTrueOnlyAfterDueDate'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
