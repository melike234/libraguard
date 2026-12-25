"""LibraGuard Yapay Zeka Destekli Test Ajanı.

6 Temel Yetenek:
1. Gereksinim ve OpenAPI (/v3/api-docs) analizinden test senaryosu üretimi
2. Mevcut JUnit test dosyalarını tarayarak eksik test durumlarının tespiti
3. Çalışan uygulamaya karşı sınır/negatif HTTP senaryolarını otomatik çalıştırma
4. Beklenmeyen davranışları (yanlış durum kodu, 5xx, eksik hata gövdesi) yakalama
5. Anlaşılır Markdown test raporu üretme
6. Hata durumunda uygulama loglarını inceleyip kök neden analizi yapma
"""

from __future__ import annotations

import json
import os
import sys
import time
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any

import requests

ROOT_DIR = Path(__file__).resolve().parent.parent
REPORT_DIR = Path(__file__).resolve().parent / "reports"
REPORT_PATH = REPORT_DIR / "ai_test_report.md"


@dataclass
class ScenarioResult:
    name: str
    method: str
    path: str
    expected_status: int
    actual_status: int | None
    passed: bool
    elapsed_ms: int
    note: str


def call_llm(prompt: str) -> str | None:
    """GEMINI_API_KEY, GROQ_API_KEY veya OLLAMA_URL varsa ücretsiz LLM API çağırır."""
    gemini_key = os.getenv("GEMINI_API_KEY", "").strip()
    if gemini_key:
        models = [os.getenv("GEMINI_MODEL", "gemini-2.5-flash"), "gemini-3.6-flash", "gemini-2.0-flash"]
        for model in dict.fromkeys(models):
            try:
                url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={gemini_key}"
                resp = requests.post(
                    url,
                    json={"contents": [{"parts": [{"text": prompt}]}]},
                    timeout=30,
                )
                if resp.ok:
                    data = resp.json()
                    return data["candidates"][0]["content"]["parts"][0]["text"]
            except Exception as exc:
                print(f"[AI Agent] Gemini ({model}) çağrısı başarısız: {exc}", file=sys.stderr)

    groq_key = os.getenv("GROQ_API_KEY", "").strip()
    if groq_key:
        try:
            resp = requests.post(
                "https://api.groq.com/openai/v1/chat/completions",
                headers={"Authorization": f"Bearer {groq_key}"},
                json={
                    "model": "llama-3.1-8b-instant",
                    "messages": [{"role": "user", "content": prompt}],
                },
                timeout=30,
            )
            if resp.ok:
                return resp.json()["choices"][0]["message"]["content"]
        except Exception as exc:
            print(f"[AI Agent] Groq API çağrısı başarısız: {exc}", file=sys.stderr)

    ollama_url = os.getenv("OLLAMA_URL", "").strip()
    if ollama_url:
        try:
            resp = requests.post(
                f"{ollama_url.rstrip('/')}/api/generate",
                json={"model": os.getenv("OLLAMA_MODEL", "llama3.2"), "prompt": prompt, "stream": False},
                timeout=45,
            )
            if resp.ok:
                return resp.json().get("response")
        except Exception as exc:
            print(f"[AI Agent] Ollama çağrısı başarısız: {exc}", file=sys.stderr)

    return None


def analyze_openapi(base_url: str) -> list[str]:
    """OpenAPI şemasından uç noktaları çıkarır."""
    try:
        resp = requests.get(f"{base_url}/v3/api-docs", timeout=10)
        resp.raise_for_status()
        paths = resp.json().get("paths", {})
        endpoints = []
        for path, methods in sorted(paths.items()):
            for method in sorted(methods.keys()):
                endpoints.append(f"{method.upper()} {path}")
        return endpoints
    except Exception as exc:
        print(f"[AI Agent] OpenAPI okunamadı: {exc}", file=sys.stderr)
        return []


def inspect_existing_tests() -> list[str]:
    """Mevcut Java test sınıflarındaki test metodlarını listeler."""
    test_dir = ROOT_DIR / "src" / "test" / "java"
    found: list[str] = []
    if not test_dir.exists():
        return found
    for path in sorted(test_dir.rglob("*.java")):
        content = path.read_text(encoding="utf-8", errors="ignore")
        rel = path.relative_to(ROOT_DIR).as_posix()
        count = content.count("@Test")
        found.append(f"{rel} ({count} test)")
    return found


