# RentMate AI — Live Demonstration Script & Viva Walkthrough Guide

**Target Duration:** 5 to 7 Minutes  
**Target Audience:** Final Year Project Examiners, Viva Review Panel & Faculty Guides  
**Prerequisites:** PHP Backend (Port 8000), Python Flask ML Service (Port 5000), and Android Emulator or Device Running.

---

## Pre-Demo Checklist (Complete 2 Minutes Before Evaluation)

1. **Verify Services Are Running:**
   - Run in PowerShell to confirm:
     ```powershell
     # 1. PHP Server
     Test-NetConnection -ComputerName 127.0.0.1 -Port 8000
     # 2. Flask ML Server
     Test-NetConnection -ComputerName 127.0.0.1 -Port 5000
     # 3. MySQL Database
     Test-NetConnection -ComputerName 127.0.0.1 -Port 3306
     ```
2. **Start Services if Needed:**
   - **PHP Backend:** `C:\xampp\php\php.exe -S 0.0.0.0:8000 -t backend`
   - **Flask ML Microservice:** `.\ml_service\venv\Scripts\python.exe ml_service\app.py`
3. **Seeded Test Accounts:**
   - **Tenant Account:** `aarav@rentmate.ai` | Password: `Password@123`
   - **Landlord Account:** `rajesh@rentmate.ai` | Password: `Password@123`
   - **Existing Registered Account:** `pnvijaykumar17@gmail.com` | Password: (Your custom password)

---

## 5-Minute Live Walkthrough Script

### Act 1: Launch & Onboarding Experience (Minute 0:00 – 1:00)
- **Action 1.1:** Launch the app from Android Studio or tap the **RentMate AI** launcher icon on the emulator.
- **What is Seen:** 
  - The **Splash Screen** appears with the animated house illustration, official logo, and tagline: *"Find • Rent • Manage Smarter"*.
  - Automatically transitions to the **Welcome Screen** featuring the hero graphic and two prominent primary buttons: **"Get Started"** and **"I already have an account"**.
- **Presenter Dialogue:**
  > *"Here you see the modern clean minimal landing experience. Notice the emerald green (#079B68) and white visual identity. Tapping 'Get Started' introduces the user to our dual-role selection: Tenant or Landlord."*
- **Action 1.2:** Tap **"I already have an account"** (or select Role $\rightarrow$ Continue to Login).
- **What is Seen:** 
  - The **Login Screen** appears with email/phone input, password field with show/hide toggle icon, "Remember Me" checkbox, and social sign-in pills.

---

### Act 2: Tenant Workflow — Dashboard & Rent Payment (Minute 1:00 – 2:30)
- **Action 2.1:** Enter Tenant credentials:
  - Email: `aarav@rentmate.ai`
  - Password: `Password@123`
  - Tap **"Login"**.
- **What is Seen:** 
  - Authentication succeeds via Retrofit. The app loads the **Tenant Dashboard Screen**.
  - Top header displays: *"Hello, Aarav Sharma 👋"*.
  - Highlighting card: **Rent Due in 5 Days** with badge: *"₹18,000 Due Oct 5"*.
  - Circular Quick Action buttons: **Pay Rent**, **Maintenance**, **Chat**, **AI Price**.
  - Current Property Glance: *"Greenfield Residency, Unit 4B"*.
- **Presenter Dialogue:**
  > *"The tenant dashboard summarizes everything the resident needs in one glance. There is no confusion about how much is owed or when it is due. Let's execute an online rent payment."*
- **Action 2.2:** Tap the **"Pay Now"** button on the rent card (or tap the **Pay Rent** quick action).
- **What is Seen:** 
  - The **Pay Rent Screen** displays an invoice breakdown (Base Rent: ₹18,000, Maintenance: ₹0, Total: ₹18,000).
  - Tapping **"Proceed to Pay"** navigates to the **Payment Gateway Screen**.
- **Action 2.3:** Select **UPI (Google Pay / PhonePe)** or **Debit/Credit Card**, then tap **"Confirm Payment ₹18,000"**.
- **What is Seen:** 
  - Loading animation triggers while backend API processes the transaction.
  - The **Payment Successful Screen** appears with a vibrant green checkmark animation, Transaction ID (`TXN_...`), and timestamp.
- **Action 2.4:** Tap **"Download Receipt"** or **"View Receipt"**.
- **What is Seen:** 
  - The **Receipt Screen** renders an official digital tax receipt with receipt number (`REC-2026-...`), property details, landlord signature badge, and print/share options.
- **Presenter Dialogue:**
  > *"The payment is committed directly to our MySQL database using PDO transactions. Immediately, an immutable cryptographic receipt is generated with a unique reference number, ready for income tax submission."*

---

