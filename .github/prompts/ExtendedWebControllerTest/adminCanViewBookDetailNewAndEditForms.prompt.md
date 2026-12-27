---
agent: agent
description: "ExtendedWebControllerTest / adminCanViewBookDetailNewAndEditForms testini yaz"
---

# adminCanViewBookDetailNewAndEditForms

## Rol
Spring Boot, Spring Security, Thymeleaf ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`adminCanViewBookDetailNewAndEditForms` davranışını doğrula (admin Can View Book Detail New And Edit Forms).

- Konum: `ExtendedWebControllerTest`
- Dosya: [ExtendedWebControllerTest.java](../../../src/test/java/com/libraguard/controller/ExtendedWebControllerTest.java)
- Metot: `void adminCanViewBookDetailNewAndEditForms()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ExtendedWebController.java](../../../src/main/java/com/libraguard/controller/ExtendedWebController.java)
- [SecurityConfig.java](../../../src/main/java/com/libraguard/config/SecurityConfig.java)
- [layout.html](../../../src/main/resources/templates/fragments/layout.html)
- [access-denied.html](../../../src/main/resources/templates/access-denied.html)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, H2, CSRF token (`csrf()`).

## Senaryo

### Given (ön koşul)
- Oturum kimliği: `@WithMockUser(username = "admin_w", roles = "ADMIN")`.

### When (eylem)
- HTTP isteği gönderilir: `GET "/books/{id}", book.getId(`.
- HTTP isteği gönderilir: `GET "/books/new"`.
- HTTP isteği gönderilir: `GET "/books/{id}/edit", book.getId(`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `200 OK`.
- Yanıt gövdesi `"Test Kitap"` metnini içerir.
- Yanıt gövdesi `"Yeni Kitap Ekle"` metnini içerir.
- Yanıt gövdesi `"Kitap Düzenle"` metnini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `adminCanViewBookDetailNewAndEditForms`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Gerçek servis ve veritabanı üzerinden tüm ekranları ve rol yetkilerini (`403`) doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='ExtendedWebControllerTest#adminCanViewBookDetailNewAndEditForms'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
