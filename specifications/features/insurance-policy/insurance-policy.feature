Business Need: Insurance Policy CRUD management

  Context:
    An insurance operator manages insurance policies through the system.
    Policies have a name, status, start and end dates.

  Purpose:
    Allow operators to create, view, edit, and list insurance policies
    with proper validation of business rules.

  Business rules:
    - A policy must have a non-empty name
    - End date must be on or after start date
    - Status defaults to ACTIVE when not specified
    - Policies are never deleted — INACTIVE is the end state
    - Updating without specifying status keeps the current one

  Rule: A valid policy can be created

    Scenario: Create a policy with valid data
      Given a policy with name "Home Insurance", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user creates the policy
      Then the policy is created with a generated id
      And the policy has createdAt equal to updatedAt

  Rule: A policy without explicit status defaults to ACTIVE

    Scenario: Create a policy without specifying status
      Given a policy with name "Default Status", no status, start date "2025-01-01" and end date "2025-12-31"
      When the user creates the policy
      Then the policy is created with a generated id
      And the policy status is "ACTIVE"

  Rule: A policy with inconsistent dates is rejected

    Scenario: Reject creation when end date is before start date
      Given a policy with name "Bad Policy", status "ACTIVE", start date "2025-12-31" and end date "2025-01-01"
      When the user creates the policy
      Then a validation error is returned with code "error.insurance-policy.invalid-date-range"

  @backend-only
  Rule: A policy with missing dates is rejected

    Scenario: Reject creation when start date is missing
      Given a policy with name "No Start", status "ACTIVE", no start date and end date "2025-12-31"
      When the user creates the policy
      Then a validation error is returned with code "error.insurance-policy.missing-start-date"

    Scenario: Reject creation when end date is missing
      Given a policy with name "No End", status "ACTIVE", start date "2025-01-01" and no end date
      When the user creates the policy
      Then a validation error is returned with code "error.insurance-policy.missing-end-date"

  Rule: A policy with empty name is rejected

    Scenario: Reject creation when name is empty
      Given a policy with name "", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user creates the policy
      Then a validation error is returned with code "error.insurance-policy.empty-name"

    Scenario: Reject creation when name is not provided
      Given a policy with no name, status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user creates the policy
      Then a validation error is returned with code "error.insurance-policy.empty-name"

  Rule: An existing policy can be edited

    Scenario: Edit an existing policy
      Given an existing policy with id "p1", name "Old Name", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user updates policy "p1" with name "New Name", status "INACTIVE", start date "2025-02-01" and end date "2025-11-30"
      Then the policy name is "New Name"
      And the policy status is "INACTIVE"
      And the policy updatedAt is after createdAt

  Rule: Updating a policy without specifying status keeps the current one

    Scenario: Edit a policy without changing status
      Given an existing policy with id "p4", name "Stable", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user updates policy "p4" with name "Updated Name", no status, start date "2025-02-01" and end date "2025-11-30"
      Then the policy name is "Updated Name"
      And the policy status is "ACTIVE"

  Rule: Updating a policy validates the same rules as creation

    Scenario: Reject update when end date is before start date
      Given an existing policy with id "p2", name "Valid", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user updates policy "p2" with name "Valid", status "ACTIVE", start date "2025-12-31" and end date "2025-01-01"
      Then a validation error is returned with code "error.insurance-policy.invalid-date-range"

    Scenario: Reject update when name is empty
      Given an existing policy with id "p3", name "Valid", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user updates policy "p3" with name "", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      Then a validation error is returned with code "error.insurance-policy.empty-name"

  Rule: An existing policy can be retrieved by ID

    Scenario: Retrieve an existing policy
      Given an existing policy with id "p5", name "My Policy", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user requests policy "p5"
      Then the policy name is "My Policy"
      And the policy status is "ACTIVE"

  Rule: The system returns an error when the policy does not exist

    Scenario: Retrieve a non-existing policy
      Given no policy with id "unknown" exists
      When the user requests policy "unknown"
      Then a not found error is returned

    Scenario: Update a non-existing policy
      Given no policy with id "unknown" exists
      When the user updates policy "unknown" with name "X", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      Then a not found error is returned

  Rule: All policies can be listed

    Scenario: List all policies
      Given the following policies exist:
        | name            | status   | startDate  | endDate    |
        | Home Insurance  | ACTIVE   | 2025-01-01 | 2025-12-31 |
        | Car Insurance   | INACTIVE | 2024-06-01 | 2024-12-31 |
      When the user lists all policies
      Then 2 policies are returned

  @backend-only
  Rule: Policies can be filtered by name or status

    Scenario: Search policies by name
      Given the following policies exist:
        | name            | status   | startDate  | endDate    |
        | Home Insurance  | ACTIVE   | 2025-01-01 | 2025-12-31 |
        | Car Insurance   | ACTIVE   | 2024-06-01 | 2024-12-31 |
        | Life Insurance  | INACTIVE | 2025-03-01 | 2025-12-31 |
      When the user searches policies with name "Car"
      Then 1 policies are returned

    Scenario: Search policies by status
      Given the following policies exist:
        | name            | status   | startDate  | endDate    |
        | Home Insurance  | ACTIVE   | 2025-01-01 | 2025-12-31 |
        | Car Insurance   | ACTIVE   | 2024-06-01 | 2024-12-31 |
        | Life Insurance  | INACTIVE | 2025-03-01 | 2025-12-31 |
      When the user searches policies with status "ACTIVE"
      Then 2 policies are returned

  Rule: An active policy can be deactivated

    Scenario: Deactivate an active policy
      Given an existing policy with id "p6", name "To Deactivate", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user deactivates policy "p6"
      Then the policy status is "INACTIVE"

  Rule: An inactive policy can be reactivated

    Scenario: Activate an inactive policy
      Given an existing policy with id "p7", name "To Activate", status "INACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user activates policy "p7"
      Then the policy status is "ACTIVE"

  @exposition-only
  Rule: Unauthenticated requests are rejected

    Scenario: Reject listing without authentication
      When an unauthenticated user lists all policies
      Then an unauthorized error is returned

  @exposition-only
  Rule: A reader can only read policies

    Scenario: A reader can list policies
      Given the following policies exist:
        | name            | status   | startDate  | endDate    |
        | Visible Policy  | ACTIVE   | 2025-01-01 | 2025-12-31 |
      When a reader lists all policies
      Then the list is not empty

    Scenario: Reject creation when user is a reader
      Given a policy with name "Forbidden", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When a reader creates the policy
      Then a forbidden error is returned

    Scenario: Reject update when user is a reader
      Given an existing policy with id "p8", name "Protected", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When a reader updates policy "p8" with name "Hacked", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      Then a forbidden error is returned

  @exposition-only
  Rule: An invalid status is rejected at the API boundary

    Scenario: Reject creation with invalid status
      Given a policy with name "Bad", status "INVALID_VALUE", start date "2025-01-01" and end date "2025-12-31"
      When the user creates the policy
      Then a validation error is returned with code "error.insurance-policy.invalid-status"

    Scenario: Reject update with invalid status
      Given an existing policy with id "p9", name "Valid", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user updates policy "p9" with name "Valid", status "BOGUS", start date "2025-01-01" and end date "2025-12-31"
      Then a validation error is returned with code "error.insurance-policy.invalid-status"

    Scenario: Reject search with invalid status filter
      When the user searches policies with status "BOGUS"
      Then a validation error is returned with code "error.insurance-policy.invalid-status"

  @frontend-only
  Rule: The policy form validates input before submission

    Scenario: Validation error is displayed when name is empty
      Given a policy with name "", status "ACTIVE", start date "2025-01-01" and end date "2025-12-31"
      When the user submits the creation form
      Then a validation error is displayed on the form

  @frontend-only
  Rule: The user can deactivate a policy from the list

    Scenario: Deactivate a policy from the list page
      Given the following policies exist:
        | name            | status   | startDate  | endDate    |
        | Home Insurance  | ACTIVE   | 2025-01-01 | 2025-12-31 |
      When the user deactivates a policy from the list
      Then the policy status shows "INACTIVE"

  @frontend-only
  Rule: The user can filter policies

    Scenario: Filter policies by status
      Given the following policies exist:
        | name            | status   | startDate  | endDate    |
        | Home Insurance  | ACTIVE   | 2025-01-01 | 2025-12-31 |
        | Car Insurance   | INACTIVE | 2024-06-01 | 2024-12-31 |
      When the user filters by status "ACTIVE"
      Then 1 policies are returned
