---
agent: agent
description: "ExtendedWebControllerTest / memberCanSubmitAndViewFeedback testini yaz"
---

# memberCanSubmitAndViewFeedback

## Rol
Spring Boot, Spring Security, Thymeleaf ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`memberCanSubmitAndViewFeedback` davranışını doğrula (member Can Submit And View Feedback).

- Konum: `ExtendedWebControllerTest`
- Dosya: [ExtendedWebControllerTest.java](../../../src/test/java/com/libraguard/controller/ExtendedWebControllerTest.java)
- Metot: `void memberCanSubmitAndViewFeedback()`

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
- Oturum kimliği: `@WithMockUser(username = "mem_w", roles = "MEMBER")`.

### When (eylem)
- HTTP isteği gönderilir: `GET "/feedback"`.
- HTTP isteği gönderilir: `POST "/feedback"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `200 OK`.
- Yanıt durumu: HTTP `3xx` yönlendirme.
- Yönlendirme adresi: `/feedback`.
- Yanıt gövdesi `"Şikayet"` metnini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `memberCanSubmitAndViewFeedback`.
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
   mvn test -Dtest='ExtendedWebControllerTest#memberCanSubmitAndViewFeedback'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
