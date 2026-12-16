import io
import time
import requests
from PIL import Image, ImageDraw
from conftest import api_headers


def test_api_001_valid_login(base_url, landlord_account, tenant_account):
    for role, acc in [("landlord", landlord_account), ("tenant", tenant_account)]:
        r = requests.post(
            f"{base_url}/auth/login.php",
            json={"email": acc["email"], "password": acc["password"], "role": role},
            timeout=15,
        )
        assert r.status_code == 200
        body = r.json()
        assert body["status"] == "success"
        assert "token" in body["data"]
        assert "password" not in str(body["data"]["user"]).lower()


def test_api_002_invalid_password(base_url, tenant_account):
    r = requests.post(
        f"{base_url}/auth/login.php",
        json={"email": tenant_account["email"], "password": "WrongPassword@999"},
        timeout=15,
    )
    assert r.status_code == 401
    assert r.json()["status"] == "error"


def test_api_003_unknown_email(base_url):
    r = requests.post(
        f"{base_url}/auth/login.php",
        json={"email": "nonexistent_user_99999@rentmate.ai", "password": "Password@123"},
        timeout=15,
    )
    assert r.status_code == 401


def test_api_004_missing_required_field(base_url):
    r = requests.post(f"{base_url}/auth/register.php", json={"email": "bad@rentmate.ai"}, timeout=15)
    assert 400 <= r.status_code < 500


def test_api_005_malformed_json(base_url):
    r = requests.post(
        f"{base_url}/auth/login.php",
        data="{not-valid-json",
        headers={"Content-Type": "application/json"},
        timeout=15,
    )
    assert 400 <= r.status_code < 500


def test_api_006_auth_me_and_token_revocation(base_url, tenant_account):
    login_r = requests.post(
        f"{base_url}/auth/login.php",
        json={"email": tenant_account["email"], "password": tenant_account["password"], "role": "tenant"},
        timeout=15,
    )
    tok = login_r.json()["data"]["token"]
    me_r = requests.get(f"{base_url}/auth/me.php", headers=api_headers(tok), timeout=15)
    assert me_r.status_code == 200
    assert me_r.json()["data"]["user"]["email"] == tenant_account["email"]

    logout_r = requests.post(f"{base_url}/auth/logout.php", headers=api_headers(tok), timeout=15)
    assert logout_r.status_code == 200

    revoked_r = requests.get(f"{base_url}/auth/me.php", headers=api_headers(tok), timeout=15)
    assert revoked_r.status_code == 401


def test_api_007_role_mismatch_rejected(base_url, tenant_account):
    r = requests.post(
        f"{base_url}/auth/login.php",
        json={"email": tenant_account["email"], "password": tenant_account["password"], "role": "landlord"},
        timeout=15,
    )
    assert r.status_code == 403


def test_api_010_properties_crud_and_locations(base_url, landlord_account):
    tok = landlord_account["token"]
    ts = int(time.time())

    # Locations
    loc_r = requests.get(f"{base_url}/locations/index.php", params={"action": "cities", "state": "Tamil Nadu"}, timeout=15)
    assert loc_r.status_code == 200
    assert len(loc_r.json()["data"]["values"]) > 0

    # Create property (defaults to Vacant)
    create_r = requests.post(
        f"{base_url}/properties/create.php",
        headers=api_headers(tok),
        json={
            "title": f"QA Villa {ts}",
            "address": "Anna Nagar",
            "city": "Chennai",
            "unit_number": "U-10",
            "rent_amount": 22000,
            "deposit_amount": 44000,
            "description": "QA test property",
        },
        timeout=15,
    )
    assert create_r.status_code == 201
    prop_id = int(create_r.json()["data"]["id"])
    assert create_r.json()["data"]["status"] == "Vacant"

    # Duplicate property blocked
    dup_r = requests.post(
        f"{base_url}/properties/create.php",
        headers=api_headers(tok),
        json={
            "title": f"QA Villa {ts}",
            "address": "Anna Nagar",
            "city": "Chennai",
            "unit_number": "U-10",
            "rent_amount": 22000,
        },
        timeout=15,
    )
    assert dup_r.status_code == 409

    # Detail & Update
    det_r = requests.get(f"{base_url}/properties/detail.php", params={"id": prop_id}, timeout=15)
    assert det_r.status_code == 200
    upd_r = requests.post(
        f"{base_url}/properties/update.php",
        headers=api_headers(tok),
        json={"id": prop_id, "title": f"QA Villa Updated {ts}", "address": "Anna Nagar", "city": "Chennai", "rent_amount": 23000},
        timeout=15,
    )
    assert upd_r.status_code == 200

    # Delete cleanup
    del_r = requests.post(f"{base_url}/properties/delete.php", params={"id": prop_id}, headers=api_headers(tok), json={"id": prop_id}, timeout=15)
    assert del_r.status_code == 200


