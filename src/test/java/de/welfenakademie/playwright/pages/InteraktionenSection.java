package de.welfenakademie.playwright.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Page-Object section for the "Interaktionen" area (counter and toggle).
 * <p>
 * Fluent API: action and expect methods return {@code this} for chaining.
 * </p>
 */
public class InteraktionenSection {

    private final Page page;

    /**
     * Creates the section for the given Playwright page.
     *
     * @param page the Playwright page
     */
    public InteraktionenSection(Page page) {
        this.page = page;
    }

    /**
     * Clicks the "+1" button to increment the counter.
     *
     * @return this section for fluent chaining
     */
    public InteraktionenSection clickIncrement() {
        page.getByTestId("btn-increment").click();
        return this;
    }

    /**
     * Clicks the "−1" button to decrement the counter.
     *
     * @return this section for fluent chaining
     */
    public InteraktionenSection clickDecrement() {
        page.getByTestId("btn-decrement").click();
        return this;
    }

    /**
     * Asserts that the counter display shows the expected value.
     *
     * @param expected the expected counter value (e.g. "0", "1", "2")
     * @return this section for fluent chaining
     */
    public InteraktionenSection expectCounterValue(String expected) {
        assertEquals(expected, getCounterValue(), "Zähler-Wert");
        return this;
    }

    /**
     * Returns the current counter value as displayed on the page.
     */
    public String getCounterValue() {
        return page.getByTestId("counter-value").textContent();
    }

    /**
     * Clicks the toggle button to show or hide the toggle content block.
     *
     * @return this section for fluent chaining
     */
    public InteraktionenSection clickToggle() {
        page.getByTestId("btn-toggle").click();
        return this;
    }

    /**
     * Asserts that the toggle content is currently hidden (CSS class contains "hidden").
     *
     * @return this section for fluent chaining
     */
    public InteraktionenSection expectToggleContentHidden() {
        assertTrue(isToggleContentHidden(), "Toggle-Inhalt sollte versteckt sein");
        return this;
    }

    /**
     * Asserts that the toggle content is currently visible.
     *
     * @return this section for fluent chaining
     */
    public InteraktionenSection expectToggleContentVisible() {
        assertFalse(isToggleContentHidden(), "Toggle-Inhalt sollte sichtbar sein");
        return this;
    }

    /**
     * Asserts that the toggle content text contains the given string.
     *
     * @param text the text that must appear in the toggle content
     * @return this section for fluent chaining
     */
    public InteraktionenSection expectToggleContentToContain(String text) {
        assertTrue(getToggleContentText().contains(text), "Toggle-Inhalt sollte enthalten: " + text);
        return this;
    }

    /**
     * Returns the locator for the toggle content div (the block that is shown/hidden).
     */
    public Locator getToggleContentLocator() {
        return page.getByTestId("toggle-content");
    }

    /**
     * Returns whether the toggle content is currently hidden (has CSS class "hidden").
     */
    public boolean isToggleContentHidden() {
        String cls = getToggleContentLocator().getAttribute("class");
        return cls != null && cls.contains("hidden");
    }

    /**
     * Returns the visible text of the toggle content block.
     */
    public String getToggleContentText() {
        return getToggleContentLocator().textContent();
    }
}
