const EVENT_API_URL = "http://localhost:8080/api/events";
const BOOKING_API_URL = "http://localhost:8081/api/bookings";

const messaggioEl = document.getElementById("messaggio");
const operatoreUsernameEl = document.getElementById("operatore-username");
const operatorePasswordEl = document.getElementById("operatore-password");
const listaEventiEl = document.getElementById("lista-eventi");
const formPrenotazioneEl = document.getElementById("form-prenotazione");
const selectEventoPrenotazioneEl = document.getElementById("prenotazione-evento");
const formCreaEventoEl = document.getElementById("form-crea-evento");
const selectFiltroPrenotazioniEl = document.getElementById("filtro-prenotazioni-evento");
const listaPrenotazioniEl = document.getElementById("lista-prenotazioni");

let eventiCache = [];
let conteggiPrenotazioni = {};

function mostraMessaggio(testo, tipo) {
    messaggioEl.textContent = testo;
    messaggioEl.className = tipo === "ok" ? "ok" : "errore";
    messaggioEl.hidden = false;
}

function getBasicAuthHeader() {
    const username = operatoreUsernameEl?.value.trim() ?? "";
    const password = operatorePasswordEl?.value ?? "";
    if (!username || !password) {
        return null;
    }
    return "Basic " + btoa(`${username}:${password}`);
}

async function leggiErrore(response, messaggioDefault, contesto = "") {
    if (response.status === 401 || response.status === 403) {
        return "Accesso operatore non autorizzato: inserisci username e password validi.";
    }
    try {
        const dati = await response.json();
        if (dati?.message) return dati.message;
        if (response.status === 400 && contesto === "prenotazione") {
            return "Prenotazione non riuscita: verifica i dati, la disponibilità o che l'e-mail non sia già stata usata per questo evento.";
        }
        if (dati?.error) return dati.error;
    } catch (_) {}
    return `${messaggioDefault} (HTTP ${response.status})`;
}

function formattaData(valoreData) {
    if (!valoreData) return "-";
    const data = new Date(valoreData);
    return Number.isNaN(data.getTime()) ? String(valoreData) : data.toLocaleString("it-IT");
}

function calcolaPostiDisponibili(evento) {
    const capienza = Number(evento.capienzaMassima ?? 0);
    const attive = Number(conteggiPrenotazioni[evento.id] ?? 0);
    return Math.max(0, capienza - attive);
}

async function caricaConteggio(eventId) {
    try {
        const response = await fetch(`${BOOKING_API_URL}/event/${encodeURIComponent(eventId)}/count`);
        if (!response.ok) return 0;
        return Number((await response.json()) ?? 0);
    } catch (_) {
        return 0;
    }
}

function aggiornaSelectEventi(eventoSelezionatoId = "") {
    const vuota = `<option value="">-- Seleziona un evento --</option>`;
    const opzioni = eventiCache
        .map((ev) => {
            const postiDisp = calcolaPostiDisponibili(ev);
            const stato = postiDisp > 0 ? `${postiDisp} posti disponibili` : "Completo";
            return `<option value="${ev.id}">${ev.titolo} (${stato})</option>`;
        })
        .join("");

    const prevPrenotazione = eventoSelezionatoId || selectEventoPrenotazioneEl.value;
    const prevFiltro = selectFiltroPrenotazioniEl.value;

    selectEventoPrenotazioneEl.innerHTML = vuota + opzioni;
    selectFiltroPrenotazioniEl.innerHTML = vuota + opzioni;

    if (prevPrenotazione) selectEventoPrenotazioneEl.value = String(prevPrenotazione);
    if (prevFiltro) selectFiltroPrenotazioniEl.value = String(prevFiltro);
}

