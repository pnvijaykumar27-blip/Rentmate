# RentMate AI — QA Execution Summary

- **Execution Date:** 2026-12-15
- **Target Environment:** Local Staging (`http://127.0.0.1:8000/api`, `http://localhost:5173`, `http://127.0.0.1:5000`, MySQL `127.0.0.1:3306`)

## Suite Results

| Suite | Tool | Executed | Passed | Failed | Skipped/Blocked | Report |
|---|---|---:|---:|---:|---:|---|
| API Testing | `pytest` + `requests` | 10 | 10 | 0 | 0 | `testing/reports/api_junit.xml` |
| Selenium Web | Selenium Edge (headless) | 4 | 4 | 0 | 0 | `testing/reports/selenium_junit.xml` |
| Security Baseline | `pytest` (non-destructive) | 4 | 4 | 0 | 0 | `testing/reports/security_junit.xml` |
| Load Benchmark | `ThreadPoolExecutor` (10/50/100 conc.) | 3 levels | 3 | 0 | 0 | `testing/reports/load_report.json` |
| Appium Android | `Appium-Python-Client` | 0 | 0 | 0 | 3 (Blocked) | `testing/appium/test_android_appium.py` |

## Load Benchmark Metrics (`/api/properties/index.php?limit=10&page=1`)

| Concurrency | Total Requests | Errors | Error Rate | Throughput (RPS) | p50 (ms) | p95 (ms) | p99 (ms) |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 10 | 30 | 0 | 0.0% | 86.81 | 106.70 | 151.26 | 153.85 |
| 50 | 100 | 0 | 0.0% | 108.42 | 254.03 | 590.51 | 634.23 |
| 100 | 150 | 0 | 0.0% | 109.35 | 631.96 | 854.61 | 868.49 |

## Missing Local Infrastructure (Blocked / External)
- **Appium Server + Android Emulator:** Not running locally (`newman`, `k6`, `jmeter`, `zap.bat` also not installed locally). Scripts and GitHub Actions workflows are ready.
