package features.insurancepolicy.exposition.steps;

import com.tinubu.insurance.policy.domain.command.CreateInsurancePolicyCommand;
import com.tinubu.insurance.policy.domain.model.PolicyStatus;
import features.insurancepolicy.application.config.ApplicationTestConfig;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@CucumberContextConfiguration
@ContextConfiguration(classes = ApplicationTestConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:test.properties")
public class InsurancePolicySteps {

    private static final String UNDERWRITER_TOKEN = "sub=underwriter;roles=UNDERWRITER";
    private static final String READER_TOKEN = "sub=reader;roles=READER";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CommandGateway commandGateway;

    private Response response;
    private String requestBody;

    @Before
    public void setUp() {
        jdbcTemplate.execute("DELETE FROM insurance_policy_view");
        response = null;
        requestBody = null;
    }

    private RequestSpecification givenAuthenticated(String token) {
        return RestAssured.given()
                .port(port)
                .header("Authorization", "Bearer " + token);
    }

    @Given("a policy with name {string}, status {string}, start date {string} and end date {string}")
    public void a_policy_with_data(String name, String status, String startDate, String endDate) {
        requestBody = """
                {"name":"%s","status":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, status, startDate, endDate);
    }

    @Given("a policy with no name, status {string}, start date {string} and end date {string}")
    public void a_policy_without_name(String status, String startDate, String endDate) {
        requestBody = """
                {"status":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(status, startDate, endDate);
    }

    @Given("a policy with name {string}, no status, start date {string} and end date {string}")
    public void a_policy_without_status(String name, String startDate, String endDate) {
        requestBody = """
                {"name":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
    }

    @Given("a policy with name {string}, status {string}, no start date and end date {string}")
    public void a_policy_without_start_date(String name, String status, String endDate) {
        requestBody = """
                {"name":"%s","status":"%s","endDate":"%s"}
                """.formatted(name, status, endDate);
    }

    @Given("a policy with name {string}, status {string}, start date {string} and no end date")
    public void a_policy_without_end_date(String name, String status, String startDate) {
        requestBody = """
                {"name":"%s","status":"%s","startDate":"%s"}
                """.formatted(name, status, startDate);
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
        response = givenAuthenticated(UNDERWRITER_TOKEN)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/api/insurance-policies");
    }

    @When("a reader creates the policy")
    public void a_reader_creates_the_policy() {
        response = givenAuthenticated(READER_TOKEN)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/api/insurance-policies");
    }

    @When("a reader updates policy {string} with name {string}, status {string}, start date {string} and end date {string}")
    public void a_reader_updates_policy(String id, String name, String status, String startDate, String endDate) {
        String body = """
                {"name":"%s","status":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, status, startDate, endDate);
        response = givenAuthenticated(READER_TOKEN)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + id);
    }

    @When("the user updates policy {string} with name {string}, status {string}, start date {string} and end date {string}")
    public void the_user_updates_policy(String id, String name, String status, String startDate, String endDate) {
        String body = """
                {"name":"%s","status":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, status, startDate, endDate);
        response = givenAuthenticated(UNDERWRITER_TOKEN)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + id);
    }

    @When("the user updates policy {string} with name {string}, no status, start date {string} and end date {string}")
    public void the_user_updates_policy_no_status(String id, String name, String startDate, String endDate) {
        String body = """
                {"name":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
        response = givenAuthenticated(UNDERWRITER_TOKEN)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + id);
    }

    @When("the user requests policy {string}")
    public void the_user_requests_policy(String id) {
        response = givenAuthenticated(READER_TOKEN)
                .when()
                .get("/api/insurance-policies/" + id);
    }

    @When("the user lists all policies")
    public void the_user_lists_all_policies() {
        response = givenAuthenticated(READER_TOKEN)
                .when()
                .get("/api/insurance-policies");
    }

    @When("the user searches policies with name {string}")
    public void the_user_searches_by_name(String name) {
        response = givenAuthenticated(READER_TOKEN)
                .queryParam("name", name)
                .when()
                .get("/api/insurance-policies");
    }

    @When("the user searches policies with status {string}")
    public void the_user_searches_by_status(String status) {
        response = givenAuthenticated(READER_TOKEN)
                .queryParam("status", status)
                .when()
                .get("/api/insurance-policies");
    }

    @When("the user deactivates policy {string}")
    public void the_user_deactivates_policy(String id) {
        var existing = givenAuthenticated(READER_TOKEN).get("/api/insurance-policies/" + id);
        String name = existing.jsonPath().getString("name");
        String startDate = existing.jsonPath().getString("startDate");
        String endDate = existing.jsonPath().getString("endDate");
        String body = """
                {"name":"%s","status":"INACTIVE","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
        response = givenAuthenticated(UNDERWRITER_TOKEN)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + id);
    }

    @When("the user activates policy {string}")
    public void the_user_activates_policy(String id) {
        var existing = givenAuthenticated(READER_TOKEN).get("/api/insurance-policies/" + id);
        String name = existing.jsonPath().getString("name");
        String startDate = existing.jsonPath().getString("startDate");
        String endDate = existing.jsonPath().getString("endDate");
        String body = """
                {"name":"%s","status":"ACTIVE","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
        response = givenAuthenticated(UNDERWRITER_TOKEN)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + id);
    }

    @Then("the policy is created with a generated id")
    public void the_policy_is_created_with_a_generated_id() {
        response.then().statusCode(201);
        assertThat(response.jsonPath().getString("id")).isNotBlank();
    }

    @Then("the policy has createdAt equal to updatedAt")
    public void the_policy_has_created_at_equal_to_updated_at() {
        assertThat(response.jsonPath().getString("createdAt"))
                .isEqualTo(response.jsonPath().getString("updatedAt"));
    }

    @Then("a validation error is returned with code {string}")
    public void a_validation_error_is_returned(String expectedCode) {
        response.then().statusCode(400);
        assertThat(response.jsonPath().getString("code")).isEqualTo(expectedCode);
    }

    @Then("the policy name is {string}")
    public void the_policy_name_is(String expectedName) {
        response.then().statusCode(200);
        assertThat(response.jsonPath().getString("name")).isEqualTo(expectedName);
    }

    @Then("the policy status is {string}")
    public void the_policy_status_is(String expectedStatus) {
        assertThat(response.jsonPath().getString("status")).isEqualTo(expectedStatus);
    }

    @Then("the policy updatedAt is after createdAt")
    public void the_policy_updated_at_is_after_created_at() {
        String created = response.jsonPath().getString("createdAt");
        String updated = response.jsonPath().getString("updatedAt");
        assertThat(Instant.parse(updated)).isAfter(Instant.parse(created));
    }

    @Then("a not found error is returned")
    public void a_not_found_error_is_returned() {
        response.then().statusCode(404);
    }

    @When("an unauthenticated user lists all policies")
    public void an_unauthenticated_user_lists_all_policies() {
        response = RestAssured.given()
                .port(port)
                .when()
                .get("/api/insurance-policies");
    }

    @When("a reader lists all policies")
    public void a_reader_lists_all_policies() {
        response = givenAuthenticated(READER_TOKEN)
                .when()
                .get("/api/insurance-policies");
    }

    @Then("an unauthorized error is returned")
    public void an_unauthorized_error_is_returned() {
        response.then().statusCode(401);
    }

    @Then("a forbidden error is returned")
    public void a_forbidden_error_is_returned() {
        response.then().statusCode(403);
    }

    @Then("the list is not empty")
    public void the_list_is_not_empty() {
        response.then().statusCode(200);
        assertThat(response.jsonPath().getList("content")).isNotEmpty();
    }

    @Then("{int} policies are returned")
    public void n_policies_are_returned(int count) {
        response.then().statusCode(200);
        assertThat(response.jsonPath().getList("content")).hasSize(count);
    }
}
