# RentMate AI — Final Project Defense & Viva Presentation

**Project Title:** RentMate AI — Intelligent House Rental Management System Using Machine Learning  
**Target Duration:** 15–20 Minutes (including Live Demo & Q&A)  
**Author / Presenter:** Final Year Engineering Project Team  
**Design Theme:** Clean Minimal — Emerald Green (`#079B68`) & Pure White (`#FFFFFF`)

---

## Slide 1: Title Slide
- **Headline:** RentMate AI — Intelligent House Rental Management System Using Machine Learning
- **Sub-headline:** A Unified Mobile Platform with Dual-Role Portals & Random Forest Valuation
- **Presented By:** Candidate Name / Roll Number / Department of Computer Science & Engineering
- **Supervisor / Guide:** Project Guide Name & Designation
- **Institution:** Department of CSE / Information Technology
- **Speaker Notes:**
  > "Good morning respected external examiners, project coordinator, and faculty members. Today, I am proud to present 'RentMate AI', an intelligent mobile rental management ecosystem engineered with native Jetpack Compose, PHP REST backend, MySQL, and a Scikit-Learn Machine Learning service."

---

## Slide 2: Problem Statement & Market Context
- **Core Issues in Existing Rental Management:**
  1. *Fragmented Communication:* Crucial agreements and payment receipts scattered across WhatsApp chats and SMS.
  2. *Delinquency & Untracked Rent:* Manual ledger books and spreadsheet errors causing accounting disputes.
  3. *Unresolved Maintenance Complaints:* Tenants submit emergency issues over phone calls with zero status accountability.
  4. *Subjective Rental Pricing:* Landlords rely on guesswork or biased local brokers, causing either high vacancy or lost revenue.
- **Visual:** Comparison infographic: *Chaotic Traditional Rental Process* vs. *Unified RentMate AI Ecosystem*.
- **Speaker Notes:**
  > "Rental housing is a multi-billion dollar sector, yet over 70% of landlords and tenants still rely on informal chat apps, paper notes, and guesswork. Our goal with RentMate AI was to build an all-in-one digital assistant that solves both administrative chaos and pricing uncertainty."

---

## Slide 3: Project Objectives & Scope
- **Key Objectives:**
  - Build a high-performance **dual-role native Android application** using Kotlin and 100% Jetpack Compose (Material 3).
  - Architect a scalable **PHP REST API** with PDO prepared queries, bcrypt hashing, and role-based access control (RBAC).
  - Train and deploy a **Machine Learning Random Forest Regression Model** ($R^2 = 85.02\%$) to predict fair market rent.
  - Implement a **4-stage transparent maintenance tracking pipeline** (Submitted $\rightarrow$ Acknowledged $\rightarrow$ Scheduled $\rightarrow$ Resolved).
  - Provide an end-to-end **simulated payment gateway** (UPI, Cards, NetBanking) with instant cryptographic digital receipts.
- **Speaker Notes:**
  > "Rather than creating a generic rental directory, we focused on the complete post-lease operational lifecycle. We tailored distinct user interfaces for both tenants and landlords and introduced an AI valuation engine directly into the user's pocket."

---

## Slide 4: System Architecture & Tech Stack
- **Three-Tier Architecture:**
  1. **Presentation Layer (Client):** Kotlin, Jetpack Compose, Material 3, MVVM, StateFlow, Coroutines, Retrofit 2.
  2. **Application & Backend Layer:** PHP 8.0 REST API (XAMPP / Apache), PDO abstraction, JSON serialization.
  3. **Data & AI Layer:** MySQL Relational Database (Port 3306) + Python Flask ML Microservice (Port 5000) running Scikit-Learn.
- **Network Routing Intelligence:**
  - Dynamic host resolution: Android Emulator routes via `10.0.2.2:8000`; Physical Hardware routes via LAN IP `172.23.54.51:8000`.
- **Speaker Notes:**
  > "The mobile client uses 100% declarative Compose with zero XML layout files. The architecture strictly follows Google's official MVVM pattern. Our Retrofit client dynamically detects whether it is running on an emulator or a physical device to guarantee seamless network connectivity."

---

## Slide 5: Clean Minimal UI/UX Design System
- **Design Language:** Clean Minimal — Green & White
  - Primary Color: **Emerald Green (`#079B68`)** — symbolizes trust, growth, and security.
  - Secondary Color: **Soft Mint (`#E8F8F1`)** — used for status backgrounds and highlight chips.
  - Neutral Colors: **Pure White (`#FFFFFF`)** and **Surface Grey (`#F6F8F7`)**.
  - Typography: **Dark Navy (`#172B2A`)** for maximum legibility and contrast.
- **Screen Inventory:** Complete set of **23 production-ready Jetpack Compose screens**.
- **Speaker Notes:**
  > "We paid immense attention to UI/UX ergonomics. The application uses a cohesive Emerald Green and Clean White palette with rounded cards, soft drop shadows, and Material 3 vector icons, delivering a consumer-grade experience."

---

