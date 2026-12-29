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
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiShopTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("shop.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserStore users;

    @Autowired
    private PasswordEncoder passwords;

    @Test
    void shopAdminLogsInAndDoesNotSeeHouseholdItems() throws Exception {
        MockHttpSession owner = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/items")
                        .session(owner)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa hộ","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":2,"reorderThreshold":1}
                                """))
                .andExpect(status().isCreated());

        MockHttpSession shop = login("shop.admin@local", "Shop@local1");
        mvc.perform(get("/api/v1/auth/me").session(shop))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("SHOP_ADMIN"));
        mvc.perform(get("/api/v1/items").session(shop))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Sữa hộ"))));
    }

    @Test
    void shopCreatesItemWithDefaultPricesThenSells() throws Exception {
        MockHttpSession shop = login("shop.admin@local", "Shop@local1");
        MvcResult created = mvc.perform(post("/api/v1/items")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa shop","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":2,"reorderThreshold":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.catalog").value("SHOP"))
                .andExpect(jsonPath("$.costPrice").value(0))
                .andExpect(jsonPath("$.sellPrice").value(0))
                .andReturn();
        String id = created.getResponse().getContentAsString().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(put("/api/v1/items/" + id)
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa shop","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":2,"reorderThreshold":1,"costPrice":9000,"sellPrice":12000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sellPrice").value(12000));

        mvc.perform(post("/api/v1/items/" + id + "/sell")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(1));

        mvc.perform(put("/api/v1/items/" + id)
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sữa shop","category":"DO_UONG","location":"TU_LANH","unit":"HOP",
                                 "quantity":1,"reorderThreshold":1,"costPrice":1,"sellPrice":1}
                                """))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/reports/shop-month").session(shop))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].soldQty").value(1))
                .andExpect(jsonPath("$.lines[0].revenue").value(12000))
                .andExpect(jsonPath("$.lines[0].cogs").value(9000));
    }

    @Test
    void householdOwnerCannotSell() throws Exception {
        MockHttpSession owner = login("admin@local", "Admin@local1");
        mvc.perform(post("/api/v1/items/missing/sell")
                        .session(owner)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/reports/shop-month").session(owner))
                .andExpect(status().isForbidden());
    }

    @Test
    void shopMemberCannotSell() throws Exception {
        User member = User.register("Minh shop", "minh-shop@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.SHOP_MEMBER, "shop.admin@local");
        users.insert(member);
        MockHttpSession session = login("minh-shop@example.com", "MatKhau12");
        mvc.perform(get("/api/v1/items").session(session))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/items/x/sell")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/reports/shop-month").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void shopWastePartialAndOwnerWasteUnchanged() throws Exception {
        MockHttpSession shop = login("shop.admin@local", "Shop@local1");
        MvcResult created = mvc.perform(post("/api/v1/items")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Trứng shop","category":"THUC_PHAM","location":"KE_BEP","unit":"CAI",
                                 "quantity":5,"reorderThreshold":1,"costPrice":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andReturn();

        created = mvc.perform(post("/api/v1/items")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Trứng shop","category":"THUC_PHAM","location":"KE_BEP","unit":"CAI",
                                 "quantity":5,"reorderThreshold":1}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String id = created.getResponse().getContentAsString().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/v1/items/" + id + "/stock")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"DISCARD\",\"amount\":2,\"reason\":\"Đổ\",\"confirm\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(3));
    }

    @Test
    void shopAdminCanDeleteShopMember() throws Exception {
        User member = User.register("Xóa shop", "xoa-shop@example.com", passwords.encode("MatKhau12"))
                .withRole(UserRole.SHOP_MEMBER, "shop.admin@local");
        users.insert(member);
        MockHttpSession shop = login("shop.admin@local", "Shop@local1");
        mvc.perform(delete("/api/v1/members/" + member.getId())
                        .session(shop)
                        .with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"xoa-shop@example.com\",\"password\":\"MatKhau12\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lastShopAdminCannotBeDemoted() throws Exception {
        MockHttpSession shop = login("shop.admin@local", "Shop@local1");
        User admin = users.findByEmail(User.SEED_SHOP_EMAIL).orElseThrow();
        mvc.perform(put("/api/v1/members/" + admin.getId() + "/role")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"SHOP_MEMBER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Không đổi được vai của tài khoản admin."));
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
