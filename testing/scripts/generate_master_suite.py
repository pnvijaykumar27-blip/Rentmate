"""
Generates testing/test-cases/Complete_Software_Testing_Suite.xlsx with:
  1. Mobile Application Testing (MOB-001..MOB-300)
  2. Website Testing (WEB-001..WEB-300)
  3. Security Testing (SEC-001..SEC-300)
  4. Load and Performance Testing (PERF-001..PERF-300)
  5. Summary Dashboard (Excel formulas + breakdown)
"""

import os
import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation
from openpyxl.formatting.rule import CellIsRule

OUT_XLSX = os.path.abspath(
    os.path.join(os.path.dirname(__file__), "..", "test-cases", "Complete_Software_Testing_Suite.xlsx")
)

HEADERS = [
    "Test Case ID",
    "Platform",
    "Module",
    "Testing Type",
    "Test Scenario",
    "Preconditions",
    "Test Steps",
    "Test Data",
    "Expected Result",
    "Actual Result",
    "Execution Status",
    "Priority",
    "Severity",
    "Automation Status",
    "Evidence Reference",
    "Remarks",
]

PRIORITIES = ["Critical", "High", "Medium", "Low"]
SEVERITIES = ["Critical", "High", "Medium", "Low"]

MOBILE_MODULES = [
    ("App Launch & Install", "Functional", "com.smamove.rentmate cold start, splash, theme init, base URL resolution"),
    ("Registration & Role Selection", "Functional", "RoleSelectionScreen, SignUpScreen, 10-digit mobile, password policy"),
    ("Login & Biometric Auth", "Functional", "LoginScreen, Bearer token storage in TokenManager, BiometricPrompt"),
    ("Session & Logout", "Functional", "auth/me.php session restore, 401 token revocation redirect, logout race guard"),
    ("Tenant Dashboard", "Functional", "TenantDashboardScreen, assigned property, rent due, active lease card"),
    ("Landlord Dashboard", "Functional", "LandlordDashboardScreen, KPI stats, revenue summary, quick actions"),
    ("Property Discovery & Details", "Functional", "PropertyListScreen, filters, PropertyDetailScreen, favorites"),
    ("Location Search", "Functional", "LocationSearchScreen, Tamil Nadu District/City/Locality autocomplete"),
    ("Tenant Management & Add Tenant", "Functional", "TenantListScreen, AddTenantScreen, vacant property dropdown, invite code"),
    ("Maintenance Requests", "Functional", "MaintenanceRequestScreen, photo multipart upload, 5-stage status timeline"),
    ("Payments & Digital Receipts", "Functional", "PayRentScreen, initiate.php, verify.php, ReceiptScreen"),
    ("Messages & Chat", "Functional", "MessagesScreen, ChatScreen, 3s polling, mark_read.php, profile photos"),
    ("Notifications & Profile", "Functional", "NotificationsScreen, ProfileScreen, photo upload, SettingsScreen dark mode"),
    ("AI Rent Prediction", "Functional", "RentalPricePredictionScreen, T. Nagar / Chennai geo features, Retry button"),
    ("Offline, Lifecycle & Accessibility", "Compatibility", "Airplane mode recovery, rotation, TalkBack labels, low memory"),
]

MOBILE_VARIATIONS = [
    "Happy path verification",
    "Empty required input validation",
    "Boundary length and numeric format check",
    "Invalid server response / 4xx error banner",
    "Network timeout / offline fallback behavior",
    "Unauthorized 401 session expiration handling",
    "Role-based permission restriction check",
    "State persistence across screen rotation",
    "Loading spinner and duplicate submit prevention",
    "Light and Dark Material 3 theme contrast",
    "Pull/auto refresh synchronization with MySQL",
    "Empty state rendering when zero records exist",
    "Special characters & Unicode (₹) rendering",
    "Slow 3G latency & retry button recovery",
    "Navigation back-stack integrity check",
    "Accessibility contentDescription & touch target",
    "Large list scrolling & pagination performance",
    "Deep-link / parameter passing accuracy",
    "Cross-platform sync with React web portal",
    "Memory & lifecycle background/foreground resume",
]

