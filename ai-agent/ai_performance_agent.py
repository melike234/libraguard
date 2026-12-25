"""LibraGuard AI Performans & Eşzamanlılık Test Ajanı (Bonus Agent #2).

Kritik uç noktalara paralel istekler atarak ortalama / p95 gecikme ve hata
oranını ölçer; ayrıca aynı ISBN ile eşzamanlı kayıt (race condition)
senaryosunu test ederek veri tutarlılığını doğrular.
"""

from __future__ import annotations

import os
import statistics
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import requests

REPORT_PATH = Path(__file__).resolve().parent / "reports" / "performance_report.md"


def measure_endpoint(base: str, path: str, auth: tuple[str, str] | None, total_requests: int = 20, workers: int = 5) -> dict:
    def hit(_: int) -> tuple[int, float]:
        t0 = time.perf_counter()
        r = requests.get(f"{base}{path}", auth=auth, timeout=10)
        return r.status_code, (time.perf_counter() - t0) * 1000.0

    with ThreadPoolExecutor(max_workers=workers) as pool:
        results = list(pool.map(hit, range(total_requests)))

    latencies = sorted(lat for _, lat in results)
    errors = sum(1 for code, _ in results if code >= 500 or code != 200)
    p95_idx = min(len(latencies) - 1, int(len(latencies) * 0.95))
    return {
        "path": path,
        "requests": total_requests,
        "errors": errors,
        "avg_ms": round(statistics.mean(latencies), 1),
        "p95_ms": round(latencies[p95_idx], 1),
        "max_ms": round(max(latencies), 1),
    }


def main() -> int:
    base = os.getenv("APP_BASE_URL", "http://localhost:8080").rstrip("/")
    password = os.getenv("DEMO_PASSWORD", "libraguard")
    admin_auth = ("admin", password)

    metrics = [
        measure_endpoint(base, "/actuator/health", None, total_requests=15, workers=5),
        measure_endpoint(base, "/api/books", admin_auth, total_requests=20, workers=5),
        measure_endpoint(base, "/api/members", admin_auth, total_requests=20, workers=5),
    ]

    # Eşzamanlı aynı ISBN testi: 5 paralel POST -> en fazla 1 adet 201, hiç 500 olmamalı
    suffix = str(int(time.time()))[-6:]
    isbn = f"978777{suffix}7"[:13]
    payload = {"title": "Perf Race Test", "author": "Agent", "isbn": isbn, "category": "Perf", "totalCopies": 1}

    def post_dup(_: int) -> int:
        r = requests.post(f"{base}/api/books", auth=admin_auth, json=payload, timeout=10)
        if r.status_code == 201:
            bid = r.json().get("id")
            if bid:
                requests.delete(f"{base}/api/books/{bid}", auth=admin_auth, timeout=10)
        return r.status_code

    with ThreadPoolExecutor(max_workers=5) as pool:
        statuses = list(pool.map(post_dup, range(5)))

    created_count = statuses.count(201)
    server_errors = sum(1 for s in statuses if s >= 500)
    race_ok = created_count == 1 and server_errors == 0

    rows = "\n".join(
        f"| `{m['path']}` | {m['requests']} | {m['errors']} | {m['avg_ms']} ms | {m['p95_ms']} ms | {m['max_ms']} ms |"
        for m in metrics
    )
    has_errors = any(m["errors"] > 0 for m in metrics) or not race_ok

    REPORT_PATH.parent.mkdir(parents=True, exist_ok=True)
    REPORT_PATH.write_text(
        f"""# LibraGuard AI Performans & Eşzamanlılık Raporu

- **Hedef URL:** `{base}`
- **Zaman:** `{time.strftime('%Y-%m-%d %H:%M:%S')}`

## 1. Yük & Gecikme Ölçümleri
| Uç Nokta | İstek | Hata | Ortalama | p95 | Maks |
|---|---:|---:|---:|---:|---:|
{rows}

## 2. Eşzamanlı Aynı ISBN (Race Condition) Testi
- **Paralel İstek:** 5
- **Dönen Durum Kodları:** `{statuses}`
- **Oluşturulan Kayıt Sayısı:** {created_count} (Beklenen: `1`)
- **Sonuç:** {'PASS' if race_ok else 'FAIL'}
""",
        encoding="utf-8",
    )
    print(f"[PerformanceAgent] Rapor: {REPORT_PATH} (race_ok={race_ok})")
    return 1 if has_errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
