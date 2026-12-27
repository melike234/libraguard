---
agent: agent
description: "BookServiceTest / createBook_rejectsInvalidIsbnLengthOrLetters testini yaz"
---

# createBook_rejectsInvalidIsbnLengthOrLetters

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`createBook_rejectsInvalidIsbnLengthOrLetters` davranışını doğrula (create Book rejects Invalid Isbn Length Or Letters).

- Konum: `BookServiceTest`
- Dosya: [BookServiceTest.java](../../../src/test/java/com/libraguard/service/BookServiceTest.java)
- Metot: `void createBook_rejectsInvalidIsbnLengthOrLetters()`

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
- Girdi nesnesi: `new BookRequest("Deneme", "Yazar", "12345", "Roman", 1, 1)`.
- Girdi nesnesi: `new BookRequest("Deneme", "Yazar", "123456789X", "Roman", 1, 1)`.

### When (eylem)
- `bookService.createBook(shortIsbn))` çağrılır.
- `bookService.createBook(alphaIsbn))` çağrılır.

### Then (beklenen sonuç)
- `BusinessRuleException` istisnası fırlatılır.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `createBook_rejectsInvalidIsbnLengthOrLetters`.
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
   mvn test -Dtest='BookServiceTest#createBook_rejectsInvalidIsbnLengthOrLetters'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
