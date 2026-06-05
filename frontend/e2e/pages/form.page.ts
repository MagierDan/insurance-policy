import type { Page, Locator } from "@playwright/test";

export class FormPage {
  readonly form: Locator;
  readonly nameInput: Locator;
  readonly statusSelect: Locator;
  readonly startDateInput: Locator;
  readonly endDateInput: Locator;
  readonly submitButton: Locator;
  readonly error: Locator;

  constructor(private page: Page) {
    this.form = page.locator('[data-testid="policy-form"]');
    this.nameInput = page.locator('[data-testid="input-name"]');
    this.statusSelect = page.locator('[data-testid="input-status"]');
    this.startDateInput = page.locator('[data-testid="input-start-date"]');
    this.endDateInput = page.locator('[data-testid="input-end-date"]');
    this.submitButton = page.locator('[data-testid="submit-button"]');
    this.error = page.locator('[data-testid="form-error"]');
  }

  async waitForForm() {
    await this.form.waitFor({ state: "visible" });
  }

  async fill(name: string, startDate: string, endDate: string, status?: string) {
    await this.nameInput.fill(name);
    if (status) {
      await this.statusSelect.selectOption(status);
    }
    await this.startDateInput.fill(startDate);
    await this.endDateInput.fill(endDate);
  }

  async submit() {
    await this.submitButton.click();
  }
}
