---
agent: agent
description: "MemberServiceTest / updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull testini yaz"
---

# updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull` davranışını doğrula (update Member updates Fields And Preserves Status When Active Is Null).

- Konum: `MemberServiceTest`
- Dosya: [MemberServiceTest.java](../../../src/test/java/com/libraguard/service/MemberServiceTest.java)
- Metot: `void updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull()`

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
- Mock tanımı: `when(memberRepository.findById(2L)).thenReturn(Optional.of(existing))`.
- Mock tanımı: `when(memberRepository.existsByEmailIgnoreCaseAndIdNot("yeni@example.com"...).thenReturn(false)`.
- Mock tanımı: `when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Veritabanı hazırlığı: `memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0))`.
- Girdi nesnesi: `new Member("Eski Ad", "eski@example.com", false)`.
- Girdi nesnesi: `new MemberRequest("Yeni Ad", "YENI@example.com", null)`.

### When (eylem)
- `memberService.updateMember(2L, update)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(res.fullName()).isEqualTo("Yeni Ad")`.
- Doğrulama: `assertThat(res.email()).isEqualTo("yeni@example.com")`.
- Doğrulama: `assertThat(res.active()).isFalse()`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull`.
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
   mvn test -Dtest='MemberServiceTest#updateMember_updatesFieldsAndPreservesStatusWhenActiveIsNull'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
