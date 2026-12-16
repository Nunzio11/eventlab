CREATE DATABASE event_db;
CREATE DATABASE booking_db;

USE event_db;

CREATE TABLE eventi (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
titolo VARCHAR (100) NOT NULL,
descrizione TEXT,
data_evento DATETIME NOT NULL,
luogo VARCHAR (255) NOT NULL,
capienza_massima INT NOT NULL
);


USE booking_db;

CREATE TABLE prenotazioni(
id BIGINT AUTO_INCREMENT PRIMARY KEY,
evento_id BIGINT NOT NULL,
nome_partecipante VARCHAR (100) NOT NULL,
email_partecipante VARCHAR (150) NOT NULL,
data_creazione DATETIME NOT NULL,
CONSTRAINT uk_prenotazione_evento_email UNIQUE (evento_id, email_partecipante)
);


SELECT COUNT(*) AS prenotazioni_attive
FROM booking_db.prenotazioni
WHERE evento_id = 1;