import { test, expect } from '@playwright/test';

// Selectors derived from timezones.html Thymeleaf template
// Thymeleaf attribute → rendered HTML → Playwright selector
// th:if="${error}"              → .alert.alert-danger
// th:if="${#lists.isEmpty(...)}"→ .alert.alert-info
// th:if="${timezones}" + table  → table.table
// id="countryInput"             → input#countryInput
// a.nav-link.active[href=...]   → active nav link (hardcoded in timezones.html)

test.describe('Timezones Directory', () => {

    test.beforeEach(async ({ page }) => {
        await page.goto('/timezones', { waitUntil: 'domcontentloaded' });
    });

    // US-009 AC-009-1 — page loads with correct heading and filter form
    test('page loads with heading and filter controls', async ({ page }) => {
        await expect(page.locator('h2')).toContainText('Timezone Directory');
        await expect(page.locator('input#countryInput')).toBeVisible();
        await expect(page.locator('button[type="submit"]')).toBeVisible();
        await expect(page.locator('a.btn-outline-secondary[href="/timezones"]')).toBeVisible();
    });

    // US-009: Timezones nav link is marked active on this page
    test('Timezones navbar link is active', async ({ page }) => {
        await expect(page.locator('a.nav-link.active[href="/timezones"]')).toBeVisible();
    });

    // US-009: Page renders result table, empty-state alert, or error banner after load
    // (covers both API-available and API-unavailable scenarios)
    test('page shows data table, empty state, or error banner after load', async ({ page }) => {
        const hasTable = await page.locator('table.table').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // US-010 AC-010-1 — country code filter appends ?country= to URL
    test('country filter applies country query parameter', async ({ page }) => {
        await page.fill('input#countryInput', 'US');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/timezones') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('country=US');
    });

    // US-010 AC-010-2 — entered country code is preserved in input after filtering
    test('entered country code is retained in input field after filtering', async ({ page }) => {
        await page.fill('input#countryInput', 'VN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/timezones') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('input#countryInput')).toHaveValue('VN');
    });

    // US-010 AC-010-3 — after country filter, result area (table, empty state, or error) is visible
    test('country filter shows result area', async ({ page }) => {
        await page.fill('input#countryInput', 'GB');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/timezones') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        const hasTable = await page.locator('table.table').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // Clear button resets all filters and returns to /timezones (no query params)
    test('clear button removes country filter from URL', async ({ page }) => {
        await page.fill('input#countryInput', 'VN');
        await page.click('button[type="submit"]');
        await page.waitForLoadState('domcontentloaded');

        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/timezones') && resp.status() === 200
            ),
            page.click('a.btn-outline-secondary[href="/timezones"]'),
        ]);
        expect(page.url()).not.toContain('country=');
    });

    // QG-Sel-05: All navbar links render with correct hrefs (including new Timezones link)
    test('navbar contains all six navigation links', async ({ page }) => {
        await expect(page.locator('a.nav-link[href="/"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/flights"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airports"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airlines"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/countries"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/timezones"]')).toBeVisible();
    });
});
