package com.tinubu.insurance.policy.domain.event;

import com.tinubu.insurance.policy.domain.model.PolicyStatus;

import java.time.Instant;
import java.time.LocalDate;

public record InsurancePolicyUpdatedEvent(
        String id,
        String name,
        PolicyStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Instant updatedAt
) {
}
