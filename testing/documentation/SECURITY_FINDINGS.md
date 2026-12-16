# RentMate AI — Security & Vulnerability Testing Findings

**Target Environment:** Local staging (`http://127.0.0.1:8000/api`)  
**Suite:** `testing/security/scanners/test_security_suite.py`  
**Reports:** `testing/security/reports/security_report.html`, `testing/security/reports/security_junit.xml`

---

## Executed Automated Security Checks (4 / 4 Passed)

| Test ID | Scenario | Result | Evidence |
| --- | --- | --- | --- |
| `SEC-001` | SQL Injection in `auth/login.php` & `properties/index.php` | **Passed** | SQLi payloads rejected safely without SQL syntax/PDO exception leakage (`test_vul_001_sql_injection_in_login_and_search`). |
| `SEC-002` | Broken Access Control & IDOR | **Passed** | Tenant Bearer token rejected on landlord-only `properties/stats.php` and `tenants/index.php`; unauthenticated requests rejected (`test_vul_002_broken_access_control_and_idor`). |
| `SEC-003` | Insecure File Upload Validation | **Passed** | Malicious `.php` script upload rejected by backend validation (`test_vul_003_file_upload_validation_rejects_php_script`). |
| `SEC-004` | Sensitive Data Exposure & CORS | **Passed** | Password hashes/plaintext omitted from `auth/me.php` and `properties/index.php`; CORS headers present (`test_vul_004_password_not_exposed_and_cors_headers`). |

---

## Static & DAST Configurations Ready for CI / Staging

- **Bandit Python SAST (`ml_service/`):** Configured in `testing/security/configurations/bandit.yaml` and `.github/workflows/security-testing.yml`.
- **OWASP ZAP Baseline DAST:** Configured in `testing/security/configurations/owasp_zap_baseline.yml` for manual `workflow_dispatch` against authorized staging URLs only.
- **Remaining 296 Security Cases (`SEC-005`..`SEC-300`):** Tracked as `Not Executed` in `testing/test-cases/Complete_Software_Testing_Suite.xlsx` pending full OWASP ZAP / MobSF / Dependency-Check runs in CI or staging.
