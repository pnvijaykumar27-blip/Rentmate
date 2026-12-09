"""
RentMate AI - Machine Learning Preprocessing Pipeline
Reproducible feature transformations for Random Forest Rental Price Regression.
"""

from typing import Dict, Any, List, Tuple
import numpy as np
import pandas as pd
from sklearn.compose import ColumnTransformer
from sklearn.preprocessing import OneHotEncoder, StandardScaler
from tn_locations_metadata import resolve_location_features

# Recognized standard categories
CITIES = [
    "chennai", "coimbatore", "madurai", "trichy", "salem", "vellore", "tirunelveli",
    "pune", "mumbai", "bangalore", "delhi", "hyderabad", "kolkata"
]
PROPERTY_TYPES = ["apartment", "independent house", "villa", "studio apartment"]
FURNISHING_LEVELS = ["unfurnished", "semi-furnished", "fully furnished"]
PARKING_TYPES = ["none", "open", "covered"]

KNOWN_AMENITIES = [
    "lift", "gym", "swimming pool", "security", "clubhouse", "power backup", "garden"
]

LOCATION_NUMERIC_FEATURES = [
    "latitude",
    "longitude",
    "distance_to_center_km",
    "metro_distance_km",
    "railway_distance_km",
    "schools_nearby",
    "hospitals_nearby",
    "it_parks_nearby",
]

NUMERIC_FEATURES = [
    "bhk", "bathrooms", "area_sqft", "property_age", "amenities_count"
] + [f"amenity_{a.replace(' ', '_')}" for a in KNOWN_AMENITIES] + LOCATION_NUMERIC_FEATURES

CATEGORICAL_FEATURES = ["city", "locality", "property_type", "furnishing", "parking"]

def _is_truthy(val: Any) -> bool:
    if val is None:
        return False
    if isinstance(val, bool):
        return val
    if isinstance(val, (int, float)):
        return val > 0
    s = str(val).strip().lower()
    return s in ("1", "true", "yes", "y", "t", "available", "present", "included")

def extract_amenity_features(amenities_input: Any, raw_dict: Dict[str, Any] = None) -> Tuple[int, Dict[str, int]]:
    """Extracts binary flags and count for known amenities from list, string, or direct keys."""
    flags = {f"amenity_{a.replace(' ', '_')}": 0 for a in KNOWN_AMENITIES}
    
    # 1. Parse from amenities array/string
    items = []
    if amenities_input:
        if isinstance(amenities_input, str):
            items = [x.strip().lower() for x in amenities_input.split(",") if x.strip()]
        elif isinstance(amenities_input, (list, tuple, set)):
            items = [str(x).strip().lower() for x in amenities_input if str(x).strip()]

    for item in items:
        for known in KNOWN_AMENITIES:
            if known in item:
                flags[f"amenity_{known.replace(' ', '_')}"] = 1
                break

    # 2. Check direct keys in raw_dict if provided
    if raw_dict and isinstance(raw_dict, dict):
        # Map common variations to known amenities
        key_mappings = {
            "amenity_lift": ["lift", "elevator"],
            "amenity_gym": ["gym", "fitness", "fitness_center", "gymnasium"],
            "amenity_swimming_pool": ["swimming_pool", "swimming pool", "pool", "swim_pool"],
            "amenity_security": ["security", "24x7_security", "cctv", "gated_security"],
            "amenity_clubhouse": ["clubhouse", "club_house", "community_hall"],
            "amenity_power_backup": ["power_backup", "power backup", "backup_power", "generator"],
            "amenity_garden": ["garden", "park", "lawn", "greenery"]
        }
        for flag_key, alias_keys in key_mappings.items():
            if flags.get(flag_key, 0) == 1:
                continue
            for alias in alias_keys:
                if alias in raw_dict and _is_truthy(raw_dict[alias]):
                    flags[flag_key] = 1
                    break

    count = sum(flags.values())
    return count, flags

