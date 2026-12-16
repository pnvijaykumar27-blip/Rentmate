# RentMate AI — Load & Performance Baseline Report

**Target Environment:** Local PHP built-in server (`http://127.0.0.1:8000/api`) + MySQL (`127.0.0.1:3306`)  
**Executed At:** `2026-12-16 08:37:32`  
**Script:** `testing/performance/scripts/run_performance_suite.py`  
**Raw Output:** `testing/performance/reports/load_report.json`

---

## Executed Concurrency Benchmarks (`/properties/index.php?limit=10&page=1`)

| Test ID | Concurrency (Simulated VUs) | Total Requests | Errors | Error Rate | Throughput (RPS) | p50 (ms) | p95 (ms) | p99 (ms) |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| `PERF-001` | 10 | 30 | 0 | 0.0% | 65.41 | 142.40 | 159.10 | 160.68 |
| `PERF-002` | 50 | 100 | 0 | 0.0% | 83.73 | 489.88 | 814.35 | 818.86 |
| `PERF-003` | 100 | 150 | 0 | 0.0% | 100.37 | 493.33 | 1068.09 | 1105.06 |

---

## Notes & Scope

- Simulated virtual-user concurrency levels (10, 50, 100) completed with **0.0% HTTP error rate**.
- **k6 Load Script:** `testing/performance/scenarios/k6_load_suite.js` is prepared for staging execution and GitHub Actions (`performance-testing.yml` via `workflow_dispatch`). `k6` CLI is not installed locally on Windows.
- **Remaining 297 Performance Cases (`PERF-004`..`PERF-300`):** Tracked as `Not Executed` in `testing/test-cases/Complete_Software_Testing_Suite.xlsx` pending k6 staging execution.
