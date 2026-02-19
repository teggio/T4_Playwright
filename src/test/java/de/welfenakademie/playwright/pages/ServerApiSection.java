package de.welfenakademie.playwright.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Page-Object section for the "Server-API" area (status and message list from the backend).
 * <p>
 * Fluent API: action and expect methods return {@code this} for chaining.
 * </p>
 */
public class ServerApiSection {

    private final Page page;

    /**
     * Creates the section for the given Playwright page.
     *
     * @param page the Playwright page
     */
    public ServerApiSection(Page page) {
        this.page = page;
    }

    /**
     * Clicks the "Status laden" button to fetch the server status from the API.
     *
     * @return this section for fluent chaining
     */
    public ServerApiSection clickLoadServerStatus() {
        page.getByTestId("btn-load-status").click();
        return this;
    }

    /**
     * Waits until the server status div is visible (after loading status).
     *
     * @return this section for fluent chaining
     */
    public ServerApiSection waitForServerStatusVisible() {
        page.getByTestId("server-status").waitFor(
            new com.microsoft.playwright.Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return this;
    }

    /**
     * Asserts that the displayed server status text contains the given string (or "ok").
     *
     * @param text the text that must appear in the status message (e.g. "Server läuft")
     * @return this section for fluent chaining
     */
    public ServerApiSection expectStatusToContain(String text) {
        String status = getServerStatusText();
        assertTrue(status.contains(text) || status.contains("ok"),
            "Server-Status sollte enthalten: " + text + ", war: " + status);
        return this;
    }

    /**
     * Returns the visible text of the server status area (after "Status laden" was clicked).
     */
    public String getServerStatusText() {
        return page.getByTestId("server-status").textContent();
    }

    /**
     * Fills the API message input with the given text (does not submit yet).
     *
     * @param text the message to send to the server
     * @return this section for fluent chaining
     */
    public ServerApiSection fillMessage(String text) {
        page.getByTestId("input-api-message").fill(text);
        return this;
    }

    /**
     * Clicks the "An Server senden" button to POST the message to the API.
     *
     * @return this section for fluent chaining
     */
    public ServerApiSection clickSendMessage() {
        page.getByTestId("btn-send-api-message").click();
        return this;
    }

    /**
     * Clicks the "Nachrichten laden" button to refresh the message list from the API.
     *
     * @return this section for fluent chaining
     */
    public ServerApiSection clickLoadMessages() {
        page.getByTestId("btn-load-messages").click();
        return this;
    }

    /**
     * Waits until at least one message item is visible in the API message list.
     *
     * @return this section for fluent chaining
     */
    public ServerApiSection waitForMessageItemVisible() {
        page.getByTestId("api-message-item").first().waitFor(
            new com.microsoft.playwright.Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return this;
    }

    /**
     * Asserts that there are at least {@code minCount} message list entries containing the given text.
     *
     * @param text     the text that must appear in the message (e.g. "Test von Playwright")
     * @param minCount minimum number of matching entries expected
     * @return this section for fluent chaining
     */
    public ServerApiSection expectMessageWithTextCountAtLeast(String text, int minCount) {
        int count = getMessageItemsWithTextCount(text);
        assertTrue(count >= minCount,
            "Erwartet mindestens " + minCount + " Nachricht(en) mit \"" + text + "\", gefunden: " + count);
        return this;
    }

    /**
     * Returns the number of message list entries that contain the given text.
     *
     * @param text the text to search for in each message item
     * @return count of matching list items
     */
    public int getMessageItemsWithTextCount(String text) {
        return page.getByTestId("api-message-item")
            .filter(new com.microsoft.playwright.Locator.FilterOptions().setHasText(text))
            .count();
    }
}
