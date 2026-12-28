package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.ExpiryCalculator;
import com.twinstack.pantrykeep.domain.ExpiryStatus;
import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemCategory;
import com.twinstack.pantrykeep.domain.ItemLocation;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.ItemUnit;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ItemController {
    private final ItemStore store;
    private final ViewFormat fmt;

    public ItemController(ItemStore store, ViewFormat fmt) {
        this.store = store;
        this.fmt = fmt;
    }

    @GetMapping("/items")
    public String list(
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "expiry", required = false) String expiry,
            Model model) {
        ItemLocation wantedLocation = FormInput.choiceOrNull(ItemLocation.class, location);
        ExpiryStatus wantedStatus = FormInput.choiceOrNull(ExpiryStatus.class, expiry);
        LocalDate today = fmt.today();

        List<Item> items = store.allNewestFirst().stream()
                .filter(item -> wantedLocation == null || item.getLocation() == wantedLocation)
                .filter(item -> wantedStatus == null || ExpiryCalculator.status(item, today) == wantedStatus)
                .toList();

        model.addAttribute("items", items);
        model.addAttribute("filtered", wantedLocation != null || wantedStatus != null);
        model.addAttribute("locations", ItemLocation.values());
        model.addAttribute("statuses", ExpiryStatus.values());
        model.addAttribute("selectedLocation", wantedLocation);
        model.addAttribute("selectedStatus", wantedStatus);
        return "items";
    }

    @GetMapping("/items/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ItemForm());
        return showForm(model);
    }

    @PostMapping("/items")
    public String create(@ModelAttribute("form") ItemForm form, Model model, RedirectAttributes redirect) {
        try {
            Item item = form.toItem();
            store.add(item);
            redirect.addFlashAttribute("success", "Đã thêm " + item.getName() + ".");
            return "redirect:/items";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return showForm(model);
        }
    }

    private String showForm(Model model) {
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("locations", ItemLocation.values());
        model.addAttribute("units", ItemUnit.values());
        return "item-form";
    }
}
