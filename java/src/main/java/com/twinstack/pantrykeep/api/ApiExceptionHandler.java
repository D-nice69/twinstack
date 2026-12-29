package com.twinstack.pantrykeep.api;

import com.twinstack.pantrykeep.i18n.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.twinstack.pantrykeep.api")
public class ApiExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badRequest(IllegalArgumentException ex) {
        String message = ex.getMessage() == null ? Messages.get("error.api.invalid") : ex.getMessage();
        if (Messages.matches("error.item.notFound", message)
                || Messages.matches("error.shopping.notFound", message)
                || Messages.matches("error.user.notFound", message)
                || Messages.matches("error.group.notFound", message)
                || Messages.matches("error.lookup.notFound", message)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiError.of("NOT_FOUND", message));
        }
        if (Messages.matches("error.auth.forbidden", message)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiError.of("FORBIDDEN", message));
        }
        if (Messages.matches("error.item.duplicate", message)
                || Messages.matches("error.user.email.duplicate", message)
                || Messages.matches("error.lookup.inUse", message)
                || Messages.matches("error.lookup.label.duplicate", message)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiError.of("CONFLICT", message));
        }
        return ResponseEntity.badRequest().body(ApiError.of("VALIDATION", message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(ApiError.of("VALIDATION", Messages.get("error.api.json")));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> storage(IllegalStateException ex) {
        LOG.error("Lỗi lưu trữ", ex);
        String message = ex.getMessage() == null ? Messages.get("error.storage.generic") : ex.getMessage();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiError.of("STORAGE", message));
    }
}
