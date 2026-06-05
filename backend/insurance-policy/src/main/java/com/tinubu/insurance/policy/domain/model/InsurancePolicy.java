package com.tinubu.insurance.policy.domain.model;

import java.time.Instant;
import java.time.LocalDate;

public record InsurancePolicy(
        String id,
        String name,
        PolicyStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Instant createdAt,
        Instant updatedAt
) {
}
