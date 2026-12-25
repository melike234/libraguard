---
agent: agent
description: "AuthServiceTest / register_createsMemberRoleWithEncodedPassword testini yaz"
---

# register_createsMemberRoleWithEncodedPassword

## Rol
Spring Boot, Spring Security ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`register_createsMemberRoleWithEncodedPassword` davranışını doğrula (register creates Member Role With Encoded Password).

- Konum: `AuthServiceTest`
- Dosya: [AuthServiceTest.java](../../../src/test/java/com/libraguard/service/AuthServiceTest.java)
- Metot: `void register_createsMemberRoleWithEncodedPassword()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [AuthService.java](../../../src/main/java/com/libraguard/service/AuthService.java)
- [AppUser.java](../../../src/main/java/com/libraguard/model/AppUser.java)
- [Role.java](../../../src/main/java/com/libraguard/model/Role.java)
- [AuthRegisterRequest.java](../../../src/main/java/com/libraguard/dto/AuthRegisterRequest.java)
- [UserResponse.java](../../../src/main/java/com/libraguard/dto/UserResponse.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, JUnit 5, `@ExtendWith(MockitoExtension.class)` (`AppUserRepository`, `PasswordEncoder` mock).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `register_createsMemberRoleWithEncodedPassword` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `register_createsMemberRoleWithEncodedPassword`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Yalnızca bağımlı repository ve `PasswordEncoder` mock'lanmalıdır; `AuthService` gerçek sınıf olmalıdır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AuthServiceTest#register_createsMemberRoleWithEncodedPassword'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
