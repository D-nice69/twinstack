package com.twinstack.pantrykeep.web;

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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Chạy cả app Spring (controller + Thymeleaf + ItemStore thật) trên một file SQLite tạm.
 * Các test dùng chung DB nên mỗi test tự tạo món tên riêng.
 */
@SpringBootTest
@AutoConfigureMockMvc
class WebFlowTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void databaseInTempDir(DynamicPropertyRegistry registry) {
        registry.add("pantrykeep.db-path", () -> tempDir.resolve("web.db").toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ItemStore store;

    @Autowired
    private ViewFormat fmt;

    @Test
    void rootRedirectsToDashboard() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void dashboardListsExpiredItem() throws Exception {
        Item milk = addItem("Sữa", ItemLocation.TU_LANH, "2", "1", fmt.today().minusDays(1));

        mvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Xin chào, Chủ hộ")))
                .andExpect(content().string(containsString(milk.getName())))
                .andExpect(content().string(containsString("Đã hết hạn")));
    }

    @Test
    void createItemRedirectsAndShowsInList() throws Exception {
        String name = unique("Trứng");

        mvc.perform(post("/items")
                        .param("name", name)
                        .param("category", "THUC_PHAM")
                        .param("location", "TU_LANH")
                        .param("unit", "CAI")
                        .param("quantity", "10")
                        .param("threshold", "6")
                        .param("expiry", "")
                        .param("note", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"))
                .andExpect(flash().attribute("success", "Đã thêm " + name + "."));

        mvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(name)))
                .andExpect(content().string(containsString("10 cái")));
    }

    @Test
    void createItemWithBlankNameShowsErrorAndKeepsInput() throws Exception {
        mvc.perform(post("/items")
                        .param("name", "   ")
                        .param("category", "THUC_PHAM")
                        .param("location", "KHO")
                        .param("unit", "GOI")
                        .param("quantity", "7")
                        .param("threshold", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("item-form"))
                .andExpect(content().string(containsString("Tên món không được để trống.")))
                .andExpect(content().string(containsString("value=\"7\"")));
    }

    @Test
    void createItemWithBadDateShowsError() throws Exception {
        mvc.perform(post("/items")
                        .param("name", unique("Bánh"))
                        .param("category", "THUC_PHAM")
                        .param("location", "KE_BEP")
                        .param("unit", "GOI")
                        .param("quantity", "1")
                        .param("threshold", "0")
                        .param("expiry", "31/02/2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hạn dùng phải là ngày hợp lệ (DD/MM/YYYY).")));
    }

    @Test
    void itemsFilterByLocation() throws Exception {
        Item fridge = addItem("Bơ", ItemLocation.TU_LANH, "1", "0", null);
        Item pantry = addItem("Gạo", ItemLocation.KHO, "5", "1", null);

        mvc.perform(get("/items").param("location", "KHO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(pantry.getName())))
                .andExpect(content().string(not(containsString(fridge.getName()))));
    }

    @Test
    void consumeOverStockShowsErrorAndKeepsStock() throws Exception {
        Item yogurt = addItem("Sữa chua", ItemLocation.TU_LANH, "1", "0", null);

        mvc.perform(post("/items/{id}/stock", yogurt.getId())
                        .param("type", "CONSUME")
                        .param("amount", "3"))
                .andExpect(status().isOk())
                .andExpect(view().name("stock"))
                .andExpect(content().string(containsString("Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).")));

        assertEquals(0, store.requireItem(yogurt.getId()).getQuantity().compareTo(BigDecimal.ONE));
    }

    @Test
    void consumeToThresholdThenBuyAndReceive() throws Exception {
        Item eggs = addItem("Trứng gà", ItemLocation.TU_LANH, "2", "1", null);

        mvc.perform(post("/items/{id}/stock", eggs.getId())
                        .param("type", "CONSUME")
                        .param("amount", "1")
                        .param("reason", "Bữa sáng"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"))
                .andExpect(flash().attribute("success", containsString("Tồn mới: 1 hộp")));

        mvc.perform(get("/shopping"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(eggs.getName())));

        ShoppingItem line = lineFor(eggs);
        mvc.perform(post("/shopping/{id}/purchased", line.getId()).param("purchased", "true"))
                .andExpect(redirectedUrl("/shopping"))
                .andExpect(flash().attribute("success", "Đã tick Đã mua."));

        mvc.perform(post("/shopping/{id}/receive", line.getId()).param("receivedQty", "6"))
                .andExpect(redirectedUrl("/shopping"))
                .andExpect(flash().attribute("success", containsString("Tồn mới: 7 hộp")));

        assertEquals(0, store.requireItem(eggs.getId()).getQuantity().compareTo(new BigDecimal("7")));
    }

    @Test
    void receiveWithoutQuantityShowsFlashError() throws Exception {
        Item salt = addItem("Muối", ItemLocation.KE_BEP, "0", "1", null);
        ShoppingItem line = lineFor(salt);
        store.markPurchased(line.getId(), true);

        mvc.perform(post("/shopping/{id}/receive", line.getId()).param("receivedQty", ""))
                .andExpect(redirectedUrl("/shopping"))
                .andExpect(flash().attribute("error", "Số lượng thực nhận không được để trống."));
    }

    @Test
    void discardNeedsConfirmationThenShowsInReport() throws Exception {
        Item veg = addItem("Rau cải", ItemLocation.TU_LANH, "3", "0", fmt.today().minusDays(2));

        mvc.perform(post("/items/{id}/stock", veg.getId()).param("type", "DISCARD"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hãy tích ô xác nhận trước khi bỏ món hết hạn.")));
        assertEquals(0, store.requireItem(veg.getId()).getQuantity().compareTo(new BigDecimal("3")));

        mvc.perform(post("/items/{id}/stock", veg.getId())
                        .param("type", "DISCARD")
                        .param("confirm", "true"))
                .andExpect(redirectedUrl("/items"));
        assertEquals(0, store.requireItem(veg.getId()).getQuantity().signum());

        mvc.perform(get("/reports"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(veg.getName())))
                .andExpect(content().string(containsString("3 hộp")));
    }

    @Test
    void reportWithInvalidMonthFallsBackToCurrentMonth() throws Exception {
        mvc.perform(get("/reports").param("month", "13/2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tháng không hợp lệ. Đang xem tháng hiện tại.")))
                .andExpect(content().string(containsString(
                        "Hao hụt tháng " + fmt.today().format(FormInput.MONTH_UI))));
    }

    @Test
    void expiryPageLinksDiscardForExpiredItem() throws Exception {
        Item cheese = addItem("Phô mai", ItemLocation.TU_LANH, "1", "0", fmt.today().minusDays(1));

        mvc.perform(get("/expiry"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(cheese.getName())))
                .andExpect(content().string(containsString(
                        "/items/" + cheese.getId() + "/stock?type=DISCARD")));
    }

    @Test
    void unknownItemStockPageIs404() throws Exception {
        mvc.perform(get("/items/{id}/stock", "khong-co"))
                .andExpect(status().isNotFound());
    }

    @Test
    void healthIsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("UP")));
    }

    private Item addItem(String prefix, ItemLocation location, String qty, String threshold, LocalDate expiry) {
        Item item = new Item(
                unique(prefix),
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

    private ShoppingItem lineFor(Item item) {
        return store.shoppingList().stream()
                .filter(line -> line.getItemId().equals(item.getId()))
                .findFirst()
                .orElseThrow();
    }

    private static String unique(String prefix) {
        return prefix + " " + UUID.randomUUID().toString().substring(0, 8);
    }
}
