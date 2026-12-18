# Documentazione Tecnica - EventLab

## 1. Architettura e servizi
- **eventlab-service (:8080)**: gestione eventi, controller `EventController.java` (`/api/events`).
- **bookinglab-service (:8081)**: gestione prenotazioni, controller `BookingController.java` (`/api/bookings`). Verifica l'evento tramite chiamata HTTP verso `EVENT_SERVICE_URL` (`http://eventlab:8080` in Docker, `http://localhost:8080` in locale).
- **eventlab-mysql (:3306)**: MySQL 8.0 con volume persistente `mysql_data` e healthcheck `mysqladmin ping`.

## 2. Database e persistenza
- Inizializzazione in `database/init/01-init-schemas.sql`:
  - `event_db` (`utf8mb4_unicode_ci`)
  - `booking_db` (`utf8mb4_unicode_ci`)
- Non sono presenti script SQL di creazione tabelle in `database/init`; le entità JPA sono gestite dai rispettivi moduli Spring Boot.
- Nessuna foreign key cross-database: `Booking` referenzia l'evento tramite `eventoId`.

## 3. Contratto REST
### EventLab (:8080)
- `GET /api/events`: elenco eventi.
- `GET /api/events/{id}`: dettaglio evento.
- `POST /api/events`: creazione evento.
- `PUT /api/events/{id}`: aggiornamento evento.

### BookingLab (:8081)
- `POST /api/bookings`: crea prenotazione (verifica evento futuro, unicita email per evento, capienza residua).
- `GET /api/bookings/event/{eventId}`: elenco prenotazioni per evento.
- `GET /api/bookings/event/{eventId}/count`: conteggio prenotazioni per evento.
- `DELETE /api/bookings/{id}`: annulla prenotazione (`404` se inesistente).

## 4. Verifica e limiti noti
- Test unitari isolati (Mockito, senza DB): `EventServiceTest` e `BookingServiceTest`.
- `EventLabApplicationTests` richiede connessione JDBC/MySQL attiva e puo fallire in esecuzione locale isolata.
