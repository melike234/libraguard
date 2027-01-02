# LibraGuard — Gereksinimler, İş Kuralları ve Yetki Matrisi

## 1. Temel İş Kuralları
| # | Kural | Doğrulama Yeri |
|---|---|---|
| 1 | Stok `0` ise kitap ödünç verilemez; rezervasyon ise stoktan bağımsız olarak belirtilen ileri bir tarihe yapılabilir (geçmiş tarih engelli). | `LoanService`, `ReservationService` |
| 2 | Bir üye aynı anda en fazla **3 aktif kitap** ödünç alabilir. | `LibraryPolicy`, `LoanService` |
| 3 | Üye zaten elinde aktif olarak bulunan aynı kitabı ikinci kez ödünç alamaz. | `LoanService` |
| 4 | Ödünç süresi **14 gün ücretsizdir**; sonrasında günlük **5 TL** gecikme cezası uygulanır (**üst sınır 150 TL**). | `LibraryPolicy` |
| 5 | Gecikmiş kitabı bulunan veya **pasif** durumdaki üye yeni kitap ödünç alamaz (pasif üye aktifleştirme talebi gönderebilir). | `LoanService`, `ExtendedWebController` |
| 6 | İade edilmiş bir ödünç kaydı tekrar iade edilemez. | `LoanService` |
| 7 | ISBN yalnızca **10 veya 13 haneli** rakamlardan oluşmalı ve benzersiz olmalıdır; ayrıca aynı **kitap adı** veya aynı **üye ad soyad / e-posta** ile mükerrer kayıt engellenir (`409 Conflict`). | `BookService`, `MemberService`, `GlobalExceptionHandler` |
| 8 | Ödünçte kopyası bulunan kitap silinemez. | `BookService` |
| 9 | Admin kendi oturumundaki `ADMIN` rolünü düşürerek sistemi kilitleyemez. | `ExtendedWebController` |

---

## 2. 3 Rollü Yetki Matrisi (RBAC)
| Özellik / Ekran | `MEMBER` (Üye) | `LIBRARIAN` (Kütüphaneci) | `ADMIN` (Yönetici) |
|---|:---:|:---:|:---:|
| Giriş / Kayıt / Profil / Şifre Değiştir | ✅ | ✅ | ✅ |
| Kitap Kataloğu (Kart/Liste), Arama, Detay | ✅ | ✅ | ✅ |
| Kendi Ödünçleri, Self-Borrow, Tarihli Rezervasyon, Favorilerim, Şikayet & Öneri | ✅ | — | — |
| Pasif Üyelik Aktifleştirme Talebi Gönderme | ✅ | — | — |
| Kitap Ekle / Düzenle / Sil | ❌ (`403`) | ✅ | ✅ |
| Üyeler, Aktif/Pasif, Ödünç Ver / İade Al, Gecikmişler | ❌ (`403`) | ✅ | ✅ |
| Yönetim Analitik & Grafikler (`/admin/reports`) | ❌ (`403`) | ❌ (`403`) | ✅ |
| Stok Yönetimi & Manuel Stok Artırımı (`/admin/stock`, `/admin/books/{id}/restock`) | ❌ (`403`) | ❌ (`403`) | ✅ |
| Şikayet & Öneri Analizi, Yanıtlama ve Üye Aktifleştirme (`/admin/feedback`) | ❌ (`403`) | ❌ (`403`) | ✅ |
| Kullanıcı & Rol Yönetimi (`/admin/users`) | ❌ (`403`) | ❌ (`403`) | ✅ |
| İşlem Geçmişi / Audit Log (`/admin/audit-logs`) | ❌ (`403`) | ❌ (`403`) | ✅ |

---

## 3. Zorunlu Fail-Fast CI/CD & Test Kalite Kapıları
1. **Unit Testler + JaCoCo (`>= %60` eşiği):** JUnit 5 + Mockito ile iş kuralları ve sınır değerler.
2. **Integration Testler:** Spring Boot Test + MockMvc + H2 ile gerçek katman ve `400/401/403/404/409` doğrulaması.
3. **E2E Testler:** Selenium WebDriver (Headless Chrome) + hata anında otomatik PNG ekran görüntüsü (`TestWatcher`).
4. **4 Yapay Zekâ Test Ajanı:** Birincil **Google Gemini API (`GEMINI_API_KEY`)**, yedek **Groq API** ve yerel **Ollama** destekli Gap, Fonksiyonel, Güvenlik ve Performans ajanları (`ai-agent/` + `com.libraguard.ai`).
5. **Deploy & Smoke Test:** `Dockerfile` / `docker-compose.yml` (PostgreSQL 16) + `/actuator/health -> UP` doğrulaması.
