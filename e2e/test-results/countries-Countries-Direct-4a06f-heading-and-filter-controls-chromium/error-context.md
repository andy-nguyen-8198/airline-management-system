# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: countries.spec.ts >> Countries Directory >> page loads with heading and filter controls
- Location: testcase\countries.spec.ts:19:9

# Error details

```
Error: expect(locator).toContainText(expected) failed

Locator: locator('h2')
Expected substring: "Country Directory"
Timeout: 5000ms
Error: element(s) not found

Call log:
  - Expect "toContainText" with timeout 5000ms
  - waiting for locator('h2')

```

# Page snapshot

```yaml
- generic [active] [ref=e1]:
  - navigation [ref=e2]:
    - generic [ref=e3]:
      - link "Airline Info System" [ref=e4] [cursor=pointer]:
        - /url: /
      - list [ref=e6]:
        - listitem [ref=e7]:
          - link "Home" [ref=e8] [cursor=pointer]:
            - /url: /
        - listitem [ref=e9]:
          - link "Flights" [ref=e10] [cursor=pointer]:
            - /url: /flights
        - listitem [ref=e11]:
          - link "Airports" [ref=e12] [cursor=pointer]:
            - /url: /airports
        - listitem [ref=e13]:
          - link "Airlines" [ref=e14] [cursor=pointer]:
            - /url: /airlines
  - main [ref=e15]:
    - alert [ref=e18]:
      - heading "Error!" [level=4] [ref=e19]
      - paragraph [ref=e20]: An error occurred while processing your request. Please try again later.
      - separator [ref=e21]
      - paragraph [ref=e22]:
        - link "Go Home" [ref=e23] [cursor=pointer]:
          - /url: /
        - button "Go Back" [ref=e24] [cursor=pointer]
```

# Test source

