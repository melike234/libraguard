# LibraGuard – Kütüphane Yönetim Sistemi

Yazılım Doğrulama ve Geçerleme dersi kapsamında geliştirilen **CI/CD ve Yapay Zekâ Destekli Yazılım Test Otomasyonu** projesi.

## CI/CD Pipeline Akışı (Fail-Fast)

```text
Code Commit
  -> 1. Unit Test (JUnit 5 + Mockito + JaCoCo Raporu)
  -> 2. Integration Test (Spring Boot Test + MockMvc + H2 DB)
  -> 3. E2E Test (Selenium Headless Chrome + Hata Ekran Görüntüsü)
  -> 4. AI Agent Test (OpenAPI Analizi + Sınır/Negatif Testler + LLM Raporu & Kök Neden Analizi)
  -> 5. Deploy (Docker Build + /actuator/health Smoke Testi)
```

Herhangi bir aşama başarısız olursa pipeline durur ve uygulama deploy edilmez.

## Teknoloji Yığını

- **Backend:** Java 17, Spring Boot 3.4.3, Spring Data JPA, Spring Validation, Spring Boot Actuator
- **Veritabanı:** H2 (geliştirme/test) & PostgreSQL (`prod` profili)
- **Arayüz:** Thymeleaf (5 sayfa: Giriş, Ana Sayfa, Kitaplar, Üyeler, Ödünç & İade)
- **API Dokümantasyonu:** Swagger / OpenAPI (`/swagger-ui.html`, `/v3/api-docs`)
- **Test & Otomasyon:** JUnit 5, Mockito, JaCoCo, MockMvc, Selenium WebDriver (Headless Chrome)
- **AI Agent:** Python 3.12 + `requests` (Gemini API / Groq / Ollama destekli)
- **Deploy:** Multi-stage `Dockerfile` + GitHub Actions

## İş Kuralları

- Stok `0` ise kitap ödünç verilemez.
- Bir üye aynı anda en fazla **3 aktif kitap** ödünç alabilir.
- **14 gün ücretsiz**, sonrasında günlük **5 TL** gecikme cezası (üst sınır **150 TL**).
- Gecikmiş kitabı veya pasif durumu olan üye yeni kitap alamaz.
- İade edilmiş kayıt tekrar iade edilemez.
- ISBN **10 veya 13 hane** ve **benzersiz** olmalıdır.

## Yerelde Çalıştırma

```bash
# Testleri çalıştır (Unit + Integration + JaCoCo eşik kontrolü)
mvn test jacoco:check

# Selenium E2E testlerini çalıştır (Headless Chrome)
mvn test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none

# Uygulamayı başlat (http://localhost:8080 | Demo giriş: admin / libraguard)
mvn spring-boot:run

# AI Test Ajanını çalıştır
pip install -r ai-agent/requirements.txt
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_test_agent.py
```

## Docker ile Çalıştırma

```bash
docker build -t libraguard:latest .
docker run -p 8080:8080 libraguard:latest
# Sağlık kontrolü: http://localhost:8080/actuator/health
```
