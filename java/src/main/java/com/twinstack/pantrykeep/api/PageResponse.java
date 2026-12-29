package com.twinstack.pantrykeep.api;

import java.util.List;

public record PageResponse<T>(List<T> data, Pagination pagination) {
    public record Pagination(int page, int size, int total, int totalPages) {
    }
}
