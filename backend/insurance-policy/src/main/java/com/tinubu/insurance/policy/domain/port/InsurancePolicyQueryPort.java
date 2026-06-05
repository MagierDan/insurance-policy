package com.tinubu.insurance.policy.domain.port;

import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.model.InsurancePolicy;
import com.tinubu.insurance.policy.domain.model.PolicyFilter;
import com.tinubu.insurance.policy.domain.model.SearchResult;
import io.vavr.control.Either;

public interface InsurancePolicyQueryPort {

    Either<InsurancePolicyErrors, InsurancePolicy> findById(String id);

    SearchResult<InsurancePolicy> search(PolicyFilter filter, int offset, int limit);
}