WEB_MODULES = [
    ("Landing & Public Discovery", "UI/Functional", "/ LandingPage, hero CTA, featured properties from API"),
    ("Role Selection & Registration", "UI/Functional", "/role-selection, /register, 10-digit phone, password rules"),
    ("Login & Session Persistence", "UI/Functional", "/login?role=..., AuthContext, localStorage token, refresh"),
    ("Landlord Dashboard", "UI/Functional", "/landlord/dashboard KPIs, collection summary, recent tickets"),
    ("Tenant Dashboard", "UI/Functional", "/tenant/dashboard lease card, Pending approval, messages card"),
    ("Properties Listing & Search", "UI/Functional", "/properties, /search, Tamil Nadu cascading dropdowns, pagination"),
    ("Property Details & Enquiry", "UI/Functional", "/properties/:id, AI recommendations, Message Landlord enquiry"),
    ("Add & Edit Property", "UI/Functional", "/properties/new, /properties/:id/edit, Vacant default, photo upload"),
    ("Tenant Management", "UI/Functional", "/tenants, /tenants/:id, Add Tenant modal, invite code, close lease"),
    ("Payments & OCR Receipt Scan", "UI/Functional", "/pay-rent, /payments, /payments/:id/receipt, OCR Receipt Scanner"),
    ("Maintenance & Status Sync", "UI/Functional", "/maintenance, /maintenance/new, /maintenance/:id timeline"),
    ("Messages & Unread Badges", "UI/Functional", "/messages, Sidebar unread badge, mark_read.php"),
    ("Notifications", "UI/Functional", "/notifications, unread filter, mark single/all read"),
    ("Profile & Settings", "UI/Functional", "/profile, photo upload/remove, /settings, password change"),
    ("AI Rent Predictor & Responsive", "UI/Functional", "/ai-predictor, desktop 1366px / tablet 768px / mobile 390px"),
]

WEB_VARIATIONS = [
    "Happy path end-to-end UI flow",
    "Client-side field validation error display",
    "Server 4xx/5xx error banner and Retry button",
    "AuthContext cache clear on account switch",
    "ProtectedRoute redirect when unauthenticated",
    "Role-based route guard (Landlord vs Tenant)",
    "Debounced search & filter query params",
    "Pagination next/previous page state",
    "Loading skeleton & empty state rendering",
    "Duplicate form submission prevention while pending",
    "Multipart image upload preview & validation",
    "Dark mode Tailwind class & contrast check",
    "Desktop (1366x900) layout & sidebar check",
    "Tablet (768x1024) responsive grid check",
    "Mobile (390x844) drawer & touch layout check",
    "Keyboard Tab/Enter accessibility check",
    "Browser refresh session preservation",
    "Logout token invalidation & redirect",
    "Console error-free rendering check",
    "Cross-platform sync with Android client",
]

