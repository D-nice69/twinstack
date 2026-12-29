package com.twinstack.pantrykeep.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Cổng 8080 chỉ còn API. Mở gốc thì chuyển sang UI React.
 */
@Controller
public class RootRedirectController {
    private final String uiOrigin;

    public RootRedirectController(@Value("${pantrykeep.cors.allowed-origin}") String uiOrigin) {
        this.uiOrigin = uiOrigin;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:" + uiOrigin;
    }
}
