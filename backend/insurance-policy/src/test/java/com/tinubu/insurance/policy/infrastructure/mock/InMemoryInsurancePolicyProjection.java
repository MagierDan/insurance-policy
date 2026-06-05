package com.tinubu.insurance.policy.infrastructure.mock;

import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.event.InsurancePolicyCreatedEvent;
import com.tinubu.insurance.policy.domain.event.InsurancePolicyUpdatedEvent;
import com.tinubu.insurance.policy.domain.model.InsurancePolicy;
import com.tinubu.insurance.policy.domain.model.PolicyFilter;
import com.tinubu.insurance.policy.domain.model.SearchResult;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyQueryPort;
import io.vavr.control.Either;
import org.axonframework.eventhandling.EventHandler;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryInsurancePolicyProjection implements InsurancePolicyQueryPort {

    private final Map<String, InsurancePolicy> store = new ConcurrentHashMap<>();

    @EventHandler
    public void on(InsurancePolicyCreatedEvent event) {
        store.put(event.id(), new InsurancePolicy(
                event.id(), event.name(),
                event.status(),
                event.startDate(), event.endDate(),
                event.createdAt(), event.createdAt()
        ));
    }

    @EventHandler
    public void on(InsurancePolicyUpdatedEvent event) {
        InsurancePolicy existing = store.get(event.id());
        store.put(event.id(), new InsurancePolicy(
                event.id(), event.name(),
                event.status(),
                event.startDate(), event.endDate(),
                existing.createdAt(), event.updatedAt()
        ));
    }

    @Override
    public Either<InsurancePolicyErrors, InsurancePolicy> findById(String id) {
        InsurancePolicy policy = store.get(id);
        if (policy == null) {
            return Either.left(InsurancePolicyErrors.NOT_FOUND);
        }
        return Either.right(policy);
    }

    @Override
    public SearchResult<InsurancePolicy> search(PolicyFilter filter, int offset, int limit) {
        String nameFilter = filter.name();
        List<InsurancePolicy> filtered = store.values().stream()
                .filter(p -> nameFilter == null || p.name().toLowerCase().contains(nameFilter.toLowerCase()))
                .filter(p -> filter.status() == null || p.status() == filter.status())
                .toList();

        int total = filtered.size();
        int from = Math.min(offset, total);
        int to = Math.min(from + limit, total);

        return new SearchResult<>(filtered.subList(from, to), total);
    }
}