SEC_TOPICS = [
    ("SQL Injection", "auth/login.php", "Parameterized PDO prepared statements"),
    ("SQL Injection", "properties/index.php", "Search/filter query escaping"),
    ("SQL Injection", "locations/index.php", "District/city/locality lookup"),
    ("Cross-Site Scripting (XSS)", "properties/create.php", "Stored script marker encoding"),
    ("Cross-Site Scripting (XSS)", "messages/send.php", "Chat message HTML sanitization"),
    ("Cross-Site Scripting (XSS)", "maintenance/create.php", "Ticket title/description encoding"),
    ("Broken Access Control", "properties/stats.php", "Tenant blocked with HTTP 403"),
    ("Broken Access Control", "tenants/index.php", "Tenant blocked with HTTP 403"),
    ("IDOR", "properties/delete.php", "Non-owner landlord blocked"),
    ("IDOR", "maintenance/detail.php", "Unrelated user blocked with HTTP 403"),
    ("IDOR", "messages/index.php", "Other tenant private chat blocked"),
    ("IDOR", "payments/receipt.php", "Other user receipt blocked with HTTP 403"),
    ("Authentication & Token", "auth/me.php", "Missing/malformed/revoked Bearer token -> 401"),
    ("Session Management", "auth/logout.php", "SHA-256 token_hash marked revoked=1"),
    ("Password Security", "auth/register.php", "bcrypt password_hash & complexity rules"),
    ("File Upload Security", "payments/ocr-scan.php", "Reject .php/.exe/oversized uploads via finfo"),
    ("File Upload Security", "properties/create.php", "Reject non-image MIME payloads"),
    ("CORS & Headers", "config/cors.php", "Allowed origins, methods, OPTIONS 204"),
    ("Sensitive Data Exposure", "auth/me.php", "No password_hash/DB credentials in JSON"),
    ("Mobile & Dependency Security", "Android/ml_service", "EncryptedSharedPreferences & pip/npm audit"),
]

SEC_VECTORS = [
    "Classic single-quote tautology payload",
    "Union-based extraction attempt",
    "Time-delay blind probe (non-destructive)",
    "Reflected script tag marker",
    "Event-handler attribute marker",
    "Cross-tenant horizontal privilege escalation",
    "Tenant-to-landlord vertical escalation",
    "Spoofed landlord_id in JSON body",
    "Expired or revoked Bearer token replay",
    "Tampered Authorization header format",
    "Double-extension executable file upload",
    "Spoofed Content-Type MIME mismatch",
    "Oversized >10MB upload rejection",
    "Unauthenticated access to private endpoint",
    "Disallowed HTTP method (PUT/DELETE probe)",
]

PERF_ENDPOINTS = [
    ("GET /api/properties/index.php", "Properties Discovery"),
    ("GET /api/locations/index.php", "Tamil Nadu Locations"),
    ("POST /api/auth/login.php", "Authentication"),
    ("POST /api/auth/register.php", "Registration"),
    ("GET /api/auth/me.php", "Profile & Lease"),
    ("GET /api/properties/stats.php", "Landlord Stats"),
    ("GET /api/tenants/index.php", "Tenant Roster"),
    ("GET /api/leases/index.php", "Leases List"),
    ("GET /api/payments/index.php", "Payments History"),
    ("GET /api/payments/summary.php", "Payment Summary"),
    ("GET /api/maintenance/index.php", "Maintenance List"),
    ("POST /api/maintenance/create.php", "Maintenance Create"),
    ("GET /api/messages/conversations.php", "Chat Conversations"),
    ("POST /api/messages/send.php", "Send Message"),
    ("GET /api/notifications/index.php", "Notifications"),
]

PERF_PROFILES = [
    ("10 Virtual Users", "Baseline", "p95 < 500ms, 0% errors"),
    ("50 Virtual Users", "Load", "p95 < 1000ms, <1% errors"),
    ("100 Virtual Users", "Load", "p95 < 1500ms, <2% errors"),
    ("300 Virtual Users", "Stress", "Controlled staging threshold <5% errors"),
    ("Spike 10->100->10 VU", "Spike", "Graceful recovery without 5xx crash"),
    ("Soak 25 VU (15m)", "Endurance", "Stable memory & DB pool latency"),
    ("Filtered Query Payload", "Database", "Indexed WHERE lookup < 300ms"),
    ("Pagination Offset Page 5", "Scalability", "Consistent response time"),
    ("Concurrent Read/Write Mix", "Concurrency", "No MySQL lock timeouts"),
    ("ML Inference Proxy", "AI Service", "Flask Random Forest < 2000ms"),
    ("Large JSON Response", "Throughput", "Payload serialization < 500ms"),
    ("Cold vs Warm Cache", "Latency", "Second request latency reduction"),
    ("Connection Pool Limit", "Resource", "Zero PDO connection refused errors"),
    ("Burst Auth Token Check", "Auth Load", "SHA-256 token lookup < 200ms"),
    ("Recovery After Peak", "Recovery", "Latency returns to baseline < 5s"),
    ("Web Bundle Asset Load", "Frontend", "Vite dist bundle < 1000ms"),
    ("OCR Multipart Upload", "File Processing", "1MB receipt scan < 5000ms"),
    ("DB Connection Reuse", "Database", "PDO singleton overhead minimal"),
    ("Error Rate Under Throttling", "Resilience", "Clean HTTP status without hang"),
    ("End-to-End Dashboard Load", "Workflow", "Parallel queries < 1500ms"),
]


