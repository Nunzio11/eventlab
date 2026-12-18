# EventLab

Applicazione a microservizi per la gestione di eventi gratuiti (`eventlab-service`) e prenotazioni (`bookinglab-service`), con database MySQL 8.0 orchestrato tramite Docker Compose e frontend essenziale HTML/CSS/JS.

## Prerequisiti
- Java 21 e Maven Wrapper (`mvnw.cmd` / `./mvnw`)
- Docker e Docker Compose
- Browser per la pagina web (`index.html`, `app.js`, `style.css`)

## Avvio con Docker Compose
docker compose up --build -d
Verifica dello stato: docker compose ps

## Avvio in locale (sviluppo)
- EventLab: `.\mvnw.cmd spring-boot:run`
- BookingLab: `cd .\BookingLab; .\mvnw.cmd spring-boot:run; cd ..` *(Richiede istanza DB raggiungibile o configurazione dedicata.)*

## Porte e servizi
- MySQL (`eventlab-mysql`): 3306 - database `event_db` e `booking_db` (script in `./database/init`)
- EventLab (`eventlab-service`): 8080 - `EventController.java`
- BookingLab (`bookinglab-service`): 8081 - `BookingController.java` (chiama EventLab via `EVENT_SERVICE_URL`)

## Sicurezza e credenziali dimostrative
- Autenticazione HTTP Basic con Spring Security su entrambi i servizi (solo scopo dimostrativo).
- Credenziali operatore: `operatore` / `eventlab123` (`ROLE_OPERATORE`).
- Operatore: creazione/modifica eventi, consultazione e annullamento prenotazioni.
- Utente / visitatore: consultazione eventi, conteggio prenotazioni e creazione prenotazioni.

## Endpoint REST principali
EventLab (:8080)
- GET /api/events - elenco eventi (pubblico)
- GET /api/events/{id} - dettaglio evento (pubblico)
- POST /api/events - creazione evento (operatore)
- PUT /api/events/{id} - modifica evento (operatore)

BookingLab (:8081)
- POST /api/bookings - creazione prenotazione (pubblico)
- GET /api/bookings/event/{eventId} - prenotazioni per evento (operatore)
- GET /api/bookings/event/{eventId}/count - conteggio prenotazioni per evento (pubblico)
- DELETE /api/bookings/{id} - annullamento prenotazione (operatore)

### Esempi payload JSON
- POST /api/events: `{"titolo":"Workshop Java 21","descrizione":"Sessione pratica","dataEvento":"2027-05-10T10:00:00","luogo":"Aula 1","capienzaMassima":20}`
- POST /api/bookings: `{"eventoId":1,"nomePartecipante":"Mario Rossi","emailPartecipante":"mario.rossi@example.com"}`

## Documentazione
- Documentazione tecnica: `docs/DOCUMENTAZIONE_TECNICA.md`
- Relazione AI: `docs/RELAZIONE_AI.md`

## Test JUnit 5 (isolati, senza DB)
- EventLab: `.\mvnw.cmd test -Dtest=EventServiceTest`
- BookingLab: `cd .\BookingLab; .\mvnw.cmd test -Dtest=BookingServiceTest; cd ..`

## Flusso demo
1. Avviare i container e attendere `mysql` `healthy`.
2. Verificare/creare un evento su :8080 (`/api/events`) con credenziali operatore.
3. Creare una prenotazione valida su `:8081` (`/api/bookings`).
4. Provare duplicato e-mail e capienza esaurita (devono essere rifiutati).
5. Annullare una prenotazione (`DELETE /api/bookings/{id}`) e controllare il posto liberato.

## Limitazioni note
- `EventLabApplicationTests` in locale fuori da Docker puo fallire per connessione JDBC/MySQL.
- Su `Booking`, verificare che `dataCreazione` sia valorizzata prima del salvataggio (service o default SQL) se non si usa `@PrePersist`.
- Diario di progetto lasciato in sospeso.
