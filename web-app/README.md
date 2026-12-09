# RentMate AI — Web Application

React + TypeScript + Vite + Tailwind CSS web frontend for **RentMate AI**, sharing the PHP REST API, MySQL database, and Python Random Forest ML service with the RentMate AI Android application.

---

## 1. Tech Stack
- **Frontend:** React 18, TypeScript 5, Vite 7, Tailwind CSS 3
- **State & Data Fetching:** TanStack React Query v5, React Context (`AuthContext`, `ThemeContext`)
- **HTTP Client:** Axios (`apiClient.ts` with Bearer token interceptor)
- **Routing:** React Router v6 (`ProtectedRoute`, `PublicOnlyRoute`)
- **Icons:** Lucide React
- **Shared Backend:** PHP 8 REST API + MySQL (`rentmate_db`) + Flask Random Forest ML Service

---

## 2. Installation & Environment Configuration

### Prerequisites
- Node.js 18+ (tested with Node v22.14.0)
- Running PHP backend (`http://127.0.0.1:8000/api`)
- Running MySQL database (`3306`) and Flask ML service (`127.0.0.1:5000`)

### Install & Run
```bash
cd web-app
npm install
npm run dev
```

### Environment Variables (`web-app/.env`)
Configure the backend API URL (do not commit secrets or database credentials):
```env
VITE_API_BASE_URL=http://127.0.0.1:8000/api
```
Asset URLs (property photos, profile photos, maintenance photos) are resolved automatically via `resolveBackendAssetUrl()` in `src/config/env.ts`.

### Scripts
- `npm run dev` — Start local Vite dev server
- `npm run typecheck` — Run TypeScript type checking (`tsc --noEmit`)
- `npm run build` — Build production bundle (`tsc -b && vite build` → `dist/`)
- `npm run preview` — Preview production build locally

---

## 3. Folder Structure
```text
web-app/
├── src/
│   ├── components/
│   │   ├── common/          # BrandLogo, EmptyState, ErrorBanner, LoadingSpinner, PageContainer, SkeletonCard, ThemeToggle
│   │   ├── layout/          # Sidebar, Topbar, MobileNav, navItems
│   │   ├── location/        # TamilNaduLocationSelector (38 districts)
│   │   ├── properties/      # PropertyCard
│   │   └── tenants/         # JoinPropertyModal
│   ├── config/              # env.ts (API & asset URL resolution)
│   ├── context/             # AuthContext, ThemeContext
│   ├── hooks/               # useDebounce
│   ├── layouts/             # PublicLayout, AppLayout
│   ├── pages/               # Landing, RoleSelection, Login, Register, Dashboards, Properties,
│   │                        # LocationSearch, TenantsManage, TenantDetail, PayRent, PaymentHistory,
│   │                        # Receipt, Maintenance, NewMaintenance, MaintenanceDetail,
│   │                        # Messages, Notifications, AiPredictor, Profile, Settings
│   ├── routes/              # AppRoutes, ProtectedRoute
│   ├── services/            # apiClient, authService, dashboardService, propertyService,
│   │                        # locationService, tenantService, paymentService,
│   │                        # maintenanceService, messageService, notificationService,
│   │                        # profileService, aiService
│   ├── styles/              # index.css
│   └── types/               # api.ts
└── package.json
```

---