def build_mobile_cases():
    cases = []
    idx = 1
    for mod, ttype, detail in MOBILE_MODULES:
        for var in MOBILE_VARIATIONS:
            tc_id = f"MOB-{idx:03d}"
            prio = "Critical" if idx <= 60 else ("High" if idx <= 180 else "Medium")
            sev = "Critical" if idx <= 45 else ("High" if idx <= 165 else "Medium")
            auto = "Automated (Appium)" if idx <= 45 else ("Automated-Ready" if idx <= 210 else "Manual")
            cases.append([
                tc_id, "Android (Kotlin/Compose)", mod, ttype,
                f"{mod}: {var}",
                "Android debug APK installed; PHP API (8000) & MySQL (3306) running on staging.",
                f"1. Launch com.smamove.rentmate. 2. Navigate to {mod}. 3. Execute: {var} ({detail}).",
                f"Synthetic QA mobile dataset for {mod}",
                f"{mod} handles '{var}' cleanly with accurate UI state and backend sync.",
                "", "Not Executed", prio, sev, auto, "testing/mobile/tests/test_mobile_appium.py", ""
            ])
            idx += 1
    return cases


def build_website_cases():
    cases = []
    idx = 1
    for mod, ttype, detail in WEB_MODULES:
        for var in WEB_VARIATIONS:
            tc_id = f"WEB-{idx:03d}"
            prio = "Critical" if idx <= 60 else ("High" if idx <= 180 else "Medium")
            sev = "Critical" if idx <= 45 else ("High" if idx <= 165 else "Medium")
            auto = "Automated (Selenium)" if idx <= 60 else ("Automated-Ready" if idx <= 240 else "Manual")
            cases.append([
                tc_id, "Web (React/Vite)", mod, ttype,
                f"{mod}: {var}",
                "Vite dev server (5173), PHP API (8000), and MySQL (3306) running on staging.",
                f"1. Open browser at http://localhost:5173. 2. Access {mod} ({detail}). 3. Verify: {var}.",
                f"Synthetic QA web dataset for {mod}",
                f"{mod} completes '{var}' with valid HTTP status, zero console errors, and accurate UI.",
                "", "Not Executed", prio, sev, auto, "testing/website/tests/test_website_selenium.py", ""
            ])
            idx += 1
    return cases


def build_security_cases():
    cases = []
    idx = 1
    for topic, endpoint, control in SEC_TOPICS:
        for vec in SEC_VECTORS:
            tc_id = f"SEC-{idx:03d}"
            prio = "Critical" if topic in ("SQL Injection", "Broken Access Control", "IDOR", "Authentication & Token") else "High"
            sev = prio
            auto = "Automated (Pytest/ZAP)" if idx <= 120 else ("Semi-Automated" if idx <= 240 else "Manual")
            cases.append([
                tc_id, "API / Web / Mobile", topic, "Security",
                f"{topic} on {endpoint} — {vec}",
                "Authorized local/staging environment only; non-destructive test payloads.",
                f"1. Target {endpoint}. 2. Send safe probe ({vec}). 3. Inspect status code, body, and headers.",
                f"Non-destructive security probe: {vec}",
                f"{control}; request rejected or safely encoded with zero sensitive leakage.",
                "", "Not Executed", prio, sev, auto, "testing/security/scanners/test_security_suite.py", ""
            ])
            idx += 1
    return cases


