package de.welfenakademie.playwright.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Page-Object section for the "Einkaufsliste" (shopping list) area.
 * <p>
 * Fluent API: action and expect methods return {@code this} for chaining.
 * </p>
 */
public class EinkaufslisteSection {

    private final Page page;

    /**
     * Creates the section for the given Playwright page.
     *
     * @param page the Playwright page
     */
    public EinkaufslisteSection(Page page) {
        this.page = page;
    }

    /**
     * Types the given text into the new-item input and clicks "Hinzufügen" to add it to the list.
     *
     * @param text the label for the new list entry
     * @return this section for fluent chaining
     */
    public EinkaufslisteSection addItem(String text) {
        page.getByTestId("input-new-item").fill(text);
        page.getByTestId("btn-add-item").click();
        return this;
    }

    /**
     * Asserts that the shopping list has exactly the expected number of items.
     *
     * @param expected the expected number of list entries
     * @return this section for fluent chaining
     */
    public EinkaufslisteSection expectItemCount(int expected) {
        assertEquals(expected, getItemCount(), "Anzahl Einträge in der Einkaufsliste");
        return this;
    }

    /**
     * Asserts that the first list item's text contains the given string.
     *
     * @param text the text that must appear in the first item
     * @return this section for fluent chaining
     */
    public EinkaufslisteSection expectFirstItemToContain(String text) {
        assertTrue(getFirstItemText().contains(text), "Erster Eintrag sollte enthalten: " + text);
        return this;
    }

    /**
     * Returns the locator for all list item elements in the shopping list.
     */
    public Locator getListItemsLocator() {
        return page.getByTestId("list-item");
    }

    /**
     * Returns the number of items currently in the shopping list.
     */
    public int getItemCount() {
        return getListItemsLocator().count();
    }

    /**
     * Returns the visible text of the first list item (including the "Entfernen" button text).
     */
    public String getFirstItemText() {
        return getListItemsLocator().first().textContent();
    }
}
