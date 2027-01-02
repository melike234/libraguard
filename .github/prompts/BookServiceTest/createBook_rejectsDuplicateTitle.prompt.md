---
agent: agent
description: "BookServiceTest / createBook_rejectsDuplicateTitle testini yaz"
---

# createBook_rejectsDuplicateTitle

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`createBook_rejectsDuplicateTitle` davranışını doğrula (create Book rejects Duplicate Title).

- Konum: `BookServiceTest`
- Dosya: [BookServiceTest.java](../../../src/test/java/com/libraguard/unit/BookServiceTest.java)
- Metot: `void createBook_rejectsDuplicateTitle()`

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
- Mock tanımı: `when(bookRepository.existsByIsbn("9780000000099")).thenReturn(false)`.
- Mock tanımı: `when(bookRepository.existsByTitleIgnoreCase("Dune")).thenReturn(true)`.
- Girdi nesnesi: `new BookRequest(" Dune ", "Frank Herbert", "9780000000099", "Bilim Kurgu", 2, 2)`.

### When (eylem)
- `bookService.createBook(req))` çağrılır.

### Then (beklenen sonuç)
- `DuplicateResourceException` istisnası fırlatılır.
- İstisna mesajı `"Dune"` ifadesini içerir.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `createBook_rejectsDuplicateTitle`.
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
   mvn test -Dtest='BookServiceTest#createBook_rejectsDuplicateTitle'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
