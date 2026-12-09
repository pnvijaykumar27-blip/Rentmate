"""
RentMate AI - Machine Learning Flask Microservice
Provides REST endpoints for Random Forest Rental Price Prediction.
"""

import os
import sys
from flask import Flask, request, jsonify

# Add directory to Python path
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from predict import predict_rental_price, get_model, MODEL_PATH

app = Flask(__name__)

@app.route("/", methods=["GET"])
def index():
    """Service status and endpoint documentation."""
    return jsonify({
        "service": "RentMate AI - Rental Price Prediction ML Service",
        "status": "online",
        "algorithm": "Random Forest Regression",
        "endpoints": {
            "health": "GET /health",
            "predict": "POST /predict or POST /predict-rent"
        }
    }), 200

@app.route("/health", methods=["GET"])
def health():
    """Health check endpoint to verify service and model availability."""
    model_exists = os.path.exists(MODEL_PATH)
    status_msg = "Model ready" if model_exists else "Model not trained yet"
    metrics = {}
    if model_exists:
        try:
            _, metrics = get_model()
        except Exception as e:
            status_msg = f"Model load error: {str(e)}"

    return jsonify({
        "status": "healthy" if model_exists else "degraded",
        "service": "RentMate AI - Rental Price Prediction ML Service",
        "model_file_exists": model_exists,
        "model_path": MODEL_PATH,
        "model_status": status_msg,
        "metrics": metrics
    }), 200

@app.route("/predict-rent", methods=["POST"])
@app.route("/predict", methods=["POST"])
def predict():
    """Predicts monthly rental price based on property features using Random Forest Regression."""
    if not request.is_json:
        return jsonify({
            "status": "error",
            "message": "Content-Type must be application/json"
        }), 400

    data = request.get_json()
    if not isinstance(data, dict):
        return jsonify({
            "status": "error",
            "message": "Invalid request body; expected JSON object."
        }), 400

    # Validation - support area_sqft, built_up_area, area_sq_ft, area, size
    raw_area = (
        data.get("area_sqft")
        or data.get("built_up_area")
        or data.get("area_sq_ft")
        or data.get("area")
        or data.get("size", 0)
    )
    try:
        area = float(raw_area)
        if area <= 0:
            return jsonify({
                "status": "error",
                "message": "Field 'area_sqft' (or 'built_up_area') must be a positive number."
            }), 400
        # Normalize in data dict
        data["area_sqft"] = area
    except (ValueError, TypeError):
        return jsonify({
            "status": "error",
            "message": "Field 'area_sqft' must be numeric."
        }), 400

    # Validate PIN code if supplied
    raw_pin = str(data.get("pin_code") or data.get("pincode") or "").strip()
    if raw_pin and (not raw_pin.isdigit() or len(raw_pin) != 6):
        return jsonify({
            "status": "error",
            "message": "Invalid PIN code. Please enter a valid 6-digit numeric PIN code."
        }), 400

    # Validate coordinates if supplied
    for coord_key, min_v, max_v in [("latitude", -90.0, 90.0), ("longitude", -180.0, 180.0)]:
        raw_coord = data.get(coord_key)
        if raw_coord is not None and str(raw_coord).strip() != "":
            try:
                c_val = float(raw_coord)
                if c_val < min_v or c_val > max_v:
                    return jsonify({
                        "status": "error",
                        "message": f"Field '{coord_key}' is out of valid geographic range."
                    }), 400
            except (ValueError, TypeError):
                return jsonify({
                    "status": "error",
                    "message": f"Field '{coord_key}' must be numeric."
                }), 400

    try:
        result = predict_rental_price(data)
        return jsonify({
            "status": "success",
            "message": "Rental price predicted successfully.",
            "data": result,
            "predicted_rent": result["predicted_rent"],
            "currency": result["currency"]
        }), 200
    except FileNotFoundError as e:
        return jsonify({
            "status": "error",
            "message": str(e)
        }), 503
    except Exception as e:
        return jsonify({
            "status": "error",
            "message": f"Inference failure: {str(e)}"
        }), 500

if __name__ == "__main__":
    port = int(os.environ.get("PORT", 5000))
    print(f"[*] Starting RentMate AI ML Service on http://0.0.0.0:{port}")
    app.run(host="0.0.0.0", port=port, debug=False)
