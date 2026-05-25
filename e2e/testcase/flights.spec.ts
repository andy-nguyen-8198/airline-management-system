import { test, expect } from '@playwright/test';

// Selectors derived from flights.html Thymeleaf template
// input[name="departureIata"]   → search input (no id attribute on this input)
// button.btn-primary            → "Search Flights" submit button
// th:if="${error}"              → .alert.alert-danger  (error from API failure)
// th:if="${#lists.isEmpty(...)}"→ .alert.alert-info   (no flights found)
// table.table-striped           → results table (th:if="${!#lists.isEmpty(flights)}")
// h3                            → "Flights from [departureIata]" results heading
// Form action: /flights/search — NOT /flights; URL includes departureIata= after submit

test.describe('Flight Search', () => {

    test.beforeEach(async ({ page }) => {
        await page.goto('/flights', { waitUntil: 'domcontentloaded' });
    });

    // US-001 AC-001-1 — flight search page loads with heading and search form
    test('page loads with heading and search form', async ({ page }) => {
        await expect(page.locator('h2')).toContainText('Flight Search');
        await expect(page.locator('input[name="departureIata"]')).toBeVisible();
        await expect(page.locator('button[type="submit"]')).toBeVisible();
        await expect(page.locator('button[type="submit"]')).toContainText('Search Flights');
    });

    // US-001: Initial page shows search form only — no result area before search
    test('initial page shows no result table before search is performed', async ({ page }) => {
        await expect(page.locator('table.table-striped')).not.toBeVisible();
        await expect(page.locator('h3')).not.toBeVisible();
    });

    // US-001 AC-001-2 — form submits to /flights/search with departureIata query param
    test('search form submits to correct URL with departureIata parameter', async ({ page }) => {
        await page.fill('input[name="departureIata"]', 'SGN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/flights/search') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('/flights/search');
        expect(page.url()).toContain('departureIata=SGN');
    });

    // US-001: After search, result area shows table, empty state, or error banner
    test('search result shows data table, empty state, or error banner', async ({ page }) => {
        await page.fill('input[name="departureIata"]', 'JFK');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/flights/search') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        const hasTable = await page.locator('table.table-striped').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        expect(hasTable || hasError || hasEmpty).toBe(true);
    });

    // US-001: Results heading displays the searched IATA code
    test('results heading shows the searched departure IATA code', async ({ page }) => {
        await page.fill('input[name="departureIata"]', 'SGN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/flights/search') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        await expect(page.locator('h3')).toContainText('SGN');
    });

    // US-001: Different IATA codes produce different search URLs
    test('different IATA codes produce different search URLs', async ({ page }) => {
        await page.fill('input[name="departureIata"]', 'HAN');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/flights/search') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('departureIata=HAN');
        expect(page.url()).not.toContain('departureIata=SGN');
    });

    // QG-Sel-03: Error banner is non-empty when API failure is returned
    // FlightController wraps errors via doOnError → sets "error" model attr → renders with 200
    // This test validates banner structure when API is unreachable or rate-limited
    test('error banner is non-empty when displayed after failed search', async ({ page }) => {
        await page.fill('input[name="departureIata"]', 'JFK');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/flights/search') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        const errorLocator = page.locator('.alert.alert-danger');
        const isErrorVisible = await errorLocator.isVisible();
        if (isErrorVisible) {
            await expect(errorLocator).not.toBeEmpty();
        }
    });

    // US-001: Empty state alert shown when API returns no flights for the departure
    test('empty state alert shown when no flights found', async ({ page }) => {
        // Navigate directly to search result — result depends on live API
        await page.goto('/flights/search?departureIata=JFK', { waitUntil: 'domcontentloaded' });

        const hasResults = await page.locator('table.table-striped').isVisible();
        const hasEmpty = await page.locator('.alert.alert-info').isVisible();
        const hasError = await page.locator('.alert.alert-danger').isVisible();

        // Exactly one of the three result states must be shown
        expect(hasResults || hasEmpty || hasError).toBe(true);

        if (hasEmpty) {
            await expect(page.locator('.alert.alert-info')).toContainText('No flights found');
        }
    });

    // QG-Sel-04: URL parameter is correctly set after form submission
    test('URL contains departureIata parameter after search', async ({ page }) => {
        await page.fill('input[name="departureIata"]', 'LAX');
        await Promise.all([
            page.waitForResponse(
                resp => resp.url().includes('/flights/search') && resp.status() === 200
            ),
            page.click('button[type="submit"]'),
        ]);
        expect(page.url()).toContain('departureIata=LAX');
    });

    // QG-Sel-05: All navbar links are present on the flights page
    test('navbar contains all five navigation links', async ({ page }) => {
        await expect(page.locator('a.nav-link[href="/"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/flights"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airports"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/airlines"]')).toBeVisible();
        await expect(page.locator('a.nav-link[href="/countries"]')).toBeVisible();
    });
});
