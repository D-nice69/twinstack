package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {
    private final ItemStore store;
    private final ViewFormat fmt;

    public DashboardController(ItemStore store, ViewFormat fmt) {
        this.store = store;
        this.fmt = fmt;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate today = fmt.today();
        List<Item> soon = store.soon(today);
        List<Item> expired = store.expired(today);
        long toBuy = store.shoppingList().stream()
                .filter(line -> line.getStatus() == ShoppingStatus.OPEN)
                .count();

        List<Item> alerts = new ArrayList<>(expired);
        alerts.addAll(soon);

        model.addAttribute("soonCount", soon.size());
        model.addAttribute("expiredCount", expired.size());
        model.addAttribute("toBuyCount", toBuy);
        model.addAttribute("alerts", alerts);
        return "dashboard";
    }
}
