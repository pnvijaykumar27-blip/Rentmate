import io
import os
import time
import requests

API_BASE = os.environ.get("RENTMATE_API_URL", "http://127.0.0.1:8000/api").rstrip("/")
WEB_BASE = os.environ.get("RENTMATE_WEB_URL", "http://localhost:5173").rstrip("/")


def _register_temp(role: str, suffix: str):
    ts = int(time.time())
    email = f"sec_{role}_{suffix}_{ts}@rentmate.ai"
    phone = f"9{str(abs(hash(email)))[:9].ljust(9, '1')}"
    pw = os.environ.get("RENTMATE_QA_PASSWORD", "SecPass@1234")
    r = requests.post(
        f"{API_BASE}/auth/register.php",
        json={"name": f"Sec {role}", "email": email, "phone": phone, "password": pw, "role": role},
        timeout=15,
    )
    assert r.status_code in (200, 201), r.text
    return r.json()["data"]["token"], r.json()["data"]["user"]


def test_vul_001_sql_injection_in_login_and_search():
    for payload in ["' OR '1'='1", "admin@rentmate.ai' -- ", "\" OR 1=1--"]:
        r = requests.post(f"{API_BASE}/auth/login.php", json={"email": payload, "password": "x"}, timeout=10)
        assert r.status_code in (400, 401, 422)
        assert "sql" not in r.text.lower() and "pdo" not in r.text.lower()

        s = requests.get(f"{API_BASE}/properties/index.php", params={"search": payload}, timeout=10)
        assert s.status_code == 200
        assert "sql" not in s.text.lower()


def test_vul_002_broken_access_control_and_idor():
    t1_tok, _ = _register_temp("tenant", "t1")
    t2_tok, _ = _register_temp("tenant", "t2")
    ll1_tok, _ = _register_temp("landlord", "l1")
    ll2_tok, _ = _register_temp("landlord", "l2")

    # Tenant cannot access landlord endpoints
    assert requests.get(f"{API_BASE}/properties/stats.php", headers={"Authorization": f"Bearer {t1_tok}"}, timeout=10).status_code == 403
    assert requests.get(f"{API_BASE}/tenants/index.php", headers={"Authorization": f"Bearer {t1_tok}"}, timeout=10).status_code == 403

    # Landlord 1 creates property; Landlord 2 cannot delete it (IDOR check)
    p = requests.post(
        f"{API_BASE}/properties/create.php",
        headers={"Authorization": f"Bearer {ll1_tok}"},
        json={"title": f"Sec Prop {time.time()}", "address": "Adyar", "city": "Chennai", "rent_amount": 18000},
        timeout=10,
    )
    assert p.status_code == 201
    prop_id = int(p.json()["data"]["id"])

    idor_del = requests.post(
        f"{API_BASE}/properties/delete.php",
        params={"id": prop_id},
        headers={"Authorization": f"Bearer {ll2_tok}"},
        json={"id": prop_id},
        timeout=10,
    )
    assert idor_del.status_code in (403, 404)

    # Tenant 1 sends message to prop_id; Tenant 2 cannot read conversation (IDOR check)
    m = requests.post(
        f"{API_BASE}/messages/send.php",
        headers={"Authorization": f"Bearer {t1_tok}"},
        json={"property_id": prop_id, "text": "Private tenant 1 msg"},
        timeout=10,
    )
    assert m.status_code in (200, 201), m.text
    msg_data = m.json().get("data") or {}
    conv_id = msg_data.get("conversationId") or msg_data.get("conversation_id")
    if not conv_id:
        convs = requests.get(
            f"{API_BASE}/messages/conversations.php",
            headers={"Authorization": f"Bearer {t1_tok}"},
            timeout=10,
        )
        assert convs.status_code == 200, convs.text
        conv_list = (convs.json().get("data") or {}).get("conversations") or []
        assert len(conv_list) > 0, convs.text
        conv_id = conv_list[0]["id"]

    idor_msg = requests.get(
        f"{API_BASE}/messages/index.php",
        params={"conversation_id": conv_id},
        headers={"Authorization": f"Bearer {t2_tok}"},
        timeout=10,
    )
    assert idor_msg.status_code == 403

    # Tenant 1 creates maintenance request; Tenant 2 and Landlord 2 cannot read it (IDOR check)
    maint = requests.post(
        f"{API_BASE}/maintenance/create.php",
        headers={"Authorization": f"Bearer {t1_tok}"},
        json={"title": "Security IDOR Check", "category": "Plumbing", "description": "Testing maintenance IDOR"},
        timeout=10,
    )
    assert maint.status_code in (200, 201), maint.text
    req_code = maint.json()["data"]["id"]
    assert requests.get(
        f"{API_BASE}/maintenance/detail.php",
        params={"code": req_code},
        headers={"Authorization": f"Bearer {t2_tok}"},
        timeout=10,
    ).status_code == 403
    assert requests.get(
        f"{API_BASE}/maintenance/detail.php",
        params={"code": req_code},
        headers={"Authorization": f"Bearer {ll2_tok}"},
        timeout=10,
    ).status_code == 403

    # Cleanup
    requests.post(f"{API_BASE}/properties/delete.php", params={"id": prop_id}, headers={"Authorization": f"Bearer {ll1_tok}"}, json={"id": prop_id}, timeout=10)


