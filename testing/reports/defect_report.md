# RentMate AI — Defect Report

## DEF-001: `/login?role=landlord` Ignored URL Query Parameter
- **Severity:** High
- **Detected By:** `testing/selenium/test_web_selenium.py::test_sel_003_landlord_login_and_dashboard_navigation`
- **Component:** `web-app/src/pages/LoginPage.tsx`
- **Description:** Navigating directly to `/login?role=landlord` kept `selectedRole` as `TENANT`, causing `POST /api/auth/login.php` to send `role: "tenant"` and fail with HTTP `403` for landlord accounts.
- **Fix Applied:** Updated `LoginPage.tsx` to read `useSearchParams().get('role')` and sync `role` + `setSelectedRole(...)`.
- **Verification:** Re-ran `pytest testing/selenium/test_web_selenium.py -v` — **4/4 passed**.
- **Status:** Fixed & Verified.
