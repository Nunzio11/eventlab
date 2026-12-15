package com.bookinglab.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookinglab.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	List<Booking> findByEventoId(Long eventoId);

	boolean existsByEventoIdAndEmailPartecipante(Long eventoId, String emailPartecipante);

	long countByEventoId(Long eventoId);

}
