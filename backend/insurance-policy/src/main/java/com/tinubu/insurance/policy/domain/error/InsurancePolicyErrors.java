package com.tinubu.insurance.policy.domain.error;

public enum InsurancePolicyErrors {

    NOT_FOUND("error.insurance-policy.not-found"),
    INVALID_DATE_RANGE("error.insurance-policy.invalid-date-range"),
    EMPTY_NAME("error.insurance-policy.empty-name"),
    MISSING_START_DATE("error.insurance-policy.missing-start-date"),
    MISSING_END_DATE("error.insurance-policy.missing-end-date"),
    INTERNAL_ERROR("error.insurance-policy.internal-error");

    private final String code;

    InsurancePolicyErrors(final String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
