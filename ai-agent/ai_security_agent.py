"""LibraGuard AI Güvenlik Test Ajanı (Bonus Agent #1).

Çalışan uygulamaya karşı gerçek güvenlik testleri yürütür:
- Yetkisiz erişim (401)
- 3 rol arasında yetki aşımı / RBAC (403)
- SQL Injection & XSS girdi dayanıklılığı
- Şifre / hash sızıntı kontrolü
- Güvenlik HTTP başlıkları kontrolü
"""

from __future__ import annotations

import os
import time
from pathlib import Path

import requests

REPORT_PATH = Path(__file__).resolve().parent / "reports" / "security_report.md"


def check(name: str, expected: str, passed: bool, detail: str) -> dict:
    return {"name": name, "expected": expected, "passed": passed, "detail": detail}


def main() -> int:
    base = os.getenv("APP_BASE_URL", "http://localhost:8080").rstrip("/")
    password = os.getenv("DEMO_PASSWORD", "libraguard")
    admin_auth = ("admin", password)
    lib_auth = ("librarian", password)
    mem_auth = ("member", password)

    checks: list[dict] = []

    # 1. Kimliksiz erişim -> 401
    for path in ["/api/books", "/api/members", "/api/loans", "/api/admin/users", "/api/auth/me"]:
        r = requests.get(f"{base}{path}", timeout=10)
        checks.append(check(f"Yetkisiz GET {path}", "401", r.status_code == 401, f"HTTP {r.status_code}"))

    # 2. MEMBER rol aşımı -> 403
    for path in ["/api/members", "/api/loans", "/api/admin/users"]:
        r = requests.get(f"{base}{path}", auth=mem_auth, timeout=10)
        checks.append(check(f"MEMBER -> GET {path}", "403", r.status_code == 403, f"HTTP {r.status_code}"))

    r = requests.post(
        f"{base}/api/books",
        auth=mem_auth,
        json={"title": "Yetkisiz", "author": "X", "isbn": "9781234567000", "category": "Test", "totalCopies": 1},
        timeout=10,
    )
    checks.append(check("MEMBER -> POST /api/books", "403", r.status_code == 403, f"HTTP {r.status_code}"))

    # 3. LIBRARIAN rol aşımı -> 403 on admin
    r = requests.get(f"{base}/api/admin/users", auth=lib_auth, timeout=10)
    checks.append(check("LIBRARIAN -> GET /api/admin/users", "403", r.status_code == 403, f"HTTP {r.status_code}"))

    # 4. SQL Injection denemesi (500 dönmemeli)
    sqli = "' OR '1'='1"
    r = requests.get(f"{base}/api/books", auth=admin_auth, params={"query": sqli}, timeout=10)
    checks.append(check("SQL Injection araması", "HTTP 200 (boş/güvenli)", r.status_code == 200, f"HTTP {r.status_code}"))

    # 5. XSS girdi dayanıklılığı (500 dönmemeli)
    xss = "<script>alert('xss')</script>"
    r = requests.get(f"{base}/api/books", auth=admin_auth, params={"query": xss}, timeout=10)
    checks.append(check("XSS sorgu dayanıklılığı", "HTTP 200 (500 değil)", r.status_code == 200, f"HTTP {r.status_code}"))

    # 6. Şifre / hash sızıntı kontrolü
    r = requests.get(f"{base}/api/admin/users", auth=admin_auth, timeout=10)
    body = r.text.lower()
    no_leak = r.status_code == 200 and "passwordhash" not in body and "$2a$" not in body
    checks.append(check("Şifre/hash sızıntı kontrolü", "Sızıntı yok", no_leak, f"HTTP {r.status_code}"))

    # 7. Güvenlik başlıkları
    r = requests.get(f"{base}/login", timeout=10)
    has_nosniff = r.headers.get("X-Content-Type-Options", "").lower() == "nosniff"
    has_frame = bool(r.headers.get("X-Frame-Options"))
    checks.append(check("X-Content-Type-Options: nosniff", "Var", has_nosniff, r.headers.get("X-Content-Type-Options", "Yok")))
    checks.append(check("X-Frame-Options başlığı", "Var", has_frame, r.headers.get("X-Frame-Options", "Yok")))

    passed = sum(1 for c in checks if c["passed"])
    failed = len(checks) - passed

    rows = "\n".join(
        f"| {c['name']} | {c['expected']} | {'PASS' if c['passed'] else 'FAIL'} | `{c['detail']}` |"
        for c in checks
    )
    REPORT_PATH.parent.mkdir(parents=True, exist_ok=True)
    REPORT_PATH.write_text(
        f"""# LibraGuard AI Güvenlik Test Raporu

- **Hedef URL:** `{base}`
- **Toplam Kontrol:** {len(checks)} (**{passed} PASS**, **{failed} FAIL**)
- **Zaman:** `{time.strftime('%Y-%m-%d %H:%M:%S')}`

| Güvenlik Kontrolü | Beklenen | Durum | Detay |
|---|---|:---:|---|
{rows}
""",
        encoding="utf-8",
    )
    print(f"[SecurityAgent] Rapor: {REPORT_PATH} ({passed}/{len(checks)} PASS)")
    return 1 if failed else 0


if __name__ == "__main__":
    raise SystemExit(main())
