# Jenkins + ngrok Kurulum ve Şifre Sıfırlama Rehberi

LibraGuard projesi **hem GitHub Actions (`.github/workflows/ci.yml`) hem Jenkins (`Jenkinsfile`)** ile çalışır. İki pipeline da **fail-fast** mantığındadır: herhangi bir test aşaması başarısız olursa sonraki aşamalar ve deploy durur.

## 1. Unutulan Jenkins Admin Şifresini Sıfırlama (Windows)

1. Jenkins servisini durdur (`services.msc` -> **Jenkins** -> Durdur).
2. `JENKINS_HOME` klasöründeki `config.xml` dosyasını aç (genellikle `C:\ProgramData\Jenkins\.jenkins\config.xml` veya `%USERPROFILE%\.jenkins\config.xml`).
3. `<useSecurity>true</useSecurity>` satırını geçici olarak `<useSecurity>false</useSecurity>` yapıp kaydet.
4. Jenkins servisini başlat ve tarayıcıdan `http://localhost:8080` (veya Jenkins portun) adresine şifresiz gir.
5. **Manage Jenkins -> Security** bölümünden güvenliği yeniden aç (**Jenkins' own user database**) ve `admin` kullanıcısına yeni şifre tanımla.

## 2. ngrok ile GitHub Webhook Bağlantısı

Yereldeki Jenkins'in GitHub push olaylarını alması için:

```bash
# Jenkins 8080 portundaysa (farklıysa kendi portunu yaz)
ngrok http 8080
```

1. ngrok'un verdiği `https://xxxx.ngrok-free.app` adresini kopyala.
2. GitHub reposunda **Settings -> Webhooks -> Add webhook** aç:
   - **Payload URL:** `https://xxxx.ngrok-free.app/github-webhook/` *(sondaki `/` önemli!)*
   - **Content type:** `application/json`
   - **Events:** *Just the push event*
3. Jenkins'te **New Item -> Pipeline** oluştur:
   - **Build Triggers:** `GitHub hook trigger for GITScm polling` işaretle.
   - **Pipeline Definition:** `Pipeline script from SCM` -> **Git** -> `https://github.com/melike234/libraguard.git` -> Branch: `*/main` -> Script Path: `Jenkinsfile`.

## 3. Ücretsiz LLM API Anahtarlarını Ekleme

İsteğe bağlı olarak Jenkins Credentials veya GitHub Secrets altına ekleyebilirsin:
- `GEMINI_API_KEY` (Google Gemini ücretsiz kota)
- `GROQ_API_KEY` (Groq ücretsiz kota)
- veya yerel bilgisayarda `OLLAMA_URL=http://localhost:11434`

Anahtar eklenmese bile ajanlar canlı testleri çalıştırıp rapor üretmeye devam eder.
