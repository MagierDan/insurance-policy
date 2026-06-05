package com.tinubu.insurance.policy.domain.error;

public class InsurancePolicyException extends RuntimeException {
    private final InsurancePolicyErrors error;

    public InsurancePolicyException(InsurancePolicyErrors error) {
        super(error.code());
        this.error = error;
    }

    public InsurancePolicyErrors error() { return error; }
}
