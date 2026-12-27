---
agent: agent
description: "LibraGuardE2ETest / memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers testini yaz"
---

# memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers

## Rol
Selenium WebDriver, Spring Boot ve E2E test otomasyonu konusunda deneyimli bir test mühendisisin.

## Görev
`memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers` davranışını doğrula (member Role Can View Books And My Loans But Gets403 On Admin And Members).

- Konum: `LibraGuardE2ETest`
- Dosya: [LibraGuardE2ETest.java](../../../src/test/java/com/libraguard/e2e/LibraGuardE2ETest.java)
- Metot: `void memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [WebController.java](../../../src/main/java/com/libraguard/controller/WebController.java)
- [ExtendedWebController.java](../../../src/main/java/com/libraguard/controller/ExtendedWebController.java)
- [SecurityConfig.java](../../../src/main/java/com/libraguard/config/SecurityConfig.java)
- [layout.html](../../../src/main/resources/templates/fragments/layout.html)

Test ortamı:
- Java 17, Spring Boot `RANDOM_PORT`, Selenium WebDriver 4.28.1 (Headless Chrome), hata anında ekran görüntüsü (`TestWatcher`).

## Senaryo

### Given (ön koşul)
- Tarayıcıda `member` / `libraguard` ile oturum açılır.

### When (eylem)
- Tarayıcı `baseUrl() + "/books"` adresine gider.
- Tarayıcı `baseUrl() + "/my-loans"` adresine gider.
- Tarayıcı `baseUrl() + "/members"` adresine gider.
- Tarayıcı `baseUrl() + "/admin/users"` adresine gider.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(driver.getPageSource()).contains("Kitaplar")`.
- Doğrulama: `assertThat(driver.getPageSource()).contains("Ödünçlerim")`.
- Doğrulama: `assertThat(driver.getPageSource()).contains("403")`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Mock kullanma; gerçek tarayıcı ve çalışan uygulama portu üzerinden doğrula.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none -Dtest='LibraGuardE2ETest#memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
