import type { Page } from "@playwright/test";

export class ApiMock {
  private page: Page;
  policies: any[] = [];
  private createResponse: any = null;
  private commandError: { status: number; body: any } | null = null;

  constructor(page: Page) {
    this.page = page;
  }

  setPolicies(policies: any[]) {
    this.policies = policies;
  }

  setCreateResponse(response: any) {
    this.createResponse = response;
  }

  setCreateError(status: number, body: any) {
    this.commandError = { status, body };
  }

  setUpdateError(status: number, body: any) {
    this.commandError = { status, body };
  }

  async install() {
    await this.page.route(/\/api\/insurance-policies(\?.*)?$/, (route) => {
      const method = route.request().method();
      if (method === "GET") {
        const url = new URL(route.request().url());
        const nameFilter = url.searchParams.get("name");
        const statusFilter = url.searchParams.get("status");
        let filtered = this.policies;
        if (nameFilter) filtered = filtered.filter((p) => p.name.toLowerCase().includes(nameFilter.toLowerCase()));
        if (statusFilter) filtered = filtered.filter((p) => p.status === statusFilter);
        const pageResponse = {
          content: filtered,
          page: 0,
          size: 20,
          totalElements: filtered.length,
          totalPages: 1,
        };
        route.fulfill({ json: pageResponse });
      } else if (method === "POST") {
        if (this.commandError) {
          route.fulfill({ status: this.commandError.status, json: this.commandError.body });
        } else if (this.createResponse) {
          route.fulfill({ status: 201, json: this.createResponse });
        } else {
          route.continue();
        }
      } else {
        route.continue();
      }
    });

    await this.page.route("**/api/insurance-policies/*", (route) => {
      const method = route.request().method();
      const url = route.request().url();
      const id = url.split("/api/insurance-policies/")[1]?.split("?")[0];

      if (method === "GET") {
        const policy = this.policies.find((p) => p.id === id);
        if (policy) {
          route.fulfill({ json: policy });
        } else {
          route.fulfill({ status: 404, json: { detail: "Not found" } });
        }
      } else if (method === "PUT") {
        if (this.commandError) {
          route.fulfill({ status: this.commandError.status, json: this.commandError.body });
        } else {
          const policy = this.policies.find((p) => p.id === id);
          if (policy) {
            const body = route.request().postDataJSON();
            const updated = {
              ...policy,
              ...body,
              status: body.status ?? policy.status,
              updatedAt: new Date().toISOString(),
            };
            const idx = this.policies.indexOf(policy);
            this.policies[idx] = updated;
            route.fulfill({ json: updated });
          } else {
            route.fulfill({ status: 404, json: { detail: "Not found" } });
          }
        }
      } else {
        route.continue();
      }
    });
  }
}
