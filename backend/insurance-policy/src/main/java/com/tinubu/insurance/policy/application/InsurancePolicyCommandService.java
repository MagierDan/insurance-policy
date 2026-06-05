package com.tinubu.insurance.policy.application;

import com.tinubu.insurance.policy.domain.command.CreateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.command.PolicyCommand;
import com.tinubu.insurance.policy.domain.command.UpdateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.error.InsurancePolicyException;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyCommandPort;
import io.vavr.control.Either;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class InsurancePolicyCommandService implements InsurancePolicyCommandPort {

    private static final Logger log = LoggerFactory.getLogger(InsurancePolicyCommandService.class);
    private final CommandGateway commandGateway;

    public InsurancePolicyCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @Override
    public Either<InsurancePolicyErrors, String> create(CreateInsurancePolicyCommand command) {
        return send(command);
    }

    @Override
    public Either<InsurancePolicyErrors, String> update(UpdateInsurancePolicyCommand command) {
        return send(command);
    }

    private Either<InsurancePolicyErrors, String> send(PolicyCommand command) {
        try {
            commandGateway.sendAndWait(command);
            return Either.right(command.id());
        } catch (Exception e) {
            return mapException(e);
        }
    }

    Either<InsurancePolicyErrors, String> mapException(Exception e) {
        Throwable root = e;
        while (root.getCause() != null) root = root.getCause();

        // Direct type match (in-memory Axon, no gRPC)
        if (root instanceof AggregateNotFoundException) {
            return Either.left(InsurancePolicyErrors.NOT_FOUND);
        }
        if (root instanceof InsurancePolicyException ipe) {
            return Either.left(ipe.error());
        }

        // Axon Server gRPC fallback: original types are lost during serialization.
        String message = root.getMessage() != null ? root.getMessage() : "";
        if (message.contains("not found in the event store")) {
            return Either.left(InsurancePolicyErrors.NOT_FOUND);
        }
        return Arrays.stream(InsurancePolicyErrors.values())
                .filter(error -> message.contains(error.code()))
                .findFirst()
                .map(Either::<InsurancePolicyErrors, String>left)
                .orElseGet(() -> {
                    log.error("Unexpected command error", e);
                    return Either.left(InsurancePolicyErrors.INTERNAL_ERROR);
                });
    }
}
