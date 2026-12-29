package com.twinstack.pantrykeep.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Path;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTenantTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("tenant.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void publicRegisterIsRejected() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Khách","email":"khach-register@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().is4xxClientError());
        mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"khach-register@example.com\",\"password\":\"MatKhau12\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void superAdminLogsInAndCannotReadPantry() throws Exception {
        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(get("/api/v1/auth/me").session(superAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("SUPER_ADMIN"));
        mvc.perform(get("/api/v1/items").session(superAdmin))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminCreatesHouseholdOwnerWithEmptyPantry() throws Exception {
        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(post("/api/v1/admin/groups")
                        .session(superAdmin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"HOUSEHOLD","groupName":"Hộ Lan","ownerName":"Lan",
                                 "email":"lan-owner@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kind").value("HOUSEHOLD"))
                .andExpect(jsonPath("$.name").value("Hộ Lan"))
                .andExpect(jsonPath("$.ownerEmail").value("lan-owner@example.com"));

        MockHttpSession lan = login("lan-owner@example.com", "MatKhau12");
        mvc.perform(get("/api/v1/auth/me").session(lan))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("HOUSEHOLD_OWNER"))
                .andExpect(jsonPath("$.groupName").value("Hộ Lan"));
        mvc.perform(get("/api/v1/items").session(lan))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination.total").value(0));
    }

    @Test
    void twoHouseholdsCannotSeeEachOthersItems() throws Exception {
        MockHttpSession ownerA = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/items")
                        .session(ownerA)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa hộ A","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":2,"reorderThreshold":1}
                                """))
                .andExpect(status().isCreated());

        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(post("/api/v1/admin/groups")
                        .session(superAdmin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"HOUSEHOLD","groupName":"Hộ B","ownerName":"Bình",
                                 "email":"owner-b@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().isCreated());

        MockHttpSession ownerB = login("owner-b@example.com", "MatKhau12");
        mvc.perform(post("/api/v1/items")
                        .session(ownerB)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa hộ B","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":1,"reorderThreshold":1}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/v1/items").session(ownerA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", hasItem("Sữa hộ A")))
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Sữa hộ B"))));
        mvc.perform(get("/api/v1/items").session(ownerB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", hasItem("Sữa hộ B")))
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Sữa hộ A"))));
    }

    @Test
    void householdOwnerCannotCreateAnotherOwner() throws Exception {
        MockHttpSession owner = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/members")
                        .session(owner)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Chủ phụ","email":"chu-phu@example.com",
                                 "password":"MatKhau12","role":"HOUSEHOLD_OWNER"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Chỉ thêm được Thành viên hộ."));
    }

    @Test
    void membersListShowsOwnerGroup() throws Exception {
        MockHttpSession owner = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/members")
                        .session(owner)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Minh","email":"minh-group@example.com",
                                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerName").exists())
                .andExpect(jsonPath("$.groupName").exists());
        mvc.perform(get("/api/v1/members").session(owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.email=='minh-group@example.com')].ownerName", hasItem("Chủ hộ")));
    }

    @Test
    void householdOwnerCannotManageOtherHouseholdMembers() throws Exception {
        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(post("/api/v1/admin/groups")
                        .session(superAdmin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"HOUSEHOLD","groupName":"Hộ C","ownerName":"Chi",
                                 "email":"owner-c@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().isCreated());
        MockHttpSession ownerC = login("owner-c@example.com", "MatKhau12");
        mvc.perform(post("/api/v1/members")
                        .session(ownerC)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Thành C","email":"member-c@example.com",
                                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isCreated());

        MockHttpSession ownerA = login("admin@local", "Admin@local1");
        mvc.perform(get("/api/v1/members").session(ownerA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].email", not(hasItem("member-c@example.com"))))
                .andExpect(jsonPath("$.data[*].email", not(hasItem("owner-c@example.com"))));
    }

    @Test
    void superAdminCreatesShopAdminIsolatedFromHousehold() throws Exception {
        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(post("/api/v1/admin/groups")
                        .session(superAdmin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"SHOP","groupName":"Shop D","ownerName":"Dũng",
                                 "email":"shop-d@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kind").value("SHOP"));

        MockHttpSession shopD = login("shop-d@example.com", "MatKhau12");
        mvc.perform(get("/api/v1/auth/me").session(shopD))
                .andExpect(jsonPath("$.role").value("SHOP_ADMIN"))
                .andExpect(jsonPath("$.groupName").value("Shop D"));
        mvc.perform(post("/api/v1/items")
                        .session(shopD)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa shop D","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":2,"reorderThreshold":1}
                                """))
                .andExpect(status().isCreated());

        MockHttpSession seedShop = login("shop.admin@local", "Shop@local1");
        mvc.perform(get("/api/v1/items").session(seedShop))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Sữa shop D"))));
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
