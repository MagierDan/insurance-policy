package com.tinubu.insurance.policy.exposition.rest.api;

import com.tinubu.insurance.policy.domain.command.CreateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.command.UpdateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.model.InsurancePolicy;
import com.tinubu.insurance.policy.domain.model.PolicyFilter;
import com.tinubu.insurance.policy.domain.model.PolicyStatus;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyCommandPort;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyQueryPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/insurance-policies", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "InsurancePolicy")
public class InsurancePolicyResource {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String INVALID_STATUS_CODE = "error.insurance-policy.invalid-status";

    private final InsurancePolicyCommandPort commandPort;
    private final InsurancePolicyQueryPort queryPort;
    private final MessageSource messageSource;

    public InsurancePolicyResource(InsurancePolicyCommandPort commandPort,
                                   InsurancePolicyQueryPort queryPort,
                                   MessageSource messageSource) {
        this.commandPort = commandPort;
        this.queryPort = queryPort;
        this.messageSource = messageSource;
    }

    @Operation(summary = "Create an insurance policy")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> create(@RequestBody PolicyRequest request, Locale locale) {
        PolicyStatus status = parseStatus(request.status());
        if (status == null && request.status() != null) {
            return invalidStatusResponse(locale);
        }
        String id = UUID.randomUUID().toString();
        var command = new CreateInsurancePolicyCommand(id, request.name(), status, request.startDate(), request.endDate());
        return commandPort.create(command)
                .flatMap(createdId -> queryPort.findById(createdId))
                .fold(
                        error -> toErrorResponse(error, locale),
                        policy -> ResponseEntity.created(URI.create("/api/insurance-policies/" + policy.id()))
                                .body(policy)
                );
    }

    @Operation(summary = "Get an insurance policy by ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable final String id, Locale locale) {
        return queryPort.findById(id).fold(
                error -> toErrorResponse(error, locale),
                policy -> ResponseEntity.ok(policy)
        );
    }

    @Operation(summary = "Update an existing insurance policy")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable final String id, @RequestBody PolicyRequest request, Locale locale) {
        PolicyStatus status = parseStatus(request.status());
        if (status == null && request.status() != null) {
            return invalidStatusResponse(locale);
        }
        var command = new UpdateInsurancePolicyCommand(id, request.name(), status, request.startDate(), request.endDate());
        return commandPort.update(command)
                .flatMap(updatedId -> queryPort.findById(updatedId))
                .fold(
                        error -> toErrorResponse(error, locale),
                        policy -> ResponseEntity.ok(policy)
                );
    }

    @Operation(summary = "Search insurance policies with pagination")
    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            Locale locale) {
        PolicyStatus policyStatus = parseStatus(status);
        if (policyStatus == null && status != null) {
            return invalidStatusResponse(locale);
        }
        int effectivePage = Math.max(0, page);
        int effectiveSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        var filter = new PolicyFilter(name, policyStatus);
        var result = queryPort.search(filter, effectivePage * effectiveSize, effectiveSize);
        return ResponseEntity.ok(PageResponse.of(result, effectivePage, effectiveSize));
    }

    private PolicyStatus parseStatus(String status) {
        if (status == null) return null;
        try {
            return PolicyStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    ResponseEntity<ProblemDetail> toErrorResponse(InsurancePolicyErrors error, Locale locale) {
        HttpStatus httpStatus = switch (error) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_DATE_RANGE, EMPTY_NAME, MISSING_START_DATE, MISSING_END_DATE -> HttpStatus.BAD_REQUEST;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        String message = messageSource.getMessage(error.code(), null, error.code(), locale);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(httpStatus, message);
        problem.setProperty("code", error.code());
        return ResponseEntity.status(httpStatus).body(problem);
    }

    private ResponseEntity<ProblemDetail> invalidStatusResponse(Locale locale) {
        String message = messageSource.getMessage(INVALID_STATUS_CODE, null, INVALID_STATUS_CODE, locale);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, message);
        problem.setProperty("code", INVALID_STATUS_CODE);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    public record PolicyRequest(String name, String status, LocalDate startDate, LocalDate endDate) {
    }
}
