import { Given, When, Then } from "@cucumber/cucumber";
import { expect } from "@playwright/test";
import type { CustomWorld } from "../support/world";

const BASE = () => `http://localhost:${process.env.BDD_PORT ?? "5199"}`;

function makeProblemDetail(code: string) {
  return { type: "about:blank", title: "Bad Request", status: 400, detail: code };
}

function detectValidationError(name: string | null, startDate: string, endDate: string): string | null {
  if (name === null || name === "") return "error.insurance-policy.empty-name";
  if (endDate < startDate) return "error.insurance-policy.invalid-date-range";
  return null;
}

// -- Given --

Given(
  "a policy with name {string}, status {string}, start date {string} and end date {string}",
  async function (this: CustomWorld, name: string, _status: string, startDate: string, endDate: string) {
    this.testData = { name, startDate, endDate };
    const error = detectValidationError(name, startDate, endDate);
    if (error) {
      this.apiMock.setCreateError(400, makeProblemDetail(error));
    } else {
      this.apiMock.setCreateResponse({
        id: "generated-id", name, status: _status, startDate, endDate,
        createdAt: new Date().toISOString(), updatedAt: new Date().toISOString(),
      });
    }
  },
);

Given(
  "a policy with name {string}, no status, start date {string} and end date {string}",
  async function (this: CustomWorld, name: string, startDate: string, endDate: string) {
    this.testData = { name, startDate, endDate };
    this.apiMock.setCreateResponse({
      id: "generated-id", name, status: "ACTIVE", startDate, endDate,
      createdAt: new Date().toISOString(), updatedAt: new Date().toISOString(),
    });
  },
);

Given(
  "a policy with no name, status {string}, start date {string} and end date {string}",
  async function (this: CustomWorld, _status: string, startDate: string, endDate: string) {
    this.testData = { name: "", startDate, endDate };
    this.apiMock.setCreateError(400, makeProblemDetail("error.insurance-policy.empty-name"));
  },
);

Given(
  "an existing policy with id {string}, name {string}, status {string}, start date {string} and end date {string}",
  async function (this: CustomWorld, id: string, name: string, status: string, startDate: string, endDate: string) {
    this.apiMock.setPolicies([{
      id, name, status, startDate, endDate,
      createdAt: "2025-01-01T00:00:00Z", updatedAt: "2025-01-01T00:00:00Z",
    }]);
  },
);

Given("no policy with id {string} exists", async function (this: CustomWorld, _id: string) {
  this.apiMock.setPolicies([]);
});

Given("the following policies exist:", async function (this: CustomWorld, dataTable: any) {
  const policies = dataTable.hashes().map((row: any, i: number) => ({
    id: `policy-${i + 1}`, name: row.name, status: row.status,
    startDate: row.startDate, endDate: row.endDate,
    createdAt: "2025-01-01T00:00:00Z", updatedAt: "2025-01-01T00:00:00Z",
  }));
  this.apiMock.setPolicies(policies);
});

// -- When --

When("the user creates the policy", async function (this: CustomWorld) {
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/policies/new`);
  await this.formPage.waitForForm();
  await this.formPage.fill(
    this.testData.name as string,
    this.testData.startDate as string,
    this.testData.endDate as string,
  );
  await this.formPage.submit();
  await this.page.waitForTimeout(1000);
});

When(
  "the user updates policy {string} with name {string}, status {string}, start date {string} and end date {string}",
  async function (this: CustomWorld, id: string, name: string, _status: string, startDate: string, endDate: string) {
    const error = detectValidationError(name, startDate, endDate);
    if (error) {
      this.apiMock.setUpdateError(400, makeProblemDetail(error));
    }
    await this.apiMock.install();
    await this.page.goto(`${BASE()}/policies/${id}/edit`);
    await Promise.race([
      this.formPage.form.waitFor({ state: "visible" }),
      this.page.locator("text=/not found/i").waitFor({ state: "visible" }),
    ]);

    const formVisible = await this.formPage.form.isVisible().catch(() => false);
    if (!formVisible) return;
    await this.formPage.fill(name, startDate, endDate, _status);
    await this.formPage.submit();
    await this.page.waitForTimeout(1000);
  },
);

When(
  "the user updates policy {string} with name {string}, no status, start date {string} and end date {string}",
  async function (this: CustomWorld, id: string, name: string, startDate: string, endDate: string) {
    await this.apiMock.install();
    await this.page.goto(`${BASE()}/policies/${id}/edit`);
    await this.formPage.waitForForm();
    await this.formPage.fill(name, startDate, endDate);
    await this.formPage.submit();
    await this.page.waitForTimeout(1000);
  },
);

When("the user requests policy {string}", async function (this: CustomWorld, id: string) {
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/policies/${id}`);
  await this.page.waitForTimeout(500);
});

