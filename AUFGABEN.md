---
title: "Übung: Playwright Tests"
subtitle: "Termin 4 – Testwerkzeuge & GUI-Testing"
author: "Rainer Körner"
institute: "WelfenAkademie Braunschweig"
date: "Termin 4 - 19.02.2026"
geometry: margin=4.0cm
fontsize: 11pt
linestretch: 1.2
header-includes: |
  \usepackage[ngerman]{babel}
  \usepackage{fancyhdr}
  \usepackage{lastpage}
  \usepackage{tocloft}
  \pagestyle{fancy}
  \fancyhf{}
  \rhead{Automatisierung von Software und Systemtests}
  \lhead{WelfenAkademie Braunschweig}
  \cfoot{Seite \thepage\ von \pageref{LastPage}}
  \renewcommand{\headrulewidth}{0.4pt}
  \renewcommand{\footrulewidth}{0.4pt}
  \renewcommand{\contentsname}{Inhaltsverzeichnis}
  \renewcommand{\cftbeforesecskip}{0.6em}
  \renewcommand{\cftbeforesubsecskip}{0.4em}
toc-title: Inhaltsverzeichnis
---

# Playwright Lern-Website – Beschreibung & Aufgaben

**Repository:** [https://github.com/teggio/T4_Playwright](https://github.com/teggio/T4_Playwright)

## Kurzbeschreibung der Anwendung

Die **Playwright Lern-Website** ist eine einfache Single-Page-Webanwendung, die über einen lokalen Java-HTTP-Server ausgeliefert wird. Sie dient ausschließlich dazu, automatisierte GUI-Tests mit **Java** und **Playwright** zu üben. Die Oberfläche besteht aus einem gemeinsamen Header mit Navigation, vier inhaltlichen Bereichen (Sections) und einem Footer.

---

## Bestandteile und funktionale Anforderungen

### 1. Header & Navigation

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **Seitentitel** | Überschrift (h1) der Seite | Der Titel „Playwright Lern-Website“ ist sichtbar und entspricht dem erwarteten Text. |
| **Navigation** | Links zu den vier Sections | Jeder Link scrollt zur zugehörigen Section (Anker `#formular`, `#interaktionen`, `#liste`, `#server`). Die entsprechende Section ist danach sichtbar bzw. die URL enthält den Anker. |

### 2. Section: Formular (Kontaktformular)

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **Eingabefelder** | Name, E-Mail, Nachricht (Textarea) | Nutzer können Name, E-Mail und Nachricht eingeben. Name und E-Mail sind Pflichtfelder. |
| **Button „Absenden“** | Submit-Button | Beim Klick wird das Formular nicht wirklich abgeschickt; stattdessen erscheint unter dem Formular eine **Bestätigungsmeldung** (form-result). |
| **Ergebnisbereich** | Anzeige nach Absenden | Die Meldung ist sichtbar und enthält den eingegebenen Namen sowie die E-Mail-Adresse. |

### 3. Section: Interaktionen (Zähler & Toggle)

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **Zähler** | Anzeige eines numerischen Werts (Start: 0) | **+1** erhöht den Wert um 1, **−1** vermindert ihn um 1. Der angezeigte Wert entspricht der tatsächlichen Rechenoperation. |
| **Toggle-Button** | „Inhalt ein-/ausblenden“ | Ein Klick blendet einen Textblock ein, ein weiterer Klick blendet ihn wieder aus (CSS-Klasse `hidden`). Der Inhalt enthält den Text „ein- und ausgeblendet“. |

### 4. Section: Einkaufsliste

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **Eingabe + „Hinzufügen“** | Textfeld und Button | Eingegebener Text wird als neuer Listenpunkt hinzugefügt. Die Liste zeigt alle hinzugefügten Einträge. |
| **Liste** | Auflistung der Einträge | Jeder Eintrag erscheint in der Liste; pro Eintrag gibt es einen „Entfernen“-Button. Die Anzahl der Einträge entspricht der Anzahl der hinzugefügten Items. |

### 5. Section: Server-API

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **„Status laden“** | Button zum Abruf des Server-Status | Ein Klick ruft `GET /api/status` auf. Die Antwort (z. B. „Server läuft“ oder „ok“) wird in einem Bereich unter dem Button angezeigt. |
| **Nachricht senden** | Eingabefeld + „An Server senden“ | Der eingegebene Text wird per `POST /api/nachrichten` an den Server gesendet und gespeichert. |
| **„Nachrichten laden“** | Button zum Abruf der Nachrichten | Ein Klick ruft `GET /api/nachrichten` auf. Die gespeicherten Nachrichten werden in einer Liste angezeigt. Eine zuvor gesendete Nachricht erscheint nach dem Laden in dieser Liste. |

### 6. Footer

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **Footer-Text** | Absatz am unteren Seitenende | Der Text ist sichtbar und enthält das Wort „Playwright“. |

### 7. Backend: WebsiteServer

| Komponente | Beschreibung | Funktionale Anforderungen |
|------------|--------------|---------------------------|
| **Statische Dateien** | HTML, CSS, JS aus `website/` | Alle Anfragen an die Root-URL bzw. an Dateipfade werden mit den Inhalten aus dem Ordner `website/` beantwortet. |
| **REST-API** | Endpunkte unter `/api/` | Siehe Tabelle im README: `GET /api/status`, `GET /api/nachrichten`, `POST /api/nachrichten`. Die gespeicherten Nachrichten bleiben während der Laufzeit des Servers erhalten. |

---

## Technische Hinweise für die Tests

- Die Tests laufen gegen einen **laufenden WebsiteServer** (wird in den Testklassen per `@BeforeAll` gestartet).
- Alle relevanten UI-Elemente haben **`data-testid`**-Attribute; die Selektoren sollten über `page.getByTestId("...")` gebildet werden.
- Die genauen `data-testid`-Werte stehen in `website/index.html` (z. B. `page-title`, `input-name`, `btn-submit`, `counter-value`, `toggle-content`, `list-item`, `server-status`, `api-message-item` usw.).

---

# Aufgaben

---

## Aufgabe 1: UI-Tests schreiben (leere Methoden füllen)

**Ziel:** Die in `WebsiteTest.java` vorgegebenen leeren Testmethoden sollen so implementiert werden, dass sie die oben beschriebenen funktionalen Anforderungen prüfen.

**Ausgangslage:**

- In `WebsiteTest` gibt es eine Reihe von Testmethoden mit aussagekräftigen Namen (z. B. `shouldDisplayPageTitleOnHomePage`, `shouldSubmitContactFormAndShowConfirmation`).
- Pro Test stellt `@BeforeEach` eine **frische Playwright-Page** bereit, die bereits zur Start-URL des WebsiteServers navigiert ist (`page`).
- Die Methoden sind (bis auf eine Beispielimplementierung) **leer** und sollen von dir ausgefüllt werden.

**Vorgehen:**

1. **Eine** leere Testmethode auswählen und deren Namen sowie `@DisplayName` lesen, um das zu testende Szenario zu verstehen.
2. Mit der bereitgestellten **`page`** die passenden Aktionen ausführen (z. B. `page.getByTestId("...").fill(...)`, `.click()`).
3. Mit **JUnit-Assertions** (z. B. `assertTrue`, `assertEquals`) die erwarteten Zustände prüfen (Sichtbarkeit, Textinhalte, Anzahl von Elementen usw.).
4. An der **Beispielmethode** (z. B. Zähler-Test) orientieren: Nutzung von `getByTestId`, sinnvolle Assertions, keine unnötige Wartezeit.
5. Dies für **alle** vorgegebenen leeren Testmethoden wiederholen, sodass die beschriebenen funktionalen Anforderungen abgedeckt sind.

**Bewertungsrelevante Punkte:**

- Korrekte und stabile Verwendung von **`data-testid`**-Selektoren.
- Klare, passende Assertions zu den Anforderungen (z. B. Titeltext, Formularbestätigung, Zählerwert, Toggle-Sichtbarkeit, Listenlänge, Server-Status, API-Nachrichten).
- Tests laufen durch, sofern die Anwendung den Anforderungen entspricht.

---

## Aufgabe 2: Page-Object-Pattern und Tests mit Page Object

**Ziel:** Das **Page-Object-Pattern** anwenden und dieselben fachlichen Szenarien in einer **zweiten Testklasse** über Page-Object-Klassen abdecken (optional mit Fluent API).

**Ausgangslage:**

- Die Lern-Website ist in **vier inhaltliche Bereiche** unterteilt: Formular, Interaktionen, Einkaufsliste, Server-API.
- Es existieren bereits **Section-Klassen** (`FormularSection`, `InteraktionenSection`, `EinkaufslisteSection`, `ServerApiSection`) und eine **Hauptseiten-Klasse** (`PlaywrightLernWebsitePage`) im Paket `pages/`.
- Eine zweite Testklasse (z. B. `WebsiteWithPageObjectTest`) nutzt diese Page Objects und deckt dieselben Szenarien wie in Aufgabe 1 ab.

**Teilaufgabe 2a – Page Object verstehen und anwenden:**

1. Die bestehenden **Section-Klassen** und **PlaywrightLernWebsitePage** lesen und verstehen:
   - Welche Aktionen (z. B. `fillContactForm`, `clickIncrement`) und welche **Expect-**/Getter-Methoden (z. B. `expectResultToContain`, `getCounterValue`) es gibt.
   - Dass die Sections die **Selektoren** (z. B. `getByTestId`) kapseln und die Tests nur noch über Methodenaufrufe arbeiten.
2. In **WebsiteWithPageObjectTest** (oder einer von dir angelegten Testklasse) die **gleichen fachlichen Szenarien** wie in Aufgabe 1 abdecken – diesmal ausschließlich über Aufrufe auf dem Page Object bzw. den Sections (z. B. `lernPage.formularSection().fillContactForm(...).submitContactForm().expectResultToContain(...)`).
3. **Keine** direkten `page.getByTestId(...)`-Aufrufe in den Testmethoden; alle UI-Zugriffe laufen über die Page-Object-/Section-Methoden.

**Teilaufgabe 2b – Page Object erweitern (optional):**

1. Falls für ein Szenario noch **keine** passende Methode in der jeweiligen Section oder auf der Hauptseite existiert: Diese Methode **in der zugehörigen Section-Klasse** (oder in `PlaywrightLernWebsitePage`) ergänzen.
2. Die neue Methode **kurz in Javadoc** (englisch) beschreiben: Was macht die Methode? Parameter? Rückgabe bzw. Verhalten bei Fluent-API?
3. Den zugehörigen Test so anpassen, dass er die neue Methode nutzt und weiterhin als lesbare „Story“ formuliert ist (Fluent API wo vorhanden).

**Bewertungsrelevante Punkte:**

- Tests nutzen **ausschließlich** das Page-Object-Pattern (kein direkter Zugriff auf `page.getByTestId` in den Testmethoden).
- Die **gleichen funktionalen Anforderungen** wie in Aufgabe 1 werden über die Page-Object-Tests abgedeckt.
- Klare Zuordnung: Welcher Test welchen **Bereich** (Section) der Anwendung prüft.
- Optional: Sinnvolle Erweiterung des Page Objects (neue Methoden + Javadoc) und lesbare, flüssige Testformulierung (Fluent API).

---

## Abgabe & Hinweise

- **Abgabe:** Implementierter Code (gefüllte Testmethoden in `WebsiteTest`, ggf. angepasste/erweiterte Page Objects und Tests in `WebsiteWithPageObjectTest` bzw. eigener Testklasse).
- **Tests ausführen:** `mvn test` soll alle relevanten Tests erfolgreich durchlaufen lassen (WebsiteServer wird automatisch gestartet).
- **Musterlösung:** Im Repository können vollständige Implementierungen als Referenz vorhanden sein; die Aufgaben sollen eigenständig gelöst werden, um den Lerneffekt zu sichern.
