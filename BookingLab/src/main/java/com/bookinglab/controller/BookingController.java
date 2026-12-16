package com.bookinglab.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookinglab.entity.Booking;
import com.bookinglab.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@PostMapping
	public ResponseEntity<Booking> creaPrenotazione(@Valid @RequestBody Booking booking) {
		Booking creata = bookingService.creaPrenotazione(booking);
		return ResponseEntity.status(HttpStatus.CREATED).body(creata);
	}

	@GetMapping("/event/{eventId}")
	public ResponseEntity<List<Booking>> prenotazioniEvento(@PathVariable Long eventId) {
		return ResponseEntity.ok(bookingService.prenotazioniEvento(eventId));
	}

	@GetMapping("/event/{eventId}/count")
	public ResponseEntity<Long> conteggioPrenotazioni(@PathVariable Long eventId) {
		return ResponseEntity.ok(bookingService.conteggioPrenotazioni(eventId));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> annullaPrenotazione(@PathVariable Long id) {
		bookingService.annullaPrenotazione(id);
		return ResponseEntity.noContent().build();
	}
}
