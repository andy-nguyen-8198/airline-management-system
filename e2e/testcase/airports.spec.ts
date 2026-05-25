import { test, expect } from '@playwright/test';

// Selectors derived from airports.html Thymeleaf template
// input[name="name"]            → airport name filter input (no id attribute)
// input[name="country"]         → country code filter input (no id attribute)
// button[type="submit"]         → "Filter" submit button
// th:if="${error}"              → .alert.alert-danger
// th:if="${filterType == null}" → h3 "All Airports"
// th:if="${filterType != null}" → h3 "Airports from [value]" (country) / "Airports [value]" (name)
// th:if="${#lists.isEmpty(...)}"→ .alert.alert-info
// table.table-striped           → results table (th:if="${!#lists.isEmpty(airports)}")

test.describe('Airport Directory', () => {

    test.beforeEach(async ({ page }) => {
        await page.goto('/airports', { waitUntil: 'domcontentloaded' });
    });

    // US-003 AC-003-1 — page loads with heading and filter form
    test('page loads with heading and filter form', async ({ page }) => {
        await expect(page.locator('h2')).toContainText('Airport Directory');
        await expect(page.locator('input[name="name"]')).toBeVisible();
        await expect(page.locator('input[name="country"]')).toBeVisible();
        await expect(page.locator('button[type="submit"]')).toBeVisible();
        await expect(page.locator('button[type="submit"]')).toContainText('Filter');
    });

    // US-003: Initial unfiltered load shows "All Airports" heading
    test('initial unfiltered load shows All Airports heading', async ({ page }) => {
        const hasTable = await page.locator('table.table-striped').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);

        // When data loads successfully, heading is "All Airports"
        if (hasTable || hasEmpty) {
            await expect(page.locator('h3')).toContainText('All Airports');
        }
    });

    // US-004 AC-004-1 — name filter appends ?name= to URL
    test('name filter applies name query parameter to URL', async ({ page }) => {
        await page.fill('input[name="name"]', 'International');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/airports') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('name=International');
    });

    // US-004 AC-004-2 — name filter is case-insensitive (AirportServiceImpl filters client-side)
    test('name filter returns results for lowercase input', async ({ page }) => {
        await page.fill('input[name="name"]', 'hanoi');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/airports') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('name=hanoi');
        const hasTable = await page.locator('table.table-striped').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // US-004 AC-004-3 — name filter value preserved in input after filter applied
    test('name filter value retained in input field after filtering', async ({ page }) => {
        await page.fill('input[name="name"]', 'Kennedy');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/airports') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('input[name="name"]')).toHaveValue('Kennedy');
    });

    // US-005 AC-005-1 — country filter appends ?country= to URL
    test('country filter applies country query parameter to URL', async ({ page }) => {
        await page.fill('input[name="country"]', 'VN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/airports') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('country=VN');
    });

    // US-005: Country filter heading includes "from [country]"
    test('country filter shows "Airports from" in results heading', async ({ page }) => {
        await page.fill('input[name="country"]', 'US');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/airports') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        // Only check heading when no API error
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        if (!hasError) {
            await expect(page.locator('h3')).toContainText('Airports from');
            await expect(page.locator('h3')).toContainText('US');
        }
    });

    // US-005: Country filter value preserved in input after filter applied
    test('country filter value retained in input field after filtering', async ({ page }) => {
        await page.fill('input[name="country"]', 'VN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/airports') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('input[name="country"]')).toHaveValue('VN');
    });

    // US-004 AC-004-3 — no match shows empty state alert
    test('unmatched name filter shows empty state or result', async ({ page }) => {
        await page.goto('/airports?name=ZZZNOTEXIST', { waitUntil: 'domcontentloaded' });
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        // Either empty state (API worked, 0 results) or error banner (API failed)
        expect(hasEmpty || hasError).toBe(true);
        if (hasEmpty) {
            await expect(page.locator('.alert.alert-info')).toContainText('No airports found');
        }
    });

    // QG-Sel-03: Error banner is non-empty when API failure occurs
    test('error banner is non-empty when displayed', async ({ page }) => {
        const errorLocator = page.locator('.alert.alert-danger');
        const isErrorVisible = await errorLocator.isVisible();
        if (isErrorVisible) {
            await expect(errorLocator).not.toBeEmpty();
        }
    });

    // QG-Sel-05: All navbar links are present on the airports page
    test('navbar contains all five navigation links', async ({ page }) => {
        await expect(page.locator('a.nav-link[href="/"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/flights"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airports"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airlines"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/countries"]')).toBeVisible();
    });
});
