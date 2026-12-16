import os

WEB_BASE_URL = os.environ.get("RENTMATE_WEB_URL", "http://localhost:5173").rstrip("/")
API_BASE_URL = os.environ.get("RENTMATE_API_URL", "http://127.0.0.1:8000/api").rstrip("/")
ML_BASE_URL = os.environ.get("RENTMATE_ML_URL", "http://127.0.0.1:5000").rstrip("/")
QA_TEST_PASSWORD = os.environ.get("RENTMATE_QA_PASSWORD", "QaPass@1234")
HEADLESS = os.environ.get("SELENIUM_HEADLESS", "true").lower() == "true"
