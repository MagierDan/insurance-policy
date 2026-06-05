package com.tinubu.insurance.policy.domain.model;

import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.error.InsurancePolicyException;
import com.tinubu.insurance.policy.domain.model.PolicyStatus;

import java.time.LocalDate;

public final class InsurancePolicyValidator {

    private InsurancePolicyValidator() {
    }

    public static void validate(String name, LocalDate startDate, LocalDate endDate) {
        if (name == null || name.isBlank()) {
            throw new InsurancePolicyException(InsurancePolicyErrors.EMPTY_NAME);
        }
        if (startDate == null) {
            throw new InsurancePolicyException(InsurancePolicyErrors.MISSING_START_DATE);
        }
        if (endDate == null) {
            throw new InsurancePolicyException(InsurancePolicyErrors.MISSING_END_DATE);
        }
        if (endDate.isBefore(startDate)) {
            throw new InsurancePolicyException(InsurancePolicyErrors.INVALID_DATE_RANGE);
        }
    }

    public static PolicyStatus effectiveStatus(PolicyStatus requested, PolicyStatus current) {
        return requested != null ? requested : current;
    }
}
