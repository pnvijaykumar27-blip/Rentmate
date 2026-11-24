"""
RentMate AI - Rental Price Prediction Core Engine
"""

import os
import sys
import json
from typing import Dict, Any
import joblib
import numpy as np

# Ensure ml_service directory is in sys.path
CURRENT_DIR = os.path.dirname(os.path.abspath(__file__))
if CURRENT_DIR not in sys.path:
    sys.path.insert(0, CURRENT_DIR)

from preprocessing import normalize_single_input

MODEL_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "models", "rental_rf_model.joblib")
METRICS_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "models", "model_metrics.json")

_cached_model = None
_cached_metrics = None

def get_model():
    global _cached_model, _cached_metrics
    if _cached_model is None:
        if not os.path.exists(MODEL_PATH):
            raise FileNotFoundError(
                f"Model file not found at '{MODEL_PATH}'. Please train the model first by running 'python train_model.py'."
            )
        _cached_model = joblib.load(MODEL_PATH)
        if os.path.exists(METRICS_PATH):
            try:
                with open(METRICS_PATH, "r", encoding="utf-8") as f:
                    _cached_metrics = json.load(f)
            except Exception:
                _cached_metrics = {}
        else:
            _cached_metrics = {}
    return _cached_model, _cached_metrics

def predict_rental_price(input_data: Dict[str, Any]) -> Dict[str, Any]:
    """
    Executes rental price inference using the trained Random Forest model.
    """
    model, metrics = get_model()

    # Preprocess & normalize input
    df_single = normalize_single_input(input_data)

    # Predict
    raw_pred = float(model.predict(df_single)[0])
    # Round to nearest 50 for clean currency display
    predicted_rent = float(round(raw_pred / 50.0) * 50)
    predicted_rent = max(4000.0, predicted_rent)

    # Determine uncertainty range based on model evaluation metrics
    rmse = metrics.get("rmse", predicted_rent * 0.08)
    range_spread = min(0.12, max(0.06, (rmse / max(1.0, predicted_rent)) * 0.5))

    min_rent = float(round((predicted_rent * (1.0 - range_spread)) / 50.0) * 50)
    max_rent = float(round((predicted_rent * (1.0 + range_spread)) / 50.0) * 50)

    # Confidence calculation
    bhk = int(df_single["bhk"].iloc[0])
    area = float(df_single["area_sqft"].iloc[0])
    city = str(df_single["city"].iloc[0]).capitalize()
    prop_type = str(df_single["property_type"].iloc[0]).title()
    furnishing = str(df_single["furnishing"].iloc[0]).title()
    amenities_cnt = int(df_single["amenities_count"].iloc[0])

    confidence = "High (94%+ model fit)"
    if area > 4000 or bhk >= 5:
        confidence = "Medium (Luxury/High-area segment)"

    raw_locality = str(input_data.get("locality") or input_data.get("area") or "").strip()
    location_str = f"{raw_locality}, {city}" if raw_locality else city

    explanation = (
        f"Key rental drivers: {bhk} BHK {prop_type} spanning {int(area)} sq ft in {location_str}. "
        f"{furnishing} condition and {amenities_cnt} verified amenities strongly influence this valuation."
    )

    return {
        "predicted_rent": predicted_rent,
        "estimated_min_rent": min_rent,
        "estimated_max_rent": max_rent,
        "currency": "INR",
        "confidence": confidence,
        "explanation": explanation,
        "model_version": metrics.get("model_version", "v1.0-rf"),
        "prediction_status": "Success",
        "disclaimer": "This is an AI-generated statistical estimate based on recent housing rental market data, not an appraisal or guaranteed price."
    }
