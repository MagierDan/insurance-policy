package com.tinubu.insurance.policy.domain.model;

public record PolicyFilter(
        String name,
        PolicyStatus status
) {
}
