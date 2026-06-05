package com.tinubu.insurance.policy.exposition.rest.api;

import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class InsurancePolicyResourceTest {

    private final InsurancePolicyResource resource = new InsurancePolicyResource(null, null, messageSource());

    @Test
    void toErrorResponse_returns_500_for_INTERNAL_ERROR() {
        ResponseEntity<ProblemDetail> response = resource.toErrorResponse(InsurancePolicyErrors.INTERNAL_ERROR, Locale.ENGLISH);
        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().getProperties().get("code")).isEqualTo("error.insurance-policy.internal-error");
    }

    private static StaticMessageSource messageSource() {
        StaticMessageSource source = new StaticMessageSource();
        for (InsurancePolicyErrors error : InsurancePolicyErrors.values()) {
            source.addMessage(error.code(), Locale.ENGLISH, error.code());
        }
        return source;
    }
}
