---
agent: agent
description: "AuthAndRbacControllerTest / adminCanListUsersAndChangeRoleToLibrarian testini yaz"
---

# adminCanListUsersAndChangeRoleToLibrarian

## Rol
Spring Boot, Spring Security ve MockMvc konusunda deneyimli bir test mühendisisin.

## Görev
`adminCanListUsersAndChangeRoleToLibrarian` davranışını doğrula (admin Can List Users And Change Role To Librarian).

- Konum: `AuthAndRbacControllerTest`
- Dosya: [AuthAndRbacControllerTest.java](../../../src/test/java/com/libraguard/controller/AuthAndRbacControllerTest.java)
- Metot: `void adminCanListUsersAndChangeRoleToLibrarian()`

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
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `adminCanListUsersAndChangeRoleToLibrarian` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `adminCanListUsersAndChangeRoleToLibrarian`.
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
   mvn test -Dtest='AuthAndRbacControllerTest#adminCanListUsersAndChangeRoleToLibrarian'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
