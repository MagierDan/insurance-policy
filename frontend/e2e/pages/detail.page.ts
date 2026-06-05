import type { Page, Locator } from "@playwright/test";

export class DetailPage {
  readonly name: Locator;
  readonly status: Locator;

  constructor(private page: Page) {
    this.name = page.locator('[data-testid="policy-name"]');
    this.status = page.locator('[data-testid="policy-status"]');
  }

  async waitForDetail() {
    await this.name.waitFor({ state: "visible" });
  }
}