def run_http_scenario(
    base_url: str,
    name: str,
    method: str,
    path: str,
    expected_status: int,
    payload: dict[str, Any] | None = None,
    auth: tuple[str, str] | None = None,
) -> tuple[ScenarioResult, requests.Response | None]:
    url = f"{base_url}{path}"
    start = time.perf_counter()
    try:
        resp = requests.request(method, url, json=payload, auth=auth, timeout=10)
        elapsed_ms = int((time.perf_counter() - start) * 1000)
        passed = resp.status_code == expected_status
        note = "Beklenen sonuç alındı."
        if not passed:
            note = f"Beklenen HTTP {expected_status}, dönen HTTP {resp.status_code}."
        elif resp.status_code >= 400:
            body_text = resp.text[:160].replace("\n", " ")
            if "message" not in body_text and "status" not in body_text:
                note = "Durum kodu doğru ancak standart ApiError gövdesi eksik."
        return (
            ScenarioResult(
                name=name,
                method=method,
                path=path,
                expected_status=expected_status,
                actual_status=resp.status_code,
                passed=passed,
                elapsed_ms=elapsed_ms,
                note=note,
            ),
            resp,
        )
    except Exception as exc:
        elapsed_ms = int((time.perf_counter() - start) * 1000)
        return (
            ScenarioResult(
                name=name,
                method=method,
                path=path,
                expected_status=expected_status,
                actual_status=None,
                passed=False,
                elapsed_ms=elapsed_ms,
                note=f"İstek hatası: {exc}",
            ),
            None,
        )


def execute_boundary_scenarios(base_url: str) -> list[ScenarioResult]:
    results: list[ScenarioResult] = []
    suffix = str(int(time.time()))[-6:]
    admin_auth = ("admin", os.getenv("DEMO_PASSWORD", "libraguard"))

    # 1. Sağlık kontrolü
    res, _ = run_http_scenario(base_url, "Actuator health kontrolü", "GET", "/actuator/health", 200)
    results.append(res)

    # 2. Negatif: 10/13 hane dışı ISBN
    res, _ = run_http_scenario(
        base_url,
        "Geçersiz ISBN uzunluğu reddi",
        "POST",
        "/api/books",
        400,
        {"title": "Hatali ISBN", "author": "AI", "isbn": "12345", "category": "Test", "totalCopies": 1},
        auth=admin_auth,
    )
    results.append(res)

    # 3. Negatif: Sıfır kopya sayısı
    res, _ = run_http_scenario(
        base_url,
        "Toplam kopya = 0 sınır değeri reddi",
        "POST",
        "/api/books",
        400,
        {"title": "Sifir Kopya", "author": "AI", "isbn": f"978001{suffix}1"[:13], "category": "Test", "totalCopies": 0},
        auth=admin_auth,
    )
    results.append(res)

    # 4. Pozitif + Çakışma (409)
    unique_isbn = f"978999{suffix}9"[:13]
    book_payload = {
        "title": f"AI Test Kitabi {suffix}",
        "author": "AI Agent",
        "isbn": unique_isbn,
        "category": "Otomasyon",
        "totalCopies": 1,
        "availableCopies": 1,
    }
    res, created_book_resp = run_http_scenario(
        base_url, "Geçerli kitap oluşturma", "POST", "/api/books", 201, book_payload, auth=admin_auth
    )
    results.append(res)
    book_id = created_book_resp.json().get("id") if created_book_resp is not None and created_book_resp.ok else None

    res, _ = run_http_scenario(
        base_url, "Aynı ISBN tekrar ekleme (409 Conflict)", "POST", "/api/books", 409, book_payload, auth=admin_auth
    )
    results.append(res)

    # 5. Negatif: Olmayan kitap ve ödünç kaydı (404)
    res, _ = run_http_scenario(base_url, "Olmayan kitap sorgusu (404)", "GET", "/api/books/999999", 404, auth=admin_auth)
    results.append(res)
    res, _ = run_http_scenario(base_url, "Olmayan ödünç kaydı (404)", "GET", "/api/loans/999999", 404, auth=admin_auth)
    results.append(res)

    # 6. Negatif: Geçersiz e-posta formatı (400)
    res, _ = run_http_scenario(
        base_url,
        "Geçersiz üye e-posta reddi",
        "POST",
        "/api/members",
        400,
        {"fullName": "AI Uye", "email": "gecersiz-eposta", "active": True},
        auth=admin_auth,
    )
    results.append(res)

    # 7. Pasif üye ödünç alamaz
    passive_payload = {"fullName": f"Pasif AI Uye {suffix}", "email": f"ai.passive.{suffix}@test.local", "active": False}
    res, passive_resp = run_http_scenario(
        base_url, "Pasif üye oluşturma", "POST", "/api/members", 201, passive_payload, auth=admin_auth
    )
    results.append(res)
    passive_id = passive_resp.json().get("id") if passive_resp is not None and passive_resp.ok else None

    if book_id and passive_id:
        res, _ = run_http_scenario(
            base_url,
            "Pasif üyenin kitap ödünç almasının engellenmesi",
            "POST",
            "/api/loans/borrow",
            400,
            {"bookId": book_id, "memberId": passive_id},
            auth=admin_auth,
        )
        results.append(res)

    # 8. Temizlik (oluşturulan test verilerini sil)
    if book_id:
        res, _ = run_http_scenario(base_url, "AI test kitabını temizleme", "DELETE", f"/api/books/{book_id}", 204, auth=admin_auth)
        results.append(res)
    if passive_id:
        res, _ = run_http_scenario(base_url, "AI pasif üyeyi temizleme", "DELETE", f"/api/members/{passive_id}", 204, auth=admin_auth)
        results.append(res)

    return results


