---
agent: agent
description: "LibraryPolicyTest / calculateFine_capsAtOneHundredFiftyTl testini yaz"
---

# calculateFine_capsAtOneHundredFiftyTl

## Rol
JUnit 5 ve sınır değer analizi konusunda deneyimli bir test mühendisisin.

## Görev
`calculateFine_capsAtOneHundredFiftyTl` davranışını doğrula (calculate Fine caps At One Hundred Fifty Tl).

- Konum: `LibraryPolicyTest`
- Dosya: [LibraryPolicyTest.java](../../../src/test/java/com/libraguard/service/LibraryPolicyTest.java)
- Metot: `void calculateFine_capsAtOneHundredFiftyTl()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, JUnit 5 (saf birim testleri, Spring context gerekmez).

## Senaryo

### Given (ön koşul)
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- `LibraryPolicy.calculateFine(dueDate, dueDate.plusDays(30))).isEqualTo(150)` çağrılır.
- `LibraryPolicy.calculateFine(dueDate, dueDate.plusDays(60))).isEqualTo(150)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(dueDate, dueDate.plusDays(30))).isEqualTo(150)`.
- Doğrulama: `assertThat(LibraryPolicy.calculateFine(dueDate, dueDate.plusDays(60))).isEqualTo(150)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `calculateFine_capsAtOneHundredFiftyTl`.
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
   mvn test -Dtest='LibraryPolicyTest#calculateFine_capsAtOneHundredFiftyTl'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
