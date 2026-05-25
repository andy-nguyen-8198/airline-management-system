import { defineConfig, devices } from "@playwright/test";

export default defineConfig({
  testDir: "./testcase",
  timeout: 90_000,
  retries: 0,
  reporter: "list",
  use: {
    baseURL: "http://localhost:8080",
    trace: "on-first-retry",
    screenshot: "only-on-failure",
  },
  projects: [{ name: "chromium", use: { ...devices["Desktop Chrome"] } }],
});
