package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.WasteLine;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;

@Controller
public class ReportController {
    private final ItemStore store;
    private final Clock clock;

    public ReportController(ItemStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    @GetMapping("/reports")
    public String waste(@RequestParam(name = "month", required = false) String month, Model model) {
        YearMonth selected = FormInput.monthOrNull(month);
        if (selected == null) {
            if (month != null && !month.isBlank()) {
                model.addAttribute("warning", "Tháng không hợp lệ. Đang xem tháng hiện tại.");
            }
            selected = YearMonth.now(clock);
        }
        List<WasteLine> lines = store.wasteReport(selected);
        int total = lines.stream().mapToInt(WasteLine::getDiscardCount).sum();

        model.addAttribute("monthText", selected.format(FormInput.MONTH_UI));
        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        return "report";
    }
}
