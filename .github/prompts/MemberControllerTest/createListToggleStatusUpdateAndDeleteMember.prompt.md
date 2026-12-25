---
agent: agent
description: "MemberControllerTest / createListToggleStatusUpdateAndDeleteMember testini yaz"
---

# createListToggleStatusUpdateAndDeleteMember

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`createListToggleStatusUpdateAndDeleteMember` davranışını doğrula (create List Toggle Status Update And Delete Member).

- Konum: `MemberControllerTest`
- Dosya: [MemberControllerTest.java](../../../src/test/java/com/libraguard/controller/MemberControllerTest.java)
- Metot: `void createListToggleStatusUpdateAndDeleteMember()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [MemberController.java](../../../src/main/java/com/libraguard/controller/MemberController.java)
- [MemberService.java](../../../src/main/java/com/libraguard/service/MemberService.java)
- [MemberRequest.java](../../../src/main/java/com/libraguard/dto/MemberRequest.java)
- [MemberStatusRequest.java](../../../src/main/java/com/libraguard/dto/MemberStatusRequest.java)
- [GlobalExceptionHandler.java](../../../src/main/java/com/libraguard/exception/GlobalExceptionHandler.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, `@WithMockUser(roles = "ADMIN")`, H2.

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `createListToggleStatusUpdateAndDeleteMember` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `createListToggleStatusUpdateAndDeleteMember`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Repository/Servis mock'lama; gerçek H2 veritabanı üzerinden doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='MemberControllerTest#createListToggleStatusUpdateAndDeleteMember'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
