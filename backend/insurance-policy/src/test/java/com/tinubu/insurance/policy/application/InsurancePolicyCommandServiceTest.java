package com.tinubu.insurance.policy.application;

import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import io.vavr.control.Either;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InsurancePolicyCommandServiceTest {

    private final InsurancePolicyCommandService service = new InsurancePolicyCommandService(null);

    @Test
    void mapException_returns_NOT_FOUND_for_axon_server_aggregate_not_found() {
        var exception = new RuntimeException("An exception was thrown by the remote message handling component: The aggregate was not found in the event store");
        Either<InsurancePolicyErrors, String> result = service.mapException(exception);
        assertThat(result.getLeft()).isEqualTo(InsurancePolicyErrors.NOT_FOUND);
    }

    @Test
    void mapException_returns_error_matching_code_in_message() {
        var exception = new RuntimeException("error.insurance-policy.empty-name");
        Either<InsurancePolicyErrors, String> result = service.mapException(exception);
        assertThat(result.getLeft()).isEqualTo(InsurancePolicyErrors.EMPTY_NAME);
    }

    @Test
    void mapException_returns_INTERNAL_ERROR_for_unknown_exception() {
        var exception = new RuntimeException("something completely unexpected");
        Either<InsurancePolicyErrors, String> result = service.mapException(exception);
        assertThat(result.getLeft()).isEqualTo(InsurancePolicyErrors.INTERNAL_ERROR);
    }

    @Test
    void mapException_handles_null_message() {
        var exception = new RuntimeException((String) null);
        Either<InsurancePolicyErrors, String> result = service.mapException(exception);
        assertThat(result.getLeft()).isEqualTo(InsurancePolicyErrors.INTERNAL_ERROR);
    }

    @Test
    void mapException_unwraps_cause_chain() {
        var root = new RuntimeException("error.insurance-policy.invalid-date-range");
        var wrapped = new RuntimeException("Axon wrapper", new RuntimeException("Middle", root));
        Either<InsurancePolicyErrors, String> result = service.mapException(wrapped);
        assertThat(result.getLeft()).isEqualTo(InsurancePolicyErrors.INVALID_DATE_RANGE);
    }
}
