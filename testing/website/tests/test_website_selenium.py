import os
import sys
import time
import pytest
import requests
from selenium import webdriver
from selenium.webdriver.common.by import By

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..")))
from config.web_config import WEB_BASE_URL, API_BASE_URL, QA_TEST_PASSWORD, HEADLESS
from pages.login_page import WebLoginPage


def _create_driver():
    try:
        opts = webdriver.EdgeOptions()
        if HEADLESS:
            opts.add_argument("--headless=new")
        opts.add_argument("--window-size=1366,900")
        return webdriver.Edge(options=opts)
    except Exception:
        opts = webdriver.ChromeOptions()
        if HEADLESS:
            opts.add_argument("--headless=new")
        opts.add_argument("--no-sandbox")
        opts.add_argument("--window-size=1366,900")
        return webdriver.Chrome(options=opts)


@pytest.fixture(scope="module")
def browser():
    drv = _create_driver()
    drv.implicitly_wait(5)
    yield drv
    drv.quit()


@pytest.fixture(scope="module")
def synthetic_users():
    ts = int(time.time())
    ll_email = f"web_pom_ll_{ts}@rentmate.ai"
    t_email = f"web_pom_t_{ts}@rentmate.ai"
    requests.post(
        f"{API_BASE_URL}/auth/register.php",
        json={"name": "POM Landlord", "email": ll_email, "phone": f"98{str(ts)[-8:]}", "password": QA_TEST_PASSWORD, "role": "landlord"},
        timeout=15,
    )
    requests.post(
        f"{API_BASE_URL}/auth/register.php",
        json={"name": "POM Tenant", "email": t_email, "phone": f"97{str(ts)[-8:]}", "password": QA_TEST_PASSWORD, "role": "tenant"},
        timeout=15,
    )
    return {"landlord_email": ll_email, "tenant_email": t_email}


def test_web_001_landing_and_role_selection(browser):
    page = WebLoginPage(browser)
    page.open(WEB_BASE_URL)
    page.wait_for((By.TAG_NAME, "body"))
    assert "RentMate" in browser.page_source
    page.open(f"{WEB_BASE_URL}/role-selection")
    assert "Landlord" in browser.page_source and "Tenant" in browser.page_source


def test_web_002_invalid_login_feedback(browser):
    page = WebLoginPage(browser)
    page.login(WEB_BASE_URL, "nonexistent_pom@rentmate.ai", "WrongPass@123")
    page.wait.until(lambda d: "Invalid" in d.page_source or "error" in d.page_source.lower())


def test_web_003_landlord_portal_and_routes(browser, synthetic_users):
    page = WebLoginPage(browser)
    page.login(WEB_BASE_URL, synthetic_users["landlord_email"], QA_TEST_PASSWORD, role="landlord")
    page.wait_url_contains("/landlord/dashboard")
    assert "Total Properties" in browser.page_source
    for route in ["/properties", "/properties/new", "/tenants", "/maintenance", "/messages", "/payments", "/notifications", "/profile", "/settings", "/ai-predictor"]:
        page.open(f"{WEB_BASE_URL}{route}")
        page.wait_for((By.TAG_NAME, "body"))
        assert len(browser.page_source) > 200


def test_web_004_tenant_portal_rbac_and_responsive(browser, synthetic_users):
    browser.execute_script("window.localStorage.clear();")
    page = WebLoginPage(browser)
    page.login(WEB_BASE_URL, synthetic_users["tenant_email"], QA_TEST_PASSWORD, role="tenant")
    page.wait_url_contains("/tenant/dashboard")
    # RBAC: tenant blocked from landlord dashboard
    page.open(f"{WEB_BASE_URL}/landlord/dashboard")
    page.wait.until(lambda d: "/landlord/dashboard" not in d.current_url)
    assert "/tenant/dashboard" in browser.current_url
    # Mobile viewport check
    browser.set_window_size(390, 844)
    page.open(f"{WEB_BASE_URL}/properties")
    page.wait_for((By.TAG_NAME, "body"))
    browser.set_window_size(1366, 900)