```ts
  1   | import { test, expect } from '@playwright/test';
  2   | 
  3   | // Selectors derived from countries.html Thymeleaf template
  4   | // Thymeleaf attribute → rendered HTML → Playwright selector
  5   | // th:if="${error}"              → .alert.alert-danger
  6   | // th:if="${#lists.isEmpty(...)}"→ .alert.alert-info
  7   | // th:if="${countries}" + table  → table.table
  8   | // id="continentSelect"          → select#continentSelect
  9   | // id="codeInput"                → input#codeInput
  10  | // a.nav-link.active[href=...]   → active nav link
  11  | 
  12  | test.describe('Countries Directory', () => {
  13  | 
  14  |     test.beforeEach(async ({ page }) => {
  15  |         await page.goto('/countries', { waitUntil: 'domcontentloaded' });
  16  |     });
  17  | 
  18  |     // US-006 AC-006-1 — page loads with correct heading and filter form
  19  |     test('page loads with heading and filter controls', async ({ page }) => {
> 20  |         await expect(page.locator('h2')).toContainText('Country Directory');
      |                                          ^ Error: expect(locator).toContainText(expected) failed
  21  |         await expect(page.locator('select#continentSelect')).toBeVisible();
  22  |         await expect(page.locator('input#codeInput')).toBeVisible();
  23  |         await expect(page.locator('button[type="submit"]')).toBeVisible();
  24  |         await expect(page.locator('a.btn-outline-secondary[href="/countries"]')).toBeVisible();
  25  |     });
  26  | 
  27  |     // US-006: Countries nav link is marked active on this page
  28  |     test('Countries navbar link is active', async ({ page }) => {
  29  |         await expect(page.locator('a.nav-link.active[href="/countries"]')).toBeVisible();
  30  |     });
  31  | 
  32  |     // US-006: Page renders result table, empty-state alert, or error banner after load
  33  |     // (covers both API-available and API-unavailable scenarios)
  34  |     test('page shows data table, empty state, or error banner after load', async ({ page }) => {
  35  |         const hasTable = await page.locator('table.table').isVisible();
  36  |         const hasError = await page.locator('.alert.alert-danger').isVisible();
  37  |         const hasEmpty = await page.locator('.alert.alert-info').isVisible();
  38  |         expect(hasTable || hasError || hasEmpty).toBe(true);
  39  |     });
  40  | 
  41  |     // US-007 AC-007-1 — continent filter appends ?continent= to URL
  42  |     test('continent filter applies continent query parameter', async ({ page }) => {
  43  |         await page.selectOption('select#continentSelect', 'AS');
  44  |         await Promise.all([
  45  |             page.waitForResponse(
  46  |                 resp => resp.url().includes('/countries') && resp.status() === 200
  47  |             ),
  48  |             page.click('button[type="submit"]'),
  49  |         ]);
  50  |         expect(page.url()).toContain('continent=AS');
  51  |     });
  52  | 
  53  |     // US-007 AC-007-2 — selected continent is preserved in dropdown after filter
  54  |     test('selected continent is retained in dropdown after filtering', async ({ page }) => {
  55  |         await page.selectOption('select#continentSelect', 'EU');
  56  |         await Promise.all([
  57  |             page.waitForResponse(
  58  |                 resp => resp.url().includes('/countries') && resp.status() === 200
  59  |             ),
  60  |             page.click('button[type="submit"]'),
  61  |         ]);
  62  |         await expect(page.locator('select#continentSelect')).toHaveValue('EU');
  63  |     });
  64  | 
  65  |     // US-007 AC-007-3 — after continent filter, result area is visible
  66  |     test('continent filter shows result area', async ({ page }) => {
  67  |         await page.selectOption('select#continentSelect', 'AS');
  68  |         await Promise.all([
  69  |             page.waitForResponse(
  70  |                 resp => resp.url().includes('/countries') && resp.status() === 200
  71  |             ),
  72  |             page.click('button[type="submit"]'),
  73  |         ]);
  74  |         const hasTable = await page.locator('table.table').isVisible();
  75  |         const hasError = await page.locator('.alert.alert-danger').isVisible();
  76  |         const hasEmpty = await page.locator('.alert.alert-info').isVisible();
  77  |         expect(hasTable || hasError || hasEmpty).toBe(true);
  78  |     });
  79  | 
  80  |     // US-008 AC-008-1 — ISO-2 code filter appends ?code= to URL
  81  |     test('ISO-2 code filter applies code query parameter', async ({ page }) => {
  82  |         await page.fill('input#codeInput', 'VN');
  83  |         await Promise.all([
  84  |             page.waitForResponse(
  85  |                 resp => resp.url().includes('/countries') && resp.status() === 200
  86  |             ),
  87  |             page.click('button[type="submit"]'),
  88  |         ]);
  89  |         expect(page.url()).toContain('code=VN');
  90  |     });
  91  | 
  92  |     // US-008: ISO-3 code also accepted and forwarded
  93  |     test('ISO-3 code filter applies code query parameter', async ({ page }) => {
  94  |         await page.fill('input#codeInput', 'VNM');
  95  |         await Promise.all([
  96  |             page.waitForResponse(
  97  |                 resp => resp.url().includes('/countries') && resp.status() === 200
  98  |             ),
  99  |             page.click('button[type="submit"]'),
  100 |         ]);
  101 |         expect(page.url()).toContain('code=VNM');
  102 |     });
  103 | 
  104 |     // US-008: entered code is preserved in input after filter
  105 |     test('entered code is retained in input field after filtering', async ({ page }) => {
  106 |         await page.fill('input#codeInput', 'VN');
  107 |         await Promise.all([
  108 |             page.waitForResponse(
  109 |                 resp => resp.url().includes('/countries') && resp.status() === 200
  110 |             ),
  111 |             page.click('button[type="submit"]'),
  112 |         ]);
  113 |         await expect(page.locator('input#codeInput')).toHaveValue('VN');
  114 |     });
  115 | 
  116 |     // CI-011: Invalid code (1 char) → CountryController returns error banner without calling API
  117 |     test('invalid code length shows error banner', async ({ page }) => {
  118 |         await page.fill('input#codeInput', 'X');
  119 |         await Promise.all([
  120 |             page.waitForResponse(
```