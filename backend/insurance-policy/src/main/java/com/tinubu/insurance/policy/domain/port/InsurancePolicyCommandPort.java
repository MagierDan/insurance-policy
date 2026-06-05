package com.tinubu.insurance.policy.domain.port;

import com.tinubu.insurance.policy.domain.command.CreateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.command.UpdateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import io.vavr.control.Either;

public interface InsurancePolicyCommandPort {

    Either<InsurancePolicyErrors, String> create(CreateInsurancePolicyCommand command);

    Either<InsurancePolicyErrors, String> update(UpdateInsurancePolicyCommand command);
}
