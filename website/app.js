// Formular: Absenden verhindern, stattdessen Ergebnis anzeigen
document.getElementById('kontakt-formular').addEventListener('submit', function (e) {
  e.preventDefault();
  const name = document.getElementById('name').value;
  const email = document.getElementById('email').value;
  const ergebnis = document.getElementById('formular-ergebnis');
  ergebnis.textContent = 'Gesendet: ' + name + ' (' + email + ')';
  ergebnis.hidden = false;
});

// Zähler
let zaehler = 0;
const zaehlerWert = document.getElementById('zaehler-wert');

document.getElementById('btn-erhoehen').addEventListener('click', function () {
  zaehler += 1;
  zaehlerWert.textContent = zaehler;
});

document.getElementById('btn-vermindern').addEventListener('click', function () {
  zaehler -= 1;
  zaehlerWert.textContent = zaehler;
});

// Ein-/Ausblenden
document.getElementById('btn-toggle').addEventListener('click', function () {
  const inhalt = document.getElementById('toggle-inhalt');
  inhalt.classList.toggle('hidden');
});

// Einkaufsliste
const liste = document.getElementById('einkaufsliste');
const inputNeuerEintrag = document.getElementById('neuer-eintrag');

document.getElementById('btn-hinzufuegen').addEventListener('click', function () {
  const text = inputNeuerEintrag.value.trim();
  if (!text) return;
  const li = document.createElement('li');
  li.setAttribute('data-testid', 'list-item');
  li.innerHTML = '<span>' + text + '</span><button type="button" data-testid="btn-remove-item">Entfernen</button>';
  li.querySelector('button').addEventListener('click', function () {
    li.remove();
  });
  liste.appendChild(li);
  inputNeuerEintrag.value = '';
});

inputNeuerEintrag.addEventListener('keypress', function (e) {
  if (e.key === 'Enter') {
    document.getElementById('btn-hinzufuegen').click();
  }
});

// Server-API (relativ zur aktuellen Origin – funktioniert mit dem lokalen WebsiteServer)
document.getElementById('btn-status').addEventListener('click', function () {
  const statusDiv = document.getElementById('server-status');
  statusDiv.hidden = true;
  fetch('/api/status')
    .then(function (r) { return r.json(); })
    .then(function (data) {
      statusDiv.textContent = data.message || data.status || 'OK';
      statusDiv.hidden = false;
    })
    .catch(function () {
      statusDiv.textContent = 'Fehler: Server nicht erreichbar (WebsiteServer starten?)';
      statusDiv.hidden = false;
    });
});

document.getElementById('btn-nachricht-senden').addEventListener('click', function () {
  const input = document.getElementById('api-nachricht');
  const text = input.value.trim();
  if (!text) return;
  fetch('/api/nachrichten', {
    method: 'POST',
    headers: { 'Content-Type': 'text/plain; charset=UTF-8' },
    body: text
  })
    .then(function () { input.value = ''; })
    .then(function () { document.getElementById('btn-nachrichten-laden').click(); })
    .catch(function () {});
});

document.getElementById('btn-nachrichten-laden').addEventListener('click', function () {
  const ul = document.getElementById('api-nachrichten-liste');
  ul.innerHTML = '';
  fetch('/api/nachrichten')
    .then(function (r) { return r.json(); })
    .then(function (arr) {
      arr.forEach(function (msg) {
        const li = document.createElement('li');
        li.setAttribute('data-testid', 'api-message-item');
        li.textContent = msg;
        ul.appendChild(li);
      });
    })
    .catch(function () {});
});
