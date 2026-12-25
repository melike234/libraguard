---
agent: agent
description: "LibraryPolicyTest / calculateFine_returnsZeroWithinFourteenDays testini yaz"
---

# calculateFine_returnsZeroWithinFourteenDays

## Rol
JUnit 5 ve sınır değer analizi konusunda deneyimli bir test mühendisisin.

## Görev
`calculateFine_returnsZeroWithinFourteenDays` davranışını doğrula (calculate Fine returns Zero Within Fourteen Days).

- Konum: `LibraryPolicyTest`
- Dosya: [LibraryPolicyTest.java](../../../src/test/java/com/libraguard/service/LibraryPolicyTest.java)
- Metot: `void calculateFine_returnsZeroWithinFourteenDays()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)

Test ortamı:
- Java 17, JUnit 5 (saf birim testleri, Spring context gerekmez).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `calculateFine_returnsZeroWithinFourteenDays` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `calculateFine_returnsZeroWithinFourteenDays`.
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
   mvn test -Dtest='LibraryPolicyTest#calculateFine_returnsZeroWithinFourteenDays'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
