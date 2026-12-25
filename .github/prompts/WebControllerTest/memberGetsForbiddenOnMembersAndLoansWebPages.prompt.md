---
agent: agent
description: "WebControllerTest / memberGetsForbiddenOnMembersAndLoansWebPages testini yaz"
---

# memberGetsForbiddenOnMembersAndLoansWebPages

## Rol
Spring Boot, Thymeleaf ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`memberGetsForbiddenOnMembersAndLoansWebPages` davranışını doğrula (member Gets Forbidden On Members And Loans Web Pages).

- Konum: `WebControllerTest`
- Dosya: [WebControllerTest.java](../../../src/test/java/com/libraguard/controller/WebControllerTest.java)
- Metot: `void memberGetsForbiddenOnMembersAndLoansWebPages()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [WebController.java](../../../src/main/java/com/libraguard/controller/WebController.java)
- [SecurityConfig.java](../../../src/main/java/com/libraguard/config/SecurityConfig.java)
- [login.html](../../../src/main/resources/templates/login.html)
- [dashboard.html](../../../src/main/resources/templates/dashboard.html)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, Spring Security test destekli.

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `memberGetsForbiddenOnMembersAndLoansWebPages` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `memberGetsForbiddenOnMembersAndLoansWebPages`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Controller veya template motorunu mock'lama; gerçek HTML render çıktısını doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='WebControllerTest#memberGetsForbiddenOnMembersAndLoansWebPages'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