function renderEventi() {
    if (!eventiCache.length) {
        listaEventiEl.innerHTML = "<p>Nessun evento disponibile.</p>";
        return;
    }

    listaEventiEl.innerHTML = eventiCache
        .map((ev) => {
            const postiDisp = calcolaPostiDisponibili(ev);
            const stato = postiDisp > 0 ? "Disponibile" : "Completo";
            const avviso =
                postiDisp === 0 ? `<p><strong>Avviso:</strong> Evento completo, posti esauriti.</p>` : "";

            return `
        <article class="evento-card">
          <h3>${ev.titolo}</h3>
          ${ev.descrizione ? `<p>${ev.descrizione}</p>` : ""}
          <p><strong>Data:</strong> ${formattaData(ev.dataEvento)}</p>
          <p><strong>Luogo:</strong> ${ev.luogo ?? "-"}</p>
          <p><strong>Capienza massima:</strong> ${ev.capienzaMassima ?? "-"}</p>
          <p><strong>Posti disponibili:</strong> ${postiDisp}</p>
          <p><strong>Stato:</strong> ${stato}</p>
          ${avviso}
        </article>
      `;
        })
        .join("");
}

async function caricaEventi(eventoSelezionatoId = "") {
    try {
        const response = await fetch(EVENT_API_URL);
        if (!response.ok) {
            throw new Error(await leggiErrore(response, "Impossibile caricare gli eventi"));
        }
        const dati = await response.json();
        eventiCache = Array.isArray(dati) ? dati : (dati.content ?? []);

        const nuoviConteggi = {};
        await Promise.all(
            eventiCache.map(async (ev) => {
                nuoviConteggi[ev.id] = await caricaConteggio(ev.id);
            })
        );
        conteggiPrenotazioni = nuoviConteggi;

        renderEventi();
        aggiornaSelectEventi(eventoSelezionatoId);
    } catch (err) {
        eventiCache = [];
        conteggiPrenotazioni = {};
        renderEventi();
        aggiornaSelectEventi("");
        mostraMessaggio(err.message || "Servizio eventi non disponibile al momento.", "errore");
    }
}

function renderPrenotazioni(prenotazioni) {
    if (!prenotazioni.length) {
        listaPrenotazioniEl.innerHTML = "<p>Nessuna prenotazione per questo evento.</p>";
        return;
    }

    const righe = prenotazioni
        .map(
            (p) => `
        <tr>
          <td>${p.nomePartecipante ?? "-"}</td>
          <td>${p.emailPartecipante ?? "-"}</td>
          <td><button type="button" data-annulla-id="${p.id}">Annulla</button></td>
        </tr>
      `
        )
        .join("");

    listaPrenotazioniEl.innerHTML = `
    <table>
      <thead>
        <tr>
          <th>Nome</th>
          <th>E-mail</th>
          <th>Azione</th>
        </tr>
      </thead>
      <tbody>${righe}</tbody>
    </table>
  `;
}

async function caricaPrenotazioni(eventId) {
    if (!eventId) {
        listaPrenotazioniEl.innerHTML = "<p>Seleziona un evento per vedere le prenotazioni.</p>";
        return;
    }

    const authHeader = getBasicAuthHeader();
    if (!authHeader) {
        listaPrenotazioniEl.innerHTML = "<p>Inserisci le credenziali operatore per consultare le prenotazioni.</p>";
        return;
    }

    try {
        const response = await fetch(`${BOOKING_API_URL}/event/${encodeURIComponent(eventId)}`, {
            headers: { Authorization: authHeader }
        });
        if (!response.ok) {
            throw new Error(await leggiErrore(response, "Impossibile caricare le prenotazioni"));
        }
        renderPrenotazioni(await response.json());
    } catch (err) {
        listaPrenotazioniEl.innerHTML = "<p>Impossibile mostrare le prenotazioni.</p>";
        mostraMessaggio(err.message || "Servizio prenotazioni non disponibile al momento.", "errore");
    }
}

