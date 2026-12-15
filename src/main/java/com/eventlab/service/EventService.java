package com.eventlab.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.eventlab.entity.Event;
import com.eventlab.exception.EventoNonTrovatoException;
import com.eventlab.exception.EventoNonValidoException;
import com.eventlab.repository.EventRepository;

@Service
public class EventService {

	private final EventRepository eventRepository;

	public EventService(EventRepository eventRepository) {
		this.eventRepository = eventRepository;
	}

	public Event createEvent(Event event) {
		validateEvent(event);
		validateFutureDate(event.getDataEvento());
		return eventRepository.save(event);
	}

	public List<Event> getAllEvents() {
		return eventRepository.findAll();
	}

	public Event getEventById(Long id) {
		return eventRepository.findById(id).orElseThrow(() -> new EventoNonTrovatoException(id));

	}

	public Event updateEvent(Long id, Event updatedEvent) {
		Event existingEvent = getEventById(id);
		validateEvent(updatedEvent);
		validateFutureDate(updatedEvent.getDataEvento());

		existingEvent.setTitolo(updatedEvent.getTitolo());
		existingEvent.setDescrizione(updatedEvent.getDescrizione());
		existingEvent.setDataEvento(updatedEvent.getDataEvento());
		existingEvent.setLuogo(updatedEvent.getLuogo());
		existingEvent.setCapienzaMassima(updatedEvent.getCapienzaMassima());

		return eventRepository.save(existingEvent);
	}

	private void validateEvent(Event event) {
		if (event == null) {
			throw new EventoNonValidoException("I dati dell'evento sono obbligatori.");
		}
		if (event.getTitolo() == null || event.getTitolo().isBlank() || event.getTitolo().length() > 100) {
			throw new EventoNonValidoException("Il titolo è obbligatorio e può avere al massimo 100 caratteri.");
		}

		if (event.getDataEvento() == null) {
			throw new EventoNonValidoException("La data dell'evento è obbligatoria.");
		}

		if (event.getLuogo() == null || event.getLuogo().isBlank()) {
			throw new EventoNonValidoException("Il luogo è obbligatorio.");
		}

		if (event.getCapienzaMassima() <= 0) {
			throw new EventoNonValidoException("La capienza massima deve essere maggiore di zero.");
		}

	}

	private void validateFutureDate(LocalDateTime dataEvento) {
		if (dataEvento != null && !dataEvento.isAfter(LocalDateTime.now())) {
			throw new EventoNonValidoException("La data dell'evento deve essere futura.");
		}

	}
}
