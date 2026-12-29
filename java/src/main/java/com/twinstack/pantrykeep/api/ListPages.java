package com.twinstack.pantrykeep.api;

import java.util.List;

public final class ListPages {
    public static final int DEFAULT_SIZE = 50;
    public static final int MAX_SIZE = 50;

    private ListPages() {
    }

    public static int sizeOf(int size) {
        if (size <= 0) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    public static int pageOf(int page) {
        return Math.max(page, 1);
    }

    public static <T> PageResponse<T> slice(List<T> all, int page, int size) {
        int safeSize = sizeOf(size);
        int safePage = pageOf(page);
        int total = all.size();
        int totalPages = total == 0 ? 0 : (int) Math.ceil(total / (double) safeSize);
        int from = Math.min((safePage - 1) * safeSize, total);
        int to = Math.min(from + safeSize, total);
        return new PageResponse<>(
                all.subList(from, to),
                new PageResponse.Pagination(safePage, safeSize, total, totalPages));
    }
}