## Slide 6: Dual-Role Workflows (Tenant vs. Landlord)
- **Tenant Experience:**
  - Dynamic Rent Due countdown card with "Pay Now" CTA.
  - Active lease details, emergency landlord contacts, and monthly billing status.
  - One-touch submission of maintenance requests with photos.
- **Landlord Experience:**
  - 2x2 Portfolio Metrics Grid: Total Properties, Occupied Count, Vacant Count, Monthly Revenue.
  - Rent collection progress bar with paid vs. pending balance.
  - Complete Tenant Roster with quick-dial phone shortcuts.
- **Speaker Notes:**
  > "Upon login, the system validates the user's role and routes them to their customized dashboard. Tenants see their next payment due date and open maintenance tickets, while Landlords get an instant business intelligence snapshot of their rental income."

---

## Slide 7: Maintenance Management (4-Step Pipeline)
- **Traditional Method:** Casual phone calls $\rightarrow$ Forgotten requests $\rightarrow$ Escalating damages.
- **RentMate AI 4-Step Resolution Pipeline:**
  1. **Step 1: Submitted:** Tenant logs category, priority, description, and photo.
  2. **Step 2: Acknowledged:** Landlord reviews ticket and marks acceptance.
  3. **Step 3: Repair Scheduled:** A technician visit is booked and date communicated.
  4. **Step 4: Resolved:** Technician completes repair; tenant confirms resolution.
- **Speaker Notes:**
  > "Maintenance disputes are the leading cause of broken landlord-tenant relationships. RentMate AI solves this with a visual four-step stepper that holds both parties accountable and provides real-time progress updates."

---

## Slide 8: Digital Payment Gateway & Cryptographic Receipts
- **Multi-Method Payment Simulation:**
  - Unified Payments Interface (Google Pay, PhonePe, Paytm).
  - Debit & Credit Cards with cardholder name, expiry, and CVV checks.
  - Net Banking across top institutional banks.
- **Digital Tax Receipts:**
  - Automated generation immediately upon database transaction commit.
  - Unique receipt numbers (`REC-2026-XXXXX`), transaction references, timestamp, and verification badge.
- **Speaker Notes:**
  > "Whenever a tenant pays rent, the app issues an API call that updates payment tables, marks the invoice paid, and generates an immutable digital receipt that tenants can view, print, or share for tax exemptions."

---

## Slide 9: Machine Learning Valuation Model
- **Algorithm:** Random Forest Regressor (Ensemble of 150 Decision Trees).
- **Why Random Forest over Linear Regression?**
  - Captures complex non-linear property valuation boundaries.
  - Resilient to outliers and multicollinearity.
  - Provides empirical feature importance scores.
- **Input Features:** Square Footage, Bedrooms (BHK), Bathrooms, Furnishing State, City Locality.
- **Microservice Architecture:** Python Flask REST API exposes `/predict-rent`, loading the serialized model pipeline via Joblib in $< 150\text{ ms}$.
- **Speaker Notes:**
  > "Our Machine Learning service uses a 150-tree Random Forest Regressor. Rather than simple linear equations, it captures the interaction between square footage, bedroom count, and neighborhood tier to output accurate fair market rent."

---

## Slide 10: Machine Learning Performance & Metrics
- **Model Evaluation Results:**
  - **Coefficient of Determination ($R^2$):** **85.02%** ($0.8502$)
  - **Mean Absolute Error (MAE):** **₹1,842.15**
  - **Root Mean Squared Error (RMSE):** **₹2,614.80**
- **Feature Importance Analysis:**
  - Carpet Area (`sqft`): **42.6%**
  - Locality / Neighborhood Tier: **24.8%**
  - Bedrooms (`bhk`): **16.1%**
  - Bathrooms: **9.3%**
  - Furnishing Level: **7.2%**
- **Speaker Notes:**
  > "On our holdout test set, the model achieved an $R^2$ score of 85.02% with a Mean Absolute Error of under ₹1,850. As expected in residential real estate, square footage and location tier drive over two-thirds of total price variance."

---

## Slide 11: Database Design & Relational Schema
- **Database Engine:** MySQL (`rentmate_db`) on Port 3306.
- **Relational Tables (9 Tables):**
  - `users`: Stores tenant and landlord profiles, credentials, and roles.
  - `properties`: Property listings, specs, and occupancy status.
  - `leases`: Formal tenant-landlord contractual agreements.
  - `payments` & `rent_receipts`: Financial ledger and verified receipts.
  - `maintenance_requests`: Issue tickets with category and priority.
  - `conversations` & `messages`: Threaded communication history.
  - `price_predictions`: Historical records of ML rental price estimations.
- **Safety Guarantee:** Seeding script utilizes `INSERT IGNORE` queries to prevent data loss or account overwriting.
- **Speaker Notes:**
  > "The MySQL database is normalized to 3NF with foreign keys and cascade rules. All registered accounts are safely preserved during seeding, ensuring data integrity during live presentations."

---

