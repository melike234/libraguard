---
agent: agent
description: "AuthAndRbacControllerTest / registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate testini yaz"
---

# registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate

## Rol
Spring Boot, Spring Security ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate` davranışını doğrula (register Creates Member Without Leaking Password And Rejects Duplicate).

- Konum: `AuthAndRbacControllerTest`
- Dosya: [AuthAndRbacControllerTest.java](../../../src/test/java/com/libraguard/controller/AuthAndRbacControllerTest.java)
- Metot: `void registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [SecurityConfig.java](../../../src/main/java/com/libraguard/config/SecurityConfig.java)
- [AuthController.java](../../../src/main/java/com/libraguard/controller/AuthController.java)
- [AdminUserController.java](../../../src/main/java/com/libraguard/controller/AdminUserController.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)
- [UserResponse.java](../../../src/main/java/com/libraguard/dto/UserResponse.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, H2, gerçek `SecurityFilterChain` + HTTP Basic.

## Senaryo

### Given (ön koşul)
- Girdi nesnesi: `new AuthRegisterRequest("new_user", "New User", "new@test.local", "pass1234")`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/auth/register"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `409 Conflict`.
- Yanıt gövdesi `"pass1234"` metnini içerir.
- Yanıt gövdesi `"passwordHash"` metnini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Mock kullanıcı (`@WithMockUser`) kullanma; gerçek `AppUser` kayıtları ve `httpBasic()` ile test et.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AuthAndRbacControllerTest#registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
