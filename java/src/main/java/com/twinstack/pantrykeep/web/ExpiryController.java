package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.ItemStore;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class ExpiryController {
    private final ItemStore store;
    private final ViewFormat fmt;

    public ExpiryController(ItemStore store, ViewFormat fmt) {
        this.store = store;
        this.fmt = fmt;
    }

    @GetMapping("/expiry")
    public String expiry(Model model) {
        LocalDate today = fmt.today();
        model.addAttribute("soon", store.soon(today));
        model.addAttribute("expired", store.expired(today));
        return "expiry";
    }
}
