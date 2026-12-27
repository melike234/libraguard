---
agent: agent
description: "BookServiceTest / getBookById_throwsWhenNotFound testini yaz"
---

# getBookById_throwsWhenNotFound

## Rol
Spring Boot ve JUnit 5/Mockito konusunda deneyimli bir test mühendisisin.

## Görev
`getBookById_throwsWhenNotFound` davranışını doğrula (get Book By Id throws When Not Found).

- Konum: `BookServiceTest`
- Dosya: [BookServiceTest.java](../../../src/test/java/com/libraguard/service/BookServiceTest.java)
- Metot: `void getBookById_throwsWhenNotFound()`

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
- Mock tanımı: `when(bookRepository.findById(99L)).thenReturn(Optional.empty())`.

### When (eylem)
- `bookService.getBookById(99L))` çağrılır.

### Then (beklenen sonuç)
- `ResourceNotFoundException` istisnası fırlatılır.

## Kurallar
- Yalnızca bu test metodunu yaz veya güncelle. Metot zaten varsa kopyasını oluşturma, bu tanıma göre düzelt.
- Metot adını aynen koru: `getBookById_throwsWhenNotFound`.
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
   mvn test -Dtest='BookServiceTest#getBookById_throwsWhenNotFound'
   ```

3. Sonucu tek cümleyle bildir. Test geçmezse beklenen ve gerçekleşen değeri yaz.

## Kabul kriterleri
- [ ] "Then" bölümündeki her madde için bir doğrulama var.
- [ ] Test tek başına çalıştırıldığında geçiyor.
- [ ] Yalnızca belirtilen test dosyası değişti.
