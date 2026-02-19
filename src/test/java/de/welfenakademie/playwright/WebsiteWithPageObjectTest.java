package de.welfenakademie.playwright;

import com.microsoft.playwright.*;
import de.welfenakademie.playwright.pages.PlaywrightLernWebsitePage;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Dieselben Szenarien wie in {@link WebsiteTest}, über Page Object mit Fluent API.
 *
 * Die Tests lesen sich als „Story“: Aktionen und Erwartungen werden verkettet,
 * z. B. {@code lernPage.formularSection().fillContactForm(...).submitContactForm().expectResultToContain(...)}.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WebsiteWithPageObjectTest {

    private static WebsiteServer server;
    private static Playwright playwright;
    private static Browser browser;
    private BrowserContext context;
    private Page page;
    private PlaywrightLernWebsitePage lernPage;
    private String currentTestName;
    private static final boolean RECORD_VIDEO = "true".equalsIgnoreCase(System.getProperty("recordVideo", "false"));
    private static final boolean RECORD_TRACE = "true".equalsIgnoreCase(System.getProperty("recordTrace", "false"));

    @BeforeAll
    void setupPlaywright() throws IOException {
        server = new WebsiteServer(0);
        server.start();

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
        page.navigate(server.getBaseUrl());
        lernPage = new PlaywrightLernWebsitePage(page);
    }

    @AfterEach
    void closeContext() {
        if (context != null) {
            if (RECORD_TRACE) {
                Path tracePath = Paths.get("target", "playwright-traces", "PO_" + currentTestName + ".zip");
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
        lernPage
            .expectPageTitleVisible()
            .expectPageTitle("Playwright Lern-Website");
    }

    @Test
    @DisplayName("Formular absenden zeigt Bestätigung")
    void shouldSubmitContactFormAndShowConfirmation() {
        lernPage.formularSection()
            .fillContactForm("Max Mustermann", "max@example.de", "Hallo!")
            .submitContactForm()
            .expectResultVisible()
            .expectResultToContain("Max Mustermann")
            .expectResultToContain("max@example.de");
    }

    @Test
    @DisplayName("Beispiel: Zähler erhöht und vermindert sich korrekt")
    void shouldIncrementAndDecrementCounter() {
        lernPage.interaktionenSection()
            .expectCounterValue("0")
            .clickIncrement()
            .clickIncrement()
            .expectCounterValue("2")
            .clickDecrement()
            .expectCounterValue("1");
    }

    @Test
    @DisplayName("Toggle blendet Inhalt ein und aus")
    void shouldToggleContentVisibility() {
        lernPage.interaktionenSection()
            .expectToggleContentHidden()
            .clickToggle()
            .expectToggleContentVisible()
            .expectToggleContentToContain("ein- und ausgeblendet")
            .clickToggle()
            .expectToggleContentHidden();
    }

    @Test
    @DisplayName("Einkaufsliste erlaubt das Hinzufügen von Einträgen")
    void shouldAddItemsToShoppingList() {
        lernPage.einkaufslisteSection()
            .addItem("Milch")
            .expectItemCount(1)
            .expectFirstItemToContain("Milch")
            .addItem("Brot")
            .expectItemCount(2);
    }

    @Test
    @DisplayName("Navigation springt zum Formular")
    void shouldNavigateToFormSectionViaNavLink() {
        lernPage
            .clickNavFormular()
            .expectFormSectionVisible();
    }

    @Test
    @DisplayName("Footer-Text ist sichtbar")
    void shouldDisplayFooterText() {
        lernPage.expectFooterToContain("Playwright");
    }

    @Test
    @DisplayName("Server-API Status laden zeigt Server-Nachricht")
    void shouldLoadServerStatusFromApiSection() {
        lernPage
            .clickNavServer();
        lernPage.serverApiSection()
            .clickLoadServerStatus()
            .waitForServerStatusVisible()
            .expectStatusToContain("Server läuft");
    }

    @Test
    @DisplayName("Server-API Nachricht senden und anschließend in Liste sichtbar")
    void shouldSendApiMessageAndSeeItInMessageList() {
        lernPage.clickNavServer();
        lernPage.serverApiSection()
            .fillMessage("Test von Playwright")
            .clickSendMessage()
            .clickLoadMessages()
            .waitForMessageItemVisible()
            .expectMessageWithTextCountAtLeast("Test von Playwright", 1);
    }
}
