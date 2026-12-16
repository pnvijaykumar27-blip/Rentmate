import os
import time
import pytest
import requests

API_BASE_URL = os.environ.get("RENTMATE_API_URL", "http://127.0.0.1:8000/api").rstrip("/")
ML_BASE_URL = os.environ.get("RENTMATE_ML_URL", "http://127.0.0.1:5000").rstrip("/")


def api_headers(token: str | None = None) -> dict[str, str]:
    headers = {"Accept": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    return headers


@pytest.fixture(scope="session")
def base_url() -> str:
    return API_BASE_URL


@pytest.fixture(scope="session")
def ml_url() -> str:
    return ML_BASE_URL


@pytest.fixture(scope="session")
def landlord_account(base_url: str) -> dict:
    ts = int(time.time())
    email = f"qa_landlord_{ts}@rentmate.ai"
    phone = f"98{str(ts)[-8:]}"
    password = os.environ.get("RENTMATE_QA_PASSWORD", "QaPass@1234")
    resp = requests.post(
        f"{base_url}/auth/register.php",
        json={"name": "QA Landlord", "email": email, "phone": phone, "password": password, "role": "landlord"},
        timeout=15,
    )
    assert resp.status_code in (200, 201), resp.text
    data = resp.json()["data"]
    return {"email": email, "phone": phone, "password": password, "token": data["token"], "user": data["user"]}


@pytest.fixture(scope="session")
def tenant_account(base_url: str) -> dict:
    ts = int(time.time())
    email = f"qa_tenant_{ts}@rentmate.ai"
    phone = f"97{str(ts)[-8:]}"
    password = os.environ.get("RENTMATE_QA_PASSWORD", "QaPass@1234")
    resp = requests.post(
        f"{base_url}/auth/register.php",
        json={"name": "QA Tenant", "email": email, "phone": phone, "password": password, "role": "tenant"},
        timeout=15,
    )
    assert resp.status_code in (200, 201), resp.text
    data = resp.json()["data"]
    return {"email": email, "phone": phone, "password": password, "token": data["token"], "user": data["user"]}


@pytest.fixture(scope="session")
def second_tenant_account(base_url: str) -> dict:
    ts = int(time.time()) + 1
    email = f"qa_tenant2_{ts}@rentmate.ai"
    phone = f"96{str(ts)[-8:]}"
    password = os.environ.get("RENTMATE_QA_PASSWORD", "QaPass@1234")
    resp = requests.post(
        f"{base_url}/auth/register.php",
        json={"name": "QA Tenant Two", "email": email, "phone": phone, "password": password, "role": "tenant"},
        timeout=15,
    )
    assert resp.status_code in (200, 201), resp.text
    data = resp.json()["data"]
    return {"email": email, "phone": phone, "password": password, "token": data["token"], "user": data["user"]}
