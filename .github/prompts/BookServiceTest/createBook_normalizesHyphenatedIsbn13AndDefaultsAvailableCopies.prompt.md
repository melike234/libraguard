---
agent: agent
description: "BookServiceTest / createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies testini yaz"
---

# createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies` davranışını doğrula (create Book normalizes Hyphenated Isbn13 And Defaults Available Copies).

- Konum: `BookServiceTest`
- Dosya: [BookServiceTest.java](../../../src/test/java/com/libraguard/service/BookServiceTest.java)
- Metot: `void createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies()`

## Bağlam
Yazmaya başlamadan önce şu dosyaları oku:
- [BookService.java](../../../src/main/java/com/libraguard/service/BookService.java)
- [Book.java](../../../src/main/java/com/libraguard/model/Book.java)
- [BookRequest.java](../../../src/main/java/com/libraguard/dto/BookRequest.java)
- [BookResponse.java](../../../src/main/java/com/libraguard/dto/BookResponse.java)
- [BookRepository.java](../../../src/main/java/com/libraguard/repository/BookRepository.java)

Test ortamı:
- Java 17, JUnit 5, Mockito (`BookRepository` mock, `BookService` gerçek).

## Senaryo

### Given (ön koşul)
- Mock tanımı: `when(bookRepository.existsByIsbn("9786051234567")).thenReturn(false)`.
- Mock tanımı: `when(bookRepository.save(any(Book.class))).thenAnswer(inv -> { Book saved = inv.getArgument(0)`.
- Veritabanı hazırlığı: `bookRepository.save(any(Book.class))).thenAnswer(inv -> { Book saved = inv.getArgument(0)`.

### When (eylem)
- `bookService.createBook(req)` çağrılır.

### Then (beklenen sonuç)
- Doğrulama: `assertThat(res.id()).isEqualTo(10L)`.
- Doğrulama: `assertThat(res.isbn()).isEqualTo("9786051234567")`.
- Doğrulama: `assertThat(res.totalCopies()).isEqualTo(4)`.
- Doğrulama: `assertThat(res.availableCopies()).isEqualTo(4)`.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies`.
- `src/main` altındaki kodu değiştirme. Uygulama beklenen sonucu vermiyorsa testi gevşetme, farkı raporla.
- Yalnızca `BookRepository` mock'lanmalıdır; `BookService` iş mantığı gerçek çalıştırılmalıdır.
- Yeni bağımlılık ekleme.

## Kaçınılacaklar
- Yalnızca HTTP durum koduna bakıp yanıt gövdesi veya kalıcı yan etki kontrolünü atlama.
- Başka testlerin verisine bağımlı kırılgan test yazma.

## Çıktı
1. Test metodunu (ve gerekiyorsa eksik import'ları) dosyaya ekle.
2. Testi çalıştır:

   ```bash
   mvn test -Dtest='BookServiceTest#createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
