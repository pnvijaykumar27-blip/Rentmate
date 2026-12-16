from .base_page import MobileBasePage


class MobileAuthPage(MobileBasePage):
    def open_role_selection(self):
        self.tap_text("Get Started")

    def select_role(self, role_label: str):
        self.tap_text(role_label)
