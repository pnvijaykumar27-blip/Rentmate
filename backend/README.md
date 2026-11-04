# RentMate AI — Backend REST API & MySQL Integration

Welcome to the backend architecture for **RentMate AI**. This backend provides a secure, session-independent PHP 8 REST API powered by a normalized MySQL database, serving both Tenant and Landlord workflows for the native Android Jetpack Compose application.

---

## 1. Required Software & Prerequisites

- **PHP:** PHP 8.0+ (8.2+ recommended) with `pdo`, `pdo_mysql`, `json`, and `openssl` extensions enabled.
- **MySQL / MariaDB:** MySQL 8.0+ or MariaDB 10.4+ (included with XAMPP).
- **Web Server:** Apache (via XAMPP) or PHP built-in CLI development server.
- **Android Studio:** 2026.1+ with Android SDK (API 24 to 37).
- **Android Device / Emulator:** With Internet capability enabled.

---

## 2. MySQL Database Setup & Import

### Step 1: Start MySQL
If using XAMPP, open the **XAMPP Control Panel** and start **MySQL**, or run from command line:
```bash
# Windows XAMPP standalone start
C:\xampp\mysql\bin\mysqld.exe --defaults-file=C:\xampp\mysql\bin\my.ini --standalone
```

### Step 2: Create Database & Import Schema and Seed Data
Execute the provided SQL files using the MySQL client:
```bash
# Windows CMD / PowerShell:
C:\xampp\mysql\bin\mysql.exe -u root < backend/database/schema.sql
C:\xampp\mysql\bin\mysql.exe -u root < backend/database/seed.sql
```

The database `rentmate_db` will be created with the following 13 normalized tables:
1. `users` — Tenant & landlord credentials, encrypted passwords, roles, contact info.
2. `user_tokens` — Hashed 256-bit Bearer authentication tokens with expiration & revocation.
3. `properties` — Portfolio listings, address, city, rent amount, security deposit, status (`Occupied`, `Vacant`, `Maintenance`).
4. `property_images` — Image paths and gallery metadata.
5. `leases` — Active & historical agreements linking tenants, landlords, and properties with lease dates and rent terms.
6. `payments` — Monthly rent payments, due dates, payment status (`Paid`, `Pending`, `Overdue`), and transaction IDs.
7. `rent_receipts` — Digitally verified rent receipts with unique serial numbers (`REC-YYYY-MM-XXXX`).
8. `maintenance_requests` — Service requests with priority, category, photo paths, and current status.
9. `maintenance_updates` — Chronological timeline updates for the 4-step maintenance workflow.
10. `conversations` — Direct messaging channels linking landlords, tenants, and properties.
11. `messages` — Individual chat messages with sender ID, timestamp, and read status flags.
12. `notifications` — Push/in-app alert records for payments, maintenance, and messages.
13. `audit_logs` — Security and payment audit trail for sensitive financial and account operations.

---

## 3. PHP Server Setup

### Option A: Using PHP Development Server (Fastest for Development)
From the project root:
```bash
# Navigate to the project root and start server pointing to backend
php -S 0.0.0.0:8000 -t backend
```
> [!NOTE]
> Binding to `0.0.0.0:8000` allows both the Android Emulator (`10.0.2.2:8000`) and physical devices on your local Wi-Fi to reach the API.

### Option B: Using XAMPP Apache
1. Copy or symlink the `backend` folder to `C:\xampp\htdocs\rentmate`.
2. Access the APIs at `http://localhost/rentmate/api/...`.

---

## 4. Environment Variables Configuration

The backend respects environment variables for secure production configuration:

| Variable | Default Value | Description |
| :--- | :--- | :--- |
| `DB_HOST` | `127.0.0.1` | MySQL Host |
| `DB_PORT` | `3306` | MySQL Port |
| `DB_NAME` | `rentmate_db` | Database Name |
| `DB_USER` | `root` | Database Username |
| `DB_PASS` | `""` (empty) | Database Password |
| `RAZORPAY_KEY_ID` | `rzp_test_...` | Razorpay Test Key ID (Optional) |
| `RAZORPAY_KEY_SECRET` | `secret_...` | Razorpay Test Key Secret (Optional) |

---

## 5. Pre-Seeded Test Accounts

