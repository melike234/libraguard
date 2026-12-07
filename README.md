# LibraGuard – Kütüphane Yönetim Sistemi

Yazılım Doğrulama ve Geçerleme dersi kapsamında geliştirilen, **CI/CD ve Yapay Zekâ Destekli Yazılım Test Otomasyonu** projesidir.

## Proje Amacı
Java (Spring Boot) tabanlı bir kütüphane yönetim web uygulaması (kitap kataloğu, stok takibi, üye yönetimi, ödünç/iade kuralları ve gecikme cezası hesaplamaları) geliştirmek ve tüm test–doğrulama–dağıtım süreçlerini GitHub Actions üzerinde uçtan uca otomatikleştirmektir.

## Planlanan CI/CD Pipeline Akışı
```text
Code Commit -> Unit Test (JUnit) -> Integration Test -> E2E Test (Selenium) -> AI Agent Test -> Deploy
```

## Kullanılacak Teknolojiler
- **Backend & Web UI:** Java 17, Spring Boot, Thymeleaf, Spring Data JPA, H2 / PostgreSQL
- **Birim & Entegrasyon Testleri:** JUnit 5, Mockito, Spring Boot Test (MockMvc), JaCoCo
- **E2E Testleri:** Selenium WebDriver (Headless Chrome)
- **AI Agent Test:** LLM API tabanlı otonom test senaryosu üretimi, yürütme ve log/hata analizi
- **CI/CD & Deploy:** GitHub Actions, Docker

## Yerel Çalıştırma
```bash
mvn spring-boot:run
```
Uygulama varsayılan olarak `http://localhost:8080` adresinde başlar. Sağlık kontrolü: `http://localhost:8080/actuator/health`.
