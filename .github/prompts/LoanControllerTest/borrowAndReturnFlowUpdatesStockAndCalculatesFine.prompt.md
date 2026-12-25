---
agent: agent
description: "LoanControllerTest / borrowAndReturnFlowUpdatesStockAndCalculatesFine testini yaz"
---

# borrowAndReturnFlowUpdatesStockAndCalculatesFine

## Rol
Spring Boot ve MockMvc entegrasyon testi konusunda deneyimli bir test mühendisisin.

## Görev
`borrowAndReturnFlowUpdatesStockAndCalculatesFine` davranışını doğrula (borrow And Return Flow Updates Stock And Calculates Fine).

- Konum: `LoanControllerTest`
- Dosya: [LoanControllerTest.java](../../../src/test/java/com/libraguard/controller/LoanControllerTest.java)
- Metot: `void borrowAndReturnFlowUpdatesStockAndCalculatesFine()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [LoanController.java](../../../src/main/java/com/libraguard/controller/LoanController.java)
- [LoanService.java](../../../src/main/java/com/libraguard/service/LoanService.java)
- [LibraryPolicy.java](../../../src/main/java/com/libraguard/service/LibraryPolicy.java)
- [BorrowRequest.java](../../../src/main/java/com/libraguard/dto/BorrowRequest.java)
- [ReturnRequest.java](../../../src/main/java/com/libraguard/dto/ReturnRequest.java)

Test ortamı:
- Java 17, Spring Boot 3.4.3, `@SpringBootTest`, `@AutoConfigureMockMvc`, `@WithMockUser(roles = "ADMIN")`, H2.

## Senaryo

### Given (ön koşul)
- Test sınıfındaki hazırlık (`@BeforeEach`) ve bu senaryoya özel gerekli veri/kimlik durumu oluşturulur.

### When (eylem)
- `borrowAndReturnFlowUpdatesStockAndCalculatesFine` senaryosunu tetikleyen servis metodu, MockMvc HTTP isteği veya tarayıcı adımı çalıştırılır.

### Then (beklenen sonuç)
- Beklenen HTTP durum kodu, dönüş değeri, istisna tipi veya sayfa içeriği doğrulanır.
- Varsa veritabanı/stok/rol yan etkisi kalıcı olarak kontrol edilir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `borrowAndReturnFlowUpdatesStockAndCalculatesFine`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Repository/Servis mock'lama; stok değişimini ve ceza hesabını gerçek H2 üzerinde doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='LoanControllerTest#borrowAndReturnFlowUpdatesStockAndCalculatesFine'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