def build_performance_cases():
    cases = []
    idx = 1
    for endpoint, mod in PERF_ENDPOINTS:
        for prof, ptype, sla in PERF_PROFILES:
            tc_id = f"PERF-{idx:03d}"
            prio = "High" if "10 " in prof or "50 " in prof or "100 " in prof else "Medium"
            sev = "High" if ptype in ("Stress", "Spike", "Database") else "Medium"
            auto = "Automated (k6/Python)" if "300 " not in prof else "Manual Staging Approval"
            cases.append([
                tc_id, "API / Staging", mod, f"Performance ({ptype})",
                f"{endpoint} under {prof}",
                "Controlled staging environment; synthetic virtual users only.",
                f"1. Configure {prof}. 2. Target {endpoint}. 3. Measure p50/p95/p99 latency, RPS, and error rate.",
                f"Synthetic VU profile: {prof}",
                f"Meets SLA: {sla}.",
                "", "Not Executed", prio, sev, auto, "testing/performance/scenarios/k6_load_suite.js", ""
            ])
            idx += 1
    return cases


def style_case_sheet(ws, rows):
    header_fill = PatternFill("solid", fgColor="079B68")
    header_font = Font(bold=True, color="FFFFFF", size=11)
    thin = Side(border_style="thin", color="DCEBE3")
    border = Border(left=thin, right=thin, top=thin, bottom=thin)

    ws.append(HEADERS)
    for col_idx in range(1, len(HEADERS) + 1):
        cell = ws.cell(row=1, column=col_idx)
        cell.fill = header_fill
        cell.font = header_font
        cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cell.border = border

    for r in rows:
        ws.append(r)

    ws.freeze_panes = "A2"
    ws.auto_filter.ref = f"A1:{get_column_letter(len(HEADERS))}{len(rows) + 1}"

    widths = [14, 22, 26, 20, 40, 38, 46, 30, 42, 34, 16, 12, 12, 22, 36, 24]
    for i, w in enumerate(widths, start=1):
        ws.column_dimensions[get_column_letter(i)].width = w

    # Dropdown validations
    dv_status = DataValidation(type="list", formula1='"Not Executed,Passed,Failed,Blocked"', allow_blank=False)
    dv_prio = DataValidation(type="list", formula1='"Critical,High,Medium,Low"', allow_blank=False)
    dv_sev = DataValidation(type="list", formula1='"Critical,High,Medium,Low"', allow_blank=False)
    ws.add_data_validation(dv_status)
    ws.add_data_validation(dv_prio)
    ws.add_data_validation(dv_sev)
    last_row = len(rows) + 1
    dv_status.add(f"K2:K{last_row}")
    dv_prio.add(f"L2:L{last_row}")
    dv_sev.add(f"M2:M{last_row}")

    # Conditional formatting for Execution Status (Column K)
    ws.conditional_formatting.add(f"K2:K{last_row}", CellIsRule(operator="equal", formula=['"Passed"'], fill=PatternFill("solid", fgColor="D1FAE5"), font=Font(color="065F46", bold=True)))
    ws.conditional_formatting.add(f"K2:K{last_row}", CellIsRule(operator="equal", formula=['"Failed"'], fill=PatternFill("solid", fgColor="FEE2E2"), font=Font(color="991B1B", bold=True)))
    ws.conditional_formatting.add(f"K2:K{last_row}", CellIsRule(operator="equal", formula=['"Blocked"'], fill=PatternFill("solid", fgColor="FEF3C7"), font=Font(color="92400E", bold=True)))


