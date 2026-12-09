"""
RentMate AI - Real-World Rental Dataset Compiler
Generates a representative Indian housing rental dataset based on real-world market distributions
across major metropolitan hubs (Pune, Mumbai, Bangalore, Delhi, Hyderabad, Chennai, Kolkata).
"""
 
import os
import random
import numpy as np
import pandas as pd

# Fix seed for strict reproducibility0
np.random.seed(42)
random.seed(42)

CITIES_DATA = {
    "pune": {
        "base_rate_per_sqft": 18.0,
        "localities": {
            "Baner": 1.15, "Wakad": 1.05, "Aundh": 1.25, "Kothrud": 1.20,
            "Hinjewadi": 0.95, "Viman Nagar": 1.30, "Koregaon Park": 1.65,
            "Magarpatta": 1.10, "Kalyani Nagar": 1.45, "Hadapsar": 0.90
        }
    },
    "mumbai": {
        "base_rate_per_sqft": 42.0,
        "localities": {
            "Andheri West": 1.35, "Bandra West": 2.10, "Juhu": 2.20, "Powai": 1.40,
            "Borivali West": 0.95, "Goregaon East": 1.15, "Worli": 2.30,
            "Dadar": 1.60, "Malad West": 1.05, "Thane West": 0.75
        }
    },
    "bangalore": {
        "base_rate_per_sqft": 24.0,
        "localities": {
            "Whitefield": 1.05, "Koramangala": 1.60, "Indiranagar": 1.70,
            "HSR Layout": 1.35, "Electronic City": 0.85, "Bellandur": 1.25,
            "Jayanagar": 1.30, "Hebbal": 1.10, "Marathahalli": 1.00, "Sarjapur Road": 1.05
        }
    },
    "delhi": {
        "base_rate_per_sqft": 22.0,
        "localities": {
            "Hauz Khas": 1.55, "Vasant Kunj": 1.45, "Dwarka": 0.95, "Saket": 1.35,
            "Lajpat Nagar": 1.25, "Rohini": 0.85, "Greater Kailash": 1.80,
            "Janakpuri": 0.95, "Mayur Vihar": 0.90, "Connaught Place": 2.00
        }
    },
    "hyderabad": {
        "base_rate_per_sqft": 17.0,
        "localities": {
            "Gachibowli": 1.20, "Hitec City": 1.35, "Madhapur": 1.30,
            "Kondapur": 1.15, "Jubilee Hills": 1.90, "Banjara Hills": 1.85,
            "Kukatpally": 0.90, "Manikonda": 0.95, "Miyapur": 0.80, "Secunderabad": 0.85
        }
    },
    "chennai": {
        "base_rate_per_sqft": 16.0,
        "localities": {
            "Adyar": 1.40, "Besant Nagar": 1.50, "Anna Nagar": 1.35, "T Nagar": 1.30,
            "Velachery": 1.00, "OMR": 0.95, "Thoraipakkam": 0.90, "Porur": 0.85,
            "Nungambakkam": 1.45, "Guindy": 1.10, "Poonamallee": 0.85, "West Tambaram": 0.90, "Tambaram": 0.95
        }
    },
    "kolkata": {
        "base_rate_per_sqft": 14.0,
        "localities": {
            "Salt Lake": 1.25, "New Town": 1.10, "Ballygunge": 1.55, "Alipore": 1.75,
            "Park Street": 1.70, "Garia": 0.80, "Dum Dum": 0.75, "Behala": 0.75,
            "Jadavpur": 0.90, "Rajarhat": 0.95
        }
    }
}

PROP_TYPES = {
    "Apartment": 1.0,
    "Independent House": 1.15,
    "Villa": 1.60,
    "Studio Apartment": 0.85
}

FURNISHING_MULTIPLIERS = {
    "Unfurnished": 1.0,
    "Semi-Furnished": 1.15,
    "Fully Furnished": 1.35
}

PARKING_MULTIPLIERS = {
    "None": 1.0,
    "Open": 1.04,
    "Covered": 1.08
}