| Role | Name | Email | Password | Linked Property |
| :--- | :--- | :--- | :--- | :--- |
| **Landlord** | Rajesh Mehta | `rajesh@rentmate.ai` | `password123` | Owner of 4 properties |
| **Tenant** | Aarav Shah | `aarav@rentmate.ai` | `password123` | Green Residency (Flat 204) |
| **Tenant** | Neha Kulkarni | `neha@rentmate.ai` | `password123` | Oak Residency (Flat 101) |
| **Tenant** | Kabir Sethi | `kabir@rentmate.ai` | `password123` | Sunrise Apartments (Flat 402) |

---

## 6. API Endpoint Documentation

All endpoints return JSON in the standardized structure:
```json
{
  "status": "success",
  "message": "Human readable message",
  "data": { ... }
}
```

### Authentication (`/api/auth/`)

#### 1. Register User
- **URL:** `POST /api/auth/register.php`
- **Body:**
  ```json
  {
    "name": "Aarav Shah",
    "email": "aarav.new@rentmate.ai",
    "phone": "+91 98765 43210",
    "password": "password123",
    "role": "tenant"
  }
  ```
- **Response (201):**
  ```json
  {
    "status": "success",
    "message": "Registration successful.",
    "data": {
      "token": "49f993d...64_char_token",
      "user": {
        "id": 5,
        "name": "Aarav Shah",
        "email": "aarav.new@rentmate.ai",
        "phone": "+91 98765 43210",
        "role": "TENANT"
      }
    }
  }
  ```

#### 2. Login User
- **URL:** `POST /api/auth/login.php`
- **Body:**
  ```json
  {
    "email": "aarav@rentmate.ai",
    "password": "password123"
  }
  ```
- **Response (200):**
  ```json
  {
    "status": "success",
    "message": "Login successful.",
    "data": {
      "token": "bearer_token_string",
      "user": {
        "id": "2",
        "name": "Aarav Shah",
        "email": "aarav@rentmate.ai",
        "phone": "+91 98765 43210",
        "role": "TENANT",
        "propertyName": "Green Residency",
        "unitDetails": "Flat 204, Baner Road, Pune",
        "monthlyRent": "₹15,000",
        "leaseEnds": "30 September 2027",
        "landlordName": "Rajesh Mehta"
      }
    }
  }
  ```

#### 3. Current User Profile
- **URL:** `GET /api/auth/me.php`
- **Header:** `Authorization: Bearer <token>`
- **Response (200):** Returns current user details and active lease associations.

#### 4. Logout
- **URL:** `POST /api/auth/logout.php`
- **Header:** `Authorization: Bearer <token>`
- **Response (200):** Revokes token in database and invalidates the session.

---

### Property Management (`/api/properties/`)

#### 1. List Properties
- **URL:** `GET /api/properties/index.php?city=Pune&status=Occupied`
- **Response (200):** Returns paginated list of properties formatted for Android views.

#### 2. Landlord Portfolio Stats
- **URL:** `GET /api/properties/stats.php`
- **Header:** `Authorization: Bearer <landlord_token>`
- **Response (200):**
  ```json
  {
    "status": "success",
    "data": {
      "totalProperties": 4,
      "occupiedProperties": 3,
      "vacantProperties": 1,
      "pendingRent": "₹30,000",
      "collectedRent": "₹15,000"
    }
  }
  ```

---

### Rent Payments & Digital Receipts (`/api/payments/`)

#### 1. List Payments
- **URL:** `GET /api/payments/index.php?status=paid`
- **Header:** `Authorization: Bearer <token>`
- **Response (200):** Returns user's rental payment items.

#### 2. Verify Payment & Generate Digital Receipt
- **URL:** `POST /api/payments/verify.php`
- **Header:** `Authorization: Bearer <tenant_token>`
- **Body:**
  ```json
  {
    "payment_id": 4,
    "method": "UPI (Google Pay)",
    "is_dev_mock": true
  }
  ```
- **Response (200):**
  ```json
  {
    "status": "success",
    "message": "Payment verified successfully.",
    "data": {
      "paymentId": "4",
      "status": "Paid",
      "dateOrDue": "Paid 29 October 2026 · UPI (Google Pay)",
      "receipt": {
        "id": "2",
        "receiptNumber": "REC-2026-10-0004",
        "issueDate": "29 October 2026",
        "tenantName": "Aarav Shah",
        "landlordName": "Rajesh Mehta",
        "propertyDetails": "Green Residency · Flat 204",
        "amount": "₹15,000",
        "paymentMethod": "UPI (Google Pay)",
        "transactionId": "TXN-SANDBOX-20261029-XXXX",
        "notes": "Rent payment digitally verified and processed successfully."
      }
    }
  }
  ```

