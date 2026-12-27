---
agent: agent
description: "WebControllerTest / authenticatedAdminCanRenderMainPages testini yaz"
---

# authenticatedAdminCanRenderMainPages

## Rol
Spring Boot, Thymeleaf ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`authenticatedAdminCanRenderMainPages` davranışını doğrula (authenticated Admin Can Render Main Pages).

- Konum: `WebControllerTest`
- Dosya: [WebControllerTest.java](../../../src/test/java/com/libraguard/controller/WebControllerTest.java)
- Metot: `void authenticatedAdminCanRenderMainPages()`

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
- Oturum kimliği: `@WithMockUser(username = "admin", roles = "ADMIN")`.

### When (eylem)
- HTTP isteği gönderilir: `GET "/login"`.
- HTTP isteği gönderilir: `GET "/dashboard"`.
- HTTP isteği gönderilir: `GET "/books"`.
- HTTP isteği gönderilir: `GET "/members"`.
- HTTP isteği gönderilir: `GET "/loans"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `200 OK`.
- Yanıt gövdesi `"Libra"` metnini içerir.
- Yanıt gövdesi `"Ana Sayfa"` metnini içerir.
- Yanıt gövdesi `"Yeni Kitap Ekle"` metnini içerir.
- Yanıt gövdesi `"Yeni Üye Ekle"` metnini içerir.
- Yanıt gövdesi `"Kitap Ödünç Ver"` metnini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `authenticatedAdminCanRenderMainPages`.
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
   mvn test -Dtest='WebControllerTest#authenticatedAdminCanRenderMainPages'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
