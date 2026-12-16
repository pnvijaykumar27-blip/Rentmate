# RentMate AI — Complete Software Testing, Security & Performance Framework

## 1. Detected Project Architecture
- **Web Frontend:** React 18 + Vite + TypeScript + Tailwind CSS (`web-app/`, port `5173`)
- **Mobile Application:** Native Android Kotlin + Jetpack Compose + Material 3 + Retrofit/OkHttp (`app/`, package `com.smamove.rentmate`)
- **Backend REST API:** PHP 8.x + PDO (`backend/api/`, port `8000`)
- **Database:** MySQL / MariaDB (`rentmate_db` on `127.0.0.1:3306`, 17 InnoDB tables)
- **AI / OCR Microservice:** Python Flask + scikit-learn Random Forest + Windows Media OCR / pdfplumber (`ml_service/`, port `5000`)

## 2. Directory Structure
```
testing/
├── mobile/          # Appium UiAutomator2 Page Objects, config & tests (MOB-001..MOB-300)
├── website/         # Selenium WebDriver Page Objects, config & tests (WEB-001..WEB-300)
├── security/        # Non-destructive OWASP/IDOR/SQLi/XSS/Upload scanners & ZAP/Bandit configs (SEC-001..SEC-300)
├── performance/     # k6 VU profiles & Python concurrent benchmark runner (PERF-001..PERF-300)
├── test-cases/      # Complete_Software_Testing_Suite.xlsx (1,200 unique cases + Summary Dashboard)
├── test-data/       # Synthetic QA templates (no real credentials)
├── documentation/   # Security & performance reports
└── README.md
```

## 3. Prerequisites & Setup
- Local services running: MySQL (`3306`), PHP (`8000`), Flask ML/OCR (`5000`), Vite (`5173`).
- Python dependencies (`ml_service\venv\Scripts\python.exe`): `pytest`, `pytest-html`, `requests`, `selenium`, `openpyxl`.
- Optional tools:
  - **Mobile UI Execution:** Appium Server (`127.0.0.1:4723`) + `UiAutomator2` driver + Android Emulator (`adb devices`).
  - **Extended Load / Security:** `k6` CLI and Docker OWASP ZAP (`ghcr.io/zaproxy/zaproxy:stable`).

## 4. Running Tests Locally

```powershell
$py = "ml_service\venv\Scripts\python.exe"

# Website Selenium Tests (POM + HTML & JUnit XML reports)
& $py -m pytest testing/website/tests/test_website_selenium.py -v --junitxml=testing/website/reports/website_junit.xml --html=testing/website/reports/website_report.html --self-contained-html

# Security & Vulnerability Baseline (Non-Destructive)
& $py -m pytest testing/security/scanners/test_security_suite.py -v --junitxml=testing/security/reports/security_junit.xml --html=testing/security/reports/security_report.html --self-contained-html

# Controlled Load Benchmark (10, 50, 100 concurrent users)
& $py testing/performance/scripts/run_performance_suite.py

# Mobile Appium Tests (requires Appium Server + Emulator + Debug APK)
& $py -m pytest testing/mobile/tests/test_mobile_appium.py -v --junitxml=testing/mobile/reports/mobile_junit.xml
```

## 5. GitHub Actions Workflows
- `.github/workflows/mobile-testing.yml`: Builds Android debug APK & verifies Appium test suite syntax/discovery on push/PR/manual.
- `.github/workflows/website-testing.yml`: Spins up MySQL 8.4 + PHP 8.2 + Vite and runs headless Selenium tests on push/PR/manual.
- `.github/workflows/security-testing.yml`: Runs safe non-destructive security & Bandit checks on push/PR; OWASP ZAP runs on `workflow_dispatch` only.
- `.github/workflows/performance-testing.yml`: Runs `k6` load stages on `workflow_dispatch` only using `secrets.STAGING_API_URL`.

## 6. Known Limitations
- **Mobile UI Execution:** Local environment lacks an active Appium Server and Android Emulator, so Appium UI execution is marked `Not Executed` (or `Blocked` when attempted without emulator) while APK compilation and test syntax/discovery are verified.
- **300-VU Stress & OWASP ZAP Active Scan:** Restricted to manual `workflow_dispatch` against approved staging URLs.
