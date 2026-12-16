import os
import sys
import urllib.request
import pytest

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..")))

from config.appium_config import APPIUM_SERVER_URL, APP_PACKAGE, APP_ACTIVITY, APK_PATH, IMPLICIT_WAIT_SEC
from pages.auth_page import MobileAuthPage

try:
    from appium import webdriver
    from appium.options.android import UiAutomator2Options
    HAS_APPIUM = True
except ImportError:
    HAS_APPIUM = False


def _is_appium_up() -> bool:
    try:
        with urllib.request.urlopen(f"{APPIUM_SERVER_URL}/status", timeout=2) as r:
            return r.status == 200
    except Exception:
        return False


@pytest.fixture(scope="module")
def mobile_driver():
    if not HAS_APPIUM:
        pytest.skip("Appium-Python-Client not installed.")
    if not _is_appium_up():
        pytest.skip(f"Appium Server unreachable at {APPIUM_SERVER_URL}.")
    if not os.path.exists(APK_PATH):
        pytest.skip(f"APK missing at {APK_PATH}.")
    opts = UiAutomator2Options()
    opts.platform_name = "Android"
    opts.automation_name = "UiAutomator2"
    opts.app = APK_PATH
    opts.app_package = APP_PACKAGE
    opts.app_activity = APP_ACTIVITY
    drv = webdriver.Remote(APPIUM_SERVER_URL, options=opts)
    drv.implicitly_wait(IMPLICIT_WAIT_SEC)
    yield drv
    drv.quit()


def test_mob_001_app_launch_and_package(mobile_driver):
    assert mobile_driver.current_package == APP_PACKAGE


def test_mob_002_welcome_and_role_selection(mobile_driver):
    auth = MobileAuthPage(mobile_driver)
    assert auth.find_by_text("RentMate").is_displayed()
    auth.open_role_selection()
    assert auth.find_by_text("Landlord").is_displayed()
    assert auth.find_by_text("Tenant").is_displayed()


def test_mob_003_offline_and_network_recovery(mobile_driver):
    mobile_driver.set_network_connection(0)
    assert mobile_driver.current_package == APP_PACKAGE
    mobile_driver.set_network_connection(6)