def test_api_020_full_tenancy_payment_maintenance_messaging_flow(base_url, landlord_account, tenant_account):
    ll_tok = landlord_account["token"]
    t_tok = tenant_account["token"]
    ts = int(time.time())

    # 1. Create vacant property
    prop_r = requests.post(
        f"{base_url}/properties/create.php",
        headers=api_headers(ll_tok),
        json={"title": f"QA Lifecycle Flat {ts}", "address": "T. Nagar", "city": "Chennai", "rent_amount": 15000, "deposit_amount": 30000},
        timeout=15,
    )
    assert prop_r.status_code == 201
    prop_id = int(prop_r.json()["data"]["id"])

    # 2. Add tenant -> Pending
    add_r = requests.post(
        f"{base_url}/tenants/add_tenant.php",
        headers=api_headers(ll_tok),
        json={
            "name": "QA Tenant",
            "email": tenant_account["email"],
            "phone": tenant_account["phone"],
            "property_id": prop_id,
            "monthly_rent": 15000,
            "security_deposit": 30000,
            "move_in_date": "2026-12-15",
            "end_date": "2027-11-15",
        },
        timeout=15,
    )
    assert add_r.status_code == 201
    lease_id = int(add_r.json()["data"]["leaseId"])
    assert add_r.json()["data"]["agreementStatus"] == "Pending"

    # 3. Tenant approves -> Landlord activates
    app_r = requests.post(f"{base_url}/leases/update_status.php", headers=api_headers(t_tok), json={"lease_id": lease_id, "status": "Approved"}, timeout=15)
    assert app_r.status_code == 200
    act_r = requests.post(f"{base_url}/leases/update_status.php", headers=api_headers(ll_tok), json={"lease_id": lease_id, "status": "Active"}, timeout=15)
    assert act_r.status_code == 200

    # 4. Sandbox payment initiate -> verify -> receipt
    init_r = requests.post(f"{base_url}/payments/initiate.php", headers=api_headers(t_tok), json={"method": "UPI"}, timeout=15)
    assert init_r.status_code == 200
    pmt_id = init_r.json()["data"]["paymentId"]
    order_id = init_r.json()["data"]["orderId"]

    ver_r = requests.post(
        f"{base_url}/payments/verify.php",
        headers=api_headers(t_tok),
        json={"payment_id": pmt_id, "order_id": order_id, "method": "UPI (Google Pay)"},
        timeout=15,
    )
    assert ver_r.status_code == 200
    assert ver_r.json()["data"]["status"] == "Paid"

    rcpt_r = requests.get(f"{base_url}/payments/receipt.php", params={"payment_id": pmt_id}, headers=api_headers(t_tok), timeout=15)
    assert rcpt_r.status_code == 200

    # 5. Maintenance create -> Landlord update status -> Notification check
    m_r = requests.post(
        f"{base_url}/maintenance/create.php",
        headers=api_headers(t_tok),
        json={"property_id": prop_id, "title": "QA Pipe Fix", "category": "Plumbing", "priority": "High", "description": "Minor leak"},
        timeout=15,
    )
    assert m_r.status_code == 201
    req_code = m_r.json()["data"]["id"]

    u_r = requests.post(
        f"{base_url}/maintenance/update_status.php",
        headers=api_headers(ll_tok),
        json={"code": req_code, "status": "Acknowledged", "note": "QA acknowledged"},
        timeout=15,
    )
    assert u_r.status_code == 200

    # 6. Messaging & mark_read
    msg_r = requests.post(
        f"{base_url}/messages/send.php",
        headers=api_headers(t_tok),
        json={"property_id": prop_id, "is_enquiry": True, "text": "QA hello landlord"},
        timeout=15,
    )
    assert msg_r.status_code == 201
    conv_id = msg_r.json()["data"]["conversationId"]

    convs_r = requests.get(f"{base_url}/messages/conversations.php", headers=api_headers(ll_tok), timeout=15)
    assert convs_r.status_code == 200
    assert any(c["id"] == str(conv_id) for c in convs_r.json()["data"]["conversations"])

    # 7. Cleanup: Complete lease -> Delete property
    requests.post(f"{base_url}/leases/update_status.php", headers=api_headers(ll_tok), json={"lease_id": lease_id, "status": "Completed"}, timeout=15)
    requests.post(f"{base_url}/properties/delete.php", params={"id": prop_id}, headers=api_headers(ll_tok), json={"id": prop_id}, timeout=15)


def test_api_050_ai_prediction_and_ocr_scan(base_url, ml_url, tenant_account):
    t_tok = tenant_account["token"]

    h = requests.get(f"{ml_url}/health", timeout=15)
    assert h.status_code == 200
    assert h.json()["status"] == "healthy"

    pred = requests.post(
        f"{base_url}/ai/predict-rent.php",
        headers=api_headers(t_tok),
        json={
            "city": "Chennai",
            "locality": "T. Nagar",
            "district": "Chennai",
            "state": "Tamil Nadu",
            "pin_code": "600017",
            "latitude": 13.0418,
            "longitude": 80.2341,
            "property_type": "Apartment",
            "bhk": 2,
            "bathrooms": 2,
            "built_up_area": 1100,
            "furnishing": "Semi-Furnished",
            "property_age": 4,
        },
        timeout=20,
    )
    assert pred.status_code == 200
    assert pred.json()["status"] == "success"

    # OCR receipt scan (multipart)
    img = Image.new("RGB", (800, 300), "white")
    draw = ImageDraw.Draw(img)
    draw.text((30, 40), "RENTMATE AI RECEIPT", fill="black")
    draw.text((30, 100), "Amount Paid: Rs. 15,000", fill="black")
    draw.text((30, 160), "Transaction ID: TXN-QA-998877", fill="black")
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    buf.seek(0)

    ocr = requests.post(
        f"{base_url}/payments/ocr-scan.php",
        headers={"Authorization": f"Bearer {t_tok}", "Accept": "application/json"},
        files={"receipt": ("qa_receipt.png", buf, "image/png")},
        timeout=30,
    )
    assert ocr.status_code == 200
    assert ocr.json()["data"]["validation"]["autoVerified"] is False
