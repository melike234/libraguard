---
agent: agent
description: "LibraGuardApplicationTests / contextLoads testini yaz"
---

# contextLoads

## Rol
Spring Boot ve JUnit 5 konusunda deneyimli bir test mühendisisin.

## Görev
`contextLoads` davranışını doğrula (context Loads).

- Konum: `LibraGuardApplicationTests`
- Dosya: [LibraGuardApplicationTests.java](../../../src/test/java/com/libraguard/LibraGuardApplicationTests.java)
- Metot: `void contextLoads()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LibraGuardApplication.java](../../../src/main/java/com/libraguard/LibraGuardApplication.java)
- [application.properties](../../../src/main/resources/application.properties)
- [application.properties](../../../src/test/resources/application.properties)

Test ortamı:
- Java 17, Spring Boot 3.4.3, JUnit 5, `@SpringBootTest` (H2 test veritabanı).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `contextLoads` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `contextLoads`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Mock kullanma; gerçek Spring context yüklenmeli.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='LibraGuardApplicationTests#contextLoads'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
