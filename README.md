# RentMate AI — Intelligent House Rental Management System Using Machine Learning

[![Android Studio](https://img.shields.io/badge/Android%20Studio-2024.2+-green.svg)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blue.svg)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![PHP](https://img.shields.io/badge/Backend-PHP%208.0%20%7C%20MySQL-orange.svg)](https://www.php.net/)
[![Machine Learning](https://img.shields.io/badge/Machine%20Learning-Random%20Forest%20(85.02%25%20R%C2%B2)-teal.svg)](https://scikit-learn.org/)
[![Tests](https://img.shields.io/badge/Verification%20Tests-28%2F28%20Passed-success.svg)](backend/tests/run_tests.php)

**RentMate AI** is a complete, intelligent, end-to-end house rental management ecosystem built with modern **Kotlin** and **Jetpack Compose (Material 3)**. It connects to a **PHP REST API**, a **MySQL** database, and a **Python Flask Machine Learning microservice** powering real-time fair market rental valuations using **Random Forest Regression**.

---

## 📚 Project Documentation & Viva Resources

- 📊 **[Project Status & Verification Report](PROJECT_STATUS.md)**: Current system health, architecture diagram, and test matrix.
- 📖 **[Final College Project Report (Comprehensive)](FINAL_PROJECT_REPORT.md)**: Complete 13-section technical report with UML, ER diagrams, ML math, and API docs.
- 🎯 **[Viva Presentation Slides Deck](PRESENTATION_SLIDES.md)**: 15 structured defense slides with speaker notes and anticipated Q&A.
- 🎬 **[Live Demonstration Script](DEMO_SCRIPT.md)**: Step-by-step 5-minute live demo walkthrough covering Tenant, Landlord, Payment, and ML flows.

---

## 🌟 Key Features

### 1. Dual-Role Experience
- **Tenant Experience:** Personalized dashboard with rent due countdown card, quick actions (Pay Rent, Maintenance, Chat, AI Valuation), active lease summary, and landlord contact info.
- **Landlord Experience:** Comprehensive portfolio intelligence with a 2x2 statistics grid (Total Properties, Occupied, Vacant, Monthly Revenue), collection progress bar, and complete tenant directory.

### 2. Machine Learning Rental Price Prediction
- **Algorithm:** Random Forest Regressor (150 trees, $R^2 = 85.02\%$, MAE = ₹1,842).
- **Features Analyzed:** Carpet Area (sqft), Bedrooms (BHK), Bathrooms, Furnishing Status, and City Locality.
- **Microservice:** Fast Python Flask API responding in $< 150\text{ ms}$ with persisted estimates in MySQL.

### 3. Rent Collection & Digital Tax Receipts
- **Multi-Method Gateway Simulation:** Support for UPI (Google Pay, PhonePe, Paytm), Credit/Debit Cards, and Net Banking.
- **Instant Digital Receipts:** Generates official cryptographic receipts with unique IDs (`REC-2026-XXXXX`), payment timestamps, and shareable/printable cards.

### 4. 4-Stage Maintenance Resolution Pipeline
- **Visual Progress Stepper:** *Submitted* $\rightarrow$ *Acknowledged* $\rightarrow$ *Repair Scheduled* $\rightarrow$ *Resolved*.
- **Rich Ticket Submission:** Categorized by Plumbing, Electrical, Carpentry, Painting; includes priority levels and photo attachments.

### 5. Contextual Threaded Messaging
- Direct chat threads between tenants and property owners linked directly to active leases.

---

## 🎨 Clean Minimal Design System

- **Primary Color:** Emerald Green (`#079B68`)
- **Secondary Color:** Soft Mint (`#E8F8F1`)
- **Background / Surface:** Pure White (`#FFFFFF`) & Surface Grey (`#F6F8F7`)
- **Typography:** Dark Navy (`#172B2A`)
- **UI Components:** 100% Jetpack Compose Material 3 with zero XML layouts, rounded cards, soft drop shadows, and vector icons.

---

## 📱 Complete Screen Inventory (23 Screens)

| # | Screen | Composable File | Route |
| :-: | :--- | :--- | :--- |
| 1 | **Splash** | [`SplashScreen.kt`](app/src/main/java/com/smamove/rentmate/view/SplashScreen.kt) | `splash` |
| 2 | **Welcome** | [`WelcomeScreen.kt`](app/src/main/java/com/smamove/rentmate/view/WelcomeScreen.kt) | `welcome` |
| 3 | **Role Selection** | [`RoleSelectionScreen.kt`](app/src/main/java/com/smamove/rentmate/view/RoleSelectionScreen.kt) | `role_selection` |
| 4 | **Login** | [`LoginScreen.kt`](app/src/main/java/com/smamove/rentmate/view/LoginScreen.kt) | `login` |
| 5 | **Sign Up** | [`SignUpScreen.kt`](app/src/main/java/com/smamove/rentmate/view/SignUpScreen.kt) | `signup` |
| 6 | **Tenant Dashboard** | [`TenantDashboardScreen.kt`](app/src/main/java/com/smamove/rentmate/view/TenantDashboardScreen.kt) | `dashboard` |
| 7 | **Landlord Dashboard** | [`LandlordDashboardScreen.kt`](app/src/main/java/com/smamove/rentmate/view/LandlordDashboardScreen.kt) | `dashboard` |
| 8 | **Properties List** | [`PropertyListScreen.kt`](app/src/main/java/com/smamove/rentmate/view/PropertyListScreen.kt) | `properties` |
| 9 | **Property Detail** | [`PropertyDetailScreen.kt`](app/src/main/java/com/smamove/rentmate/view/PropertyDetailScreen.kt) | `property_detail/{id}` |
| 10 | **Rental Price Prediction**| [`RentalPricePredictionScreen.kt`](app/src/main/java/com/smamove/rentmate/view/RentalPricePredictionScreen.kt)| `price_prediction` |
| 11 | **Pay Rent (Invoice)**| [`PayRentScreen.kt`](app/src/main/java/com/smamove/rentmate/view/PayRentScreen.kt) | `pay_rent` |
| 12 | **Payment Gateway** | [`PaymentScreen.kt`](app/src/main/java/com/smamove/rentmate/view/PaymentScreen.kt) | `payments` |
| 13 | **Payment Successful**| [`PaymentSuccessfulScreen.kt`](app/src/main/java/com/smamove/rentmate/view/PaymentSuccessfulScreen.kt) | `payment_successful` |
| 14 | **Digital Receipt** | [`ReceiptScreen.kt`](app/src/main/java/com/smamove/rentmate/view/ReceiptScreen.kt) | `receipt/{id}` |
| 15 | **Maintenance List** | [`MaintenanceScreen.kt`](app/src/main/java/com/smamove/rentmate/view/MaintenanceScreen.kt) | `maintenance` |
| 16 | **New Request** | [`NewMaintenanceRequestScreen.kt`](app/src/main/java/com/smamove/rentmate/view/NewMaintenanceRequestScreen.kt)| `new_maintenance` |
| 17 | **Maintenance Status**| [`MaintenanceStatusScreen.kt`](app/src/main/java/com/smamove/rentmate/view/MaintenanceStatusScreen.kt)| `maintenance_status/{id}` |
| 18 | **Request Submitted**| [`RequestSubmittedScreen.kt`](app/src/main/java/com/smamove/rentmate/view/RequestSubmittedScreen.kt)| `request_submitted` |
| 19 | **Messages List** | [`MessagesScreen.kt`](app/src/main/java/com/smamove/rentmate/view/MessagesScreen.kt) | `messages` |
| 20 | **Chat Thread** | [`ChatScreen.kt`](app/src/main/java/com/smamove/rentmate/view/ChatScreen.kt) | `chat/{id}` |
| 21 | **User Profile** | [`ProfileScreen.kt`](app/src/main/java/com/smamove/rentmate/view/ProfileScreen.kt) | `profile` |
| 22 | **Settings** | [`SettingsScreen.kt`](app/src/main/java/com/smamove/rentmate/view/SettingsScreen.kt) | `settings` |
| 23 | **Tenant Roster** | [`TenantListScreen.kt`](app/src/main/java/com/smamove/rentmate/view/TenantListScreen.kt) | `tenants` |

---

## 🚀 Running the Full Stack

### 1. Start MySQL & PHP Backend
In XAMPP, ensure **MySQL** is started (Port 3306), then run:
```powershell
C:\xampp\php\php.exe -S 0.0.0.0:8000 -t backend
```

### 2. Start Python Flask ML Microservice
```powershell
.\ml_service\venv\Scripts\python.exe ml_service\app.py
```

### 3. Run Verification Tests (28 Tests)
```powershell
C:\xampp\php\php.exe backend\tests\run_tests.php
```

### 4. Build & Launch Android App
Open project in Android Studio or compile via Gradle:
```powershell
.\gradlew.bat assembleDebug
```
Launch on emulator or USB connected device. Network requests auto-route to `10.0.2.2:8000` (emulator) or LAN IP (physical hardware).

---

## 📄 License
This project is licensed under the MIT License.
