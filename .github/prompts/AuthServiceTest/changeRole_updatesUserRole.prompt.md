---
agent: agent
description: "AuthServiceTest / changeRole_updatesUserRole testini yaz"
---

# changeRole_updatesUserRole

## Rol
Spring Boot, Spring Security ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`changeRole_updatesUserRole` davranışını doğrula (change Role updates User Role).

- Konum: `AuthServiceTest`
- Dosya: [AuthServiceTest.java](../../../src/test/java/com/libraguard/service/AuthServiceTest.java)
- Metot: `void changeRole_updatesUserRole()`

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
- Mock tanımı: `when(userRepository.findById(5L)).thenReturn(Optional.of(user))`.
- Mock tanımı: `when(userRepository.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Veritabanı hazırlığı: `userRepository.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0))`.

### When (eylem)
- `authService.changeRole(5L, Role.LIBRARIAN)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(res.role()).isEqualTo(Role.LIBRARIAN)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `changeRole_updatesUserRole`.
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
   mvn test -Dtest='AuthServiceTest#changeRole_updatesUserRole'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
