import { World, setWorldConstructor, type IWorldOptions } from "@cucumber/cucumber";
import { type Browser, type BrowserContext, type Page, chromium } from "@playwright/test";
import { ListPage } from "../pages/list.page";
import { FormPage } from "../pages/form.page";
import { DetailPage } from "../pages/detail.page";
import { ApiMock } from "./api-mock";

export class CustomWorld extends World {
  browser!: Browser;
  context!: BrowserContext;
  page!: Page;

  listPage!: ListPage;
  formPage!: FormPage;
  detailPage!: DetailPage;
  apiMock!: ApiMock;

  testData: Record<string, unknown> = {};

  constructor(options: IWorldOptions) {
    super(options);
  }

  async init(): Promise<void> {
    this.browser = await chromium.launch({ headless: true });
    this.context = await this.browser.newContext();
    this.page = await this.context.newPage();

    this.listPage = new ListPage(this.page);
    this.formPage = new FormPage(this.page);
    this.detailPage = new DetailPage(this.page);
    this.apiMock = new ApiMock(this.page);
  }

  async destroy(): Promise<void> {
    await this.page?.close();
    await this.context?.close();
    await this.browser?.close();
  }
}

setWorldConstructor(CustomWorld);
