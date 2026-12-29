package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void rejectsChangingSeedAdminRoleEvenWhenAnotherOwnerExists() {
        try (UserStore users = UserStore.open(tempDir.resolve("users.db"))) {
            users.seedOwnerIfMissing("hash");
            User admin = users.findByEmail(User.SEED_EMAIL).orElseThrow();
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> users.assignRole(admin.getId(), UserRole.HOUSEHOLD_MEMBER, User.SEED_EMAIL));
            assertEquals("Không đổi được vai của tài khoản admin.", ex.getMessage());
            assertEquals(UserRole.HOUSEHOLD_OWNER, users.requireById(admin.getId()).getRole());
        }
    }

    @Test
    void allowsKeepingSeedAdminAsOwner() {
        try (UserStore users = UserStore.open(tempDir.resolve("users-keep.db"))) {
            users.seedOwnerIfMissing("hash");
            User admin = users.findByEmail(User.SEED_EMAIL).orElseThrow();
            User updated = users.assignRole(admin.getId(), UserRole.HOUSEHOLD_OWNER, User.SEED_EMAIL);
            assertEquals(UserRole.HOUSEHOLD_OWNER, updated.getRole());
        }
    }
}
