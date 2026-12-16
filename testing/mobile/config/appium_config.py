import os

APPIUM_SERVER_URL = os.environ.get("APPIUM_SERVER_URL", "http://127.0.0.1:4723")
APP_PACKAGE = "com.smamove.rentmate"
APP_ACTIVITY = "com.smamove.rentmate.MainActivity"
APK_PATH = os.path.abspath(
    os.path.join(os.path.dirname(__file__), "..", "..", "..", "app", "build", "outputs", "apk", "debug", "app-debug.apk")
)
IMPLICIT_WAIT_SEC = int(os.environ.get("MOBILE_IMPLICIT_WAIT", "10"))
