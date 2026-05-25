import { test, expect } from '@playwright/test';

// Selectors derived from airlines.html Thymeleaf template
// No filter form on this page — airlines page loads all airlines unconditionally
// th:if="${error}"              → .alert.alert-danger
// th:if="${airlines}"           → section containing h3 + table or empty state
// h3                            → "All Airlines" (hardcoded — no dynamic filter heading)
// th:if="${#lists.isEmpty(...)}"→ .alert.alert-info  "No airlines found."
// table.table-striped           → results table (3 cols: Name, IATA, ICAO)

test.describe('Airline Directory', () => {

    test.beforeEach(async ({ page }) => {
        await page.goto('/airlines', { waitUntil: 'domcontentloaded' });
    });

    // US-002 AC-002-1 — page loads with correct page heading
    test('page loads with Airline Directory heading', async ({ page }) => {
        await expect(page.locator('h2')).toContainText('Airline Directory');
    });

    // US-002: After load, page shows one of three states: table, empty, or error
    test('page shows result table, empty state, or error banner after load', async ({ page }) => {
        const hasTable = await page.locator('table.table-striped').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // US-002 AC-002-1 — "All Airlines" sub-heading shown when API responds
    test('All Airlines sub-heading shown when API responds successfully', async ({ page }) => {
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        if (!hasError) {
            await expect(page.locator('h3')).toContainText('All Airlines');
        }
    });

    // US-002: Table has correct column headers when airlines are returned
    test('result table has Name, IATA, and ICAO column headers', async ({ page }) => {
        const hasTable = await page.locator('table.table-striped').isVisible();
        if (hasTable) {
            await expect(page.locator('table.table-striped thead th').nth(0)).toContainText('Name');
            await expect(page.locator('table.table-striped thead th').nth(1)).toContainText('IATA');
            await expect(page.locator('table.table-striped thead th').nth(2)).toContainText('ICAO');
        }
    });

    // US-002: Table rows are present when airlines are returned (at least 1 airline)
    test('result table contains at least one airline row when data loads', async ({ page }) => {
        const hasTable = await page.locator('table.table-striped').isVisible();
        if (hasTable) {
            const rowCount = await page.locator('table.table-striped tbody tr').count();
            expect(rowCount).toBeGreaterThan(0);
        }
    });

    // US-002 AC-002-2 — empty state shown when API returns no airlines
    test('empty state alert shown when no airlines found', async ({ page }) => {
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        if (hasEmpty) {
            await expect(page.locator('.alert.alert-info')).toContainText('No airlines found');
        }
    });

    // QG-Sel-03: Error banner is non-empty when API failure occurs
    // AirlineController wraps errors via doOnError → sets "error" model attr → renders 200
    test('error banner is non-empty when displayed', async ({ page }) => {
        const errorLocator = page.locator('.alert.alert-danger');
        const isErrorVisible = await errorLocator.isVisible();
        if (isErrorVisible) {
            await expect(errorLocator).not.toBeEmpty();
        }
    });

    // US-002: No filter form present — airlines page is read-only directory
    test('page has no filter form', async ({ page }) => {
        await expect(page.locator('form')).not.toBeVisible();
    });

    // QG-Sel-04: N/A — airlines page has no filter URL parameters by design.
    // URL is always /airlines with no query params (verified below)
    test('URL remains /airlines with no unexpected query parameters', async ({ page }) => {
        expect(page.url()).toMatch(/\/airlines$/);
    });

    // QG-Sel-05: All navbar links present on the airlines page
    test('navbar contains all five navigation links', async ({ page }) => {
        await expect(page.locator('a.nav-link[href="/"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/flights"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airports"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airlines"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/countries"]')).toBeVisible();
    });
});
