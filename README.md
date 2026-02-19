# Playwright Lernprojekt – GUI-Tests mit Java

Dieses Repository unterstützt Studenten beim Einstieg in **automatisierte GUI-Tests** mit **Java** und **Playwright**.

## Inhalt

- **`website/`** – Eine einfache HTML-Website mit Formular, Zähler, Toggle, Einkaufsliste und **Server-API-Bereich** zum Üben von Tests
- **`src/main/java/.../WebsiteServer.java`** – Einfacher HTTP-Server, der die Website ausliefert und eine kleine REST-API bereitstellt (für einfache Dynamik)
- **`src/test/java/`** – JUnit-5-Tests mit dem Playwright-Java-API

## Voraussetzungen

- **Java 17** (oder höher)
- **Maven 3.6+**

## Schnellstart

### 1. Playwright-Browser installieren

Einmalig die Browser (z. B. Chromium) für Playwright installieren:

```bash
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install"
```

Optional nur Chromium:

```bash
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

### 2. Website mit Server ansehen (optional)

Die Website wird von einem kleinen **Java-HTTP-Server** ausgeliefert. So kannst du sie inkl. API im Browser testen:

```bash
mvn clean compile exec:java -Dexec.mainClass=de.welfenakademie.playwright.WebsiteServer
```

Standard-URL: **http://localhost:8765**

**Port schon belegt?** (`Address already in use`) – Server auf anderem Port starten:

```bash
mvn clean compile exec:java -Dexec.mainClass=de.welfenakademie.playwright.WebsiteServer -Dexec.args="8766"
```

Dann im Browser **http://localhost:8766** öffnen. Oder den alten Prozess beenden: `lsof -ti:8765 | xargs kill`

> **Hinweis:** Bei „Unresolved compilation problem“ zuerst `mvn clean compile` ausführen, danach den Befehl erneut ausführen.

Der Server liefert die statischen Dateien aus `website/` und stellt eine einfache API bereit:

| Endpoint | Methode | Beschreibung |
|----------|---------|--------------|
| `/api/status` | GET | Liefert `{"status":"ok","message":"Server läuft"}` |
| `/api/nachrichten` | GET | Liefert alle gespeicherten Nachrichten (JSON-Array) |
| `/api/nachrichten` | POST | Body = eine Nachricht (Text), wird gespeichert |

Im Bereich **„Server-API“** auf der Website kannst du Status laden, Nachrichten senden und die Liste laden – ideal, um dynamisches Verhalten zu testen oder eigene API-Endpunkte in `WebsiteServer.java` zu ergänzen.

### 3. Tests ausführen

```bash
mvn test
```

In `WebsiteTest` ist aktuell **ein** Test als Beispiel vollständig implementiert (Zähler-Interaktion). Die übrigen Tests sind bewusst leer (TODO), damit Studenten sie selbst implementieren können.

## Projektstruktur

```
T4_Playwright/
├── website/
│   ├── index.html    # Startseite (Formular, Zähler, Liste, Server-API)
│   ├── style.css
│   └── app.js
├── src/main/java/de/welfenakademie/playwright/
│   └── WebsiteServer.java   # HTTP-Server + einfache REST-API
├── src/test/java/de/welfenakademie/playwright/
│   ├── WebsiteTest.java              # Tests direkt mit page (Übung + Musterlösung)
│   ├── WebsiteWithPageObjectTest.java # dieselben Szenarien über Page Object
│   └── pages/
│       ├── PlaywrightLernWebsitePage.java  # Page Object (Header/Nav/Footer + 4 Sections)
│       ├── FormularSection.java            # Section: Kontaktformular
│       ├── InteraktionenSection.java       # Section: Zähler + Toggle
│       ├── EinkaufslisteSection.java       # Section: Einkaufsliste
│       └── ServerApiSection.java           # Section: Server-API
├── pom.xml
└── README.md
```

## Was du in den Tests lernst

- **Seite öffnen** mit `page.navigate(...)` (gegen echten HTTP-Server)
- **Elemente finden** mit `getByTestId(...)` (empfohlen: `data-testid` in HTML)
- **Eingaben** mit `fill()` und `click()`
- **Assertions** mit JUnit (`assertEquals`, `assertTrue` usw.)
- **Sichtbarkeit** mit `isVisible()`
- **Dynamik/API** testen (z. B. „Status laden“, Nachrichten senden/laden im Bereich Server-API)

## Eigene Tests schreiben

In `WebsiteTest.java` sind (bis auf 1 Beispiel) bewusst **leere Testmethoden** enthalten, die Studenten ausfüllen sollen.

Empfehlung für gute Testnamen:

- **Methode**: `should<Erwartung><UnterBedingung>()` (macht die Intention sofort klar)
- **@DisplayName**: lesbarer Satz (für Test-Reports)

Vorgehen:

1. Nimm dir eine leere TODO-Methode in `WebsiteTest.java` und implementiere sie.
2. **`@BeforeEach`** öffnet pro Test einen neuen Kontext und navigiert zur Startseite – in jeder Testmethode steht dir **`page`** bereits zur Verfügung.
3. **`@AfterEach`** schließt den Kontext (und speichert ggf. Video/Trace). Du musst kein eigenes Setup/Teardown schreiben.
4. Orientiere dich am Beispiel `shouldIncrementAndDecrementCounter()` (nur die eigentlichen Aktionen und Assertions).
5. Nutze `data-testid`-Attribute in der Website, um stabile Selektoren zu verwenden.

Mini-Beispiel (Selektoren + Assertion):

```java
@Test
void meinTest() {
    page.getByTestId("input-name").fill("Test");
    page.getByTestId("btn-submit").click();
    assertTrue(page.getByTestId("form-result").isVisible());
}
```

## Page-Object-Pattern (Musterlösung zum Vergleichen)

Zusätzlich zu den „rohen“ Tests in **`WebsiteTest.java`** gibt es dieselben Szenarien über ein **Page-Object-Pattern mit 4 Section-Klassen**:

- **`PlaywrightLernWebsitePage`** – Hauptseite mit Header, Navigation, Footer und Zugriff auf die 4 Sections.
- **4 Section-Klassen** (eine pro Bereich der Website):
  - **`FormularSection`** – Kontaktformular (Ausfüllen, Absenden, Ergebnis).
  - **`InteraktionenSection`** – Zähler und Toggle.
  - **`EinkaufslisteSection`** – Einträge hinzufügen, Liste auslesen.
  - **`ServerApiSection`** – Status laden, Nachrichten senden/laden.
- **`WebsiteWithPageObjectTest`** – nutzt eine **Fluent API**: Aktionen und `expect*`-Methoden geben `this` zurück, die Tests lesen sich wie eine Story, z. B.  
  `lernPage.formularSection().fillContactForm(...).submitContactForm().expectResultToContain("Max")`  
  oder  
  `lernPage.interaktionenSection().expectCounterValue("0").clickIncrement().clickIncrement().expectCounterValue("2")`.

So ist klar zugeordnet, welcher Test welchen Bereich anspricht; Änderungen am UI landen in der passenden Section-Klasse. Beide Testklassen werden mit `mvn test` ausgeführt.

## Tests mit sichtbarem Browser (Headful)

Damit der Browser beim Testen sichtbar ist:

```bash
mvn test -Dheadless=false
```

Der Browser öffnet sich dann für jeden Test; Standard ist weiterhin headless (unsichtbar).

**Tests verlangsamen** (z. B. für Videos oder zum Zuschauen): Verzögerung in Millisekunden zwischen den Aktionen setzen:

```bash
mvn test -Dheadless=false -DslowMo=300
```

`-DslowMo=300` = 300 ms pro Aktion; typisch sind 200–500.

## Tests aufzeichnen (Video oder Trace)

**Video:** Jeden Test als Video speichern (z. B. zum Zeigen oder Debuggen):

```bash
mvn test -DrecordVideo=true
```

Videos landen in **`target/playwright-videos/`** (ein Video pro Test).

**Trace:** Detaillierte Aufzeichnung (Schritte, Screenshots, DOM-Snapshots) zum späteren Anschauen im Playwright Trace Viewer:

```bash
mvn test -DrecordTrace=true
```

Traces in **`target/playwright-traces/`** (eine `.zip` pro Test). Anschauen z. B. mit:

```bash
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="show-trace target/playwright-traces/CounterExample.zip"
```

Oder die ZIP auf [trace.playwright.dev](https://trace.playwright.dev) hochladen.

Kombination mit sichtbarem Browser und langsamer Geschwindigkeit:

```bash
mvn test -Dheadless=false -DrecordVideo=true -DslowMo=600
```

## Eigene API / mehr Dynamik

Die Logik des Servers steht in **`WebsiteServer.java`** (JDK `HttpServer`, keine Extra-Dependencies). Du kannst dort:

- weitere **GET-/POST-Endpunkte** unter `/api/...` anlegen,
- einfache **Logik** (z. B. Zähler, Speicher) implementieren,
- die **Website** in `website/` so anpassen, dass sie diese Endpunkte aufruft (z. B. per `fetch()` in `app.js`).

Die bestehenden Tests zeigen, wie du die Anzeige nach API-Aufrufen prüfst (z. B. `serverStatusLaden`, `serverNachrichtSendenUndLaden`).

## Weitere Infos

- [Playwright für Java – Dokumentation](https://playwright.dev/java/)
- [Playwright Java – API](https://playwright.dev/java/docs/api/class-playwright)

Viel Erfolg beim Lernen!
