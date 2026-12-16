import os
import time
import pytest
import requests
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

WEB_URL = os.environ.get("RENTMATE_WEB_URL", "http://localhost:5173").rstrip("/")
API_URL = os.environ.get("RENTMATE_API_URL", "http://127.0.0.1:8000/api").rstrip("/")


def _build_driver():
    # Try Edge first (pre-installed on Windows), then Chrome
    try:
        opts = webdriver.EdgeOptions()
        opts.add_argument("--headless=new")
        opts.add_argument("--window-size=1366,900")
        return webdriver.Edge(options=opts)
    except Exception:
        opts = webdriver.ChromeOptions()
        opts.add_argument("--headless=new")
        opts.add_argument("--no-sandbox")
        opts.add_argument("--window-size=1366,900")
        return webdriver.Chrome(options=opts)


@pytest.fixture(scope="module")
def driver():
    drv = _build_driver()
    drv.implicitly_wait(5)
    yield drv
    drv.quit()


@pytest.fixture(scope="module")
def web_accounts():
    ts = int(time.time())
    pw = os.environ.get("RENTMATE_QA_PASSWORD", "QaPass@1234")
    ll_email = f"sel_ll_{ts}@rentmate.ai"
    t_email = f"sel_t_{ts}@rentmate.ai"
    requests.post(
        f"{API_URL}/auth/register.php",
        json={"name": "Selenium Landlord", "email": ll_email, "phone": f"94{str(ts)[-8:]}", "password": pw, "role": "landlord"},
        timeout=15,
    )
    requests.post(
        f"{API_URL}/auth/register.php",
        json={"name": "Selenium Tenant", "email": t_email, "phone": f"93{str(ts)[-8:]}", "password": pw, "role": "tenant"},
        timeout=15,
    )
    return {"landlord_email": ll_email, "tenant_email": t_email, "password": pw}


def test_sel_001_landing_and_role_selection(driver):
    driver.get(WEB_URL)
    WebDriverWait(driver, 10).until(EC.presence_of_element_located((By.TAG_NAME, "body")))
    assert "RentMate" in driver.page_source
    driver.get(f"{WEB_URL}/role-selection")
    assert "Landlord" in driver.page_source and "Tenant" in driver.page_source


def test_sel_002_invalid_login_shows_error(driver):
    driver.get(f"{WEB_URL}/login")
    email_input = WebDriverWait(driver, 10).until(EC.presence_of_element_located((By.ID, "login-identifier")))
    pass_input = driver.find_element(By.ID, "login-password")
    email_input.clear()
    email_input.send_keys("invalid_sel@rentmate.ai")
    pass_input.clear()
    pass_input.send_keys("WrongPass@123")
    driver.find_element(By.CSS_SELECTOR, "button[type='submit']").click()
    WebDriverWait(driver, 10).until(lambda d: "Invalid" in d.page_source or "error" in d.page_source.lower())


def test_sel_003_landlord_login_and_dashboard_navigation(driver, web_accounts):
    driver.get(f"{WEB_URL}/login?role=landlord")
    email_input = WebDriverWait(driver, 10).until(EC.presence_of_element_located((By.ID, "login-identifier")))
    pass_input = driver.find_element(By.ID, "login-password")
    email_input.clear()
    email_input.send_keys(web_accounts["landlord_email"])
    pass_input.clear()
    pass_input.send_keys(web_accounts["password"])
    driver.find_element(By.CSS_SELECTOR, "button[type='submit']").click()
    WebDriverWait(driver, 12).until(EC.url_contains("/landlord/dashboard"))
    assert "Total Properties" in driver.page_source

    for route in ["/properties", "/tenants", "/maintenance", "/messages", "/payments"]:
        driver.get(f"{WEB_URL}{route}")
        WebDriverWait(driver, 10).until(EC.presence_of_element_located((By.TAG_NAME, "body")))
        assert len(driver.page_source) > 200


def test_sel_004_tenant_login_and_rbac_redirect(driver, web_accounts):
    # Clear localStorage to switch account cleanly
    driver.execute_script("window.localStorage.clear();")
    driver.get(f"{WEB_URL}/login?role=tenant")
    email_input = WebDriverWait(driver, 10).until(EC.presence_of_element_located((By.ID, "login-identifier")))
    pass_input = driver.find_element(By.ID, "login-password")
    email_input.clear()
    email_input.send_keys(web_accounts["tenant_email"])
    pass_input.clear()
    pass_input.send_keys(web_accounts["password"])
    driver.find_element(By.CSS_SELECTOR, "button[type='submit']").click()
    WebDriverWait(driver, 12).until(EC.url_contains("/tenant/dashboard"))

    # Role-based access check: tenant cannot access /landlord/dashboard
    driver.get(f"{WEB_URL}/landlord/dashboard")
    WebDriverWait(driver, 10).until(lambda d: "/landlord/dashboard" not in d.current_url)
    assert "/tenant/dashboard" in driver.current_url
