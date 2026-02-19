package de.welfenakademie.playwright.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Page Object for the Playwright learning website (fluent API).
 * <p>
 * The page is split into 4 sections; header, navigation and footer are handled here.
 * Fluent methods return {@code this} so tests can be written as readable "stories".
 * </p>
 */
public class PlaywrightLernWebsitePage {

    private final Page page;
    private final FormularSection formularSection;
    private final InteraktionenSection interaktionenSection;
    private final EinkaufslisteSection einkaufslisteSection;
    private final ServerApiSection serverApiSection;

    /**
     * Creates the page object for the given Playwright page.
     *
     * @param page the Playwright page (already navigated to the learning website)
     */
    public PlaywrightLernWebsitePage(Page page) {
        this.page = page;
        this.formularSection = new FormularSection(page);
        this.interaktionenSection = new InteraktionenSection(page);
        this.einkaufslisteSection = new EinkaufslisteSection(page);
        this.serverApiSection = new ServerApiSection(page);
    }

    /**
     * Clicks the "Formular" navigation link to scroll to the contact form section.
     *
     * @return this page for fluent chaining
     */
    public PlaywrightLernWebsitePage clickNavFormular() {
        page.getByTestId("nav-formular").click();
        return this;
    }

    /**
     * Clicks the "Server-API" navigation link to scroll to the server API section.
     *
     * @return this page for fluent chaining
     */
    public PlaywrightLernWebsitePage clickNavServer() {
        page.getByTestId("nav-server").click();
        return this;
    }

    /**
     * Asserts that the main page title (h1) is visible.
     *
     * @return this page for fluent chaining
     */
    public PlaywrightLernWebsitePage expectPageTitleVisible() {
        assertTrue(getPageTitleLocator().isVisible(), "Seitentitel sollte sichtbar sein");
        return this;
    }

    /**
     * Asserts that the main page title text equals the expected value.
     *
     * @param expected the expected title text
     * @return this page for fluent chaining
     */
    public PlaywrightLernWebsitePage expectPageTitle(String expected) {
        assertEquals(expected, getPageTitleText(), "Seitentitel");
        return this;
    }

    /**
     * Asserts that the footer text contains the given string.
     *
     * @param text the text that must appear in the footer
     * @return this page for fluent chaining
     */
    public PlaywrightLernWebsitePage expectFooterToContain(String text) {
        assertTrue(getFooterText().contains(text), "Footer sollte enthalten: " + text);
        return this;
    }

    /**
     * Asserts that the form section is visible (e.g. after clicking the form nav link).
     *
     * @return this page for fluent chaining
     */
    public PlaywrightLernWebsitePage expectFormSectionVisible() {
        assertTrue(formularSection.isVisible() || getCurrentUrl().contains("#formular"),
            "Formular-Bereich sollte sichtbar sein");
        return this;
    }

    /**
     * Returns the locator for the main page title (h1).
     */
    public Locator getPageTitleLocator() {
        return page.getByTestId("page-title");
    }

    /**
     * Returns the visible text of the main page title.
     */
    public String getPageTitleText() {
        return getPageTitleLocator().textContent();
    }

    /**
     * Returns the current browser URL.
     */
    public String getCurrentUrl() {
        return page.url();
    }

    /**
     * Returns whether the URL contains the form section anchor (#formular).
     */
    public boolean isFormAnchorInUrl() {
        return getCurrentUrl().contains("#formular");
    }

    /**
     * Returns the locator for the footer text element.
     */
    public Locator getFooterLocator() {
        return page.getByTestId("footer-text");
    }

    /**
     * Returns the visible text of the footer.
     */
    public String getFooterText() {
        return getFooterLocator().textContent();
    }

    /**
     * Returns the section object for the contact form (Formular) area.
     */
    public FormularSection formularSection() {
        return formularSection;
    }

    /**
     * Returns the section object for the interactions area (counter and toggle).
     */
    public InteraktionenSection interaktionenSection() {
        return interaktionenSection;
    }

    /**
     * Returns the section object for the shopping list (Einkaufsliste) area.
     */
    public EinkaufslisteSection einkaufslisteSection() {
        return einkaufslisteSection;
    }

    /**
     * Returns the section object for the Server-API area.
     */
    public ServerApiSection serverApiSection() {
        return serverApiSection;
    }
}
