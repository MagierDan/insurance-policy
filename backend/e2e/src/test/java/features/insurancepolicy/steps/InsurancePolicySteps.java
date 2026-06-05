package features.insurancepolicy.steps;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class InsurancePolicySteps {

    private Response response;
    private String requestBody;
    private final Map<String, String> policyIdMapping = new HashMap<>();
    private String accessToken;

    @Before
    public void setUp() {
        accessToken = obtainAccessToken("underwriter", "underwriter");
    }

    public InsurancePolicySteps() {
        final String baseUrl = System.getenv().getOrDefault("API_BASE_URL", "http://localhost:8080");
        RestAssured.baseURI = baseUrl;
        RestAssured.useRelaxedHTTPSValidation();
    }

    private String obtainAccessToken(String username, String password) {
        String keycloakUrl = System.getenv().getOrDefault("KEYCLOAK_URL", "http://localhost:8280");
        String realm = System.getenv().getOrDefault("KEYCLOAK_REALM", "insurance-policy");
        String clientId = System.getenv().getOrDefault("KEYCLOAK_CLIENT_ID", "insurance-policy-app");

        Response tokenResponse = RestAssured.given()
                .baseUri(keycloakUrl)
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "password")
                .formParam("client_id", clientId)
                .formParam("username", username)
                .formParam("password", password)
                .when()
                .post("/realms/" + realm + "/protocol/openid-connect/token");

        tokenResponse.then().statusCode(200);
        return tokenResponse.jsonPath().getString("access_token");
    }

    private RequestSpecification givenAuthenticated() {
        return RestAssured.given()
                .header("Authorization", "Bearer " + accessToken);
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
        String body = """
                {"name":"%s","status":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, status, startDate, endDate);
        Response createResponse = givenAuthenticated()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/insurance-policies");
        createResponse.then().statusCode(201);
        String realId = createResponse.jsonPath().getString("id");
        policyIdMapping.put(id, realId);
    }

    @Given("no policy with id {string} exists")
    public void no_policy_exists(String id) {
    }

    @Given("the following policies exist:")
    public void the_following_policies_exist(io.cucumber.datatable.DataTable dataTable) {
        for (Map<String, String> row : dataTable.asMaps()) {
            String body = """
                    {"name":"%s","status":"%s","startDate":"%s","endDate":"%s"}
                    """.formatted(row.get("name"), row.get("status"), row.get("startDate"), row.get("endDate"));
            givenAuthenticated()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/api/insurance-policies")
                    .then().statusCode(201);
        }
    }

    @When("the user creates the policy")
    public void the_user_creates_the_policy() {
        response = givenAuthenticated()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/api/insurance-policies");
    }

    @When("the user updates policy {string} with name {string}, status {string}, start date {string} and end date {string}")
    public void the_user_updates_policy(String id, String name, String status, String startDate, String endDate) {
        String resolvedId = policyIdMapping.getOrDefault(id, id);
        String body = """
                {"name":"%s","status":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, status, startDate, endDate);
        response = givenAuthenticated()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + resolvedId);
    }

    @When("the user updates policy {string} with name {string}, no status, start date {string} and end date {string}")
    public void the_user_updates_policy_no_status(String id, String name, String startDate, String endDate) {
        String resolvedId = policyIdMapping.getOrDefault(id, id);
        String body = """
                {"name":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
        response = givenAuthenticated()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + resolvedId);
    }

    @When("the user requests policy {string}")
    public void the_user_requests_policy(String id) {
        String resolvedId = policyIdMapping.getOrDefault(id, id);
        response = givenAuthenticated()
                .when()
                .get("/api/insurance-policies/" + resolvedId);
    }

    @When("the user lists all policies")
    public void the_user_lists_all_policies() {
        response = givenAuthenticated()
                .when()
                .get("/api/insurance-policies");
    }

    @When("the user searches policies with name {string}")
    public void the_user_searches_by_name(String name) {
        response = givenAuthenticated()
                .queryParam("name", name)
                .when()
                .get("/api/insurance-policies");
    }

    @When("the user searches policies with status {string}")
    public void the_user_searches_by_status(String status) {
        response = givenAuthenticated()
                .queryParam("status", status)
                .when()
                .get("/api/insurance-policies");
    }

    @When("the user deactivates policy {string}")
    public void the_user_deactivates_policy(String id) {
        String resolvedId = policyIdMapping.getOrDefault(id, id);
        var existing = givenAuthenticated().get("/api/insurance-policies/" + resolvedId);
        String name = existing.jsonPath().getString("name");
        String startDate = existing.jsonPath().getString("startDate");
        String endDate = existing.jsonPath().getString("endDate");
        String body = """
                {"name":"%s","status":"INACTIVE","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
        response = givenAuthenticated()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + resolvedId);
    }

    @When("the user activates policy {string}")
    public void the_user_activates_policy(String id) {
        String resolvedId = policyIdMapping.getOrDefault(id, id);
        var existing = givenAuthenticated().get("/api/insurance-policies/" + resolvedId);
        String name = existing.jsonPath().getString("name");
        String startDate = existing.jsonPath().getString("startDate");
        String endDate = existing.jsonPath().getString("endDate");
        String body = """
                {"name":"%s","status":"ACTIVE","startDate":"%s","endDate":"%s"}
                """.formatted(name, startDate, endDate);
        response = givenAuthenticated()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/insurance-policies/" + resolvedId);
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
        assertThat(java.time.Instant.parse(updated)).isAfter(java.time.Instant.parse(created));
    }

    @Then("a not found error is returned")
    public void a_not_found_error_is_returned() {
        response.then().statusCode(404);
    }

    @Then("{int} policies are returned")
    public void n_policies_are_returned(int count) {
        response.then().statusCode(200);
        assertThat(response.jsonPath().getList("content").size()).isGreaterThanOrEqualTo(count);
    }
}
