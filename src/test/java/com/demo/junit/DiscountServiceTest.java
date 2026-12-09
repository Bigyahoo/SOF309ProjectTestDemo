package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountServiceTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    @ParameterizedTest(name = "unitPrice={0}, qty={1}, coupon={2} => expected={3}")
    @CsvSource({
            "100000, 1, '', 100000.0",
            "100000, 4, '', 400000.0",
            "100000, 5, '', 475000.0",
            "100000, 9, '', 855000.0",
            "100000, 10, '', 900000.0"
    })
    @DisplayName("TC_JU_01..04: Tinh gia theo phan vung va gia tri bien so luong (EP & BVA)")
    void calculateFinalPrice_bulkDiscountBoundaries_returnsExpectedPrice(
            double unitPrice, int quantity, String coupon, double expected) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, coupon);
        assertEquals(expected, actual, 0.001);
    }

    @Test
    @DisplayName("TC_JU_05 (BR-DISC-03): Ap ma SALE10 khi subtotal=500.000 nhung afterBulk=475.000 (< 500.000) khong duoc giam them")
    void calculateFinalPrice_sale10ChecksAfterBulkNotSubtotal_noCouponApplied() {
        double actual = discountService.calculateFinalPrice(100_000, 5, "SALE10");
        assertEquals(475_000.0, actual, 0.001);
    }

    @Test
    @DisplayName("TC_JU_06: Ap ma SALE10 cham tran giam toi da 100.000d")
    void calculateFinalPrice_sale10HitsMaxCap_capsAt100k() {
        double actual = discountService.calculateFinalPrice(200_000, 10, "SALE10");
        assertEquals(1_700_000.0, actual, 0.001);
    }

    @Test
    @DisplayName("TC_JU_07: Ap ma VIP50K ngay duoi nguong 500.000 va tai nguong 500.000")
    void calculateFinalPrice_vip50kThresholdBoundary_appliesOnlyAt500k() {
        assertEquals(499_999.0, discountService.calculateFinalPrice(499_999, 1, "VIP50K"), 0.001);
        assertEquals(450_000.0, discountService.calculateFinalPrice(500_000, 1, "VIP50K"), 0.001);
    }

    @ParameterizedTest(name = "Invalid input: price={0}, qty={1}, coupon={2}")
    @CsvSource({
            "0, 1, ''",
            "-1000, 2, ''",
            "100000, 0, ''",
            "100000, 1, INVALID"
    })
    @DisplayName("TC_JU_08: Dau vao am/0 hoac ma giam gia khong hop le nem IllegalArgumentException")
    void calculateFinalPrice_invalidInputs_throwsIllegalArgumentException(
            double unitPrice, int quantity, String coupon) {
        assertThrows(IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(unitPrice, quantity, coupon));
    }
}
