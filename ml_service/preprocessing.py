"""
RentMate AI - Machine Learning Preprocessing Pipeline
Reproducible feature transformations for Random Forest Rental Price Regression.
"""

from typing import Dict, Any, List, Tuple
import numpy as np
import pandas as pd
from sklearn.compose import ColumnTransformer
from sklearn.preprocessing import OneHotEncoder, StandardScaler

# Recognized standard categories
CITIES = ["pune", "mumbai", "bangalore", "delhi", "hyderabad", "chennai", "kolkata"]
PROPERTY_TYPES = ["apartment", "independent house", "villa", "studio apartment"]
FURNISHING_LEVELS = ["unfurnished", "semi-furnished", "fully furnished"]
PARKING_TYPES = ["none", "open", "covered"]

KNOWN_AMENITIES = [
    "lift", "gym", "swimming pool", "security", "clubhouse", "power backup", "garden"
]

NUMERIC_FEATURES = ["bhk", "bathrooms", "area_sqft", "property_age", "amenities_count"] + [
    f"amenity_{a.replace(' ', '_')}" for a in KNOWN_AMENITIES
]
CATEGORICAL_FEATURES = ["city", "property_type", "furnishing", "parking"]

def extract_amenity_features(amenities_input: Any) -> Tuple[int, Dict[str, int]]:
    """Extracts binary flags and count for known amenities."""
    flags = {f"amenity_{a.replace(' ', '_')}": 0 for a in KNOWN_AMENITIES}
    if not amenities_input:
        return 0, flags
    
    if isinstance(amenities_input, str):
        items = [x.strip().lower() for x in amenities_input.split(",") if x.strip()]
    elif isinstance(amenities_input, (list, tuple)):
        items = [str(x).strip().lower() for x in amenities_input if str(x).strip()]
    else:
        items = []

    count = 0
    for item in items:
        for known in KNOWN_AMENITIES:
            if known in item:
                flags[f"amenity_{known.replace(' ', '_')}"] = 1
                count += 1
                break
    return count, flags

def normalize_single_input(raw: Dict[str, Any]) -> pd.DataFrame:
    """
    Normalizes a single property dictionary into a DataFrame ready for the trained preprocessor.
    """
    city = str(raw.get("city", "pune")).strip().lower()
    if city in ["bengaluru", "blr"]:
        city = "bangalore"
    elif city not in CITIES:
        city = "pune"

    prop_type = str(raw.get("property_type", "apartment")).strip().lower()
    if prop_type not in PROPERTY_TYPES:
        prop_type = "apartment"

    furnishing = str(raw.get("furnishing", "semi-furnished")).strip().lower()
    if furnishing in ["furnished", "full", "fully"]:
        furnishing = "fully furnished"
    elif furnishing not in FURNISHING_LEVELS:
        furnishing = "semi-furnished"

    parking = str(raw.get("parking", "covered")).strip().lower()
    if parking not in PARKING_TYPES:
        parking = "covered"

    try:
        raw_bhk = raw.get("bhk") if raw.get("bhk") is not None else raw.get("bedrooms", 2)
        bhk = max(1, min(10, int(raw_bhk)))
    except (ValueError, TypeError):
        bhk = 2

    try:
        bathrooms = max(1, min(10, int(raw.get("bathrooms", 2))))
    except (ValueError, TypeError):
        bathrooms = 2

    try:
        raw_area = raw.get("area_sqft") or raw.get("area_sq_ft") or raw.get("area", 1000.0)
        area_sqft = max(150.0, min(15000.0, float(raw_area)))
    except (ValueError, TypeError):
        area_sqft = 1000.0

    try:
        property_age = max(0, min(50, int(raw.get("property_age", 5))))
    except (ValueError, TypeError):
        property_age = 5

    amenities_count, amenity_flags = extract_amenity_features(raw.get("amenities", []))

    row = {
        "city": city,
        "property_type": prop_type,
        "bhk": bhk,
        "bathrooms": bathrooms,
        "area_sqft": area_sqft,
        "furnishing": furnishing,
        "parking": parking,
        "property_age": property_age,
        "amenities_count": amenities_count,
        **amenity_flags
    }
    return pd.DataFrame([row])

def build_column_transformer() -> ColumnTransformer:
    """Builds a scikit-learn ColumnTransformer for categorical and numerical features."""
    return ColumnTransformer(
        transformers=[
            (
                "cat",
                OneHotEncoder(handle_unknown="ignore", sparse_output=False),
                CATEGORICAL_FEATURES
            ),
            (
                "num",
                StandardScaler(),
                NUMERIC_FEATURES
            )
        ],
        remainder="drop"
    )
