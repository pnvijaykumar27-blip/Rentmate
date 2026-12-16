try:
    from appium.webdriver.common.appiumby import AppiumBy
except ImportError:
    AppiumBy = None


class MobileBasePage:
    def __init__(self, driver):
        self.driver = driver

    def find_by_text(self, text: str):
        return self.driver.find_element(AppiumBy.ANDROID_UIAUTOMATOR, f'new UiSelector().textContains("{text}")')

    def tap_text(self, text: str):
        self.find_by_text(text).click()
