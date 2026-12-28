package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class ShoppingController {
    private final ItemStore store;
    private final ViewFormat fmt;

    public ShoppingController(ItemStore store, ViewFormat fmt) {
        this.store = store;
        this.fmt = fmt;
    }

    @GetMapping("/shopping")
    public String list(Model model) {
        List<ShoppingItem> lines = store.shoppingList();
        Map<String, Item> itemsById = store.allNewestFirst().stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        model.addAttribute("itemsById", itemsById);
        model.addAttribute("open", linesWith(lines, ShoppingStatus.OPEN, itemsById));
        model.addAttribute("purchased", linesWith(lines, ShoppingStatus.PURCHASED, itemsById));
        return "shopping";
    }

    @PostMapping("/shopping/{id}/purchased")
    public String markPurchased(
            @PathVariable("id") String id,
            @RequestParam("purchased") boolean purchased,
            RedirectAttributes redirect) {
        try {
            store.markPurchased(id, purchased);
            redirect.addFlashAttribute("success", purchased ? "Đã tick Đã mua." : "Đã bỏ tick, dòng quay lại Cần mua.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/shopping";
    }

    @PostMapping("/shopping/{id}/receive")
    public String receive(
            @PathVariable("id") String id,
            @RequestParam(name = "receivedQty", defaultValue = "") String receivedQty,
            RedirectAttributes redirect) {
        try {
            Item updated = store.receivePurchased(id, FormInput.decimal(receivedQty, "Số lượng thực nhận"));
            redirect.addFlashAttribute(
                    "success",
                    "Đã nhập kho " + updated.getName() + ". Tồn mới: " + fmt.qty(updated.getQuantity(), updated.getUnit()) + ".");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/shopping";
    }

    private static List<ShoppingItem> linesWith(
            List<ShoppingItem> lines, ShoppingStatus status, Map<String, Item> itemsById) {
        return lines.stream()
                .filter(line -> line.getStatus() == status)
                .filter(line -> itemsById.containsKey(line.getItemId()))
                .toList();
    }
}
