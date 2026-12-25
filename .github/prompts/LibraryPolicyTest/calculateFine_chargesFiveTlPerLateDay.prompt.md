---
agent: agent
description: "LibraryPolicyTest / calculateFine_chargesFiveTlPerLateDay testini yaz"
---

# calculateFine_chargesFiveTlPerLateDay

## Rol
JUnit 5 ve sınır değer analizi konusunda deneyimli bir test mühendisisin.

## Görev
`calculateFine_chargesFiveTlPerLateDay` davranışını doğrula (calculate Fine charges Five Tl Per Late Day).

- Konum: `LibraryPolicyTest`
- Dosya: [LibraryPolicyTest.java](../../../src/test/java/com/libraguard/service/LibraryPolicyTest.java)
- Metot: `void calculateFine_chargesFiveTlPerLateDay()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, JUnit 5 (saf birim testleri, Spring context gerekmez).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `calculateFine_chargesFiveTlPerLateDay` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `calculateFine_chargesFiveTlPerLateDay`.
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
   mvn test -Dtest='LibraryPolicyTest#calculateFine_chargesFiveTlPerLateDay'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
