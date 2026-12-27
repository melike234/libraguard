---
agent: agent
description: "WebControllerTest / unauthenticatedRequestsRedirectToLogin testini yaz"
---

# unauthenticatedRequestsRedirectToLogin

## Rol
Spring Boot, Thymeleaf ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`unauthenticatedRequestsRedirectToLogin` davranışını doğrula (unauthenticated Requests Redirect To Login).

- Konum: `WebControllerTest`
- Dosya: [WebControllerTest.java](../../../src/test/java/com/libraguard/controller/WebControllerTest.java)
- Metot: `void unauthenticatedRequestsRedirectToLogin()`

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
- Sınıf `@BeforeEach` hazırlığı ile temiz başlangıç durumu oluşturulur.

### When (eylem)
- HTTP isteği gönderilir: `GET "/"`.
- HTTP isteği gönderilir: `GET "/dashboard"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `3xx` yönlendirme.
- Yönlendirme adresi: `**/login`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `unauthenticatedRequestsRedirectToLogin`.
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
   mvn test -Dtest='WebControllerTest#unauthenticatedRequestsRedirectToLogin'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
