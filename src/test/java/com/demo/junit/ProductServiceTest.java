package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @Test
    @DisplayName("TC_JU_14: Tao san pham moi thanh cong tai bien gia = 1 va so luong = 0, tu dong viet hoa code")
    void create_validBoundaryInputs_normalizesCodeAndSaves() {
        Product created = productService.create("sp005", "USB", 1, 0, "Phu kien");

        assertNotNull(created);
        assertEquals("SP005", created.getCode());
        assertEquals("USB", created.getName());
        assertEquals(1, created.getPrice());
        assertEquals(0, created.getQuantity());
    }

    @ParameterizedTest(name = "Invalid product: code={0}, name={1}, price={2}, qty={3}, cat={4}")
    @CsvSource({
            "'', San pham A, 10000, 1, Phu kien",
            "SP006, AB, 10000, 1, Phu kien",
            "SP006, San pham A, 0, 1, Phu kien",
            "SP006, San pham A, 1000000001, 1, Phu kien",
            "SP006, San pham A, 10000, -1, Phu kien",
            "SP006, San pham A, 10000, 10001, Phu kien",
            "SP001, Trung ma, 10000, 1, Phu kien"
    })
    @DisplayName("TC_JU_15: Tao san pham that bai khi vi pham bien hoac trung ma")
    void create_invalidOrDuplicate_throwsIllegalArgumentException(
            String code, String name, double price, int quantity, String category) {
        assertThrows(IllegalArgumentException.class,
                () -> productService.create(code, name, price, quantity, category));
    }

    @Test
    @DisplayName("Cap nhat san pham thanh cong khi giu nguyen ma cua chinh minh")
    void update_keepOwnCode_updatesFields() {
        Product updated = productService.update(1, "sp001", "Ban phim Keychron K2 Pro", 2100000, 20, "Phu kien");

        assertEquals("SP001", updated.getCode());
        assertEquals("Ban phim Keychron K2 Pro", updated.getName());
        assertEquals(2100000, updated.getPrice());
        assertEquals(20, updated.getQuantity());
    }

    @Test
    @DisplayName("TC_JU_16: Tim kiem khong phan biet hoa thuong va xoa ID khong ton tai")
    void searchAndDelete_caseInsensitiveAndMissingId_behavesCorrectly() {
        List<Product> results = productService.search("keychron");
        assertEquals(1, results.size());
        assertEquals("SP001", results.get(0).getCode());

        assertTrue(productService.delete(1));
        assertFalse(productService.delete(9999));
    }
}