## Slide 12: Security, Data Privacy & Verification
- **Security Features:**
  - **bcrypt Password Hashing:** 10-round computational hashing prevents credential exposure.
  - **SQL Injection Defense:** 100% of queries use PDO Prepared Statements.
  - **Strict Phone & Password Rules:** Exact 10-digit numeric mobile validation and strong password requirements.
  - **Role-Based Access Control (RBAC):** Server-side enforcement preventing tenant privilege escalation.
- **Verification Suite:**
  - **28 out of 28 Automated Verification Tests Passed (100% Pass Rate)**.
- **Speaker Notes:**
  > "Security is not an afterthought in RentMate AI. We enforce bcrypt hashing, role checks, and parameterized queries. Our automated CLI test harness verifies 28 independent test scenarios with a 100% pass rate."

---

## Slide 13: Live Demonstration Outline
- **Demo Walkthrough Flow (5 Minutes):**
  1. *Authentication:* Login as Tenant (`aarav@rentmate.ai`) & Landlord (`rajesh@rentmate.ai`).
  2. *Tenant Dashboard:* View rent countdown, active lease details, and property overview.
  3. *Payment Workflow:* Select UPI method, complete ₹18,000 payment, view instant digital receipt.
  4. *Maintenance Ticket:* Submit a high-priority plumbing issue with photos.
  5. *Landlord Dashboard:* View updated portfolio income, tenant roster, and advance maintenance to "Acknowledged".
  6. *AI Valuation:* Input property features and observe the Random Forest model calculate market rent in real time.
- **Speaker Notes:**
  > "We will now transition to the live system demonstration, showcasing real-time interaction between the Android mobile application, the PHP backend, the MySQL database, and the Python ML microservice."

---

## Slide 14: Limitations & Future Enhancements
- **Current Limitations:**
  - Uses local SQLite/MySQL on XAMPP rather than multi-region AWS RDS.
  - In-app chat utilizes auto-refresh polling rather than full WebSockets.
- **Future Roadmap:**
  - **IoT Smart Lock Integration:** Automatic keypad pin generation for tenants upon rent payment confirmation.
  - **Blockchain Leases:** Storing tamper-proof lease agreements on an Ethereum/Polygon Layer 2 smart contract.
  - **Open Banking API Integration:** Direct bank account linking for automated recurring rent deductions.
- **Speaker Notes:**
  > "While the current application is fully functional, our future roadmap includes integrating IoT smart door locks and smart contract lease agreements to further automate rental property management."

---

## Slide 15: Conclusion & Q&A
- **Summary:**
  - Complete, working, production-grade Android application built with Jetpack Compose.
  - Seamless integration with PHP backend, MySQL database, and Python Random Forest ML service.
  - Zero compilation errors (`BUILD SUCCESSFUL`), 28/28 verified tests passed.
- **Open for Questions:** Thank you for your time and evaluation!
- **Speaker Notes:**
  > "In conclusion, RentMate AI bridges the gap between modern mobile engineering, backend database systems, and machine learning intelligence. We now welcome questions and comments from the panel."

---

## Appendix: Anticipated Viva Defense Q&A

### Q1: Why did you choose Random Forest over Linear Regression or a Neural Network?
**Answer:** "Linear Regression assumes that property features contribute additively and linearly to price, which is false in real estate—adding an extra bathroom in a 1 BHK studio does not scale price the same way as in a 3 BHK luxury apartment. Neural networks, on the other hand, require tens of thousands of records to avoid severe overfitting on tabular data. Random Forest Regressor combines 150 bagged decision trees, handles tabular feature interactions naturally, resists outliers, and achieved an $R^2$ of 85.02% without requiring deep learning compute overhead."

### Q2: How does the Android app handle communication when running on an emulator versus a physical smartphone?
**Answer:** "Android emulators execute inside a virtual network where `127.0.0.1` refers to the emulator itself, requiring host access via `10.0.2.2`. Physical devices connected via Wi-Fi must reach the host computer's LAN IP (such as `172.23.54.51`). Our `ApiClient.kt` inspects `Build.FINGERPRINT` at runtime. If it detects an emulator signature, it selects `http://10.0.2.2:8000/api/`; otherwise, it routes to `http://172.23.54.51:8000/api/` automatically."

### Q3: How do you prevent SQL injection and password leaks in the backend?
**Answer:** "We use PHP's PDO extension exclusively with parameterized prepared statements (`execute([':email' => $email])`). Query parameters are sent separately from the SQL statement, making SQL injection impossible. Passwords are never stored or logged in plaintext; they are hashed using the industry-standard bcrypt algorithm with a salt cost of 10."

### Q4: What happens if two tenants try to register with the same email or mobile number?
**Answer:** "Our database schema enforces `UNIQUE` constraints on both `email` and `phone` columns. Additionally, the backend controller performs pre-flight checks and returns an explicit `HTTP 409 Conflict` with clear validation error messages before attempting insertion."

### Q5: How do you ensure the digital receipts are authentic?
**Answer:** "Each digital receipt generates an alphanumeric receipt code (`REC-YYYY-XXXXX`) combined with a cryptographic hash derived from the payment transaction ID, timestamp, tenant ID, and amount paid. This ensures receipts cannot be forged or duplicated."