formCreaEventoEl.addEventListener("submit", async (e) => {
    e.preventDefault();
    messaggioEl.hidden = true;

    const authHeader = getBasicAuthHeader();
    if (!authHeader) {
        mostraMessaggio("Inserisci username e password operatore per creare un evento.", "errore");
        return;
    }

    const titolo = document.getElementById("evento-titolo").value.trim();
    const descrizione = document.getElementById("evento-descrizione").value.trim();
    const dataEvento = document.getElementById("evento-data").value;
    const luogo = document.getElementById("evento-luogo").value.trim();
    const capienzaMassima = Number(document.getElementById("evento-capienza").value);

    if (!titolo || titolo.length > 100 || !dataEvento || !luogo || !Number.isInteger(capienzaMassima) || capienzaMassima < 1) {
        mostraMessaggio("Controlla i campi: titolo obbligatorio (max 100 caratteri), data, luogo e capienza > 0.", "errore");
        return;
    }

    if (new Date(dataEvento).getTime() <= Date.now()) {
        mostraMessaggio("La data dell'evento deve essere futura.", "errore");
        return;
    }

    try {
        const response = await fetch(EVENT_API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                Authorization: authHeader
            },
            body: JSON.stringify({
                titolo,
                descrizione: descrizione || null,
                dataEvento,
                luogo,
                capienzaMassima
            })
        });
        if (!response.ok) {
            throw new Error(await leggiErrore(response, "Creazione evento non riuscita"));
        }

        formCreaEventoEl.reset();
        mostraMessaggio("Evento creato correttamente.", "ok");
        await caricaEventi();
    } catch (err) {
        mostraMessaggio(err.message || "Errore durante la creazione dell'evento.", "errore");
    }
});

formPrenotazioneEl.addEventListener("submit", async (e) => {
    e.preventDefault();
    messaggioEl.hidden = true;

    const eventoId = Number(selectEventoPrenotazioneEl.value);
    const nomePartecipante = document.getElementById("prenotazione-nome").value.trim();
    const emailPartecipante = document.getElementById("prenotazione-email").value.trim();

    if (!eventoId || !nomePartecipante || !emailPartecipante) {
        mostraMessaggio("Seleziona un evento e inserisci nome ed e-mail.", "errore");
        return;
    }

    const eventoSelezionato = eventiCache.find((ev) => Number(ev.id) === eventoId);
    if (eventoSelezionato && calcolaPostiDisponibili(eventoSelezionato) <= 0) {
        mostraMessaggio("Evento completo: posti esauriti.", "errore");
        return;
    }

    try {
        const response = await fetch(BOOKING_API_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ eventoId, nomePartecipante, emailPartecipante })
        });
        if (!response.ok) {
            throw new Error(await leggiErrore(response, "Prenotazione non riuscita", "prenotazione"));
        }

        formPrenotazioneEl.reset();
        mostraMessaggio("Prenotazione confermata.", "ok");
        await caricaEventi(String(eventoId));
        if (selectFiltroPrenotazioniEl.value === String(eventoId)) {
            await caricaPrenotazioni(eventoId);
        }
    } catch (err) {
        mostraMessaggio(err.message || "Errore durante la prenotazione.", "errore");
    }
});

selectFiltroPrenotazioniEl.addEventListener("change", (e) => {
    messaggioEl.hidden = true;
    caricaPrenotazioni(e.target.value);
});

listaPrenotazioniEl.addEventListener("click", async (e) => {
    const btn = e.target.closest("button[data-annulla-id]");
    if (!btn) return;

    messaggioEl.hidden = true;
    const authHeader = getBasicAuthHeader();
    if (!authHeader) {
        mostraMessaggio("Inserisci username e password operatore per annullare una prenotazione.", "errore");
        return;
    }

    const bookingId = btn.dataset.annullaId;
    const eventId = selectFiltroPrenotazioniEl.value;

    try {
        const response = await fetch(`${BOOKING_API_URL}/${encodeURIComponent(bookingId)}`, {
            method: "DELETE",
            headers: { Authorization: authHeader }
        });
        if (!response.ok) {
            throw new Error(await leggiErrore(response, "Annullamento prenotazione non riuscito"));
        }
        mostraMessaggio("Prenotazione annullata. Posto reso nuovamente disponibile.", "ok");
        await caricaEventi(eventId);
        await caricaPrenotazioni(eventId);
    } catch (err) {
        mostraMessaggio(err.message || "Errore durante l'annullamento della prenotazione.", "errore");
    }
});

caricaEventi();