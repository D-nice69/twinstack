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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiAuthTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("auth.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserStore users;

    @Autowired
    private PasswordEncoder passwords;

    @Test
    void dashboardRequiresLogin() throws Exception {
        mvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void loginAdminThenMe() throws Exception {
        MockHttpSession session = login("admin@local", "Admin@local1");
        mvc.perform(get("/api/v1/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("HOUSEHOLD_OWNER"))
                .andExpect(jsonPath("$.email").value("admin@local"));
    }

    @Test
    void wrongPasswordIs401() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@local\",\"password\":\"sai-mat-khau\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_FAILED"))
                .andExpect(jsonPath("$.message").value("Email hoặc mật khẩu không đúng."));
    }

    @Test
    void pendingCannotReadItems() throws Exception {
        users.insert(User.register("Lan Nguyễn", "lan-pending@example.com", passwords.encode("MatKhau12")));
        MockHttpSession session = login("lan-pending@example.com", "MatKhau12");
        mvc.perform(get("/api/v1/items").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void memberCannotCreateItem() throws Exception {
        User member = User.register("Minh", "minh-member@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.HOUSEHOLD_MEMBER, "admin@local");
        users.insert(member);
        MockHttpSession session = login("minh-member@example.com", "MatKhau12");
        mvc.perform(post("/api/v1/items")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Muối","category":"GIA_VI","location":"KE_BEP","unit":"GOI",
                                 "quantity":1,"reorderThreshold":1}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void postWithoutCsrfIs403() throws Exception {
        MockHttpSession session = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/items")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Muối","category":"GIA_VI","location":"KE_BEP","unit":"GOI",
                                 "quantity":1,"reorderThreshold":1}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF"));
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
