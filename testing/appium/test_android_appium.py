"""
RentMate AI - Appium Android Automation Suite
Targets native Jetpack Compose Android app: com.smamove.rentmate
Requires:
  1. Appium Server running at http://127.0.0.1:4723 (with uiautomator2 driver)
  2. Android Emulator or physical USB device connected via `adb devices`
  3. Built APK at app/build/outputs/apk/debug/app-debug.apk
"""

import os
import urllib.request
import pytest

try:
    from appium import webdriver
    from appium.options.android import UiAutomator2Options
    from appium.webdriver.common.appiumby import AppiumBy
    HAS_APPIUM = True
except ImportError:
    HAS_APPIUM = False

APPIUM_URL = os.environ.get("APPIUM_SERVER_URL", "http://127.0.0.1:4723")
APK_PATH = os.path.abspath(
    os.path.join(os.path.dirname(__file__), "..", "..", "app", "build", "outputs", "apk", "debug", "app-debug.apk")
)


def _appium_reachable() -> bool:
    try:
        with urllib.request.urlopen(f"{APPIUM_URL}/status", timeout=2) as r:
            return r.status == 200
    except Exception:
        return False


@pytest.fixture(scope="module")
def android_driver():
    if not HAS_APPIUM:
        pytest.skip("Appium-Python-Client is not installed (pip install Appium-Python-Client).")
    if not _appium_reachable():
        pytest.skip(f"Appium server is not running at {APPIUM_URL}.")
    if not os.path.exists(APK_PATH):
        pytest.skip(f"Debug APK not found at {APK_PATH}. Run .\\gradlew.bat assembleDebug first.")

    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.automation_name = "UiAutomator2"
    options.app = APK_PATH
    options.app_package = "com.smamove.rentmate"
    options.app_activity = "com.smamove.rentmate.MainActivity"
    options.no_reset = False

    drv = webdriver.Remote(APPIUM_URL, options=options)
    drv.implicitly_wait(10)
    yield drv
    drv.quit()


def test_app_001_launch_and_welcome_screen(android_driver):
    assert android_driver.current_package == "com.smamove.rentmate"
    el = android_driver.find_element(AppiumBy.ANDROID_UIAUTOMATOR, 'new UiSelector().textContains("RentMate")')
    assert el.is_displayed()


def test_app_002_login_screen_navigation(android_driver):
    btn = android_driver.find_element(AppiumBy.ANDROID_UIAUTOMATOR, 'new UiSelector().textContains("Get Started")')
    btn.click()
    assert android_driver.find_element(AppiumBy.ANDROID_UIAUTOMATOR, 'new UiSelector().textContains("Landlord")').is_displayed()
    assert android_driver.find_element(AppiumBy.ANDROID_UIAUTOMATOR, 'new UiSelector().textContains("Tenant")').is_displayed()


def test_app_003_offline_network_handling(android_driver):
    # Toggle airplane/offline mode and confirm app remains stable without crashing
    android_driver.set_network_connection(0)
    assert android_driver.current_package == "com.smamove.rentmate"
    android_driver.set_network_connection(6)
