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
def predict():
    """Predicts monthly rental price based on property features."""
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

    # Validation - support area_sqft, area_sq_ft, and area
    raw_area = data.get("area_sqft") or data.get("area_sq_ft") or data.get("area", 0)
    try:
        area = float(raw_area)
        if area <= 0:
            return jsonify({
                "status": "error",
                "message": "Field 'area_sqft' must be a positive number."
            }), 400
        # Normalize in data dict
        data["area_sqft"] = area
    except (ValueError, TypeError):
        return jsonify({
            "status": "error",
            "message": "Field 'area_sqft' must be numeric."
        }), 400

    try:
        result = predict_rental_price(data)
        return jsonify({
            "status": "success",
            "message": "Rental price predicted successfully.",
            "data": result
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
