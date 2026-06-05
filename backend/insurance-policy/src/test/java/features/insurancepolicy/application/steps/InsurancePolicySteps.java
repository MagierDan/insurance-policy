package features.insurancepolicy.application.steps;

import com.tinubu.insurance.policy.domain.command.CreateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.command.UpdateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.error.InsurancePolicyErrors;
import com.tinubu.insurance.policy.domain.model.InsurancePolicy;
import com.tinubu.insurance.policy.domain.model.PolicyStatus;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyCommandPort;
import com.tinubu.insurance.policy.domain.port.InsurancePolicyQueryPort;
import features.insurancepolicy.application.config.ApplicationTestConfig;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import io.vavr.control.Either;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@CucumberContextConfiguration
@ContextConfiguration(classes = ApplicationTestConfig.class)
@SpringBootTest
@TestPropertySource(locations = "classpath:test.properties")
public class InsurancePolicySteps {

    @Autowired
    private InsurancePolicyCommandPort commandPort;

    @Autowired
    private InsurancePolicyQueryPort queryPort;

    @Autowired
    private CommandGateway commandGateway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String inputName;
    private String inputStatus;
    private LocalDate inputStartDate;
    private LocalDate inputEndDate;
    private Either<InsurancePolicyErrors, InsurancePolicy> result;
    private List<InsurancePolicy> listResult;

    @Before
    public void setUp() {
        jdbcTemplate.execute("DELETE FROM insurance_policy_view");
        result = null;
        listResult = null;
    }

    @Given("a policy with name {string}, status {string}, start date {string} and end date {string}")
    public void a_policy_with_data(String name, String status, String startDate, String endDate) {
        inputName = name;
        inputStatus = status;
        inputStartDate = LocalDate.parse(startDate);
        inputEndDate = LocalDate.parse(endDate);
    }

    @Given("a policy with no name, status {string}, start date {string} and end date {string}")
    public void a_policy_without_name(String status, String startDate, String endDate) {
        inputName = null;
        inputStatus = status;
        inputStartDate = LocalDate.parse(startDate);
        inputEndDate = LocalDate.parse(endDate);
    }

    @Given("a policy with name {string}, no status, start date {string} and end date {string}")
    public void a_policy_without_status(String name, String startDate, String endDate) {
        inputName = name;
        inputStatus = null;
        inputStartDate = LocalDate.parse(startDate);
        inputEndDate = LocalDate.parse(endDate);
    }

    @Given("a policy with name {string}, status {string}, no start date and end date {string}")
    public void a_policy_without_start_date(String name, String status, String endDate) {
        inputName = name;
        inputStatus = status;
        inputStartDate = null;
        inputEndDate = LocalDate.parse(endDate);
    }

    @Given("a policy with name {string}, status {string}, start date {string} and no end date")
    public void a_policy_without_end_date(String name, String status, String startDate) {
        inputName = name;
        inputStatus = status;
        inputStartDate = LocalDate.parse(startDate);
        inputEndDate = null;
    }

    @Given("an existing policy with id {string}, name {string}, status {string}, start date {string} and end date {string}")
    public void an_existing_policy(String id, String name, String status, String startDate, String endDate) {
        commandGateway.sendAndWait(new CreateInsurancePolicyCommand(
                id, name, PolicyStatus.valueOf(status), LocalDate.parse(startDate), LocalDate.parse(endDate)
        ));
    }

    @Given("no policy with id {string} exists")
    public void no_policy_exists(String id) {
    }

    @Given("the following policies exist:")
    public void the_following_policies_exist(io.cucumber.datatable.DataTable dataTable) {
        for (Map<String, String> row : dataTable.asMaps()) {
            commandGateway.sendAndWait(new CreateInsurancePolicyCommand(
                    UUID.randomUUID().toString(),
                    row.get("name"),
                    PolicyStatus.valueOf(row.get("status")),
                    LocalDate.parse(row.get("startDate")),
                    LocalDate.parse(row.get("endDate"))
            ));
        }
    }

    @When("the user creates the policy")
    public void the_user_creates_the_policy() {
        PolicyStatus status = inputStatus != null ? PolicyStatus.valueOf(inputStatus) : null;
        String id = UUID.randomUUID().toString();
        var command = new CreateInsurancePolicyCommand(id, inputName, status, inputStartDate, inputEndDate);
        Either<InsurancePolicyErrors, String> cmdResult = commandPort.create(command);
        result = cmdResult.flatMap(createdId -> queryPort.findById(createdId));
    }