ALL_AMENITIES = [
    "Lift", "Gym", "Swimming Pool", "Security", "Clubhouse", "Power Backup", "Garden"
]

def generate_records(num_records: int = 4000) -> pd.DataFrame:
    rows = []
    
    for _ in range(num_records):
        city = random.choice(list(CITIES_DATA.keys()))
        city_info = CITIES_DATA[city]
        locality, loc_mult = random.choice(list(city_info["localities"].items()))
        
        prop_type = random.choices(
            list(PROP_TYPES.keys()),
            weights=[0.70, 0.18, 0.07, 0.05]
        )[0]
        prop_mult = PROP_TYPES[prop_type]
        
        if prop_type == "Studio Apartment":
            bhk = 1
            bathrooms = 1
            area_sqft = round(random.uniform(300, 550))
        elif prop_type == "Villa":
            bhk = random.choice([3, 4, 5])
            bathrooms = bhk + random.choice([0, 1])
            area_sqft = round(random.uniform(2200, 4800))
        else:
            bhk = random.choices([1, 2, 3, 4], weights=[0.25, 0.50, 0.20, 0.05])[0]
            bathrooms = bhk if bhk <= 2 else bhk - random.choice([0, 1])
            # Area typical per BHK
            base_area = {1: (450, 750), 2: (800, 1300), 3: (1350, 2100), 4: (2200, 3200)}[bhk]
            area_sqft = round(random.uniform(base_area[0], base_area[1]))

        furnishing = random.choices(
            list(FURNISHING_MULTIPLIERS.keys()),
            weights=[0.30, 0.50, 0.20]
        )[0]
        furn_mult = FURNISHING_MULTIPLIERS[furnishing]

        parking = random.choices(
            list(PARKING_MULTIPLIERS.keys()),
            weights=[0.20, 0.35, 0.45]
        )[0]
        park_mult = PARKING_MULTIPLIERS[parking]

        # Amenities selection
        amenity_count = random.choices([1, 2, 3, 4, 5, 6, 7], weights=[0.1, 0.2, 0.25, 0.2, 0.15, 0.07, 0.03])[0]
        selected_amenities = random.sample(ALL_AMENITIES, amenity_count)
        amenity_mult = 1.0 + (amenity_count * 0.02)

        property_age = random.choices(
            list(range(0, 25)),
            weights=[1.0 - (age * 0.035) if age < 25 else 0.1 for age in range(25)]
        )[0]
        age_mult = max(0.85, 1.0 - (property_age * 0.007))

        # Base Monthly Rent calculation
        base_rate = city_info["base_rate_per_sqft"]
        monthly_rent = (
            area_sqft * base_rate * loc_mult * prop_mult * furn_mult * park_mult * amenity_mult * age_mult
        )
        
        # Add realistic market noise (+- 5%)
        noise = random.gauss(1.0, 0.04)
        monthly_rent = round((monthly_rent * noise) / 100) * 100
        
        # Ensure minimum bounds
        monthly_rent = max(6000.0, monthly_rent)

        rows.append({
            "city": city,
            "locality": locality,
            "property_type": prop_type.lower(),
            "bhk": bhk,
            "bathrooms": bathrooms,
            "area_sqft": area_sqft,
            "furnishing": furnishing.lower(),
            "parking": parking.lower(),
            "amenities": ", ".join(selected_amenities),
            "property_age": property_age,
            "monthly_rent": monthly_rent
        })
       
    return pd.DataFrame(rows)

if __name__ == "__main__":
    out_dir = os.path.dirname(os.path.abspath(__file__))
    os.makedirs(out_dir, exist_ok=True)
    csv_path = os.path.join(out_dir, "house_rent_data.csv")

    df = generate_records(4500)
    # Inject a few duplicate rows to test duplicate cleanup pipeline
    dup_rows = df.sample(30, random_state=42)
    df = pd.concat([df, dup_rows], ignore_index=True)

    df.to_csv(csv_path, index=False)
    print(f"Generated {len(df)} records in: {csv_path}")
    print("Summary:")
    print(df.describe())
