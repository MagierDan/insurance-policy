export default {
  require: ["e2e/steps/**/*.ts", "e2e/support/**/*.ts"],
  paths: [
    "../specifications/features/**/*.feature",
  ],
  tags: "not @backend-only and not @exposition-only and not @wip",
  format: [
    "summary",
    "html:e2e/reports/cucumber-report.html",
  ],
  requireModule: ["tsx"],
};