def test_vul_003_file_upload_validation_rejects_php_script():
    t_tok, _ = _register_temp("tenant", "up")

    # 1. Authorization check: unauthenticated upload rejected
    unauth = requests.post(
        f"{API_BASE}/profile/upload-photo.php",
        files={"photo": ("shell.php", io.BytesIO(b"<?php echo 'pwned'; ?>"), "application/x-php")},
        timeout=10,
    )
    assert unauth.status_code == 401

    # 2. File type validation: PHP script rejected
    fake_php = io.BytesIO(b"<?php echo 'pwned'; ?>")
    r = requests.post(
        f"{API_BASE}/profile/upload-photo.php",
        headers={"Authorization": f"Bearer {t_tok}"},
        files={"photo": ("shell.php", fake_php, "application/x-php")},
        timeout=10,
    )
    assert r.status_code == 400

    # 3. Size limit validation (>10MB rejected)
    oversized = io.BytesIO(b"\x89PNG\r\n\x1a\n" + (b"A" * (11 * 1024 * 1024)))
    big = requests.post(
        f"{API_BASE}/profile/upload-photo.php",
        headers={"Authorization": f"Bearer {t_tok}"},
        files={"photo": ("huge.png", oversized, "image/png")},
        timeout=20,
    )
    assert big.status_code == 400

    # 4. Safe storage check: path-traversal filename sanitized to randomized user_*.png
    valid_png = (
        b"\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR\x00\x00\x00\x01\x00\x00\x00\x01"
        b"\x08\x06\x00\x00\x00\x1f\x15c4\x00\x00\x00\nIDATx\x9cc\x00\x01\x00\x00\x05\x00\x01"
        b"\r\n-\xb4\x00\x00\x00\x00IEND\xaeB`\x82"
    )
    safe = requests.post(
        f"{API_BASE}/profile/upload-photo.php",
        headers={"Authorization": f"Bearer {t_tok}"},
        files={"photo": ("../../evil.png", io.BytesIO(valid_png), "image/png")},
        timeout=10,
    )
    assert safe.status_code == 200, safe.text
    stored_url = str((safe.json().get("data") or {}).get("profileImage") or "")
    assert ".." not in stored_url and "evil" not in stored_url and "uploads/profiles/user_" in stored_url


def test_vul_004_password_not_exposed_and_cors_headers():
    t_tok, _ = _register_temp("tenant", "hdr")
    me = requests.get(
        f"{API_BASE}/auth/me.php",
        headers={"Authorization": f"Bearer {t_tok}", "Origin": WEB_BASE},
        timeout=10,
    )
    assert me.status_code == 200
    assert "password_hash" not in me.text
    assert me.headers.get("Access-Control-Allow-Origin") in (WEB_BASE, "*")