def build_summary_sheet(ws):
    header_fill = PatternFill("solid", fgColor="079B68")
    header_font = Font(bold=True, color="FFFFFF", size=11)

    ws["A1"] = "RentMate AI — Complete Software Testing Suite Dashboard (1,200 Test Cases)"
    ws["A1"].font = Font(bold=True, size=14, color="079B68")

    cols = ["Category / Worksheet", "Total Cases", "Executed", "Passed", "Failed", "Blocked", "Not Executed", "Pass % (of Total)", "Progress %"]
    for i, h in enumerate(cols, start=1):
        c = ws.cell(row=3, column=i, value=h)
        c.fill = header_fill
        c.font = header_font
        c.alignment = Alignment(horizontal="center", vertical="center")

    sheets = [
        ("Mobile Application Testing", "Mobile Application Testing"),
        ("Website Testing", "Website Testing"),
        ("Security Testing", "Security Testing"),
        ("Load and Performance Testing", "Load and Performance Testing"),
    ]
    for idx, (label, sname) in enumerate(sheets, start=4):
        ws.cell(row=idx, column=1, value=label)
        ws.cell(row=idx, column=2, value=f"=COUNTA('{sname}'!A2:A301)")
        ws.cell(row=idx, column=3, value=f"=D{idx}+E{idx}+F{idx}")
        ws.cell(row=idx, column=4, value=f'=COUNTIF(\'{sname}\'!K2:K301,"Passed")')
        ws.cell(row=idx, column=5, value=f'=COUNTIF(\'{sname}\'!K2:K301,"Failed")')
        ws.cell(row=idx, column=6, value=f'=COUNTIF(\'{sname}\'!K2:K301,"Blocked")')
        ws.cell(row=idx, column=7, value=f'=COUNTIF(\'{sname}\'!K2:K301,"Not Executed")')
        ws.cell(row=idx, column=8, value=f"=IF(B{idx}=0,0,D{idx}/B{idx})")
        ws.cell(row=idx, column=9, value=f"=IF(B{idx}=0,0,C{idx}/B{idx})")
        ws.cell(row=idx, column=8).number_format = "0.0%"
        ws.cell(row=idx, column=9).number_format = "0.0%"

    # Total Row (Row 8)
    ws.cell(row=8, column=1, value="TOTAL (ALL SUITES)").font = Font(bold=True)
    for col_i in range(2, 8):
        col_l = get_column_letter(col_i)
        c = ws.cell(row=8, column=col_i, value=f"=SUM({col_l}4:{col_l}7)")
        c.font = Font(bold=True)
    ws.cell(row=8, column=8, value="=IF(B8=0,0,D8/B8)").number_format = "0.0%"
    ws.cell(row=8, column=9, value="=IF(B8=0,0,C8/B8)").number_format = "0.0%"
    ws.cell(row=8, column=8).font = Font(bold=True)
    ws.cell(row=8, column=9).font = Font(bold=True)

    for i, w in enumerate([32, 14, 12, 12, 12, 12, 14, 18, 14], start=1):
        ws.column_dimensions[get_column_letter(i)].width = w


def main():
    wb = openpyxl.Workbook()
    ws_mob = wb.active
    ws_mob.title = "Mobile Application Testing"
    ws_web = wb.create_sheet("Website Testing")
    ws_sec = wb.create_sheet("Security Testing")
    ws_perf = wb.create_sheet("Load and Performance Testing")
    ws_sum = wb.create_sheet("Summary Dashboard")

    mob = build_mobile_cases()
    web = build_website_cases()
    sec = build_security_cases()
    perf = build_performance_cases()

    assert len(mob) == 300 and len(web) == 300 and len(sec) == 300 and len(perf) == 300
    all_ids = [r[0] for r in (mob + web + sec + perf)]
    assert len(all_ids) == 1200 and len(set(all_ids)) == 1200

    style_case_sheet(ws_mob, mob)
    style_case_sheet(ws_web, web)
    style_case_sheet(ws_sec, sec)
    style_case_sheet(ws_perf, perf)
    build_summary_sheet(ws_sum)

    os.makedirs(os.path.dirname(OUT_XLSX), exist_ok=True)
    wb.save(OUT_XLSX)
    print(f"Generated {OUT_XLSX} with {len(all_ids)} unique test cases across 5 sheets.")


if __name__ == "__main__":
    main()
