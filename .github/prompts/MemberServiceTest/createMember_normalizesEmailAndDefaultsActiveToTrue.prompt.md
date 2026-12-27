---
agent: agent
description: "MemberServiceTest / createMember_normalizesEmailAndDefaultsActiveToTrue testini yaz"
---

# createMember_normalizesEmailAndDefaultsActiveToTrue

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`createMember_normalizesEmailAndDefaultsActiveToTrue` davranışını doğrula (create Member normalizes Email And Defaults Active To True).

- Konum: `MemberServiceTest`
- Dosya: [MemberServiceTest.java](../../../src/test/java/com/libraguard/service/MemberServiceTest.java)
- Metot: `void createMember_normalizesEmailAndDefaultsActiveToTrue()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [MemberService.java](../../../src/main/java/com/libraguard/service/MemberService.java)
- [Member.java](../../../src/main/java/com/libraguard/model/Member.java)
- [MemberRequest.java](../../../src/main/java/com/libraguard/dto/MemberRequest.java)
- [MemberResponse.java](../../../src/main/java/com/libraguard/dto/MemberResponse.java)
- [MemberRepository.java](../../../src/main/java/com/libraguard/repository/MemberRepository.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`MemberRepository` mock, `MemberService` gerçek).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(memberRepository.existsByEmailIgnoreCase("selin.kaya@example.com")).thenReturn(false)`.
- Mock tanımı: `when(memberRepository.save(any(Member.class))).thenAnswer(inv -> { Member saved = inv.getArgument(0)`.
- Veritabanı hazırlığı: `memberRepository.save(any(Member.class))).thenAnswer(inv -> { Member saved = inv.getArgument(0)`.
- Girdi nesnesi: `new MemberRequest(" Selin Kaya ", " Selin.Kaya@Example.COM ", null)`.

### When (eylem)
- `memberService.createMember(req)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(res.id()).isEqualTo(1L)`.
- Doğrulama: `assertThat(res.fullName()).isEqualTo("Selin Kaya")`.
- Doğrulama: `assertThat(res.email()).isEqualTo("selin.kaya@example.com")`.
- Doğrulama: `assertThat(res.active()).isTrue()`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `createMember_normalizesEmailAndDefaultsActiveToTrue`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Yalnızca `MemberRepository` mock'lanmalıdır; `MemberService` iş mantığı gerçek çalıştırılmalıdır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='MemberServiceTest#createMember_normalizesEmailAndDefaultsActiveToTrue'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
