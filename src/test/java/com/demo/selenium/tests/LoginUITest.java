package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginUITest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Dang nhap thanh cong voi admin chuyen sang /products")
    void login_validAdmin_redirectsToProducts() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin@123");

        ProductsPage productsPage = new ProductsPage(driver);
        assertTrue(driver.getCurrentUrl().contains("/products"));
        assertTrue(productsPage.getWelcomeText().contains("Xin chao, admin"));
    }

    @Test
    @DisplayName("TC_SE_02: Dang nhap that bai voi tai khoan bi khoa")
    void login_lockedUser_showsErrorMessage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("lockeduser", "Lock@123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertEquals("Tai khoan da bi khoa", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("TC_SE_05: Truy cap /products khi chua dang nhap bi chuyen ve /login")
    void accessProducts_unauthenticated_redirectsToLogin() {
        driver.get(BASE_URL + "/products");
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