    @When("the user updates policy {string} with name {string}, status {string}, start date {string} and end date {string}")
    public void the_user_updates_policy(String id, String name, String status, String startDate, String endDate) {
        var command = new UpdateInsurancePolicyCommand(id, name, PolicyStatus.valueOf(status),
                LocalDate.parse(startDate), LocalDate.parse(endDate));
        Either<InsurancePolicyErrors, String> cmdResult = commandPort.update(command);
        result = cmdResult.flatMap(updatedId -> queryPort.findById(updatedId));
    }

    @When("the user updates policy {string} with name {string}, no status, start date {string} and end date {string}")
    public void the_user_updates_policy_no_status(String id, String name, String startDate, String endDate) {
        var command = new UpdateInsurancePolicyCommand(id, name, null,
                LocalDate.parse(startDate), LocalDate.parse(endDate));
        Either<InsurancePolicyErrors, String> cmdResult = commandPort.update(command);
        result = cmdResult.flatMap(updatedId -> queryPort.findById(updatedId));
    }

    @When("the user requests policy {string}")
    public void the_user_requests_policy(String id) {
        result = queryPort.findById(id);
    }

    @When("the user lists all policies")
    public void the_user_lists_all_policies() {
        listResult = queryPort.search(new com.tinubu.insurance.policy.domain.model.PolicyFilter(null, null), 0, 100).items();
    }

    @When("the user searches policies with name {string}")
    public void the_user_searches_by_name(String name) {
        listResult = queryPort.search(new com.tinubu.insurance.policy.domain.model.PolicyFilter(name, null), 0, 20).items();
    }

    @When("the user searches policies with status {string}")
    public void the_user_searches_by_status(String status) {
        listResult = queryPort.search(new com.tinubu.insurance.policy.domain.model.PolicyFilter(null, com.tinubu.insurance.policy.domain.model.PolicyStatus.valueOf(status)), 0, 20).items();
    }

    @When("the user deactivates policy {string}")
    public void the_user_deactivates_policy(String id) {
        InsurancePolicy existing = queryPort.findById(id).get();
        var command = new UpdateInsurancePolicyCommand(id, existing.name(), PolicyStatus.INACTIVE,
                existing.startDate(), existing.endDate());
        Either<InsurancePolicyErrors, String> cmdResult = commandPort.update(command);
        result = cmdResult.flatMap(updatedId -> queryPort.findById(updatedId));
    }

    @When("the user activates policy {string}")
    public void the_user_activates_policy(String id) {
        InsurancePolicy existing = queryPort.findById(id).get();
        var command = new UpdateInsurancePolicyCommand(id, existing.name(), PolicyStatus.ACTIVE,
                existing.startDate(), existing.endDate());
        Either<InsurancePolicyErrors, String> cmdResult = commandPort.update(command);
        result = cmdResult.flatMap(updatedId -> queryPort.findById(updatedId));
    }

    @Then("the policy is created with a generated id")
    public void the_policy_is_created_with_a_generated_id() {
        assertThat(result.isRight()).isTrue();
        assertThat(result.get().id()).isNotBlank();
    }

    @Then("the policy has createdAt equal to updatedAt")
    public void the_policy_has_created_at_equal_to_updated_at() {
        assertThat(result.get().createdAt()).isEqualTo(result.get().updatedAt());
    }

    @Then("a validation error is returned with code {string}")
    public void a_validation_error_is_returned(String expectedCode) {
        assertThat(result.isLeft()).isTrue();
        assertThat(result.getLeft().code()).isEqualTo(expectedCode);
    }

    @Then("the policy name is {string}")
    public void the_policy_name_is(String expectedName) {
        assertThat(result.isRight()).isTrue();
        assertThat(result.get().name()).isEqualTo(expectedName);
    }

    @Then("the policy status is {string}")
    public void the_policy_status_is(String expectedStatus) {
        assertThat(result.get().status().name()).isEqualTo(expectedStatus);
    }

    @Then("the policy updatedAt is after createdAt")
    public void the_policy_updated_at_is_after_created_at() {
        assertThat(result.get().updatedAt()).isAfter(result.get().createdAt());
    }

    @Then("a not found error is returned")
    public void a_not_found_error_is_returned() {
        assertThat(result.isLeft()).isTrue();
        assertThat(result.getLeft()).isEqualTo(InsurancePolicyErrors.NOT_FOUND);
    }

    @Then("{int} policies are returned")
    public void n_policies_are_returned(int count) {
        assertThat(listResult).hasSize(count);
    }
}
