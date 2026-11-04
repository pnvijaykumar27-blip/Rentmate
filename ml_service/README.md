# RentMate AI — Machine Learning Service

This microservice provides Machine Learning capabilities for **RentMate AI**, specifically **Rental Price Prediction** using **Random Forest Regression**.

---

## 1. Machine Learning Architecture

- **Algorithm:** Random Forest Regressor (`scikit-learn`) with 160 decision trees.
- **Problem Formulation:** Supervised Multiple Regression.
- **Target Variable:** `monthly_rent` (in INR / Indian Rupees).
- **Features Handled:**
  1. `city` (One-Hot Encoded): Pune, Mumbai, Bangalore, Delhi, Hyderabad, Chennai, Kolkata.
  2. `locality` (Locality tier weighting and regional adjustments).
  3. `property_type` (One-Hot Encoded): Apartment, Independent House, Villa, Studio Apartment.
  4. `bhk` (Numeric): Bedrooms configuration (1 to 10 BHK).
  5. `bathrooms` (Numeric): Number of bathrooms.
  6. `area_sqft` (Numeric, Standard Scaled): Super built-up / carpet area in square feet.
  7. `furnishing` (One-Hot Encoded): Unfurnished, Semi-Furnished, Fully Furnished.
  8. `parking` (One-Hot Encoded): None, Open, Covered.
  9. `amenities` (Multi-label extracted flags): Lift, Gym, Swimming Pool, Security, Clubhouse, Power Backup, Garden.
  10. `property_age` (Numeric, Standard Scaled): Age of construction in years.

---

## 2. Dataset Information

- **Path:** `ml_service/datasets/house_rent_data.csv`
- **Samples:** 4,500+ records across 7 major metro cities.
- **Preprocessing:**
  - Duplicate record deduplication.
  - Missing value imputation (medians for numerical, dominant modes for categorical).
  - Outlier filtering (valid range: ₹4,000 to ₹1,500,000 monthly rent; 150 to 15,000 sq ft).
  - Feature transformation using reproducible Scikit-Learn `ColumnTransformer`.

---

## 3. Training & Evaluation

To train or retrain the model:
```bash
python ml_service/train_model.py
```

The pipeline outputs:
- Trained model file: `ml_service/models/rental_rf_model.joblib`
- Model metrics: `ml_service/models/model_metrics.json`
- Evaluated on a 20% held-out test split:
  - **MAE** (Mean Absolute Error)
  - **RMSE** (Root Mean Squared Error)
  - **R² Score** (Coefficient of Determination)

---

## 4. Running the ML API Service

Start the Flask REST service on port 5000:
```bash
python ml_service/app.py
```

Endpoints:
- `GET /health` — Check ML service health, trained model availability, and evaluation metrics.
- `POST /predict-rent` — Compute price prediction for a property input JSON.
