package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemCategory;
import com.twinstack.pantrykeep.domain.ItemLocation;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.ItemUnit;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin@local", roles = "HOUSEHOLD_OWNER")
class ApiFlowTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("api.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ItemStore store;

    @Autowired
    private Clock clock;

    @Test
    void rootRedirectsToReactUi() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost:5173"));
    }

    @Test
    void htmlScreensAreGone() throws Exception {
        mvc.perform(get("/dashboard")).andExpect(status().isNotFound());
        mvc.perform(get("/items")).andExpect(status().isNotFound());
    }

    @Test
    void dashboardReturnsCounts() throws Exception {
        mvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soonCount").isNumber())
                .andExpect(jsonPath("$.alerts").isArray());
    }

    @Test
    void dashboardListsExpiredItem() throws Exception {
        Item milk = addItem("Sữa", "2", LocalDate.now(clock).minusDays(1));

        mvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiredCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.alerts[?(@.name=='" + milk.getName() + "')].expiryStatus")
                        .value(org.hamcrest.Matchers.hasItem("EXPIRED")));
    }

    @Test
    void createItemThenList() throws Exception {
        String name = unique("Trứng");
        mvc.perform(post("/api/v1/items")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","category":"THUC_PHAM","location":"TU_LANH","unit":"CAI",
                                 "quantity":10,"reorderThreshold":6,"expiryDate":null,"note":null}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.unit").value("CAI"));

        mvc.perform(get("/api/v1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.name=='" + name + "')]").exists());
    }

    @Test
    void itemsFilterByLocation() throws Exception {
        Item fridge = addItem("Bơ", "1", null);
        Item pantry = new Item(
                unique("Gạo"),
                ItemCategory.THUC_PHAM,
                ItemLocation.KHO,
                ItemUnit.HOP,
                new BigDecimal("5"),
                BigDecimal.ONE,
                null,
                null);
        store.add(pantry);

        mvc.perform(get("/api/v1/items").param("location", "KHO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.name=='" + pantry.getName() + "')]").exists())
                .andExpect(jsonPath("$.data[?(@.name=='" + fridge.getName() + "')]").isEmpty());
    }

    @Test
    void createItemBlankNameIs400() throws Exception {
        mvc.perform(post("/api/v1/items")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"  ","category":"THUC_PHAM","location":"KHO","unit":"GOI",
                                 "quantity":1,"reorderThreshold":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION"))
                .andExpect(jsonPath("$.message").value("Tên món không được để trống."));
    }

    @Test
    void consumeOverStockIs400AndKeepsStock() throws Exception {
        Item yogurt = addItem("Sữa chua", "1");

        mvc.perform(post("/api/v1/items/{id}/stock", yogurt.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"CONSUME","amount":3}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("vượt tồn hiện tại")));

        assertEquals(0, store.requireItem(yogurt.getId()).getQuantity().compareTo(BigDecimal.ONE));
    }

    @Test
    void discardNeedsConfirmationThenShowsInReport() throws Exception {
        Item veg = addItem("Rau cải", "3", LocalDate.now(clock).minusDays(2));

        mvc.perform(post("/api/v1/items/{id}/stock", veg.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"DISCARD\",\"confirm\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Hãy tích ô xác nhận trước khi bỏ món hết hạn."));
        assertEquals(0, store.requireItem(veg.getId()).getQuantity().compareTo(new BigDecimal("3")));

        mvc.perform(post("/api/v1/items/{id}/stock", veg.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"DISCARD\",\"confirm\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(0));

        mvc.perform(get("/api/v1/reports/waste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[?(@.itemName=='" + veg.getName() + "')]").exists());
    }

    @Test
    void reportWithInvalidMonthFallsBackToCurrentMonth() throws Exception {
        mvc.perform(get("/api/v1/reports/waste").param("month", "13/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthInvalid").value(true));
    }

    @Test
    void expiryListsExpiredItem() throws Exception {
        Item cheese = addItem("Phô mai", "1", LocalDate.now(clock).minusDays(1));

        mvc.perform(get("/api/v1/expiry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired.data[?(@.name=='" + cheese.getName() + "')]").exists());
    }

    @Test
    void healthIsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("UP")));
    }

    @Test
    void shoppingTickAndReceive() throws Exception {
        Item eggs = addItem("Trứng gà", "1");
        store.consume(eggs.getId(), BigDecimal.ONE, null);
        ShoppingItem line = store.shoppingList().stream()
                .filter(row -> row.getItemId().equals(eggs.getId()))
                .findFirst()
                .orElseThrow();

        mvc.perform(post("/api/v1/shopping/{id}/purchased", line.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchased\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PURCHASED"));

        mvc.perform(post("/api/v1/shopping/{id}/receive", line.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receivedQty\":6}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(6));
    }

    @Test
    void receiveAfterDiscardNeedsNewExpiry() throws Exception {
        Item milk = addItem("Sữa hạn", "2", LocalDate.now(clock).minusDays(1));
        mvc.perform(post("/api/v1/items/{id}/stock", milk.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"DISCARD\",\"confirm\":true}"))
                .andExpect(status().isOk());
        ShoppingItem line = store.shoppingList().stream()
                .filter(row -> row.getItemId().equals(milk.getId()))
                .findFirst()
                .orElseThrow();
        mvc.perform(post("/api/v1/shopping/{id}/purchased", line.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchased\":true}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/shopping/{id}/receive", line.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receivedQty\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Hàng mới cần hạn dùng mới."));
        String nextExpiry = LocalDate.now(clock).plusDays(12).toString();
        mvc.perform(post("/api/v1/shopping/{id}/receive", line.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receivedQty\":2,\"expiryDate\":\"" + nextExpiry + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.expiryDate").value(nextExpiry))
                .andExpect(jsonPath("$.expiryStatus").value("FRESH"));
    }

    @Test
    void unknownItemIs404() throws Exception {
        mvc.perform(get("/api/v1/items/{id}", "khong-co"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void ownerCanUpdateAndDeleteItem() throws Exception {
        Item jam = addItem("Mứt", "2");
        mvc.perform(put("/api/v1/items/{id}", jam.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","category":"THUC_PHAM","location":"TU_LANH","unit":"HOP",
                                 "quantity":2,"reorderThreshold":1,"expiryDate":null,"note":"ngăn mát"}
                                """.formatted(jam.getName())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value("ngăn mát"));

        mvc.perform(delete("/api/v1/items/{id}", jam.getId()).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/items/{id}", jam.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsReactOrigin() throws Exception {
        mvc.perform(get("/api/v1/dashboard").header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    private Item addItem(String prefix, String qty) {
        return addItem(prefix, qty, LocalDate.now(clock).plusDays(10));
    }

    private Item addItem(String prefix, String qty, LocalDate expiry) {
        Item item = new Item(
                unique(prefix),
                ItemCategory.THUC_PHAM,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal(qty),
                BigDecimal.ONE,
                expiry,
                null);
        store.add(item);
        return item;
    }

    private static String unique(String prefix) {
        return prefix + " " + UUID.randomUUID().toString().substring(0, 8);
    }
}
