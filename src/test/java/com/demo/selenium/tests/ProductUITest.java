package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductUITest extends BaseSeleniumTest {

    private ProductsPage productsPage;

    @BeforeEach
    void loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin@123");
        productsPage = new ProductsPage(driver);
        assertTrue(productsPage.getWelcomeText().contains("Xin chao, admin"));
        assertTrue(driver.getCurrentUrl().contains("/products"));
    }

    @Test
    @DisplayName("TC_SE_06 & TC_SE_09: Them moi san pham voi so luong bien = 0 va xoa khoi bang")
    void product_createAndDelete_updatesTable() {
        String code = "SP" + (System.currentTimeMillis() % 10000);
        productsPage.createProduct(code, "Chuot Gaming UI", "450000", "0", "Phu kien");

        assertEquals("Them san pham thanh cong!", productsPage.getSuccessMessage());
        assertTrue(productsPage.hasProductCode(code));

        productsPage.deleteProductByCode(code);
        assertEquals("Xoa san pham thanh cong!", productsPage.getSuccessMessage());
        assertFalse(productsPage.hasProductCode(code));
    }

    @Test
    @DisplayName("TC_SE_07: Them san pham that bai khi ten duoi bien (< 3 ky tu)")
    void product_shortName_showsValidationError() {
        productsPage.createProduct("SP998", "AB", "100000", "5", "Phu kien");

        assertEquals("Ten san pham phai tu 3-100 ky tu", productsPage.getErrorMessage());
    }

    @Test
    @DisplayName("TC_SE_08: Tim kiem san pham theo tu khoa")
    void product_searchByKeyword_filtersRows() {
        productsPage.search("Keychron");

        assertEquals(1, productsPage.getTableRows().size());
        assertTrue(productsPage.hasProductCode("SP001"));
    }

    @Test
    @DisplayName("TC_SE_10: Dang xuat khoi he thong va chan truy cap lai /products")
    void product_logout_invalidatesSession() {
        productsPage.logout();
        assertTrue(driver.getCurrentUrl().contains("/login"));

        driver.get(BASE_URL + "/products");
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    @DisplayName("UI Edit Product: Sua san pham SP001 tren UI phai cap nhat thanh cong")
    void product_editExistingProduct_updatesSuccessfully() {
        driver.findElement(org.openqa.selenium.By.id("btn-edit-1")).click();
        productsPage.createProduct("SP001", "Ban phim Keychron K2 Updated", "1950000", "15", "Phu kien");

        assertEquals("Cap nhat san pham thanh cong!", productsPage.getSuccessMessage());
    }
}
