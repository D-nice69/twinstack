package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.domain.User;
import com.twinstack.pantrykeep.domain.UserRole;
import com.twinstack.pantrykeep.domain.UserStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Path;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiMembersTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("members.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserStore users;

    @Autowired
    private PasswordEncoder passwords;

    @Test
    void ownerCanAddMemberWhoThenLogsIn() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Lan Nguyễn","email":"lan-add@example.com",
                                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("lan-add@example.com"))
                .andExpect(jsonPath("$.role").value("HOUSEHOLD_MEMBER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        MockHttpSession member = login("lan-add@example.com", "MatKhau12");
        mvc.perform(get("/api/v1/items").session(member))
                .andExpect(status().isOk());
    }

    @Test
    void addMemberRejectsShortPassword() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Minh","email":"minh-short@example.com",
                                 "password":"short","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"))
                .andExpect(jsonPath("$.message").value("Mật khẩu phải từ 8 đến 72 ký tự."));
    }

    @Test
    void addMemberRejectsDuplicateEmail() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        String body = """
                {"displayName":"Hà","email":"ha-dup@example.com",
                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                """;
        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Email này đã được đăng ký."));
    }

    @Test
    void addMemberRejectsReservedAdminEmail() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Admin giả","email":"admin@local",
                                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Không đăng ký được email này."));
    }

    @Test
    void addMemberRejectsPendingRole() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Chờ","email":"cho-pending@example.com",
                                 "password":"MatKhau12","role":"PENDING"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Chỉ thêm được Thành viên hộ."));
    }

    @Test
    void memberCannotAddMember() throws Exception {
        User member = User.register("Minh", "minh-no-add@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        MockHttpSession session = login("minh-no-add@example.com", "MatKhau12");
        mvc.perform(post("/api/v1/members")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Khách","email":"khach@example.com",
                                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerCanEditMemberProfileAndPassword() throws Exception {
        User member = User.register("Lan", "lan-edit@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(put("/api/v1/members/" + member.getId())
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Lan mới","email":"lan-moi@example.com","password":"MatKhau99"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Lan mới"))
                .andExpect(jsonPath("$.email").value("lan-moi@example.com"));

        login("lan-moi@example.com", "MatKhau99");
    }

    @Test
    void memberCannotEditAnotherAccount() throws Exception {
        User member = User.register("Minh", "minh-edit@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        User other = User.register("Hà", "ha-edit@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(other);
        MockHttpSession session = login("minh-edit@example.com", "MatKhau12");
        mvc.perform(put("/api/v1/members/" + other.getId())
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Hà sửa","email":"ha-edit@example.com","password":"MatKhau99"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void memberCanChangeOwnPasswordOnly() throws Exception {
        User member = User.register("Minh", "minh-self@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        MockHttpSession session = login("minh-self@example.com", "MatKhau12");
        mvc.perform(put("/api/v1/auth/password")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"sai-mat-khau\",\"newPassword\":\"MatKhau99\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mật khẩu hiện tại không đúng."));
        mvc.perform(put("/api/v1/auth/password")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"MatKhau12\",\"newPassword\":\"MatKhau99\"}"))
                .andExpect(status().isOk());
        login("minh-self@example.com", "MatKhau99");
    }

    @Test
    void pendingCanChangeOwnPassword() throws Exception {
        users.insert(User.register("Chờ", "cho-self@example.com", passwords.encode("MatKhau12")));
        MockHttpSession session = login("cho-self@example.com", "MatKhau12");
        mvc.perform(put("/api/v1/auth/password")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"MatKhau12\",\"newPassword\":\"MatKhau99\"}"))
                .andExpect(status().isOk());
        login("cho-self@example.com", "MatKhau99");
    }

    @Test
    void cannotChangeSeedAdminEmail() throws Exception {
        User adminUser = users.findByEmail(User.SEED_EMAIL).orElseThrow();
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(put("/api/v1/members/" + adminUser.getId())
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Chủ hộ","email":"owner@local"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Không đổi được email của tài khoản admin."));
    }

    @Test
    void ownerCanDeleteMemberThenMemberCannotLogin() throws Exception {
        User member = User.register("Xóa", "xoa-member@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(delete("/api/v1/members/" + member.getId())
                        .session(admin)
                        .with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/members").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].email", org.hamcrest.Matchers.not(hasItem("xoa-member@example.com"))));
        mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"xoa-member@example.com\",\"password\":\"MatKhau12\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerCannotDeleteSelf() throws Exception {
        User adminUser = users.findByEmail(User.SEED_EMAIL).orElseThrow();
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(delete("/api/v1/members/" + adminUser.getId())
                        .session(admin)
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Không xóa được tài khoản của chính mình."));
    }

    @Test
    void ownerCannotDeleteSeedAdminAccount() throws Exception {
        User adminUser = users.findByEmail(User.SEED_EMAIL).orElseThrow();
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(delete("/api/v1/members/" + adminUser.getId())
                        .session(admin)
                        .with(csrf()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/auth/me").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@local"));
    }

    @Test
    void memberCannotDeleteMember() throws Exception {
        User member = User.register("Minh", "minh-no-del@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        User other = User.register("Hà", "ha-no-del@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(other);
        MockHttpSession session = login("minh-no-del@example.com", "MatKhau12");
        mvc.perform(delete("/api/v1/members/" + other.getId())
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void cannotChangeSeedAdminRoleWhenAnotherOwnerExists() throws Exception {
        User adminUser = users.findByEmail(User.SEED_EMAIL).orElseThrow();

        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(put("/api/v1/members/" + adminUser.getId() + "/role")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"HOUSEHOLD_MEMBER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"))
                .andExpect(jsonPath("$.message").value("Không đổi được vai của tài khoản admin."));

        mvc.perform(get("/api/v1/members").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.email=='admin@local')].role", hasItem("HOUSEHOLD_OWNER")))
                .andExpect(jsonPath("$.data[?(@.email=='admin@local')].roleLocked", hasItem(true)));
    }

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }
}
