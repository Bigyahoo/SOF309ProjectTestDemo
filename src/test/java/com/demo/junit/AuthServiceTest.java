package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_09: Login thanh cong voi tai khoan hop le dang hoat dong")
    void login_validActiveUser_returnsUser() {
        User user = authService.login("admin", "Admin@123");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_10: Login that bai voi tai khoan bi khoa (active = false)")
    void login_lockedUser_throwsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("lockeduser", "Lock@123")
        );
        assertEquals("Tai khoan da bi khoa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_11: Login that bai khi sai mat khau (phan biet hoa thuong)")
    void login_wrongPassword_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("admin", "admin@123")
        );
        assertEquals("Mat khau khong chinh xac", ex.getMessage());
    }

    @ParameterizedTest(name = "Login that bai voi username={0}, password={1}")
    @CsvSource({
            "'', Admin@123",
            "admin, ''",
            "unknown_user, Admin@123"
    })
    @DisplayName("Login that bai khi thieu thong tin hoac tai khoan khong ton tai")
    void login_blankOrUnknown_throwsIllegalArgumentException(String username, String password) {
        assertThrows(IllegalArgumentException.class, () -> authService.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_13: Register thanh cong tai bien duoi username 4 ky tu")
    void register_validBoundaryUsername4Chars_createsUser() {
        User created = authService.register("u_01", "u01@fpt.edu.vn", "Pass12", "Pass12");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("u_01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest(name = "Username khong hop le: {0}")
    @ValueSource(strings = {"abc", "user_name_over_20_chars", "bad-user!", "   "})
    @DisplayName("TC_JU_12: Register that bai khi username vi pham bien do dai hoac ky tu")
    void register_invalidUsername_throwsIllegalArgumentException(String invalidUsername) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(invalidUsername, "valid@fpt.edu.vn", "Pass123", "Pass123")
        );
        assertTrue(ex.getMessage().contains("Username phai tu 4-20 ky tu"));
    }

    @Test
    @DisplayName("Register that bai khi email sai dinh dang hoac mat khau khong khop")
    void register_invalidEmailOrMismatchedPassword_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("new_user", "invalid-email", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("new_user", "new@fpt.edu.vn", "Pass123", "Pass999"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ADMIN", "another@fpt.edu.vn", "Pass123", "Pass123"));
    }
}
