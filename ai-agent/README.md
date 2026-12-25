# LibraGuard AI Test Agent Suite (4 Ajan)

| Ajan | Görevi | Çıktı |
|---|---|---|
| `ai_test_agent.py` | OpenAPI analizi, sınır/negatif canlı API testleri, kök neden analizi | `ai-agent/reports/ai_test_report.md` |
| `ai_gap_test_agent.py` | JaCoCo `jacoco.xml` raporundan kapsanmayan metotları (gap) bulur, ayrı klasöre JUnit 5 testi üretir | `src/test/java/com/libraguard/ai/AiGeneratedGapTest.java` & `ai-agent/reports/gap_report.md` |
| `ai_security_agent.py` | *(Bonus #1)* `401/403` RBAC, SQLi, XSS, şifre sızıntısı ve güvenlik başlıkları testi | `ai-agent/reports/security_report.md` |
| `ai_performance_agent.py` | *(Bonus #2)* Paralel yük/gecikme (ort., p95) ve eşzamanlı aynı ISBN yarış durumu testi | `ai-agent/reports/performance_report.md` |

## Ücretsiz LLM API Seçenekleri

- `GEMINI_API_KEY` (Google Gemini API ücretsiz kota)
- `GROQ_API_KEY` (Groq ücretsiz kota)
- `OLLAMA_URL` (yerel açık kaynak Ollama, örn. `http://localhost:11434`)

## Çalıştırma

```bash
pip install -r ai-agent/requirements.txt
python ai-agent/ai_gap_test_agent.py
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_test_agent.py
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_security_agent.py
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_performance_agent.py
```