### Act 3: Maintenance Service Request Flow (Minute 2:30 – 3:30)
- **Action 3.1:** Navigate back or tap **Maintenance** from the bottom navigation bar.
- **What is Seen:** 
  - The **Maintenance Screen** displays active and past tickets.
- **Action 3.2:** Tap the floating action button or **"+ New Request"**.
- **What is Seen:** 
  - The **New Maintenance Request Screen** opens with category selector chips (Plumbing, Electrical, Carpentry, Painting).
  - Priority selector (Low, Medium, High).
  - Photo attachment placeholder card.
- **Action 3.3:** Fill in:
  - Category: **Plumbing**
  - Priority: **High**
  - Title: *Kitchen Sink Pipe Leak*
  - Description: *Water leaking beneath the kitchen counter.*
  - Tap **"Submit Request"**.
- **What is Seen:** 
  - Transitions to **Request Submitted Screen** with ticket ID and estimated resolution time.
- **Action 3.4:** Tap **"Track Status"**.
- **What is Seen:** 
  - The **Maintenance Status Screen** renders the real-time **4-Step Timeline**:
    1. *Submitted* (Active Green)
    2. *Acknowledged*
    3. *Repair Scheduled*
    4. *Resolved*
- **Presenter Dialogue:**
  > *"Notice the 4-step progress stepper. When the landlord accepts the ticket, it transitions to 'Acknowledged', and when a technician is booked, it moves to 'Repair Scheduled'. This eliminates endless phone calls."*

---

### Act 4: Landlord Workflow & Portfolio Intelligence (Minute 3:30 – 4:30)
- **Action 4.1:** Navigate to **Profile** $\rightarrow$ Tap **Logout**.
- **Action 4.2:** On Login Screen, enter Landlord credentials:
  - Email: `rajesh@rentmate.ai`
  - Password: `Password@123`
  - Tap **"Login"**.
- **What is Seen:** 
  - System recognizes `role: "landlord"` and routes to the **Landlord Dashboard Screen**.
  - Top header displays: *"Portfolio Overview — Rajesh Patel"*.
  - **2x2 Statistics Grid:**
    - Total Properties: **4**
    - Occupied: **3**
    - Vacant: **1**
    - Monthly Collection: **₹84,000**
  - **Rent Collection Progress Bar:** Shows 75% collected for the current month.
- **Action 4.3:** Tap **"Tenants"** in the bottom navigation.
- **What is Seen:** 
  - The **Tenant List Screen** displays active tenants (including Aarav Sharma), unit details, lease end dates, and phone call / messaging shortcuts.
- **Presenter Dialogue:**
  > *"Switching to the landlord perspective shows a comprehensive business dashboard. The landlord has instantaneous visibility into property occupancy, income velocity, and active tenants without opening external spreadsheets."*

---

### Act 5: Machine Learning AI Rental Price Prediction (Minute 4:30 – 5:30)
- **Action 5.1:** Tap the **AI Assistant** card on the dashboard or navigate to **Rental Price Prediction**.
- **What is Seen:** 
  - The **Rental Price Prediction Screen** opens with clean input fields and interactive stepper counters:
    - Carpet Area: *1200 Sq Ft*
    - Bedrooms: *2 BHK*
    - Bathrooms: *2*
    - Furnishing Status: *Furnished* (Chip selector)
    - Locality: *Indiranagar, Bangalore*
- **Action 5.2:** Tap **"Estimate Fair Market Rent"**.
- **What is Seen:** 
  - In $< 150\text{ ms}$, the PHP backend proxies the parameters to the Python Flask microservice running the Random Forest Regressor.
  - An animated green valuation card appears:
    - **Estimated Fair Rent: ₹24,500 / month**
    - Range: *₹22,800 – ₹26,200*
    - Confidence Metric: **High (Model $R^2 = 85.02\%$)**
    - Suggestion pill: *"Competitive market rate for Indiranagar 2 BHK Furnished"*
- **Presenter Dialogue:**
  > *"This calculation is powered by our Machine Learning microservice. Using a Random Forest Regressor trained on 150 estimators with an R-squared accuracy of 85.02%, it evaluates non-linear market factors in real-time, helping landlords price accurately and tenants avoid overpaying."*

---

### Act 6: Viva Defense Conclusion (Minute 5:30 – 6:00)
- **Presenter Dialogue:**
  > *"In summary, RentMate AI combines:
  > 1. Modern Android engineering with 100% Jetpack Compose and Material 3.
  > 2. A secure, role-enforced PHP REST backend and MySQL database.
  > 3. An intelligent Random Forest machine learning pricing engine.
  > 4. All 28 automated verification tests pass with 100% success.
  > Thank you, and I am now ready to answer any questions from the panel."*
