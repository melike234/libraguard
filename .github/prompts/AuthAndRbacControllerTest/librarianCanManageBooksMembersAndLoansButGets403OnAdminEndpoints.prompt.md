---
agent: agent
description: "AuthAndRbacControllerTest / librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints testini yaz"
---

# librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints

## Rol
Spring Boot, Spring Security ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints` davranışını doğrula (librarian Can Manage Books Members And Loans But Gets403 On Admin Endpoints).

- Konum: `AuthAndRbacControllerTest`
- Dosya: [AuthAndRbacControllerTest.java](../../../src/test/java/com/libraguard/controller/AuthAndRbacControllerTest.java)
- Metot: `void librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints()`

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
- Girdi nesnesi: `new BookRequest("Lib Book", "Author", "9781234567891", "Cat", 2, 2)`.

### When (eylem)
- HTTP isteği gönderilir: `POST "/api/books"`.
- HTTP isteği gönderilir: `GET "/api/members"`.
- HTTP isteği gönderilir: `GET "/api/loans"`.
- HTTP isteği gönderilir: `GET "/api/admin/users"`.

### Then (beklenen sonuç)
- Yanıt durumu: HTTP `201 Created`.
- Yanıt durumu: HTTP `200 OK`.
- Yanıt durumu: HTTP `403 Forbidden`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints`.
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
   mvn test -Dtest='AuthAndRbacControllerTest#librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
