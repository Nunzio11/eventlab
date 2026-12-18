package com.bookinglab.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.bookinglab.dto.EventoDto;
import com.bookinglab.entity.Booking;
import com.bookinglab.repository.BookingRepository;

import tools.jackson.databind.ObjectMapper;

@Service
public class BookingService {

	private final BookingRepository bookingRepository;
	private final String eventServiceUrl;
	private final HttpClient httpClient = HttpClient.newHttpClient();
	private final ObjectMapper objectMapper = new ObjectMapper();

	public BookingService(BookingRepository bookingRepository,
			@Value("${event-service.url:http://localhost:8080}") String eventServiceUrl) {
		this.bookingRepository = bookingRepository;
		this.eventServiceUrl = eventServiceUrl;
	}

	public EventoDto chiediEvento(Long eventId) {
		try {
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(eventServiceUrl + "/api/events/" + eventId)).GET().build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

			if (response.statusCode() == 404) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Evento non esistente");
			}

			if (response.statusCode() != 200) {
				throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Errore del servizio eventi");
			}

			return objectMapper.readValue(response.body(), EventoDto.class);
		} catch (ResponseStatusException e) {
			throw e;
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Servizio eventi non raggiungibile");
		}
	}

	public Booking creaPrenotazione(Booking booking) {

		EventoDto evento = chiediEvento(booking.getEventoId());

		if (evento.getDataEvento() != null && !evento.getDataEvento().isAfter(LocalDateTime.now())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Evento già passato");
		}

		if (bookingRepository.existsByEventoIdAndEmailPartecipante(booking.getEventoId(),
				booking.getEmailPartecipante())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email già prenotata per questo evento");
		}

		long occupati = bookingRepository.countByEventoId(booking.getEventoId());
		if (evento.getCapienzaMassima() - occupati <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Posti esauriti");
		}

		booking.setId(null);
		booking.setDataCreazione(LocalDateTime.now());
		return bookingRepository.save(booking);
	}

	public List<Booking> prenotazioniEvento(Long eventId) {
		chiediEvento(eventId);
		return bookingRepository.findByEventoId(eventId);
	}

	public long conteggioPrenotazioni(Long eventId) {
		chiediEvento(eventId);
		return bookingRepository.countByEventoId(eventId);
	}

	public void annullaPrenotazione(Long id) {
		if (!bookingRepository.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prenotazione non trovata");
		}
		bookingRepository.deleteById(id);
	}
}