#### 3. Download / View Digital Receipt
- **URL:** `GET /api/payments/receipt.php?payment_id=1`
- **Header:** `Authorization: Bearer <token>`
- **Response (200):** Full receipt object for the Android Receipt Screen.

---

### Maintenance Requests (`/api/maintenance/`)

#### 1. Submit Maintenance Request
- **URL:** `POST /api/maintenance/create.php`
- **Header:** `Authorization: Bearer <tenant_token>`
- **Body (Multipart or JSON):**
  ```json
  {
    "title": "Kitchen Tap Leakage",
    "category": "Plumbing",
    "description": "Tap drips continuously, even when fully closed.",
    "priority": "Medium"
  }
  ```
- **Response (201):** Returns created request code (`RM-M1004`) and logs initial status update.

#### 2. Update Status (4-Step Workflow)
- **URL:** `POST /api/maintenance/update_status.php`
- **Header:** `Authorization: Bearer <landlord_token>`
- **Body:**
  ```json
  {
    "code": "RM-M1004",
    "status": "Repair Scheduled",
    "note": "Plumber scheduled for tomorrow, 10–11 AM."
  }
  ```
- **Response (200):** Advances the ticket and appends to `maintenance_updates`.

---

### In-App Messaging (`/api/messages/`)

#### 1. List Conversations
- **URL:** `GET /api/messages/conversations.php`
- **Header:** `Authorization: Bearer <token>`
- **Response (200):** Returns conversation threads with unread counters.

#### 2. Get Thread Messages
- **URL:** `GET /api/messages/index.php?conversation_id=1`
- **Header:** `Authorization: Bearer <token>`
- **Response (200):** Chronological list of chat messages.

#### 3. Send Message
- **URL:** `POST /api/messages/send.php`
- **Header:** `Authorization: Bearer <token>`
- **Body:**
  ```json
  {
    "conversation_id": 1,
    "text": "The plumber has completed the repair. Thank you!"
  }
  ```
- **Response (201):** Appends message, updates conversation last message, and sends alert.

---

## 7. Android Integration & Network Configuration

### API Base URL Setup
The Android client uses `com.smamove.rentmate.data.remote.ApiClient`:

1. **Android Emulator:**
   - Base URL: `http://10.0.2.2:8000/api/` (Default)
   - `10.0.2.2` is the special alias provided by the Android emulator that routes to `127.0.0.1` on the development host.

2. **Physical Android Device on Wi-Fi:**
   - Connect both computer and phone to the same Wi-Fi.
   - Run `ipconfig` on Windows to find your IPv4 address (e.g. `192.168.1.100`).
   - Configure the base URL in the app or via `ApiClient.setBaseUrl("http://192.168.1.100:8000/api/")`.

3. **Production Server:**
   - Supply your HTTPS URL, e.g. `https://api.rentmate.ai/api/`.

### Network Security Config
The application includes `app/src/main/res/xml/network_security_config.xml`:
- In local development, cleartext HTTP is explicitly permitted for `10.0.2.2`, `127.0.0.1`, `localhost`, and local subnet IPs (`192.168.x.x`).
- In production, cleartext traffic is disabled and HTTPS is enforced.

### Encrypted Keystore Token Storage
Tokens are stored using `androidx.security.crypto.EncryptedSharedPreferences` backed by `Android Keystore` using `AES256_GCM` encryption. Plaintext tokens or credentials are never stored in plain preferences or local logs.

---

## 8. Running the Backend Test Suite

An automated test suite is included in `backend/tests/run_tests.php`. To execute all 14 integration test suites:
```bash
php backend/tests/run_tests.php
```

All 14 test suites test:
1. Tenant login (`aarav@rentmate.ai`)
2. Landlord login (`rajesh@rentmate.ai`)
3. Authenticated profile `/api/auth/me.php`
4. Property search & filtering
5. Landlord 2x2 portfolio statistics
6. Landlord active tenant roster
7. Payments list retrieval
8. Rent payment verification & receipt generation
9. Digital receipt retrieval
10. Maintenance request creation & 4-step status progression
11. Conversations & threaded messaging
12. Notification retrieval & mark as read
13. Role-Based Access Control (RBAC) enforcement
14. Token revocation and logout

