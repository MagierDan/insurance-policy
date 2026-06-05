package com.tinubu.insurance.policy.exposition.rest.api;

import com.tinubu.insurance.policy.domain.model.SearchResult;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> of(SearchResult<T> result, int page, int size) {
        int totalPages = (int) Math.ceil((double) result.totalCount() / size);
        return new PageResponse<>(result.items(), page, size, result.totalCount(), totalPages);
    }
}
