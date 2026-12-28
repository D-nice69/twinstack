package com.twinstack.pantrykeep.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Lỗi SQLite từ PantryDatabase là IllegalStateException với câu tiếng Việt.
 * Hiện câu đó trên trang lỗi, chi tiết kỹ thuật chỉ ghi vào log.
 */
@ControllerAdvice
public class WebErrorAdvice {
    private static final Logger LOG = LoggerFactory.getLogger(WebErrorAdvice.class);

    @ExceptionHandler(IllegalStateException.class)
    public ModelAndView storageError(IllegalStateException ex) {
        LOG.error("Lỗi lưu trữ", ex);
        ModelAndView view = new ModelAndView("error", HttpStatus.INTERNAL_SERVER_ERROR);
        view.addObject("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        view.addObject("detail", ex.getMessage());
        return view;
    }
}
