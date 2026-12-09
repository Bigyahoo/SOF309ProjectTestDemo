package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterUITest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Dang ky tai khoan moi thanh cong chuyen ve /login?registered=true")
    void register_validUser_redirectsToLoginWithSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.clickRegisterLink();

        String suffix = String.valueOf(System.currentTimeMillis() % 100000);
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.register("e2e_" + suffix, "e2e" + suffix + "@fpt.edu.vn", "E2e@1234", "E2e@1234");

        assertTrue(driver.getCurrentUrl().contains("/login?registered=true"));
        assertTrue(loginPage.getSuccessMessage().contains("Dang ky thanh cong"));
    }

    @Test
    @DisplayName("TC_SE_04: Dang ky that bai khi email khong dung dinh dang")
    void register_invalidEmail_showsErrorMessage() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("user_bad", "email-sai", "Pass1234", "Pass1234");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertEquals("Email khong dung dinh dang", registerPage.getErrorMessage());
    }
}
