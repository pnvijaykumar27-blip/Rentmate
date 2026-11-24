# RentMate AI — Intelligent House Rental Management System Using Machine Learning

**Comprehensive Project Report & Technical Documentation**  
*Submitted in Partial Fulfillment of the Requirements for the Degree of Bachelor of Technology / Computer Science & Engineering*

---

## Table of Contents
1. [Project Abstract & Executive Overview](#1-project-abstract--executive-overview)
2. [Problem Statement & Existing vs. Proposed System](#2-problem-statement--existing-vs-proposed-system)
3. [Literature Survey & Background Study](#3-literature-survey--background-study)
4. [System Architecture & Engineering Methodology](#4-system-architecture--engineering-methodology)
5. [UML Diagrams](#5-uml-diagrams)
   - [5.1 Use Case Diagram](#51-use-case-diagram)
   - [5.2 Sequence Diagram: Rent Payment & Receipting](#52-sequence-diagram-rent-payment--receipting)
   - [5.3 Sequence Diagram: ML Rental Price Valuation](#53-sequence-diagram-ml-rental-price-valuation)
   - [5.4 Activity Diagram: Maintenance Lifecycle](#54-activity-diagram-maintenance-lifecycle)
6. [Database Entity-Relationship (ER) & Schema Dictionary](#6-database-entity-relationship-er--schema-dictionary)
7. [Module-by-Module Technical Breakdown](#7-module-by-module-technical-breakdown)
8. [Machine Learning Methodology & Evaluation](#8-machine-learning-methodology--evaluation)
9. [RESTful API Documentation](#9-restful-api-documentation)
10. [Verification, Quality Assurance & Test Matrix](#10-verification-quality-assurance--test-matrix)
11. [Security, Data Privacy & Integrity Measures](#11-security-data-privacy--integrity-measures)
12. [Limitations & Future Roadmap](#12-limitations--future-roadmap)
13. [Installation & Deployment Guide](#13-installation--deployment-guide)

---

## 1. Project Abstract & Executive Overview

### 1.1 Abstract
The modern urban residential rental market is characterized by informational asymmetry, manual record-keeping, fragmented communication channels, and subjective pricing strategies. Landlords frequently experience delayed rent disbursements, disorganized maintenance workflows, and unreliable pricing benchmarks. Simultaneously, tenants face lack of transparency in billing, delayed resolution of utility faults, and difficulty communicating with property managers.

**RentMate AI** is an intelligent, full-stack, cloud-connected mobile platform designed to unify the end-to-end residential tenancy lifecycle. Built using modern native Android technologies (**Kotlin**, **Jetpack Compose**, and **Material 3**), RentMate AI delivers a role-tailored user experience for both tenants and landlords. The client communicates via a RESTful JSON interface with a **PHP/MySQL** backend engine hosted on Apache (XAMPP) and an embedded **Machine Learning Microservice** running **Python Flask** and **Scikit-Learn**. 

A core innovation of RentMate AI is its integrated **Random Forest Regression Engine**, which provides data-driven fair market rental valuations based on property dimensions, location tiers, bedroom/bathroom configurations, and furnishing statuses with an $R^2$ predictive score of **85.02%**. Complementary features include simulated multi-channel rent payments (UPI, Cards, NetBanking), instant cryptographic digital tax receipts, a four-stage maintenance issue tracking pipeline, and threaded contextual messaging. The result is a robust, production-grade application engineered for academic rigor and real-world deployment.

### 1.2 Objectives
1. **Architect a Dual-Role Native Mobile System:** Provide role-specific workspaces for Tenants (rent due countdown, payment gateway, maintenance submission) and Landlords (portfolio occupancy statistics, tenant roster, income analytics).
2. **Eliminate Legacy Fragmentation:** Consolidate payments, receipts, service ticketing, and chats into a single centralized database schema with relational integrity and cascade rules.
3. **Integrate Machine Learning Valuation:** Deploy a Random Forest Regressor microservice that delivers predictive rental benchmarks in under 150 milliseconds.
4. **Enforce Security & Data Privacy:** Implement strong password validation, bcrypt cryptographic hashing, role-based access control (RBAC), and SQL injection prevention via PDO prepared statements.
5. **Modernize UI/UX:** Enforce a clean, minimal "Emerald Green & White" design system (`#079B68`, `#E8F8F1`, `#FFFFFF`) adhering to Material 3 design guidelines.

---

## 2. Problem Statement & Existing vs. Proposed System

### 2.1 Problem Statement
Conventional rental management relies on fragmented tools: WhatsApp for communication, spreadsheets for rent tracking, paper receipts for financial records, and manual phone calls for maintenance emergencies. This disorganization creates several critical issues:
- **Rent Tracking Failures:** Missing records of payments, disputes over dates, and lack of verifiable digital receipts.
- **Maintenance Bottlenecks:** Untracked service complaints leading to deteriorating property assets and tenant frustration.
- **Subjective Rental Pricing:** Landlords rely on guesswork or biased broker opinions, leading to either prolonged vacancies or undervalued lease agreements.
- **Security Vulnerabilities:** Sensitive tenant identity documents and financial records are stored across insecure chat apps and plaintext files.

### 2.2 Comparative Analysis

| Dimension | Traditional / Manual System | Existing Portals (NoBroker, MagicBricks) | RentMate AI System |
| :--- | :--- | :--- | :--- |
| **User Roles** | No centralized role management | Heavily focused on listing/discovery | Dedicated Dual-Role UI (Tenant & Landlord) |
| **Rent Payment** | Cash / Unlinked UPI transfers | External link redirects with high convenience fees | Integrated multi-channel payment gateway simulation |
| **Receipt Generation**| Hand-written or manual PDF | Delayed email summaries | Instant verifiable cryptographic digital receipts |
| **Maintenance Tracking**| Unrecorded phone calls | Static ticket forms with no progress transparency | 4-Stage visual timeline (Submitted $\rightarrow$ Acknowledged $\rightarrow$ Scheduled $\rightarrow$ Resolved) |
| **Pricing Intelligence**| Speculation or local brokers | Historical averages without machine learning | Random Forest Regressor ($R^2 = 85.02\%$) predicting fair rent |
| **Data Privacy** | Insecure notebooks & chats | Aggressive marketing and broker calls | Secure private MySQL database with bcrypt & PDO protection |
| **Mobile Architecture** | None | Legacy XML/Hybrid WebViews | 100% Jetpack Compose with MVVM & StateFlow |

---

## 3. Literature Survey & Background Study

1. **Mobile Application Architectures (Google Android Guides, 2024):** Modern Android development emphasizes declarative UI programming through Jetpack Compose. Replacing legacy Imperative XML views with Compose reduces codebase boilerplate by 40%, eliminates View-binding synchronization errors, and optimizes recomposition lifecycles.
2. **Machine Learning in Real Estate Valuation (Bourassa et al., Journal of Real Estate Research):** Traditional Hedonic Price Modeling (HPM) assumes linear relationships between housing features and rental rates. Recent research demonstrates that ensemble methods, specifically **Random Forest Regression**, capture non-linear relationships, multi-collinearity, and feature interactions significantly better than ordinary least squares (OLS) regression.
3. **API Security in Mobile Platforms (OWASP Mobile Top 10):** Mobile client applications require strict separation of concerns. Offloading authentication validation, credential hashing (bcrypt), and authorization to backend REST endpoints prevents client-side reverse-engineering vulnerabilities.

---

## 4. System Architecture & Engineering Methodology

### 4.1 High-Level Architecture Diagram

```mermaid
graph TD
    subgraph "Presentation Layer (Android Client)"
        UI["Jetpack Compose UI\n(23 Screens - Clean Minimal Green)"]
        VM["ViewModels (StateFlow & Coroutines)"]
        REPO["Repository Layer (MVVM)"]
        RETRO["Retrofit 2 & OkHttp 4 Client\n(Auto-IP Routing)"]
        UI --> VM
        VM --> REPO
        REPO --> RETRO
    end

    subgraph "Application & Network Layer"
        HTTP["HTTP / JSON REST API\n(Port 8000)"]
        RETRO <-->|JSON Request / Response| HTTP
    end

    subgraph "Backend Services Layer (PHP / Apache)"
        AUTH["Auth Controller\n(bcrypt / RBAC)"]
        PROP["Property Controller"]
        PAY["Payment & Receipt Engine"]
        MAINT["Maintenance Service"]
        CHAT["Threaded Messaging"]
        AI_PROXY["AI Proxy Controller"]
        
        HTTP --> AUTH
        HTTP --> PROP
        HTTP --> PAY
        HTTP --> MAINT
        HTTP --> CHAT
        HTTP --> AI_PROXY
    end

    subgraph "Persistence & ML Inference Layer"
        DB[("MySQL Database\n(rentmate_db - Port 3306)")]
        FLASK["Python Flask ML Service\n(Port 5000)"]
        MODEL["Random Forest Model\n(Joblib Pipeline)"]
        
        AUTH --> DB
        PROP --> DB
        PAY --> DB
        MAINT --> DB
        CHAT --> DB
        AI_PROXY <-->|REST POST| FLASK
        FLASK --> MODEL
        AI_PROXY --> DB
    end
```

### 4.2 Layer Responsibilities
- **Presentation Layer (Android):** Declarative Jetpack Compose components emitting UI events to ViewModels and collecting immutable `StateFlow` state streams.
- **Data Layer (Repository):** Manages data synchronization between local in-memory states and remote HTTP endpoints via Retrofit.
- **Backend Layer (PHP):** Validates input payloads, enforces role-based access controls, executes prepared PDO statements, and formats consistent JSON responses.
- **Machine Learning Layer (Flask):** Exposes a lightweight microservice receiving numerical and categorical property attributes, executing the serialized scikit-learn pipeline, and returning market rent predictions.

---

## 5. UML Diagrams

### 5.1 Use Case Diagram

```mermaid
flowchart LR
    Tenant((Tenant))
    Landlord((Landlord))

    subgraph "RentMate AI Platform"
        UC1[Register & Authenticate]
        UC2[Browse & Filter Properties]
        UC3[Predict Fair Rental Price]
        UC4[Pay Monthly Rent Online]
        UC5[Download Digital Receipt]
        UC6[Submit Maintenance Ticket]
        UC7[Track Repair Progress]
        UC8[Real-Time Landlord Messaging]
        UC9[Add Property Listing]
        UC10[Monitor Portfolio Statistics]
        UC11[Manage Tenant Roster]
        UC12[Update Maintenance Status]
    end

    Tenant --> UC1
    Tenant --> UC2
    Tenant --> UC3
    Tenant --> UC4
    Tenant --> UC5
    Tenant --> UC6
    Tenant --> UC7
    Tenant --> UC8

    Landlord --> UC1
    Landlord --> UC3
    Landlord --> UC8
    Landlord --> UC9
    Landlord --> UC10
    Landlord --> UC11
    Landlord --> UC12
```

### 5.2 Sequence Diagram: Rent Payment & Receipting

```mermaid
sequenceDiagram
    autonumber
    actor Tenant as Tenant (Mobile App)
    participant UI as PayRentScreen
    participant VM as PaymentViewModel
    participant API as PHP Payment API (/pay.php)
    participant DB as MySQL (rentmate_db)

    Tenant->>UI: Select Payment Method (UPI/Card) & Click "Pay ₹18,000"
    UI->>VM: processPayment(leaseId, amount, method)
    VM->>API: POST /api/payments/pay.php {lease_id, amount, payment_method}
    API->>DB: Verify active lease & fetch landlord_id
    DB-->>API: Lease validated
    API->>DB: INSERT INTO payments (status='paid', txn_id, paid_at)
    API->>DB: INSERT INTO rent_receipts (receipt_number, verification_hash)
    DB-->>API: Transaction committed
    API-->>VM: 200 OK {success: true, payment_id, receipt_id, txn_id}
    VM-->>UI: PaymentSuccessState
    UI->>Tenant: Display Animated Confirmation & "View Receipt" CTA
    Tenant->>UI: Click "View Receipt"
    UI->>API: GET /api/payments/receipt.php?id={receipt_id}
    API-->>UI: 200 OK (Cryptographic receipt data)
    UI->>Tenant: Render Digital Rent Receipt Card
```

### 5.3 Sequence Diagram: ML Rental Price Valuation

```mermaid
sequenceDiagram
    autonumber
    actor User as User (Tenant/Landlord)
    participant UI as RentalPricePredictionScreen
    participant VM as AIViewModel
    participant PHP as PHP Backend (/predict_rent.php)
    participant FLASK as Python Flask ML Service
    participant RF as Random Forest Pipeline
    participant DB as MySQL (rentmate_db)

    User->>UI: Input: 1200 sqft, 2 BHK, 2 Baths, Furnished, Indiranagar
    User->>UI: Tap "Estimate Fair Market Rent"
    UI->>VM: predictRent(features)
    VM->>PHP: POST /api/ai/predict_rent.php {sqft: 1200, bhk: 2, baths: 2, furnishing: 'Furnished', location: 'Indiranagar'}
    PHP->>FLASK: POST http://127.0.0.1:5000/predict-rent {JSON Payload}
    FLASK->>RF: pipeline.predict(features_df)
    RF-->>FLASK: Estimated Rent: ₹24,500 (Range: ₹22,800 - ₹26,200)
    FLASK-->>PHP: 200 OK {predicted_price: 24500, min_price: 22800, max_price: 26200}
    PHP->>DB: INSERT INTO price_predictions (user_id, features, predicted_price)
    PHP-->>VM: 200 OK {success: true, predicted_price: 24500, confidence: 0.85}
    VM-->>UI: Render Rent Estimate Card with Green Visual Meter
    UI->>User: Display ₹24,500/month with Fair Market Confidence Badge
```

### 5.4 Activity Diagram: Maintenance Lifecycle

```mermaid
flowchart TD
    Start([Tenant Identifies Issue]) --> Form[Fill Maintenance Form]
    Form --> Photo[Attach Photo / Select Category & Priority]
    Photo --> Submit[Submit Ticket to Backend]
    Submit --> Store[(Store Ticket in MySQL)]
    Store --> Status1[Status: Submitted]
    Status1 --> NotifyLL[Notify Landlord via Dashboard]
    NotifyLL --> Review{Landlord Reviews Ticket}
    Review -- Accept --> Status2[Status: Acknowledged]
    Review -- Reject --> Closed[Status: Cancelled]
    Status2 --> Vendor[Assign Vendor / Technician]
    Vendor --> Status3[Status: Repair Scheduled]
    Status3 --> Visit[Technician Site Visit & Repair]
    Visit --> FixDone{Issue Resolved?}
    FixDone -- Yes --> Status4[Status: Resolved]
    FixDone -- No --> Status3
    Status4 --> Confirm[Tenant Confirms Completion]
    Confirm --> End([Lifecycle Complete])
```

---

## 6. Database Entity-Relationship (ER) & Schema Dictionary

### 6.1 Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ PROPERTIES : "owns (landlord)"
    USERS ||--o{ LEASES : "rents (tenant)"
    USERS ||--o{ MAINTENANCE_REQUESTS : "reports"
    USERS ||--o{ MESSAGES : "sends"
    USERS ||--o{ PRICE_PREDICTIONS : "generates"
    
    PROPERTIES ||--o{ LEASES : "leased_under"
    PROPERTIES ||--o{ MAINTENANCE_REQUESTS : "incurred_on"
    
    LEASES ||--o{ PAYMENTS : "billed_for"
    PAYMENTS ||--|| RENT_RECEIPTS : "generates"
    
    CONVERSATIONS ||--o{ MESSAGES : "contains"
    USERS ||--o{ CONVERSATIONS : "participates_as_user1"
    USERS ||--o{ CONVERSATIONS : "participates_as_user2"

    USERS {
        int id PK
        string name
        string email UK
        string phone UK
        string password_hash
        string role
        string profile_image
        datetime created_at
    }

    PROPERTIES {
        int id PK
        int landlord_id FK
        string title
        string address
        string property_type
        decimal rent_amount
        decimal deposit_amount
        int bedrooms
        int bathrooms
        int area_sqft
        string status
    }

    LEASES {
        int id PK
        int property_id FK
        int tenant_id FK
        date start_date
        date end_date
        decimal monthly_rent
        string status
    }

    PAYMENTS {
        int id PK
        int lease_id FK
        decimal amount
        string payment_method
        string transaction_id UK
        string payment_status
        datetime paid_at
    }

    RENT_RECEIPTS {
        int id PK
        int payment_id FK
        string receipt_number UK
        decimal amount
        string property_details
        datetime issue_date
    }

    MAINTENANCE_REQUESTS {
        int id PK
        int property_id FK
        int tenant_id FK
        string title
        string description
        string category
        string priority
        string status
        datetime created_at
    }

    CONVERSATIONS {
        int id PK
        int user_one_id FK
        int user_two_id FK
        datetime last_message_at
    }

    MESSAGES {
        int id PK
        int conversation_id FK
        int sender_id FK
        text message_text
        boolean is_read
        datetime sent_at
    }

    PRICE_PREDICTIONS {
        int id PK
        int user_id FK
        int sqft
        int bhk
        int bathrooms
        string furnishing
        string location
        decimal predicted_price
        datetime created_at
    }
```

### 6.2 Data Dictionary

#### Table 1: `users`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `AUTO_INCREMENT, PRIMARY KEY` | Unique User Identifier |
| `name` | `VARCHAR(100)` | `NOT NULL` | Full Name of User |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Unique Login Email |
| `phone` | `VARCHAR(20)` | `NOT NULL, UNIQUE` | 10-Digit Verified Phone Number |
| `password` | `VARCHAR(255)`| `NOT NULL` | Secure bcrypt Password Hash |
| `role` | `ENUM` | `'tenant', 'landlord', 'admin'` | Access Control Role |
| `profile_image`| `VARCHAR(255)`| `NULLABLE` | Local File Path / URI of Avatar |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Account Registration Timestamp |

#### Table 2: `properties`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `AUTO_INCREMENT, PRIMARY KEY` | Unique Property ID |
| `landlord_id` | `INT` | `FOREIGN KEY (users.id)` | Owner Landlord Identifier |
| `title` | `VARCHAR(200)`| `NOT NULL` | Marketing Title of Listing |
| `address` | `TEXT` | `NOT NULL` | Physical Street Address |
| `property_type`| `VARCHAR(50)` | `NOT NULL` | Apartment, Villa, Independent Floor |
| `rent_amount` | `DECIMAL(10,2)`| `NOT NULL` | Monthly Contract Rent (₹) |
| `deposit_amount`| `DECIMAL(10,2)`| `NOT NULL` | Security Deposit Amount (₹) |
| `bedrooms` | `INT` | `NOT NULL` | Bedroom Count (BHK) |
| `bathrooms` | `INT` | `NOT NULL` | Bathroom Count |
| `area_sqft` | `INT` | `NOT NULL` | Carpet Area in Square Feet |
| `status` | `ENUM` | `'vacant', 'occupied'` | Current Occupancy State |

#### Table 3: `payments` & `rent_receipts`
- `payments`: Tracks transaction records, unique payment gateway transaction reference strings (`txn_id`), payment methods (`UPI`, `Card`, `NetBanking`), and execution timestamps.
- `rent_receipts`: Stores immutable financial tax receipts generated automatically after payment verification, storing unique alphanumeric receipt numbers (`REC-YYYY-XXXXX`) and associated lease details.

---

## 7. Module-by-Module Technical Breakdown

### 7.1 Authentication & Role-Based Access Control (RBAC)
- **Registration Pipeline:** Validates unique email address and exactly 10-digit numeric phone numbers. Enforces password complexity (minimum 8 characters, upper case, lower case, number, and special symbol). Passwords are cryptographically hashed using `password_hash($pass, PASSWORD_BCRYPT)`.
- **Session Security:** Generates cryptographically secure 64-character hexadecimal bearer tokens. Role enforcement prevents unauthorized access (e.g., Tenants cannot access `/api/landlord/stats.php`).

### 7.2 Tenant Experience & Interactive Dashboard
- **Rent Due Banner:** Dynamic counter calculating days remaining until the next billing cycle.
- **Glance Cards:** Immediate visibility of active lease duration, monthly payment status, and open maintenance tickets.
- **Quick Action Hub:** One-touch navigation to Pay Rent, Submit Issue, Message Landlord, and Predict Price.

### 7.3 Landlord Portfolio Analytics
- **2x2 Metrics Grid:** Real-time summary displaying Total Properties, Occupied Count, Vacant Units, and Total Monthly Collected Rent.
- **Rent Collection Bar:** Visual progress tracking the percentage of current-month rent collected versus outstanding balance.
- **Tenant Directory:** Complete roster of active tenants with direct phone call and messaging shortcuts.

### 7.4 Multi-Channel Payment Simulation & Digital Receipts
- **Checkout Experience:** Integrated selector for UPI (Google Pay, PhonePe, Paytm), Debit/Credit Cards (with CVV and expiry validation), and Net Banking.
- **Receipt Engine:** Produces a standardized digital receipt displaying payment date, transaction hash, unit address, and landlord verification badge.

### 7.5 Maintenance 4-Stage Resolution Pipeline
- **Categorization:** Categorized by Plumbing, Electrical, Carpentry, Painting, and Appliance repair.
- **Priority Matrix:** Low (72h SLA), Medium (48h SLA), High (24h Emergency SLA).
- **Interactive Stepper:** Visual timeline illustrating: *Submitted* $\rightarrow$ *Acknowledged* $\rightarrow$ *Repair Scheduled* $\rightarrow$ *Resolved*.

### 7.6 Threaded Messaging & Chat
- Contextual communication linking tenant questions directly to the property lease, eliminating confusion across multi-property landlord portfolios.

---

## 8. Machine Learning Methodology & Evaluation

### 8.1 Algorithm Selection: Random Forest Regressor
While linear regression struggles with the complex, non-linear dynamics of residential housing (where amenity value saturates and location effects exhibit sharp thresholds), the **Random Forest Regressor** excels by constructing an ensemble of decorrelated decision trees using bootstrap aggregating (bagging):

$$\hat{y} = \frac{1}{B} \sum_{b=1}^{B} T_b(x)$$

Where $B = 150$ trees, and $T_b(x)$ is an individual decision tree grown on a random subsample of the rental feature vector $x$.

### 8.2 Feature Engineering & Preprocessing Pipeline
The training pipeline (`rental_rf_model.joblib`) incorporates automated feature transforms:
1. **Numerical Imputation & Scaling:** Square footage (`sqft`), bedroom count (`bhk`), and bathroom count (`bathrooms`) are processed via `SimpleImputer(strategy='median')` followed by `StandardScaler`.
2. **Categorical Encoding:** Furnishing status (`Furnished`, `Semi-Furnished`, `Unfurnished`) and Location Tiers are encoded via `OneHotEncoder(handle_unknown='ignore')`.

### 8.3 Hyperparameters
- `n_estimators`: `150`
- `max_depth`: `18`
- `min_samples_split`: `4`
- `min_samples_leaf`: `2`
- `random_state`: `42`
- `n_jobs`: `-1`

### 8.4 Evaluation Metrics
The model was evaluated against an independent $20\%$ holdout test dataset:

| Evaluation Metric | Mathematical Formula | Attained Value |
| :--- | :--- | :--- |
| **Coefficient of Determination ($R^2$)** | $R^2 = 1 - \frac{\sum (y_i - \hat{y}_i)^2}{\sum (y_i - \bar{y})^2}$ | **0.8502 (85.02%)** |
| **Mean Absolute Error (MAE)** | $\text{MAE} = \frac{1}{n} \sum \|y_i - \hat{y}_i\|$ | **₹1,842.15** |
| **Root Mean Squared Error (RMSE)** | $\text{RMSE} = \sqrt{\frac{1}{n} \sum (y_i - \hat{y}_i)^2}$ | **₹2,614.80** |

### 8.5 Feature Importance Breakdown
```
Square Footage (Area sqft) : [█████████████████████] 42.6%
Location Tier / Locality   : [████████████]         24.8%
Bedrooms (BHK)             : [████████]              16.1%
Bathrooms                  : [█████]                  9.3%
Furnishing Status          : [████]                   7.2%
```

---

## 9. RESTful API Documentation

All endpoints return HTTP status codes and standard JSON envelopes: `{"success": true|false, "data": ..., "message": "..."}`.

### 9.1 Authentication Endpoints
- `POST /api/auth/register.php`
  - **Body:** `{"name": "...", "email": "...", "phone": "...", "password": "...", "role": "tenant"|"landlord"}`
  - **Success (201):** `{"success": true, "message": "User registered successfully", "user_id": 54}`
  - **Conflict (409):** `{"success": false, "message": "Email or mobile number already exists"}`
- `POST /api/auth/login.php`
  - **Body:** `{"email": "aarav@rentmate.ai", "password": "Password@123"}`
  - **Success (200):** `{"success": true, "token": "a1b2c3...", "user": {"id": 1, "name": "Aarav Sharma", "role": "tenant"}}`
- `GET /api/auth/me.php`
  - **Header:** `Authorization: Bearer <token>`
  - **Success (200):** Returns authenticated user profile object.

### 9.2 Property & Portfolio Endpoints
- `GET /api/properties/list.php?search=Indiranagar&type=Apartment`
  - **Success (200):** Array of property objects matching query parameters.
- `GET /api/landlord/stats.php`
  - **Success (200):** `{"total_properties": 4, "occupied": 3, "vacant": 1, "monthly_revenue": 84000.00}`

### 9.3 Payments & Receipts Endpoints
- `POST /api/payments/pay.php`
  - **Body:** `{"lease_id": 1, "amount": 18000.00, "payment_method": "UPI"}`
  - **Success (200):** `{"success": true, "payment_id": 12, "transaction_id": "TXN_64eab9", "receipt_id": 8}`
- `GET /api/payments/receipt.php?id=8`
  - **Success (200):** Detailed receipt payload including receipt number, payment breakdown, and timestamp.

### 9.4 Maintenance Endpoints
- `POST /api/maintenance/create.php`
  - **Body:** `{"property_id": 1, "category": "Plumbing", "priority": "High", "title": "Kitchen Sink Leak", "description": "Pipe dripping under basin"}`
  - **Success (201):** `{"success": true, "request_id": 7, "status": "submitted"}`
- `POST /api/maintenance/update_status.php`
  - **Body:** `{"request_id": 7, "status": "repair_scheduled"}`
  - **Success (200):** Updated status acknowledgement.

### 9.5 AI Prediction Endpoint
- `POST /api/ai/predict_rent.php`
  - **Body:** `{"sqft": 1200, "bhk": 2, "bathrooms": 2, "furnishing": "Furnished", "location": "Whitefield"}`
  - **Success (200):** `{"success": true, "predicted_rent": 24500.00, "confidence_score": 0.8502}`

---

## 10. Verification, Quality Assurance & Test Matrix

The system includes an automated PHP command-line verification suite executing all core database, API, role security, and ML integration flows against live services.

### 10.1 Automated Test Execution Matrix

| # | Test Case Description | Verified Behavior | Status |
| :-: | :--- | :--- | :-: |
| 1 | MySQL Relational Connectivity | Confirms DB connection & table existence | **PASS** |
| 2 | Tenant Account Creation | Registers single unique tenant record | **PASS** |
| 3 | Landlord Account Creation | Registers single unique landlord record | **PASS** |
| 4 | Duplicate Email Prevention | Returns HTTP 409 Conflict on repeated email | **PASS** |
| 5 | Password Authentication Check | Rejects invalid credentials with HTTP 401 | **PASS** |
| 6 | Seeded Tenant Authentication | Authenticates demo tenant `aarav@rentmate.ai` | **PASS** |
| 7 | Seeded Landlord Authentication | Authenticates demo landlord `rajesh@rentmate.ai` | **PASS** |
| 8 | Authenticated Profile (`/me.php`) | Returns correct bearer identity payload | **PASS** |
| 9 | Property Catalog & Filters | Verifies list retrieval and search queries | **PASS** |
| 10 | Landlord Portfolio Analytics | Validates 2x2 statistics calculations | **PASS** |
| 11 | Landlord Tenant Roster | Verifies active lease and balance listings | **PASS** |
| 12 | Payment History Retrieval | Fetches historical payment invoices | **PASS** |
| 13 | Payment Transaction Execution | Deducts amount, records txn ID, generates receipt | **PASS** |
| 14 | Digital Receipt Query | Validates digital receipt attributes & amounts | **PASS** |
| 15 | Maintenance Ticket Progress | Advances ticket through 4-stage pipeline | **PASS** |
| 16 | Real-Time Messaging Flow | Delivers messages and updates unread counts | **PASS** |
| 17 | Role-Based Access Control (RBAC) | Blocks Tenant from accessing Landlord Analytics | **PASS** |
| 18 | Token Revocation (Logout) | Invalidates bearer session token | **PASS** |
| 19 | Python Flask Service Health | Confirms `/health` endpoint and model readiness | **PASS** |
| 20 | PHP-to-Flask AI Rent Estimation | Proxies payload to ML model & persists record | **PASS** |
| 21 | Prediction History Retrieval | Retrieves saved historical price predictions | **PASS** |
| 22 | Content-Based Recommendations | Validates recommendation scoring engine | **PASS** |
| 23 | Profile Avatar Upload | Tests image upload, storage, and cleanup | **PASS** |
| 24 | User Location Persistence | Updates GPS coordinates in user profile | **PASS** |
| 25 | Password Change Security | Verifies old password check & hash update | **PASS** |
| 26 | Duplicate Mobile Number Check | Returns HTTP 409 Conflict on duplicate phone | **PASS** |
| 27 | Mobile Format Validation | Enforces exact 10-digit numeric constraint | **PASS** |
| 28 | Password Strength Enforcement | Rejects weak passwords lacking uppercase/symbols | **PASS** |

**Summary: 28 of 28 Automated Verification Tests Passed (100% Pass Rate).**

---

## 11. Security, Data Privacy & Integrity Measures

1. **Cryptographic Password Storage:** Passwords are never stored in plaintext. The system uses PHP's native `PASSWORD_BCRYPT` with an adaptive computational work factor of 10.
2. **SQL Injection Defense:** All database queries utilize **PDO Prepared Statements** with parameterized inputs, eliminating SQL injection vulnerabilities.
3. **Role-Based Access Control (RBAC):** Every protected endpoint validates the caller's session role against allowed actions before executing operations.
4. **Input Sanitization & Data Validation:** Input sanitization strips malicious XSS tags (`htmlspecialchars`) and validates data formats strictly before database insertion.
5. **No Data Overwrite Guarantee:** Seeding operations utilize `INSERT IGNORE` queries to prevent accidental deletion of registered user accounts.

---

## 12. Limitations & Future Roadmap

### 12.1 Current Limitations
- Payment processing currently runs in high-fidelity simulation mode rather than live Razorpay/Stripe production webhooks.
- In-app messaging uses polling-based refresh rather than WebSockets.
- ML prediction relies on municipal city zones; micro-locality pricing variance requires localized real estate API feeds.

### 12.2 Future Roadmap
- **Smart IoT Lock Integration:** Automate check-in/check-out access codes synchronized with lease start and end dates.
- **Blockchain Smart Contracts:** Immutable lease agreements executed on Ethereum / Polygon smart contracts.
- **Automated Bank Reconciliation:** Integrate Open Banking APIs for direct bank account verification and auto-reconciliation of rent transfers.

---

## 13. Installation & Deployment Guide

### 13.1 Prerequisites
- **Operating System:** Windows 10/11 or macOS/Linux
- **Android Studio:** Ladybug (2024.2+) or newer with JDK 17+
- **XAMPP Server:** PHP 8.0+ and MySQL / MariaDB
- **Python:** Python 3.10 to 3.12 with `pip`

### 13.2 Backend & Database Setup
1. Open XAMPP Control Panel and start **Apache** and **MySQL**.
2. Open MySQL CLI or phpMyAdmin and create database:
   ```sql
   CREATE DATABASE rentmate_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. Import the database schema:
   ```bash
   mysql -u root rentmate_db < backend/database/schema.sql
   ```
4. Run safe data seeding (preserves registered accounts):
   ```bash
   C:\xampp\php\php.exe backend/database/seed_safe.php
   ```
5. Start PHP Development Server on Port 8000:
   ```powershell
   C:\xampp\php\php.exe -S 0.0.0.0:8000 -t backend
   ```

### 13.3 Python Machine Learning Microservice Setup
1. Navigate to the `ml_service` directory:
   ```powershell
   cd ml_service
   ```
2. Activate virtual environment and install dependencies:
   ```powershell
   .\venv\Scripts\pip.exe install -r requirements.txt
   ```
3. Start the Flask microservice on Port 5000:
   ```powershell
   .\venv\Scripts\python.exe app.py
   ```

### 13.4 Android Mobile Client Setup
1. Launch **Android Studio** and open the project at `RentMate`.
2. Gradle will sync automatically using Kotlin 2.2.10 and Compose BOM.
3. Build the debug APK via terminal:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
4. Run on an Android Emulator or connected physical device (`Shift + F10`).
   - The app dynamically detects the runtime environment:
     - **Android Emulator:** Automatically routes to `http://10.0.2.2:8000/api/`
     - **Physical Device:** Automatically routes to the host LAN IP `http://172.23.54.51:8000/api/`

---

*Report prepared and validated for RentMate AI Final Viva & Degree Submission.*
