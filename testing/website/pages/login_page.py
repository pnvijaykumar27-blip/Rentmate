from selenium.webdriver.common.by import By
from .base_page import WebBasePage


class WebLoginPage(WebBasePage):
    IDENTIFIER_INPUT = (By.ID, "login-identifier")
    PASSWORD_INPUT = (By.ID, "login-password")
    SUBMIT_BTN = (By.CSS_SELECTOR, "button[type='submit']")

    def login(self, base_url: str, identifier: str, password: str, role: str | None = None):
        suffix = f"/login?role={role}" if role else "/login"
        self.open(f"{base_url}{suffix}")
        el = self.wait_for(self.IDENTIFIER_INPUT)
        if role:
            label = "Landlord" if role.lower() == "landlord" else "Tenant"
            buttons = self.driver.find_elements(By.XPATH, f"//button[normalize-space()='{label}']")
            if buttons:
                buttons[0].click()
        el.clear()
        el.send_keys(identifier)
        pwd = self.driver.find_element(*self.PASSWORD_INPUT)
        pwd.clear()
        pwd.send_keys(password)
        self.driver.find_element(*self.SUBMIT_BTN).click()
