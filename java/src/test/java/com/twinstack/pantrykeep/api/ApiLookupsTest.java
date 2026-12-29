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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiLookupsTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("lookups.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void ownerSeesDefaultLookupsAndMemberCannotWrite() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        mvc.perform(get("/api/v1/lookups").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locations[*].code", hasItem("TU_LANH")))
                .andExpect(jsonPath("$.locations[*].label", hasItem("Tủ lạnh")))
                .andExpect(jsonPath("$.categories[*].code", hasItem("THUC_PHAM")))
                .andExpect(jsonPath("$.units[*].code", hasItem("HOP")));

        mvc.perform(post("/api/v1/members")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Lan","email":"lan-lookup@example.com",
                                 "password":"MatKhau12","role":"HOUSEHOLD_MEMBER"}
                                """))
                .andExpect(status().isCreated());

        MockHttpSession member = login("lan-lookup@example.com", "MatKhau12");
        mvc.perform(get("/api/v1/lookups").session(member))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locations[*].code", hasItem("TU_LANH")));
        mvc.perform(post("/api/v1/lookups")
                        .session(member)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"LOCATION\",\"label\":\"Ban công\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerAddsRenamesAndUsesCustomLocation() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        MvcResult created = mvc.perform(post("/api/v1/lookups")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"LOCATION\",\"label\":\"Ban công\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kind").value("LOCATION"))
                .andExpect(jsonPath("$.label").value("Ban công"))
                .andReturn();
        String body = created.getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String code = body.replaceAll(".*\"code\"\\s*:\\s*\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/v1/items")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Chậu hoa lookup","category":"KHAC","location":"%s","unit":"CAI",
                                 "quantity":1,"reorderThreshold":1}
                                """.formatted(code)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.location").value(code));

        mvc.perform(put("/api/v1/lookups/" + id)
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"label\":\"Sân thượng\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label").value("Sân thượng"));

        mvc.perform(get("/api/v1/lookups").session(admin))
                .andExpect(jsonPath("$.locations[*].label", hasItem("Sân thượng")))
                .andExpect(jsonPath("$.locations[*].label", not(hasItem("Ban công"))));

        mvc.perform(delete("/api/v1/lookups/" + id).session(admin).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Không xóa được giá trị đang được món dùng."));
    }

    @Test
    void unusedLookupCanBeDeletedAndShopCatalogIsIsolated() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        MvcResult created = mvc.perform(post("/api/v1/lookups")
                        .session(admin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"CATEGORY\",\"label\":\"Đồ khô lookup\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String id = created.getResponse().getContentAsString()
                .replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        mvc.perform(delete("/api/v1/lookups/" + id).session(admin).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/lookups").session(admin))
                .andExpect(jsonPath("$.categories[*].label", not(hasItem("Đồ khô lookup"))));

        MockHttpSession shop = login("shop.admin@local", "Shop@local1");
        mvc.perform(post("/api/v1/lookups")
                        .session(shop)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"LOCATION\",\"label\":\"Kệ shop lookup\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/lookups").session(admin))
                .andExpect(jsonPath("$.locations[*].label", not(hasItem("Kệ shop lookup"))));
        mvc.perform(get("/api/v1/lookups").session(shop))
                .andExpect(jsonPath("$.locations[*].label", hasItem("Kệ shop lookup")));
    }

    @Test
    void superAdminCannotReadLookups() throws Exception {
        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(get("/api/v1/lookups").session(superAdmin))
                .andExpect(status().isForbidden());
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
