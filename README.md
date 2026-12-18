# EventLab

Applicazione a microservizi per la gestione di eventi (eventlab-service) e prenotazioni (bookinglab-service), con database MySQL 8.0 orchestrato tramite Docker Compose.

## Prerequisiti
- Java 21 e Maven Wrapper (mvnw.cmd / ./mvnw)
- Docker e Docker Compose

## Avvio con Docker Compose
docker compose up --build

Verifica dello stato:
docker compose ps

## Avvio in locale (sviluppo)
- EventLab: .\mvnw.cmd spring-boot:run
- BookingLab: cd .\BookingLab; .\mvnw.cmd spring-boot:run; cd ..
(Richiede istanza DB raggiungibile o configurazione dedicata.)

## Porte e servizi
- MySQL (eventlab-mysql): 3306 - database event_db e booking_db (script in ./database/init)
- EventLab (eventlab-service): 8080 - EventController.java
- BookingLab (bookinglab-service): 8081 - BookingController.java (chiama EventLab via EVENT_SERVICE_URL)

## Endpoint REST principali
### EventLab (:8080)
- GET /api/events - elenco eventi
- GET /api/events/{id} - dettaglio evento
- POST /api/events - creazione evento
- PUT /api/events/{id} - modifica evento

### BookingLab (:8081)
- POST /api/bookings - creazione prenotazione
- GET /api/bookings/event/{eventId} - prenotazioni per evento
- GET /api/bookings/event/{eventId}/count - conteggio prenotazioni per evento
- DELETE /api/bookings/{id} - annullamento prenotazione

## Ruoli principali
- Operatore: creazione/modifica eventi e consultazione prenotazioni.
- Utente / visitatore: consultazione eventi, creazione e annullamento prenotazioni.

## Test JUnit 5 (isolati, senza DB)
- EventLab: .\mvnw.cmd test -Dtest=EventServiceTest
- BookingLab: cd .\BookingLab; .\mvnw.cmd test -Dtest=BookingServiceTest; cd ..

## Flusso demo
1. Avviare i container e attendere mysql healthy.
2. Verificare/creare un evento su :8080 (/api/events).
3. Creare una prenotazione valida su :8081 (/api/bookings).
4. Provare duplicato e-mail e capienza esaurita (devono essere rifiutati).
5. Annullare una prenotazione (DELETE /api/bookings/{id}) e controllare il posto liberato.

## Limitazioni note
- EventLabApplicationTests in locale fuori da Docker puo fallire per connessione JDBC/MySQL.
