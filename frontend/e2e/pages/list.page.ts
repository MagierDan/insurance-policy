import type { Page, Locator } from "@playwright/test";

export class ListPage {
  readonly table: Locator;
  readonly rows: Locator;
  readonly createLink: Locator;

  constructor(private page: Page) {
    this.table = page.locator('[data-testid="policies-table"]');
    this.rows = page.locator('[data-testid="policy-row"]');
    this.createLink = page.locator('[data-testid="create-link"]');
  }

  async waitForTable() {
    await this.table.waitFor({ state: "visible" });
  }
}
