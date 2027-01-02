# LibraGuard – Kütüphane Yönetim Sistemi

Yazılım Doğrulama ve Geçerleme dersi kapsamında geliştirilen **Çift CI/CD (GitHub Actions + Jenkins), 3 Rollü Yetkilendirme, 19 Ekranlık Koyu Tema Web Arayüzü, 75 Kitaplık Katalog, Clean Prompt Mimarisi ve 4 Yapay Zekâ Test Ajanlı Test Otomasyonu** projesi.

> **Dokümantasyon:** [DeveloperDocs.md](DeveloperDocs.md) · [ER Diyagramı](docs/ER_DIYAGRAMI.md) · [Gereksinimler & Yetki Matrisi](docs/GEREKSINIMLER.md) · [Jenkins & ngrok Rehberi](docs/jenkins-ngrok.md)

## Çift CI/CD Pipeline Akışı (Fail-Fast)

Hem **GitHub Actions** (`.github/workflows/ci.yml`) hem **Jenkins** (`Jenkinsfile`) aynı fail-fast sırasıyla çalışır:

```text
Code Commit
  -> 1. Unit Test (JUnit 5 + Mockito + JaCoCo Raporu & %60 Eşik)
  -> 2. Integration Test (Spring Boot Test + MockMvc + 400/401/403/404/409 + H2)
  -> 3. E2E Test (Selenium Headless Chrome + Hata Anı Ekran Görüntüsü)
  -> 4. AI Agent Suite (Gap Test Üretici + Fonksiyonel + Güvenlik + Performans)
  -> 5. Deploy (Docker Build + /actuator/health Smoke Testi)
```

Herhangi bir aşama başarısız olursa pipeline durur ve uygulama canlıya alınmaz.

## 3 Rollü Yetki Düzeyi (RBAC)

Demo hesapların şifresi: `libraguard` (giriş ekranında **Hızlı Test Girişi** açılır listesiyle 7 hesap hazır)

| Rol | Demo Kullanıcı(lar) | Yetkiler |
|---|---|---|
| **`ADMIN`** | `admin` | Tam erişim (Yönetim & Analitik grafikleri, manuel stok artırımı, Şikayet/Öneri analizi & üye aktifleştirme, Audit Log, kullanıcı/rol yönetimi, kitap, üye, ödünç/iade) |
| **`LIBRARIAN`** | `librarian` | Operasyon Masası (kitap ekle/düzenle/sil, üye yönet, ödünç ver/iade al, gecikmişler; `/admin/**` -> **403**) |
| **`MEMBER`** | `member`..`member5` | 75 kitaplık katalog (Kart/Liste + Favorilerim), detay (açıklama + alıntı), ödünç al, tarihli rezervasyon, Şikayet & Öneri, pasif üye aktifleştirme talebi (yönetim -> **403**, girişsiz -> **401**) |

## 19 Web Ekranı (Thymeleaf)

`/login`, `/register`, `/dashboard`, `/books`, `/books/{id}`, `/books/new`, `/books/{id}/edit`, `/members`, `/members/{id}`, `/loans`, `/loans/overdue`, `/my-loans`, `/feedback`, `/profile`, `/admin/stock`, `/admin/users`, `/admin/reports`, `/admin/feedback`, `/admin/audit-logs`, `/access-denied` (403).

## Test Sayıları & Clean Prompt Yapısı

- **Toplam:** **22 test sınıfı, 107 test — %100 YEŞİL**
  - `unit/` (**9 sınıf, 54 test**): JUnit 5 + Mockito ile iş kuralları ve sınır değerler
  - `controller/` + `integration/` + Smoke (**8 sınıf, 34 test**): Gerçek Spring Boot + MockMvc + H2 (`400/401/403/404/409`)
  - `e2e/` (**1 sınıf, 9 test**): Selenium Headless Chrome + hata anında otomatik PNG ekran görüntüsü (`TestWatcher`)
  - `ai/` (**4 sınıf, 10 test**): AI Gap, Fonksiyonel, Güvenlik ve Performans test paketleri
- **JaCoCo Kod Kapsama:** Alt eşik **`%60`**, güncel satır kapsama **`%85.2`** (`target/site/jacoco/index.html`)
- **Clean Prompt Şablonları:** [.github/prompts/README.md](.github/prompts/README.md) — her test sınıfı için klasör ve her test metodu için somut `Given/When/Then` içeren **107 `.prompt.md`** dosyası.

## AI Agent Suite (4 Ajan — Ücretsiz LLM / Ollama Destekli)

| Ajan | Görevi | Çıktı |
|---|---|---|
| `ai-agent/ai_gap_test_agent.py` | JaCoCo `jacoco.xml` raporundan gap bulur, ayrı klasöre JUnit testi üretir | `src/test/java/com/libraguard/ai/AiGeneratedGapTest.java` |
| `ai-agent/ai_test_agent.py` | OpenAPI analizi, canlı sınır/negatif testler, kök neden analizi | `ai-agent/reports/ai_test_report.md` |
| `ai-agent/ai_security_agent.py` | *(Bonus #1)* `401/403` RBAC, SQLi, XSS, şifre sızıntısı, güvenlik başlıkları | `ai-agent/reports/security_report.md` |
| `ai-agent/ai_performance_agent.py` | *(Bonus #2)* Paralel yük/p95 gecikme ve eşzamanlı aynı ISBN yarış testi | `ai-agent/reports/performance_report.md` |

Desteklenen ücretsiz LLM'ler: **Google Gemini API** (`GEMINI_API_KEY` — birincil), **Groq API** (`GROQ_API_KEY`), veya yerel **Ollama** (`OLLAMA_URL`). Örnek değişkenler için: [.env.example](.env.example).

## Yerelde Çalıştırma

```powershell
# Birim + Entegrasyon + AI testleri + JaCoCo %60 eşik kontrolü
mvn test jacoco:check

# Selenium E2E testleri (Headless Chrome)
mvn test -Dgroups=e2e "-Dsurefire.excludedGroups=skip-none"

# Uygulamayı başlat (Jenkins 8080 kullandığından yerelde 8081 önerilir)
# Web UI: http://localhost:8081 | Swagger: /swagger-ui.html | Health: /actuator/health
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"

# AI Ajanları çalıştır
pip install -r ai-agent/requirements.txt
$env:APP_BASE_URL = "http://localhost:8081"
python ai-agent/ai_gap_test_agent.py
python ai-agent/ai_test_agent.py
python ai-agent/ai_security_agent.py
python ai-agent/ai_performance_agent.py
```

## Docker & PostgreSQL ile Çalıştırma

```bash
# Tek komutla LibraGuard + PostgreSQL 16 (önerilen)
docker compose up --build

# Sadece uygulama container'ı (H2)
docker build -t libraguard:latest .
docker run -p 8081:8080 libraguard:latest
# Sağlık kontrolü: http://localhost:8081/actuator/health
```
