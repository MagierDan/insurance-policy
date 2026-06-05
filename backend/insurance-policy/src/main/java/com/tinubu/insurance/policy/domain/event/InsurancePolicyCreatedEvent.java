package com.tinubu.insurance.policy.domain.event;

import com.tinubu.insurance.policy.domain.model.PolicyStatus;

import java.time.Instant;
import java.time.LocalDate;

public record InsurancePolicyCreatedEvent(
        String id,
        String name,
        PolicyStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Instant createdAt
) {
}
