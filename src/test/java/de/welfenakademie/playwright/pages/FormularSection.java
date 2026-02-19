package de.welfenakademie.playwright.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Page-Object section for the "Formular" (contact form) area.
 * <p>
 * Fluent API: action and expect methods return {@code this} for chaining.
 * </p>
 */
public class FormularSection {

    private final Page page;

    /**
     * Creates the section for the given Playwright page.
     *
     * @param page the Playwright page
     */
    public FormularSection(Page page) {
        this.page = page;
    }

    /**
     * Fills the contact form fields (name, email, message) and returns this section for chaining.
     *
     * @param name    value for the name field
     * @param email   value for the email field
     * @param message value for the message textarea
     * @return this section for fluent chaining
     */
    public FormularSection fillContactForm(String name, String email, String message) {
        page.getByTestId("input-name").fill(name);
        page.getByTestId("input-email").fill(email);
        page.getByTestId("input-message").fill(message);
        return this;
    }

    /**
     * Clicks the form submit button. The result message is shown below the form after submit.
     *
     * @return this section for fluent chaining
     */
    public FormularSection submitContactForm() {
        page.getByTestId("btn-submit").click();
        return this;
    }

    /**
     * Asserts that the form result area (confirmation message) is visible.
     *
     * @return this section for fluent chaining
     */
    public FormularSection expectResultVisible() {
        assertTrue(getFormResultLocator().isVisible(), "Formular-Ergebnis sollte sichtbar sein");
        return this;
    }

    /**
     * Asserts that the form result text contains the given string.
     *
     * @param text the text that must appear in the result message
     * @return this section for fluent chaining
     */
    public FormularSection expectResultToContain(String text) {
        assertTrue(getFormResultText().contains(text), "Formular-Ergebnis sollte enthalten: " + text);
        return this;
    }

    /**
     * Returns the locator for the form result/confirmation div (shown after submit).
     */
    public Locator getFormResultLocator() {
        return page.getByTestId("form-result");
    }

    /**
     * Returns the visible text of the form result message.
     */
    public String getFormResultText() {
        return getFormResultLocator().textContent();
    }

    /**
     * Returns whether the contact form element is visible (e.g. after clicking the form nav link).
     */
    public boolean isVisible() {
        return page.getByTestId("contact-form").isVisible();
    }
}
