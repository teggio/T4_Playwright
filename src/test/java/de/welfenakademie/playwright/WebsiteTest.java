package de.welfenakademie.playwright;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Beispiel-Tests für die Playwright Lern-Website.
 *
 * Dieses Repo ist ein Übungsrepo: Bis auf EINEN Beispiel-Test (Zähler-Interaktion)
 * sind die Tests absichtlich leer, damit Studenten sie selbst implementieren können.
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
    @DisplayName("TODO: Startseite zeigt den Titel")
    void shouldDisplayPageTitleOnHomePage() {}

    @Test
    @DisplayName("TODO: Formular absenden zeigt Bestätigung")
    void shouldSubmitContactFormAndShowConfirmation() {}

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
    @DisplayName("TODO: Toggle blendet Inhalt ein und aus")
    void shouldToggleContentVisibility() {}

    @Test
    @DisplayName("TODO: Einkaufsliste erlaubt das Hinzufügen von Einträgen")
    void shouldAddItemsToShoppingList() {}

    @Test
    @DisplayName("TODO: Navigation springt zum Formular")
    void shouldNavigateToFormSectionViaNavLink() {}

    @Test
    @DisplayName("TODO: Footer-Text ist sichtbar")
    void shouldDisplayFooterText() {}

    @Test
    @DisplayName("TODO: Server-API Status laden zeigt Server-Nachricht")
    void shouldLoadServerStatusFromApiSection() {}

    @Test
    @DisplayName("TODO: Server-API Nachricht senden und anschließend in Liste sichtbar")
    void shouldSendApiMessageAndSeeItInMessageList() {}
}
