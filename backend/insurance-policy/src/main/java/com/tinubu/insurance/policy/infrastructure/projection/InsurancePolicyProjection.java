package com.tinubu.insurance.policy.infrastructure.projection;

import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.event.InsurancePolicyCreatedEvent;
import com.tinubu.insurance.policy.domain.event.InsurancePolicyUpdatedEvent;
import com.tinubu.insurance.policy.domain.model.InsurancePolicy;
import com.tinubu.insurance.policy.domain.model.PolicyFilter;
import com.tinubu.insurance.policy.domain.model.PolicyStatus;
import com.tinubu.insurance.policy.domain.model.SearchResult;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyQueryPort;
import io.vavr.control.Either;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Component
public class InsurancePolicyProjection implements InsurancePolicyQueryPort {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<InsurancePolicy> ROW_MAPPER = (rs, rowNum) -> new InsurancePolicy(
            rs.getString("id"),
            rs.getString("name"),
            PolicyStatus.valueOf(rs.getString("status")),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            rs.getTimestamp("created_at").toInstant(),
            rs.getTimestamp("updated_at").toInstant()
    );

    public InsurancePolicyProjection(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventHandler
    public void on(InsurancePolicyCreatedEvent event) {
        jdbcTemplate.update(
                "INSERT INTO insurance_policy_view (id, name, status, start_date, end_date, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                event.id(), event.name(), event.status().name(),
                event.startDate(), event.endDate(),
                Timestamp.from(event.createdAt()), Timestamp.from(event.createdAt())
        );
    }

    @EventHandler
    public void on(InsurancePolicyUpdatedEvent event) {
        jdbcTemplate.update(
                "UPDATE insurance_policy_view SET name = ?, status = ?, start_date = ?, end_date = ?, updated_at = ? WHERE id = ?",
                event.name(), event.status().name(),
                event.startDate(), event.endDate(),
                Timestamp.from(event.updatedAt()), event.id()
        );
    }

    @Override
    public Either<InsurancePolicyErrors, InsurancePolicy> findById(String id) {
        List<InsurancePolicy> results = jdbcTemplate.query(
                "SELECT id, name, status, start_date, end_date, created_at, updated_at FROM insurance_policy_view WHERE id = ?",
                ROW_MAPPER, id
        );
        if (results.isEmpty()) {
            return Either.left(InsurancePolicyErrors.NOT_FOUND);
        }
        return Either.right(results.getFirst());
    }

    @Override
    public SearchResult<InsurancePolicy> search(PolicyFilter filter, int offset, int limit) {
        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();

        if (filter.name() != null) {
            where.append(" AND LOWER(name) LIKE ?");
            params.add("%" + filter.name().toLowerCase() + "%");
        }
        if (filter.status() != null) {
            where.append(" AND status = ?");
            params.add(filter.status().name());
        }

        String countSql = "SELECT COUNT(*) FROM insurance_policy_view WHERE 1=1" + where;
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

        String querySql = "SELECT id, name, status, start_date, end_date, created_at, updated_at FROM insurance_policy_view WHERE 1=1"
                + where + " ORDER BY created_at DESC LIMIT ? OFFSET ?";
        params.add(limit);
        params.add(offset);

        List<InsurancePolicy> content = jdbcTemplate.query(querySql, ROW_MAPPER, params.toArray());

        return new SearchResult<>(content, total);
    }
}
