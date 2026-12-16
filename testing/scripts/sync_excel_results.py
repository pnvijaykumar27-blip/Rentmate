import datetime
import json
from pathlib import Path
import openpyxl

ROOT = Path(__file__).resolve().parents[2]
XLSX_PATH = ROOT / "testing" / "test-cases" / "Complete_Software_Testing_Suite.xlsx"
PERF_REPORT_PATH = ROOT / "testing" / "performance" / "reports" / "load_report.json"


def main() -> None:
    wb = openpyxl.load_workbook(XLSX_PATH)
    ws_web = wb["Website Testing"]
    all_headers = [ws_web.cell(1, c).value for c in range(1, ws_web.max_column + 1)]
    print("Headers:", all_headers)

    with open(PERF_REPORT_PATH, "r", encoding="utf-8") as f:
        perf = json.load(f)["results"]

    today = datetime.date.today().isoformat()

    updates = {
        "Website Testing": {
            "WEB-001": (
                "Passed",
                "Selenium Chrome headless verified Landing Page and /role-selection navigation (test_web_001_landing_and_role_selection PASSED).",
            ),
            "WEB-002": (
                "Passed",
                "Selenium verified invalid login error feedback displayed on /login without crash (test_web_002_invalid_login_feedback PASSED).",
            ),
            "WEB-003": (
                "Passed",
                "Selenium verified Landlord login & protected routes /landlord/dashboard, /properties, /tenants, /maintenance (test_web_003_landlord_portal_and_routes PASSED).",
            ),
            "WEB-004": (
                "Passed",
                "Selenium verified Tenant login, RBAC redirect away from landlord routes, and mobile 390x844 responsive layout (test_web_004_tenant_portal_rbac_and_responsive PASSED).",
            ),
        },
        "Security Testing": {
            "SEC-001": (
                "Passed",
                "SQLi payloads in auth/login.php and properties/index.php rejected safely without SQL error leakage (test_vul_001 PASSED).",
            ),
            "SEC-002": (
                "Passed",
                "Tenant token blocked from landlord-only properties/stats.php & tenants/index.php; unauthenticated requests rejected (test_vul_002 PASSED).",
            ),
            "SEC-003": (
                "Passed",
                "Malicious .php upload rejected by backend file validation (test_vul_003 PASSED).",
            ),
            "SEC-004": (
                "Passed",
                "Password hash/plaintext not exposed in /auth/me.php or /properties/index.php; CORS headers verified (test_vul_004 PASSED).",
            ),
        },
        "Load and Performance Testing": {
            "PERF-001": (
                "Passed",
                f"Concurrency {perf[0]['concurrency']}: {perf[0]['total_requests']} reqs, {perf[0]['errors']} errors, RPS={perf[0]['rps']}, p95={perf[0]['p95_ms']}ms.",
            ),
            "PERF-002": (
                "Passed",
                f"Concurrency {perf[1]['concurrency']}: {perf[1]['total_requests']} reqs, {perf[1]['errors']} errors, RPS={perf[1]['rps']}, p95={perf[1]['p95_ms']}ms.",
            ),
            "PERF-003": (
                "Passed",
                f"Concurrency {perf[2]['concurrency']}: {perf[2]['total_requests']} reqs, {perf[2]['errors']} errors, RPS={perf[2]['rps']}, p95={perf[2]['p95_ms']}ms.",
            ),
        },
        "Mobile Application Testing": {
            "MOB-001": (
                "Blocked",
                "Skipped in local pytest run: Appium Server (http://127.0.0.1:4723) / Android Emulator not running locally.",
            ),
            "MOB-002": (
                "Blocked",
                "Skipped in local pytest run: Appium Server (http://127.0.0.1:4723) / Android Emulator not running locally.",
            ),
            "MOB-003": (
                "Blocked",
                "Skipped in local pytest run: Appium Server (http://127.0.0.1:4723) / Android Emulator not running locally.",
            ),
        },
    }

    col_idx = {h: i + 1 for i, h in enumerate(all_headers)}
    seen_ids = set()
    counts = {}

    for sheet_name in [
        "Mobile Application Testing",
        "Website Testing",
        "Security Testing",
        "Load and Performance Testing",
    ]:
        ws = wb[sheet_name]
        sheet_updates = updates.get(sheet_name, {})
        counts[sheet_name] = 0
        for r in range(2, ws.max_row + 1):
            tc_id = ws.cell(r, col_idx["Test Case ID"]).value
            if tc_id:
                seen_ids.add(tc_id)
                counts[sheet_name] += 1
            if tc_id in sheet_updates:
                status, actual = sheet_updates[tc_id]
                ws.cell(r, col_idx["Actual Result"]).value = actual
                ws.cell(r, col_idx["Execution Status"]).value = status
                if "Execution Date" in col_idx:
                    ws.cell(r, col_idx["Execution Date"]).value = today

    wb.save(XLSX_PATH)
    print("Counts per sheet:", counts)
    print("Total unique IDs:", len(seen_ids))


if __name__ == "__main__":
    main()