## 4. API Integration Map
| Module | Endpoints Used |
| --- | --- |
| **Auth** | `POST auth/login.php`, `POST auth/register.php`, `GET auth/me.php`, `POST auth/logout.php`, `POST auth/change-password.php` |
| **Dashboards** | `GET properties/stats.php`, `GET leases/index.php` |
| **Properties** | `GET properties/index.php`, `GET properties/detail.php`, `POST properties/create.php`, `POST properties/update.php`, `POST properties/delete.php` |
| **Locations (38 TN Districts)** | `GET locations/index.php`, `GET properties/search_locations.php`, `GET properties/search_properties.php` |
| **Tenants & Invitations** | `GET tenants/index.php`, `GET tenants/get_tenant_details.php`, `POST tenants/add_tenant.php`, `POST tenants/update_tenant.php`, `POST tenants/delete_tenant.php`, `POST tenants/generate_invitation.php`, `GET tenants/verify_invitation.php`, `POST tenants/assign_tenant.php` |
| **Payments & Receipts** | `GET payments/index.php`, `GET payments/summary.php`, `POST payments/initiate.php`, `POST payments/verify.php`, `GET payments/receipt.php` |
| **Maintenance** | `GET maintenance/index.php`, `GET maintenance/detail.php`, `POST maintenance/create.php`, `POST maintenance/update_status.php` |
| **Messaging & Notifications** | `GET messages/conversations.php`, `GET messages/index.php`, `POST messages/send.php`, `POST messages/mark_read.php`, `GET notifications/index.php`, `POST notifications/mark_read.php` |
| **Profile** | `POST profile/update.php`, `POST profile/upload-photo.php` |
| **AI Rent Predictor** | `POST ai/predict-rent.php`, `GET ai/predictions-history.php`, `GET ai/recommend-properties.php` |

---

## 5. Feature Completion Checklist
- [x] Role-separated Landlord & Tenant authentication with persistent Bearer session (`localStorage` + `/auth/me.php`)
- [x] Role-protected routing (`LANDLORD` vs `TENANT` guards in `ProtectedRoute`)
- [x] Landlord Dashboard & Tenant Dashboard with live MySQL metrics
- [x] Property Listings, Details, Create, Edit, Delete, and Multipart Image Upload
- [x] Tamil Nadu 38-District Location Selector & Debounced Location Search
- [x] Landlord Tenant Management (`/tenants`, `/tenants/:id`) + Invitation Code Generation
- [x] Tenant Invitation Verification & Property Assignment (`JoinPropertyModal`)
- [x] Tenant Rent Payment (`initiate.php` → `verify.php`), Payment History, and Printable Digital Receipts
- [x] Maintenance Ticket Creation (with Multipart Photo) & Landlord Status Timeline Updates
- [x] Two-Way Messaging (`/messages`) & Notifications (`/notifications`) with visibility-aware polling
- [x] Profile Editing, Photo Upload/Removal, Change Password, and Persistent Light/Dark Mode
- [x] AI Rent Price Prediction (Random Forest `v1.0-rf`), Prediction History, and Property Recommendations
- [x] Responsive Desktop, Tablet, and Mobile Layouts (including slide-out mobile navigation drawer)

---

## 6. Testing Report
- **TypeScript (`npm run typecheck`):** Passed with **0 errors**.
- **Production Build (`npm run build`):** Passed (`vite build` → `dist/`).
- **Backend & ML Suite (`backend/tests/run_tests.php`):** **30 / 30** tests passed, verifying cross-platform data sharing between Android, Web, PHP, MySQL, and the Python Random Forest service.
- **Browser Visual Audit (`http://127.0.0.1:5173/`):** Verified `/` (Landing), `/role-selection`, `/login`, `/landlord/dashboard`, `/tenants`, `/properties`, `/payments`, `/messages`, `/notifications`, `/ai-predictor`, `/profile`, `/settings` (Light & Dark modes), and `390×844` mobile layout + drawer with 0 console errors and 0 failed network requests.

---

## 7. Known Limitations
- **Payments:** `payments/initiate.php` and `payments/verify.php` run in `sandbox_verified` mode unless `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET` environment variables are configured on the PHP server.
- **Real-Time Updates:** Messaging and notifications use visibility-aware HTTP polling (`refetchIntervalInBackground: false`) rather than WebSockets to match the PHP REST architecture.

---

## 8. Production Deployment Instructions
1. Build the static web bundle:
   ```bash
   cd web-app
   VITE_API_BASE_URL=https://your-api-domain.com/api npm run build
   ```
2. Serve the generated `web-app/dist/` directory via Nginx, Apache, or a static CDN, with SPA fallback routing (`try_files $uri /index.html;`) so all React Router paths (`/tenants`, `/properties`, `/ai-predictor`, etc.) resolve cleanly.
3. Configure HTTPS and CORS on the PHP API server for your production web origin, and run the Python ML service behind a process manager (`systemd`, `supervisor`, or `gunicorn`).