def read_log_tail(log_path: str | None) -> str:
    if not log_path:
        return ""
    path = Path(log_path)
    if not path.exists():
        return ""
    lines = path.read_text(encoding="utf-8", errors="ignore").splitlines()
    return "\n".join(lines[-80:])


def build_report(
    base_url: str,
    endpoints: list[str],
    existing_tests: list[str],
    results: list[ScenarioResult],
    ai_insights: str,
    root_cause: str,
) -> str:
    passed = sum(1 for r in results if r.passed)
    failed = len(results) - passed
    rows = "\n".join(
        f"| {r.name} | `{r.method} {r.path}` | {r.expected_status} | {r.actual_status} | "
        f"{'PASS' if r.passed else 'FAIL'} | {r.elapsed_ms} ms | {r.note} |"
        for r in results
    )
    endpoint_list = "\n".join(f"- `{e}`" for e in endpoints) or "- OpenAPI uç noktaları okunamadı."
    test_list = "\n".join(f"- `{t}`" for t in existing_tests) or "- Test dosyası bulunamadı."

    return f"""# LibraGuard AI Agent Test Raporu

- **Hedef URL:** `{base_url}`
- **Toplam Senaryo:** {len(results)} (**{passed} PASS**, **{failed} FAIL**)
- **Zaman:** `{time.strftime('%Y-%m-%d %H:%M:%S')}`

## 1. Keşfedilen API Uç Noktaları (OpenAPI)
{endpoint_list}

## 2. Mevcut Test Dosyaları İncelemesi
{test_list}

## 3. Otomatik Sınır ve Negatif Senaryo Sonuçları
| Senaryo | İstek | Beklenen | Gerçek | Durum | Süre | Not |
|---|---|---:|---:|:---:|---:|---|
{rows}

## 4. Yapay Zekâ Değerlendirmesi & Eksik Test Önerileri
{ai_insights}

## 5. Kök Neden Analizi (Log İncelemesi)
{root_cause}
"""


def main() -> int:
    base_url = os.getenv("APP_BASE_URL", "http://localhost:8080").rstrip("/")
    log_path = os.getenv("APP_LOG_PATH", "")

    endpoints = analyze_openapi(base_url)
    existing_tests = inspect_existing_tests()
    results = execute_boundary_scenarios(base_url)
    failures = [r for r in results if not r.passed]

    prompt = (
        "Sen LibraGuard kütüphane yönetim sistemi için kıdemli bir QA mühendisisin. "
        "Türkçe, kısa ve maddeler halinde şu 2 başlığı üret:\n"
        "1) Eksik olabilecek ek negatif/sınır test senaryoları\n"
        "2) Çalıştırılan sonuçların kısa değerlendirmesi\n\n"
        f"API Uç Noktaları: {json.dumps(endpoints, ensure_ascii=False)}\n"
        f"Mevcut Testler: {json.dumps(existing_tests, ensure_ascii=False)}\n"
        f"Sonuçlar: {json.dumps([asdict(r) for r in results], ensure_ascii=False)}"
    )
    ai_insights = call_llm(prompt) or (
        "*(Canlı LLM API anahtarı tanımlı olmadığı için yerel kural tabanlı analiz çalıştırıldı.)*\n"
        "- Eşzamanlı ödünç alma (son kopya için iki paralel istek) senaryosu eklenebilir.\n"
        "- Çok uzun başlık/yazar (>200 karakter) ve özel karakter/XSS girdileri test edilebilir.\n"
        "- `availableCopies > totalCopies` güncelleme sınır testi genişletilebilir.\n"
        "- `GEMINI_API_KEY`, `GROQ_API_KEY` veya `OLLAMA_URL` tanımlanarak canlı LLM analizi açılabilir."
    )

    if failures:
        log_tail = read_log_tail(log_path)
        rca_prompt = (
            "Aşağıdaki başarısız test senaryoları ve uygulama loglarına göre Türkçe kök neden analizi yap:\n"
            f"Hatalar: {json.dumps([asdict(f) for f in failures], ensure_ascii=False)}\n"
            f"Loglar:\n{log_tail}"
        )
        root_cause = call_llm(rca_prompt) or (
            f"Toplam **{len(failures)}** senaryo başarısız oldu. "
            "Hata alan uç noktalar ve dönen durum kodları yukarıdaki tabloda işaretlendi."
        )
    else:
        root_cause = "Başarısız senaryo bulunmadığı için kök neden analizi gerektiren bir hata tespit edilmedi."

    REPORT_DIR.mkdir(parents=True, exist_ok=True)
    report = build_report(base_url, endpoints, existing_tests, results, ai_insights, root_cause)
    REPORT_PATH.write_text(report, encoding="utf-8")
    print(f"[AI Agent] Rapor oluşturuldu: {REPORT_PATH}")
    print(f"[AI Agent] Sonuç: {len(results) - len(failures)}/{len(results)} PASS")

    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
