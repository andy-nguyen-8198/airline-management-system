import { test, expect } from '@playwright/test';

// Selectors derived from countries.html Thymeleaf template
// Thymeleaf attribute → rendered HTML → Playwright selector
// th:if="${error}"              → .alert.alert-danger
// th:if="${#lists.isEmpty(...)}"→ .alert.alert-info
// th:if="${countries}" + table  → table.table
// id="continentSelect"          → select#continentSelect
// id="codeInput"                → input#codeInput
// a.nav-link.active[href=...]   → active nav link

test.describe('Countries Directory', () => {

    test.beforeEach(async ({ page }) => {
        await page.goto('/countries', { waitUntil: 'domcontentloaded' });
    });

    // US-006 AC-006-1 — page loads with correct heading and filter form
    test('page loads with heading and filter controls', async ({ page }) => {
        await expect(page.locator('h2')).toContainText('Country Directory');
        await expect(page.locator('select#continentSelect')).toBeVisible();
        await expect(page.locator('input#codeInput')).toBeVisible();
        await expect(page.locator('button[type="submit"]')).toBeVisible();
        await expect(page.locator('a.btn-outline-secondary[href="/countries"]')).toBeVisible();
    });

    // US-006: Countries nav link is marked active on this page
    test('Countries navbar link is active', async ({ page }) => {
        await expect(page.locator('a.nav-link.active[href="/countries"]')).toBeVisible();
    });

    // US-006: Page renders result table, empty-state alert, or error banner after load
    // (covers both API-available and API-unavailable scenarios)
    test('page shows data table, empty state, or error banner after load', async ({ page }) => {
        const hasTable = await page.locator('table.table').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // US-007 AC-007-1 — continent filter appends ?continent= to URL
    test('continent filter applies continent query parameter', async ({ page }) => {
        await page.selectOption('select#continentSelect', 'AS');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('continent=AS');
    });

    // US-007 AC-007-2 — selected continent is preserved in dropdown after filter
    test('selected continent is retained in dropdown after filtering', async ({ page }) => {
        await page.selectOption('select#continentSelect', 'EU');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('select#continentSelect')).toHaveValue('EU');
    });

    // US-007 AC-007-3 — after continent filter, result area is visible
    test('continent filter shows result area', async ({ page }) => {
        await page.selectOption('select#continentSelect', 'AS');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        const hasTable = await page.locator('table.table').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // US-008 AC-008-1 — ISO-2 code filter appends ?code= to URL
    test('ISO-2 code filter applies code query parameter', async ({ page }) => {
        await page.fill('input#codeInput', 'VN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('code=VN');
    });

    // US-008: ISO-3 code also accepted and forwarded
    test('ISO-3 code filter applies code query parameter', async ({ page }) => {
        await page.fill('input#codeInput', 'VNM');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('code=VNM');
    });

    // US-008: entered code is preserved in input after filter
    test('entered code is retained in input field after filtering', async ({ page }) => {
        await page.fill('input#codeInput', 'VN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('input#codeInput')).toHaveValue('VN');
    });

    // CI-011: Invalid code (1 char) → CountryController returns error banner without calling API
    test('invalid code length shows error banner', async ({ page }) => {
        await page.fill('input#codeInput', 'X');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('.alert.alert-danger')).toBeVisible();
        await expect(page.locator('.alert.alert-danger')).toContainText('Invalid code');
        // Table must NOT appear when input is invalid
        await expect(page.locator('table.table')).not.toBeVisible();
    });

    // Clear button resets all filters and returns to /countries
    test('clear button removes all filters from URL', async ({ page }) => {
        await page.fill('input#codeInput', 'VN');
        await page.click('button[type="submit"]');
        await page.waitForLoadState('domcontentloaded');

        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/countries') && resp.status() === 200
            ),
            page.click('a.btn-outline-secondary[href="/countries"]'),
        ]);
        expect(page.url()).not.toContain('code=');
        expect(page.url()).not.toContain('continent=');
    });

    // QG-Sel-05: All navbar links render with correct hrefs
    test('navbar contains all five navigation links', async ({ page }) => {
        await expect(page.locator('a.nav-link[href="/"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/flights"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airports"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airlines"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/countries"]')).toBeVisible();
    });
});
