package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.MovementType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StockController {
    private final ItemStore store;
    private final ViewFormat fmt;

    public StockController(ItemStore store, ViewFormat fmt) {
        this.store = store;
        this.fmt = fmt;
    }

    @GetMapping("/items/{id}/stock")
    public String show(
            @PathVariable("id") String id,
            @RequestParam(name = "type", required = false) String type,
            Model model) {
        Item item = findItem(id);
        StockForm form = new StockForm();
        MovementType preset = FormInput.choiceOrNull(MovementType.class, type);
        if (preset != null) {
            form.setType(preset.name());
        }
        model.addAttribute("form", form);
        return showPage(item, model);
    }

    @PostMapping("/items/{id}/stock")
    public String save(
            @PathVariable("id") String id,
            @ModelAttribute("form") StockForm form,
            Model model,
            RedirectAttributes redirect) {
        Item item = findItem(id);
        try {
            Item updated = apply(id, form);
            redirect.addFlashAttribute(
                    "success",
                    "Đã lưu " + updated.getName() + ". Tồn mới: " + fmt.qty(updated.getQuantity(), updated.getUnit()) + ".");
            return "redirect:/items";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return showPage(item, model);
        }
    }

    private Item apply(String id, StockForm form) {
        MovementType type = FormInput.choice(MovementType.class, form.getType(), "Loại điều chỉnh");
        String reason = FormInput.trimToNull(form.getReason());
        return switch (type) {
            case CONSUME -> store.consume(id, FormInput.decimal(form.getAmount(), "Số lượng"), reason);
            case IN -> store.receive(id, FormInput.decimal(form.getAmount(), "Số lượng"), reason);
            case ADJUST -> store.adjustTo(id, FormInput.decimal(form.getAmount(), "Tồn thực tế"), reason);
            case DISCARD -> {
                if (!form.isConfirm()) {
                    throw new IllegalArgumentException("Hãy tích ô xác nhận trước khi bỏ món hết hạn.");
                }
                yield store.discardExpired(id, fmt.today(), reason);
            }
        };
    }

    private String showPage(Item item, Model model) {
        model.addAttribute("item", item);
        model.addAttribute("types", MovementType.values());
        return "stock";
    }

    private Item findItem(String id) {
        try {
            return store.requireItem(id);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}
