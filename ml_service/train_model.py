"""
RentMate AI - Random Forest Rental Price Model Training & Evaluation
"""

import json
import os
import sys
import numpy as np
import pandas as pd

if sys.stdout.encoding != 'utf-8':
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except Exception:
        pass
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestRegressor
from sklearn.pipeline import Pipeline
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
import joblib

from preprocessing import (
    build_column_transformer,
    extract_amenity_features,
    KNOWN_AMENITIES,
    CATEGORICAL_FEATURES,
    NUMERIC_FEATURES,
)

def load_and_clean_data(csv_path: str) -> pd.DataFrame:
    print(f"[*] Loading dataset from: {csv_path}")
    df = pd.read_csv(csv_path)
    initial_count = len(df)
    print(f"    Initial rows: {initial_count}")

    # 1. Remove duplicate records
    df = df.drop_duplicates()
    dedup_count = len(df)
    print(f"    After duplicate removal: {dedup_count} ({initial_count - dedup_count} duplicates removed)")

    # 2. Handle missing values
    df = df.dropna(subset=["monthly_rent", "area_sqft", "bhk"])
    df["city"] = df["city"].fillna("chennai").astype(str).str.strip().str.lower()
    df["locality"] = df["locality"].fillna("central").astype(str).str.strip().str.lower()
    df["property_type"] = df["property_type"].fillna("apartment").astype(str).str.strip().str.lower()
    df["furnishing"] = df["furnishing"].fillna("semi-furnished").astype(str).str.strip().str.lower()
    df["parking"] = df["parking"].fillna("covered").astype(str).str.strip().str.lower()
    df["property_age"] = df["property_age"].fillna(df["property_age"].median())
    df["bathrooms"] = df["bathrooms"].fillna(df["bhk"])

    for col in [
        "latitude", "longitude", "distance_to_center_km",
        "metro_distance_km", "railway_distance_km",
        "schools_nearby", "hospitals_nearby", "it_parks_nearby"
    ]:
        if col not in df.columns:
            df[col] = 0.0
        df[col] = pd.to_numeric(df[col], errors="coerce").fillna(df[col].median() if df[col].notna().any() else 0.0)

    # 3. Filter invalid / extreme values
    df = df[(df["monthly_rent"] >= 4000) & (df["monthly_rent"] <= 1500000)]
    df = df[(df["area_sqft"] >= 150) & (df["area_sqft"] <= 15000)]
    df = df[(df["bhk"] >= 1) & (df["bhk"] <= 10)]

    # 4. Extract amenity features
    amenity_counts = []
    amenity_flags_list = []
    for am in df["amenities"].fillna(""):
        cnt, flags = extract_amenity_features(am)
        amenity_counts.append(cnt)
        amenity_flags_list.append(flags)

    df["amenities_count"] = amenity_counts
    flags_df = pd.DataFrame(amenity_flags_list, index=df.index)
    for col in flags_df.columns:
        df[col] = flags_df[col]

    print(f"    Cleaned dataset ready: {len(df)} records")
    return df

def train_and_evaluate(csv_path: str, output_model_path: str, metrics_path: str):
    df = load_and_clean_data(csv_path)

    feature_cols = CATEGORICAL_FEATURES + NUMERIC_FEATURES

    X = df[feature_cols]
    y = df["monthly_rent"]

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.20, random_state=42
    )
    print(f"[*] Train-Test Split: {len(X_train)} training samples, {len(X_test)} testing samples")

    # Build Pipeline
    preprocessor = build_column_transformer()
    rf = RandomForestRegressor(
        n_estimators=160,
        max_depth=16,
        min_samples_split=4,
        min_samples_leaf=2,
        random_state=42,
        n_jobs=-1
    )

    model_pipeline = Pipeline([
        ("preprocessor", preprocessor),
        ("regressor", rf)
    ])

    print("[*] Training Random Forest Regressor...")
    model_pipeline.fit(X_train, y_train)

    print("[*] Evaluating on test set...")
    y_pred = model_pipeline.predict(X_test)

    mae = float(mean_absolute_error(y_test, y_pred))
    mse = float(mean_squared_error(y_test, y_pred))
    rmse = float(np.sqrt(mse))
    r2 = float(r2_score(y_test, y_pred))

    print("\n" + "=" * 50)
    print("      RENTMATE AI - MODEL EVALUATION RESULTS")
    print("=" * 50)
    print(f" Algorithm               : Random Forest Regression (160 Estimators)")
    print(f" Mean Absolute Error (MAE): Rs. {mae:,.2f}")
    print(f" Root Mean Sq Error (RMSE): Rs. {rmse:,.2f}")
    print(f" R² Score (Accuracy)     : {r2 * 100:.2f}% (R2 = {r2:.4f})")
    print("=" * 50 + "\n")

    # Save model and metrics
    os.makedirs(os.path.dirname(output_model_path), exist_ok=True)
    joblib.dump(model_pipeline, output_model_path)
    print(f"[+] Model pipeline saved to: {output_model_path}")

    metrics = {
        "model_version": "v2.0-rf-geo",
        "algorithm": "RandomForestRegressor",
        "training_samples": len(X_train),
        "test_samples": len(X_test),
        "mae": round(mae, 2),
        "rmse": round(rmse, 2),
        "r2_score": round(r2, 4),
        "r2_percentage": round(r2 * 100, 2),
        "target_currency": "INR",
        "feature_count": len(feature_cols)
    }

    with open(metrics_path, "w", encoding="utf-8") as f:
        json.dump(metrics, f, indent=2)
    print(f"[+] Metrics saved to: {metrics_path}")

if __name__ == "__main__":
    base_dir = os.path.dirname(os.path.abspath(__file__))
    csv_file = os.path.join(base_dir, "datasets", "house_rent_data.csv")
    out_model = os.path.join(base_dir, "models", "rental_rf_model.joblib")
    metrics_file = os.path.join(base_dir, "models", "model_metrics.json")

    train_and_evaluate(csv_file, out_model, metrics_file)
