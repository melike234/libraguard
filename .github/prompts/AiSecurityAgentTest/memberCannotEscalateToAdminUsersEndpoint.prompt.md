---
agent: agent
description: "AiSecurityAgentTest / memberCannotEscalateToAdminUsersEndpoint testini yaz"
---

# memberCannotEscalateToAdminUsersEndpoint

## Rol
Uygulama güvenliği, Spring Security ve OWASP testleri konusunda deneyimli bir test mühendisisin.

## Görev
`memberCannotEscalateToAdminUsersEndpoint` davranışını doğrula (member Cannot Escalate To Admin Users Endpoint).

- Konum: `AiSecurityAgentTest`
- Dosya: [AiSecurityAgentTest.java](../../../src/test/java/com/libraguard/ai/AiSecurityAgentTest.java)
- Metot: `void memberCannotEscalateToAdminUsersEndpoint()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [ai_security_agent.py](../../../ai-agent/ai_security_agent.py)
- [SecurityConfig.java](../../../src/main/java/com/libraguard/config/SecurityConfig.java)
- [AdminUserController.java](../../../src/main/java/com/libraguard/controller/AdminUserController.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, gerçek Spring Security + BCrypt (`com.libraguard.ai` paketi).

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `memberCannotEscalateToAdminUsersEndpoint` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `memberCannotEscalateToAdminUsersEndpoint`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Mock kullanıcı kullanma; gerçek `AppUser` kayıtları ve `httpBasic()` ile 401/403 ve sızıntı kontrolü yap.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='AiSecurityAgentTest#memberCannotEscalateToAdminUsersEndpoint'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
