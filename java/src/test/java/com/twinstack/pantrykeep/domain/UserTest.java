package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {

    @Test
    void normalizesEmailToLowercase() {
        assertEquals("lan@example.com", User.normalizeEmail("  Lan@Example.COM "));
    }

    @Test
    void rejectsShortPassword() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> User.requirePassword("short"));
        assertEquals("Mật khẩu phải từ 8 đến 72 ký tự.", ex.getMessage());
    }

    @Test
    void registerStartsPending() {
        User user = User.register("Lan Nguyễn", "lan@example.com", "hash");
        assertEquals(UserRole.PENDING, user.getRole());
        assertEquals(UserStatus.ACTIVE, user.getStatus());
    }

    @Test
    void createdByOwnerRejectsPendingRole() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> User.createdByOwner("Lan", "lan@example.com", "hash", UserRole.PENDING, "admin@local"));
        assertEquals("Chỉ thêm được Thành viên hộ.", ex.getMessage());
    }
}
