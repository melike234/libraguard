# LibraGuard – Kütüphane Yönetim Sistemi

Yazılım Doğrulama ve Geçerleme dersi kapsamında geliştirilen **Çift CI/CD (GitHub Actions + Jenkins), 3 Rollü Yetkilendirme, 15 Ekranlık Web Arayüzü, Clean Prompt Mimarisi ve Yapay Zekâ Destekli Test Otomasyonu** projesi.

## Çift CI/CD Pipeline Akışı (Fail-Fast)

Hem **GitHub Actions** (`.github/workflows/ci.yml`) hem **Jenkins** (`Jenkinsfile`) aynı fail-fast sırasıyla çalışır:

```text
Code Commit
  -> 1. Unit Test (JUnit 5 + Mockito + JaCoCo Raporu & %60 Eşik)
  -> 2. Integration Test (Spring Boot Test + MockMvc + 400/401/403/404/409 + H2)
  -> 3. E2E Test (Selenium Headless Chrome + Hata Ekran Görüntüsü)
  -> 4. AI Agent Suite (Gap Test Üretici + Fonksiyonel + Güvenlik + Performans)
  -> 5. Deploy (Docker Build + /actuator/health Smoke Testi)
```

Herhangi bir aşama başarısız olursa pipeline durur ve deploy edilmez. Jenkins şifre sıfırlama ve **ngrok** webhook kurulumu için: [docs/jenkins-ngrok.md](docs/jenkins-ngrok.md).

## 3 Rollü Yetki Düzeyi (RBAC)

Demo hesapların şifresi: `libraguard`

| Rol | Demo Kullanıcı | Yetkiler |
|---|---|---|
| **`ADMIN`** | `admin` | Tam erişim (kullanıcı/rol yönetimi, raporlar, kitap, üye, ödünç/iade) |
| **`LIBRARIAN`** | `librarian` | Kitap ekle/düzenle/sil, üye yönet, ödünç ver/iade al, gecikmişler (`/admin/**` -> **403**) |
| **`MEMBER`** | `member` | Kitap kataloğu görüntüleme, kendi ödünç/ceza geçmişi, profil (yazma/yönetim -> **403**, girişsiz -> **401**) |

## 15 Web Ekranı (Thymeleaf)

`/login`, `/register`, `/dashboard`, `/books`, `/books/{id}`, `/books/new`, `/books/{id}/edit`, `/members`, `/members/{id}`, `/loans`, `/loans/overdue`, `/my-loans`, `/profile`, `/admin/users`, `/admin/reports`, `/access-denied` (403).

## Test Sayıları & Clean Prompt Yapısı

- **Toplam:** **15 test sınıfı, 73 test** (36 birim + 28 entegrasyon/controller/web + 7 Selenium E2E + 2 AI tarafından üretilen test).
- **Clean Prompt Şablonları:** [.github/prompts/README.md](.github/prompts/README.md) — her test sınıfı için klasör ve her test metodu için `.prompt.md` dosyası (73 prompt).

## AI Agent Suite (4 Ajan — Ücretsiz LLM / Ollama Destekli)

| Ajan | Görevi | Çıktı |
|---|---|---|
| `ai-agent/ai_gap_test_agent.py` | JaCoCo `jacoco.xml` raporundan gap bulur, ayrı klasöre JUnit testi üretir | `src/test/java/com/libraguard/ai/AiGeneratedGapTest.java` |
| `ai-agent/ai_test_agent.py` | OpenAPI analizi, canlı sınır/negatif testler, kök neden analizi | `ai-agent/reports/ai_test_report.md` |
| `ai-agent/ai_security_agent.py` | *(Bonus #1)* `401/403` RBAC, SQLi, XSS, şifre sızıntısı, güvenlik başlıkları | `ai-agent/reports/security_report.md` |
| `ai-agent/ai_performance_agent.py` | *(Bonus #2)* Paralel yük/p95 gecikme ve eşzamanlı aynı ISBN yarış testi | `ai-agent/reports/performance_report.md` |

Desteklenen ücretsiz LLM'ler: `GEMINI_API_KEY`, `GROQ_API_KEY`, veya yerel `OLLAMA_URL`.

## Yerelde Çalıştırma

```bash
# Birim + Entegrasyon + AI üretilen testler + JaCoCo eşik kontrolü
mvn test jacoco:check

# Selenium E2E testleri (Headless Chrome)
mvn test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none

# Uygulamayı başlat (http://localhost:8080 | Swagger: /swagger-ui.html)
mvn spring-boot:run

# AI Ajanları çalıştır
pip install -r ai-agent/requirements.txt
python ai-agent/ai_gap_test_agent.py
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_test_agent.py
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_security_agent.py
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_performance_agent.py
```

## Docker ile Çalıştırma

```bash
docker build -t libraguard:latest .
docker run -p 8080:8080 libraguard:latest
# Sağlık kontrolü: http://localhost:8080/actuator/health
```
