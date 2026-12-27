---
agent: agent
description: "ExtendedWebControllerTest / adminCanViewAndRespondToFeedbackAndActivatePassiveMember testini yaz"
---

# adminCanViewAndRespondToFeedbackAndActivatePassiveMember

## Rol
Spring Boot, Spring Security, Thymeleaf ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`adminCanViewAndRespondToFeedbackAndActivatePassiveMember` davranışını doğrula (admin Can View And Respond To Feedback And Activate Passive Member).

- Konum: `ExtendedWebControllerTest`
- Dosya: [ExtendedWebControllerTest.java](../../../src/test/java/com/libraguard/controller/ExtendedWebControllerTest.java)
- Metot: `void adminCanViewAndRespondToFeedbackAndActivatePassiveMember()`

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
- Veritabanı hazırlığı: `memberRepository.save(member)`.
- Veritabanı hazırlığı: `feedbackRepository.save(new Feedback( FeedbackType.SUGGESTION, GlobalModelAttributes.ACTIVATION_CATEGORY, "...`.

### When (eylem)
- HTTP isteği gönderilir: `GET "/admin/feedback"`.
- HTTP isteği gönderilir: `POST "/admin/feedback/" + fb.getId() + "/respond"`.
- HTTP isteği gönderilir: `POST "/admin/feedback/" + fb.getId() + "/activate-member"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `200 OK`.
- Yanıt durumu: HTTP `3xx` yönlendirme.
- Yönlendirme adresi: `/admin/feedback?tab=suggestions`.
- Yönlendirme adresi: `/admin/feedback?tab=all`.
- Yanıt gövdesi `"Aktivasyon Talebi"` metnini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `adminCanViewAndRespondToFeedbackAndActivatePassiveMember`.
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
   mvn test -Dtest='ExtendedWebControllerTest#adminCanViewAndRespondToFeedbackAndActivatePassiveMember'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
