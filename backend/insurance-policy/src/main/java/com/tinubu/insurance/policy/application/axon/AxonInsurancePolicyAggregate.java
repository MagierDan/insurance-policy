package com.tinubu.insurance.policy.application.axon;

import com.tinubu.insurance.policy.domain.model.InsurancePolicyValidator;
import com.tinubu.insurance.policy.domain.command.CreateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.command.UpdateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.event.InsurancePolicyCreatedEvent;
import com.tinubu.insurance.policy.domain.event.InsurancePolicyUpdatedEvent;
import com.tinubu.insurance.policy.domain.model.PolicyStatus;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class AxonInsurancePolicyAggregate {

    @AggregateIdentifier
    private String id;
    private PolicyStatus status;

    protected AxonInsurancePolicyAggregate() {
    }

    @CommandHandler
    public AxonInsurancePolicyAggregate(CreateInsurancePolicyCommand cmd) {
        InsurancePolicyValidator.validate(cmd.name(), cmd.startDate(), cmd.endDate());
        PolicyStatus effectiveStatus = InsurancePolicyValidator.effectiveStatus(cmd.status(), PolicyStatus.ACTIVE);
        apply(new InsurancePolicyCreatedEvent(cmd.id(), cmd.name(), effectiveStatus, cmd.startDate(), cmd.endDate(), Instant.now()));
    }

    @CommandHandler
    public void handle(UpdateInsurancePolicyCommand cmd) {
        InsurancePolicyValidator.validate(cmd.name(), cmd.startDate(), cmd.endDate());
        PolicyStatus effectiveStatus = InsurancePolicyValidator.effectiveStatus(cmd.status(), this.status);
        apply(new InsurancePolicyUpdatedEvent(cmd.id(), cmd.name(), effectiveStatus, cmd.startDate(), cmd.endDate(), Instant.now()));
    }

    @EventSourcingHandler
    public void on(InsurancePolicyCreatedEvent event) {
        this.id = event.id();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(InsurancePolicyUpdatedEvent event) {
        this.status = event.status();
    }
}