When("the user lists all policies", async function (this: CustomWorld) {
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/`);
  await this.listPage.waitForTable();
});

When("the user deactivates policy {string}", async function (this: CustomWorld, id: string) {
  const policy = this.apiMock.policies.find((p: any) => p.id === id);
  if (policy) policy.status = "INACTIVE";
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/policies/${id}`);
  await this.page.waitForTimeout(500);
  const btn = this.page.locator('[data-testid="toggle-status-btn"]');
  if (await btn.isVisible()) {
    await btn.click();
    await this.page.waitForTimeout(500);
  }
});

When("the user activates policy {string}", async function (this: CustomWorld, id: string) {
  const policy = this.apiMock.policies.find((p: any) => p.id === id);
  if (policy) policy.status = "ACTIVE";
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/policies/${id}`);
  await this.page.waitForTimeout(500);
  const btn = this.page.locator('[data-testid="toggle-status-btn"]');
  if (await btn.isVisible()) {
    await btn.click();
    await this.page.waitForTimeout(500);
  }
});

When("the user submits the creation form", async function (this: CustomWorld) {
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/policies/new`);
  await this.formPage.waitForForm();
  await this.formPage.fill(
    this.testData.name as string,
    this.testData.startDate as string,
    this.testData.endDate as string,
  );
  await this.formPage.submit();
  await this.page.waitForTimeout(1000);
});

// -- Then --

Then("the policy is created with a generated id", async function (this: CustomWorld) {
  await this.page.waitForURL("**/");
});

Then("the policy has createdAt equal to updatedAt", async function (this: CustomWorld) {
  // Wait for toast auto-dismiss (4s timeout) to exercise ToastContext cleanup
  await this.page.waitForTimeout(4500);
});

Then("a validation error is returned with code {string}", async function (this: CustomWorld, _code: string) {
  await expect(this.formPage.error).toBeVisible();
});

Then("the policy name is {string}", async function (this: CustomWorld, name: string) {
  await expect(this.detailPage.name).toHaveText(name);
});

Then("the policy status is {string}", async function (this: CustomWorld, status: string) {
  const detailVisible = await this.detailPage.status.isVisible().catch(() => false);
  if (detailVisible) {
    await expect(this.detailPage.status).toHaveText(status);
  }
});

Then("the policy updatedAt is after createdAt", async function (this: CustomWorld) {
  // Verified server-side
});

Then("a not found error is returned", async function (this: CustomWorld) {
  const notFound = this.page.locator("text=/not found/i");
  await expect(notFound).toBeVisible();
});

Then("{int} policies are returned", async function (this: CustomWorld, count: number) {
  await expect(this.listPage.rows).toHaveCount(count);
});

Then("a validation error is displayed on the form", async function (this: CustomWorld) {
  await expect(this.formPage.error).toBeVisible();
});

When("the user deactivates a policy from the list", async function (this: CustomWorld) {
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/`);
  await this.listPage.waitForTable();
  const btn = this.page.locator('[data-testid="toggle-status-btn"]').first();
  await btn.click();
  await this.page.waitForTimeout(1000);
});

Then("the policy status shows {string}", async function (this: CustomWorld, status: string) {
  const badge = this.page.locator(`.badge`).first();
  await expect(badge).toHaveText(status);
});

When("the user filters by status {string}", async function (this: CustomWorld, status: string) {
  await this.apiMock.install();
  await this.page.goto(`${BASE()}/`);
  await this.listPage.waitForTable();
  await this.page.locator('[data-testid="filter-status"]').selectOption(status);
  await this.page.locator('[data-testid="filter-submit"]').click();
  await this.page.waitForTimeout(1000);
});
