package com.tinubu.insurance.policy.domain.command;

import com.tinubu.insurance.policy.domain.model.PolicyStatus;

import java.time.LocalDate;

public record CreateInsurancePolicyCommand(
        String id,
        String name,
        PolicyStatus status,
        LocalDate startDate,
        LocalDate endDate
) implements PolicyCommand {
}
