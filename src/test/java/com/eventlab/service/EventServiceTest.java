package com.eventlab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.eventlab.entity.Event;
import com.eventlab.exception.EventoNonTrovatoException;
import com.eventlab.exception.EventoNonValidoException;
import com.eventlab.repository.EventRepository;

class EventServiceTest {

	private EventRepository eventRepository;
	private EventService eventService;

	@BeforeEach
	void setUp() {
		eventRepository = mock(EventRepository.class);
		eventService = new EventService(eventRepository);
	}

	@Test
	void shouldCreateValidEvent() {
		Event event = new Event();
		event.setTitolo("Seminario Java");
		event.setDataEvento(LocalDateTime.now().plusDays(5));
		event.setLuogo("Aula 1");
		event.setCapienzaMassima(30);

		when(eventRepository.save(any(Event.class))).thenReturn(event);

		Event saved = eventService.createEvent(event);

		assertNotNull(saved);
		assertEquals("Seminario Java", saved.getTitolo());
	}

	@Test
	void shouldThrowExceptionWhenTitleIsMissing() {
		Event event = new Event();
		event.setTitolo(" ");
		event.setDataEvento(LocalDateTime.now().plusDays(5));
		event.setLuogo("Aula 1");
		event.setCapienzaMassima(30);

		assertThrows(EventoNonValidoException.class, () -> eventService.createEvent(event));
	}

	@Test
	void shouldThrowExceptionWhenEventNotFound() {
		assertThrows(EventoNonTrovatoException.class, () -> eventService.getEventById(99L));
	}
}