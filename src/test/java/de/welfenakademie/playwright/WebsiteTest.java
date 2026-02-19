package de.welfenakademie.playwright;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Beispiel-Tests für die Playwright Lern-Website.
 *
 * Dieses Repo ist ein Übungsrepo. Die Implementierungen hier sind die Musterlösung;
 * für die Übung können die Testmethoden geleert werden.
 *
 * Vor jedem Test: frischer Browser-Kontext + Page, Navigation zur Startseite.
 * Nach jedem Test: Kontext wird geschlossen (Video/Trace ggf. gespeichert).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WebsiteTest {

    private static WebsiteServer server;
    private static Playwright playwright;
    private static Browser browser;
    private BrowserContext context;
    private Page page;
    private String baseUrl;
    private String currentTestName;
    private static final boolean RECORD_VIDEO = "true".equalsIgnoreCase(System.getProperty("recordVideo", "false"));
    private static final boolean RECORD_TRACE = "true".equalsIgnoreCase(System.getProperty("recordTrace", "false"));

    @BeforeAll
    void setupPlaywright() throws IOException {
        server = new WebsiteServer(0);
        server.start();
        baseUrl = server.getBaseUrl();

        playwright = Playwright.create();
        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless", "true"));
        int slowMo = 0;
        try {
            slowMo = Integer.parseInt(System.getProperty("slowMo", "0"));
        } catch (NumberFormatException ignored) { }
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(headless);
        if (slowMo > 0) launchOptions.setSlowMo(slowMo);
        browser = playwright.chromium().launch(launchOptions);
    }

    @AfterAll
    void tearDownPlaywright() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
        if (server != null) server.stop();
    }

    @BeforeEach
    void openPage(TestInfo testInfo) {
        currentTestName = testInfo.getDisplayName().replaceAll("[^a-zA-Z0-9_-]", "_");
        Browser.NewContextOptions options = new Browser.NewContextOptions();
        if (RECORD_VIDEO) {
            options.setRecordVideoDir(Paths.get("target", "playwright-videos"));
        }
        context = browser.newContext(options);
        if (RECORD_TRACE) {
            context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        }
        page = context.newPage();
        page.navigate(baseUrl);
    }

    @AfterEach
    void closeContext() {
        if (context != null) {
            if (RECORD_TRACE) {
                Path tracePath = Paths.get("target", "playwright-traces", currentTestName + ".zip");
                try {
                    tracePath.getParent().toFile().mkdirs();
                    context.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
                } catch (Exception ignored) { }
            }
            context.close();
        }
    }

    @Test
    @DisplayName("Startseite zeigt den Titel")
    void shouldDisplayPageTitleOnHomePage() {
        Locator titel = page.getByTestId("page-title");
        assertTrue(titel.isVisible());
        assertEquals("Playwright Lern-Website", titel.textContent());
    }

    @Test
    @DisplayName("Formular absenden zeigt Bestätigung")
    void shouldSubmitContactFormAndShowConfirmation() {
        page.getByTestId("input-name").fill("Max Mustermann");
        page.getByTestId("input-email").fill("max@example.de");
        page.getByTestId("input-message").fill("Hallo!");
        page.getByTestId("btn-submit").click();

        Locator ergebnis = page.getByTestId("form-result");
        assertTrue(ergebnis.isVisible());
        assertTrue(ergebnis.textContent().contains("Max Mustermann"));
        assertTrue(ergebnis.textContent().contains("max@example.de"));
    }

    @Test
    @DisplayName("Beispiel: Zähler erhöht und vermindert sich korrekt")
    void shouldIncrementAndDecrementCounter() {
        Locator wert = page.getByTestId("counter-value");
        assertEquals("0", wert.textContent());

        page.getByTestId("btn-increment").click();
        page.getByTestId("btn-increment").click();
        assertEquals("2", wert.textContent());

        page.getByTestId("btn-decrement").click();
        assertEquals("1", wert.textContent());
    }

    @Test
    @DisplayName("Toggle blendet Inhalt ein und aus")
    void shouldToggleContentVisibility() {
        Locator inhalt = page.getByTestId("toggle-content");
        assertTrue(inhalt.getAttribute("class").contains("hidden"));

        page.getByTestId("btn-toggle").click();
        assertFalse(inhalt.getAttribute("class").contains("hidden"));
        assertTrue(inhalt.textContent().contains("ein- und ausgeblendet"));

        page.getByTestId("btn-toggle").click();
        assertTrue(inhalt.getAttribute("class").contains("hidden"));
    }

    @Test
    @DisplayName("Einkaufsliste erlaubt das Hinzufügen von Einträgen")
    void shouldAddItemsToShoppingList() {
        page.getByTestId("input-new-item").fill("Milch");
        page.getByTestId("btn-add-item").click();

        Locator eintraege = page.getByTestId("list-item");
        assertEquals(1, eintraege.count());
        assertTrue(eintraege.first().textContent().contains("Milch"));

        page.getByTestId("input-new-item").fill("Brot");
        page.getByTestId("btn-add-item").click();
        assertEquals(2, eintraege.count());
    }

    @Test
    @DisplayName("Navigation springt zum Formular")
    void shouldNavigateToFormSectionViaNavLink() {
        page.getByTestId("nav-formular").click();
        assertTrue(page.url().contains("#formular") || page.locator("#formular").isVisible());
        assertTrue(page.getByTestId("contact-form").isVisible());
    }

    @Test
    @DisplayName("Footer-Text ist sichtbar")
    void shouldDisplayFooterText() {
        Locator footer = page.getByTestId("footer-text");
        assertTrue(footer.isVisible());
        assertTrue(footer.textContent().contains("Playwright"));
    }

    @Test
    @DisplayName("Server-API Status laden zeigt Server-Nachricht")
    void shouldLoadServerStatusFromApiSection() {
        page.getByTestId("nav-server").click();
        page.getByTestId("btn-load-status").click();
        page.getByTestId("server-status").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        Locator status = page.getByTestId("server-status");
        assertTrue(status.textContent().contains("Server läuft") || status.textContent().contains("ok"));
    }

    @Test
    @DisplayName("Server-API Nachricht senden und anschließend in Liste sichtbar")
    void shouldSendApiMessageAndSeeItInMessageList() {
        page.getByTestId("nav-server").click();
        page.getByTestId("input-api-message").fill("Test von Playwright");
        page.getByTestId("btn-send-api-message").click();
        page.getByTestId("btn-load-messages").click();
        page.getByTestId("api-message-item").first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        Locator ourMessage = page.getByTestId("api-message-item").filter(new Locator.FilterOptions().setHasText("Test von Playwright"));
        assertTrue(ourMessage.count() >= 1);
    }
}