def normalize_single_input(raw: Dict[str, Any]) -> Tuple[pd.DataFrame, Dict[str, Any]]:
    """
    Normalizes a single property dictionary into a DataFrame ready for the trained preprocessor,
    and returns the resolved location metadata dictionary.
    """
    city = str(raw.get("city", "chennai")).strip().lower()
    if city in ["bengaluru", "blr"]:
        city = "bangalore"
    elif city in ["tiruchirappalli"]:
        city = "trichy"
    elif city not in CITIES:
        city = "chennai"

    locality_raw = str(raw.get("locality") or raw.get("area") or "").strip()
    pin_raw = str(raw.get("pin_code") or raw.get("pincode") or "").strip()

    lat_val = None
    lng_val = None
    if raw.get("latitude") is not None and str(raw.get("latitude")).strip() != "":
        try:
            lat_val = float(raw.get("latitude"))
        except (ValueError, TypeError):
            lat_val = None
    if raw.get("longitude") is not None and str(raw.get("longitude")).strip() != "":
        try:
            lng_val = float(raw.get("longitude"))
        except (ValueError, TypeError):
            lng_val = None

    loc_meta = resolve_location_features(
        city=city,
        locality=locality_raw,
        pin_code=pin_raw,
        latitude=lat_val,
        longitude=lng_val,
    )

    raw_prop_type = raw.get("property_type") or raw.get("type", "apartment")
    prop_type = str(raw_prop_type).strip().lower()
    if prop_type not in PROPERTY_TYPES:
        prop_type = "apartment"

    raw_furnishing = raw.get("furnishing") or raw.get("furnishing_status", "semi-furnished")
    furnishing = str(raw_furnishing).strip().lower()
    if furnishing in ["furnished", "full", "fully"]:
        furnishing = "fully furnished"
    elif furnishing not in FURNISHING_LEVELS:
        furnishing = "semi-furnished"

    raw_parking = raw.get("parking") or raw.get("parking_availability", "covered")
    parking = str(raw_parking).strip().lower()
    if parking in ["yes", "available", "1", "true"]:
        parking = "covered"
    elif parking in ["no", "none", "0", "false"]:
        parking = "none"
    elif parking not in PARKING_TYPES:
        parking = "covered"

    try:
        raw_bhk = raw.get("bhk") if raw.get("bhk") is not None else (
            raw.get("bedrooms") if raw.get("bedrooms") is not None else raw.get("bedroom", 2)
        )
        bhk = max(1, min(10, int(raw_bhk)))
    except (ValueError, TypeError):
        bhk = 2

    try:
        raw_bath = raw.get("bathrooms") if raw.get("bathrooms") is not None else raw.get("bathroom", bhk)
        bathrooms = max(1, min(10, int(raw_bath)))
    except (ValueError, TypeError):
        bathrooms = 2

    try:
        raw_area = (
            raw.get("built_up_area")
            or raw.get("area_sqft")
            or raw.get("area_sq_ft")
            or raw.get("area")
            or raw.get("size", 1000.0)
        )
        area_sqft = max(150.0, min(15000.0, float(raw_area)))
    except (ValueError, TypeError):
        area_sqft = 1000.0

    try:
        raw_age = raw.get("property_age") if raw.get("property_age") is not None else raw.get("age", 5)
        property_age = max(0, min(50, int(raw_age)))
    except (ValueError, TypeError):
        property_age = 5

    amenities_count, amenity_flags = extract_amenity_features(raw.get("amenities", []), raw_dict=raw)

    row = {
        "city": loc_meta["city"],
        "locality": loc_meta["locality"].lower(),
        "property_type": prop_type,
        "bhk": bhk,
        "bathrooms": bathrooms,
        "area_sqft": area_sqft,
        "furnishing": furnishing,
        "parking": parking,
        "property_age": property_age,
        "amenities_count": amenities_count,
        "latitude": loc_meta["latitude"],
        "longitude": loc_meta["longitude"],
        "distance_to_center_km": loc_meta["distance_to_center_km"],
        "metro_distance_km": loc_meta["metro_distance_km"],
        "railway_distance_km": loc_meta["railway_distance_km"],
        "schools_nearby": loc_meta["schools_nearby"],
        "hospitals_nearby": loc_meta["hospitals_nearby"],
        "it_parks_nearby": loc_meta["it_parks_nearby"],
        **amenity_flags
    }
    return pd.DataFrame([row]), loc_meta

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
