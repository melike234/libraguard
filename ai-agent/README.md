# LibraGuard AI Test Agent

Bu ajan, çalışan LibraGuard uygulamasına karşı otomatik sınır ve negatif testler çalıştırır, OpenAPI uç noktalarını analiz eder, mevcut test dosyalarındaki eksikleri raporlar ve hata durumunda loglardan kök neden analizi üretir.

## Çalıştırma

```bash
pip install -r ai-agent/requirements.txt
APP_BASE_URL=http://localhost:8080 python ai-agent/ai_test_agent.py
```

## Ücretsiz LLM API Seçenekleri (Opsiyonel)

- `GEMINI_API_KEY` (Google Gemini API ücretsiz kota)
- `GROQ_API_KEY` (Groq ücretsiz kota)
- `OLLAMA_URL` (yerel Ollama sunucusu, örn. `http://localhost:11434`)

Anahtar verilmezse ajan canlı HTTP testlerini yine çalıştırır ve yerel kural tabanlı analiz raporu üretir (`ai-agent/reports/ai_test_report.md`).
