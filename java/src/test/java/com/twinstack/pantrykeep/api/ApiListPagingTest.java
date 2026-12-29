package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemCategory;
import com.twinstack.pantrykeep.domain.ItemLocation;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.ItemUnit;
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

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiListPagingTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("paging.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ItemStore store;

    @Autowired
    private UserStore users;

    @Autowired
    private PasswordEncoder passwords;

    @Test
    void itemsFilterNameLikeAndPaginate() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        addHousehold("Sữa tươi lọc", ItemLocation.TU_LANH, null);
        addHousehold("Sữa chua lọc", ItemLocation.TU_LANH, null);
        addHousehold("Gạo lọc", ItemLocation.KHO, null);
        for (int i = 0; i < 5; i++) {
            addHousehold("Món trang " + i, ItemLocation.KE_BEP, null);
        }

        mvc.perform(get("/api/v1/items").session(admin).param("name", "sữa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", hasItem("Sữa tươi lọc")))
                .andExpect(jsonPath("$.data[*].name", hasItem("Sữa chua lọc")))
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Gạo lọc"))));

        mvc.perform(get("/api/v1/items").session(admin).param("size", "5").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(5))
                .andExpect(jsonPath("$.pagination.page").value(1))
                .andExpect(jsonPath("$.pagination.size").value(5))
                .andExpect(jsonPath("$.pagination.totalPages").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));

        mvc.perform(get("/api/v1/items").session(admin).param("size", "5").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination.page").value(2))
                .andExpect(jsonPath("$.data.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    void expiryFilterNameLikeAndPaginate() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        addHousehold("Phô mai hạn", ItemLocation.TU_LANH, yesterday);
        addHousehold("Sữa hạn", ItemLocation.TU_LANH, yesterday);
        addHousehold("Trứng hạn", ItemLocation.KE_BEP, yesterday);

        mvc.perform(get("/api/v1/expiry").session(admin).param("name", "sữa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired.data[*].name", hasItem("Sữa hạn")))
                .andExpect(jsonPath("$.expired.data[*].name", not(hasItem("Phô mai hạn"))));

        mvc.perform(get("/api/v1/expiry").session(admin).param("size", "1").param("expiredPage", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired.data.length()").value(1))
                .andExpect(jsonPath("$.expired.pagination.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));
    }

    @Test
    void shoppingFilterNameLikeAndPaginate() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        Item milk = addHousehold("Sữa đi chợ", ItemLocation.TU_LANH, null, "1", "4");
        Item rice = addHousehold("Gạo đi chợ", ItemLocation.KHO, null, "1", "4");
        store.consume(milk.getId(), BigDecimal.ONE, null);
        store.consume(rice.getId(), BigDecimal.ONE, null);

        mvc.perform(get("/api/v1/shopping").session(admin).param("name", "sữa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.open.data[*].itemName", hasItem("Sữa đi chợ")))
                .andExpect(jsonPath("$.open.data[*].itemName", not(hasItem("Gạo đi chợ"))));

        mvc.perform(get("/api/v1/shopping").session(admin).param("size", "1").param("openPage", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.open.data.length()").value(1))
                .andExpect(jsonPath("$.open.pagination.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));
    }

    @Test
    void membersFilterNameLikeAndPaginate() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        users.insert(User.createdByOwner(
                "Lan lọc",
                "lan.loc@example.com",
                passwords.encode("MatKhau12"),
                UserRole.HOUSEHOLD_MEMBER,
                "admin@local",
                users.findByEmail(User.SEED_EMAIL).orElseThrow().getGroupId()));
        users.insert(User.createdByOwner(
                "Minh khác",
                "minh.khac@example.com",
                passwords.encode("MatKhau12"),
                UserRole.HOUSEHOLD_MEMBER,
                "admin@local",
                users.findByEmail(User.SEED_EMAIL).orElseThrow().getGroupId()));

        mvc.perform(get("/api/v1/members").session(admin).param("name", "lan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].displayName", hasItem("Lan lọc")))
                .andExpect(jsonPath("$.data[*].displayName", not(hasItem("Minh khác"))));

        mvc.perform(get("/api/v1/members").session(admin).param("size", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.pagination.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));
    }

    @Test
    void wasteReportFilterNameLikeAndPaginate() throws Exception {
        MockHttpSession admin = login("admin@local", "Admin@local1");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Item cheese = addHousehold("Phô mai bỏ", ItemLocation.TU_LANH, yesterday);
        Item milk = addHousehold("Sữa bỏ", ItemLocation.TU_LANH, yesterday);
        store.discardExpired(cheese.getId(), LocalDate.now(), null);
        store.discardExpired(milk.getId(), LocalDate.now(), null);

        mvc.perform(get("/api/v1/reports/waste").session(admin).param("name", "sữa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[*].itemName", hasItem("Sữa bỏ")))
                .andExpect(jsonPath("$.lines[*].itemName", not(hasItem("Phô mai bỏ"))));

        mvc.perform(get("/api/v1/reports/waste").session(admin).param("size", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(1))
                .andExpect(jsonPath("$.pagination.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));
    }

    @Test
    void groupsFilterNameLikeAndPaginate() throws Exception {
        MockHttpSession superAdmin = login("super@local", "Super@local1");
        mvc.perform(post("/api/v1/admin/groups")
                        .session(superAdmin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"HOUSEHOLD","groupName":"Hộ Lọc Alpha","ownerName":"An",
                                 "email":"an.loc@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/admin/groups")
                        .session(superAdmin)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"kind":"SHOP","groupName":"Shop Khác","ownerName":"Binh",
                                 "email":"binh.khac@example.com","password":"MatKhau12"}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/v1/admin/groups").session(superAdmin).param("name", "lọc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].name", hasItem("Hộ Lọc Alpha")))
                .andExpect(jsonPath("$.data[*].name", not(hasItem("Shop Khác"))));

        mvc.perform(get("/api/v1/admin/groups").session(superAdmin).param("size", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.pagination.total").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));
    }

    private Item addHousehold(String name, ItemLocation location, LocalDate expiry) {
        return addHousehold(name, location, expiry, "2", "1");
    }

    private Item addHousehold(String name, ItemLocation location, LocalDate expiry, String qty, String threshold) {
        Item item = new Item(
                unique(name),
                ItemCategory.THUC_PHAM,
                location,
                ItemUnit.HOP,
                new BigDecimal(qty),
                new BigDecimal(threshold),
                expiry,
                null);
        store.add(item);
        return item;
    }

    private static String unique(String prefix) {
        return prefix;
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
