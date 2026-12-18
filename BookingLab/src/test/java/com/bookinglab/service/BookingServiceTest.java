package com.bookinglab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.bookinglab.dto.EventoDto;
import com.bookinglab.entity.Booking;
import com.bookinglab.repository.BookingRepository;

class BookingServiceTest {

	private BookingRepository bookingRepository;
	private BookingService bookingService;

	@BeforeEach
	void preparaTest() {
		bookingRepository = mock(BookingRepository.class);
		bookingService = spy(new BookingService(bookingRepository, "http://localhost:8080"));
	}

	private EventoDto eventoFuturo(Long id, int capienza) {
		EventoDto dto = new EventoDto();
		dto.setId(id);
		dto.setDataEvento(LocalDateTime.now().plusDays(3));
		dto.setCapienzaMassima(capienza);
		return dto;
	}

	@Test
	void deveCrearePrenotazioneValida() {
		EventoDto evento = eventoFuturo(1L, 10);
		doReturn(evento).when(bookingService).chiediEvento(1L);

		Booking booking = new Booking();
		booking.setEventoId(1L);
		booking.setNomePartecipante("Mario Rossi");
		booking.setEmailPartecipante("mario@example.com");

		when(bookingRepository.existsByEventoIdAndEmailPartecipante(1L, "mario@example.com")).thenReturn(false);
		when(bookingRepository.countByEventoId(1L)).thenReturn(2L);
		when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

		Booking salvata = bookingService.creaPrenotazione(booking);

		assertNotNull(salvata);
		assertNotNull(salvata.getDataCreazione());
		assertEquals("mario@example.com", salvata.getEmailPartecipante());
		verify(bookingRepository).save(booking);
	}

	@Test
	void deveRifiutareEmailDuplicataPerStessoEvento() {
		EventoDto evento = eventoFuturo(1L, 10);
		doReturn(evento).when(bookingService).chiediEvento(1L);

		Booking booking = new Booking();
		booking.setEventoId(1L);
		booking.setEmailPartecipante("mario@example.com");

		when(bookingRepository.existsByEventoIdAndEmailPartecipante(1L, "mario@example.com")).thenReturn(true);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> bookingService.creaPrenotazione(booking));

		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
		verify(bookingRepository, never()).save(any());
	}

	@Test
	void deveRifiutarePrenotazioneQuandoEventoCompleto() {
		EventoDto evento = eventoFuturo(1L, 2);
		doReturn(evento).when(bookingService).chiediEvento(1L);

		Booking booking = new Booking();
		booking.setEventoId(1L);
		booking.setEmailPartecipante("nuovo@example.com");

		when(bookingRepository.existsByEventoIdAndEmailPartecipante(1L, "nuovo@example.com")).thenReturn(false);
		when(bookingRepository.countByEventoId(1L)).thenReturn(2L);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> bookingService.creaPrenotazione(booking));

		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
		verify(bookingRepository, never()).save(any());
	}

	@Test
	void deveAnnullarePrenotazioneEsistente() {
		when(bookingRepository.existsById(5L)).thenReturn(true);

		bookingService.annullaPrenotazione(5L);

		verify(bookingRepository).deleteById(5L);
	}

	@Test
	void deveRestituireNotFoundSePrenotazioneNonEsiste() {
		when(bookingRepository.existsById(99L)).thenReturn(false);

		ResponseStatusException ex = assertThrows(ResponseStatusException.class,
				() -> bookingService.annullaPrenotazione(99L));

		assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
		verify(bookingRepository, never()).deleteById(any());
	}
}