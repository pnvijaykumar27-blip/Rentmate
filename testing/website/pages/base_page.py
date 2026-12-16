from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC


class WebBasePage:
    def __init__(self, driver, timeout: int = 12):
        self.driver = driver
        self.wait = WebDriverWait(driver, timeout)

    def open(self, url: str):
        self.driver.get(url)

    def wait_for(self, locator):
        return self.wait.until(EC.presence_of_element_located(locator))

    def wait_url_contains(self, fragment: str):
        return self.wait.until(EC.url_contains(fragment))
