package com.tinubu.insurance.policy.domain.model;

import java.util.List;

public record SearchResult<T>(
        List<T> items,
        long totalCount
) {
}
