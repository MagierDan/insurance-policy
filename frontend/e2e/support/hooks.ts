import { Before, After, setDefaultTimeout } from "@cucumber/cucumber";
import { writeFileSync, mkdirSync } from "node:fs";
import { join } from "node:path";
import type { CustomWorld } from "./world";

setDefaultTimeout(30_000);

Before(async function (this: CustomWorld) {
  await this.init();
});

After(async function (this: CustomWorld) {
  const coverage = await this.page.evaluate(() => (window as any).__coverage__);
  if (coverage) {
    const dir = "e2e/reports/.nyc_output";
    mkdirSync(dir, { recursive: true });
    const file = join(dir, `coverage-${Date.now()}.json`);
    writeFileSync(file, JSON.stringify(coverage));
  }
  await this.destroy();
});
