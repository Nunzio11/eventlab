package com.bookinglab.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "prenotazioni", uniqueConstraints = @UniqueConstraint(name = "uk_prenotazione_evento_email", columnNames = {
		"evento_id", "email_partecipante" }))
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "L'ID dell'evento è obbligatorio")
	@Column(name = "evento_id", nullable = false)
	private Long eventoId;

	@NotBlank(message = "Il nome del partecipante è obbligatorio")
	@Size(max = 100, message = "Il nome del partecipante non può superare i 100 caratteri")
	@Column(name = "nome_partecipante", nullable = false, length = 100)
	private String nomePartecipante;

	@NotBlank(message = "L'email del partecipante è obbligatoria")
	@Email(message = "Formato email non valido")
	@Size(max = 150, message = "L'email del partecipante non può superare i 150 caratteri")
	@Column(name = "email_partecipante", nullable = false, length = 150)
	private String emailPartecipante;

	@Column(name = "data_creazione", nullable = false, updatable = false)
	private LocalDateTime dataCreazione;

	public Booking() {

	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getEventoId() {
		return eventoId;
	}

	public void setEventoId(Long eventoId) {
		this.eventoId = eventoId;
	}

	public String getNomePartecipante() {
		return nomePartecipante;
	}

	public void setNomePartecipante(String nomePartecipante) {
		this.nomePartecipante = nomePartecipante;
	}

	public String getEmailPartecipante() {
		return emailPartecipante;
	}

	public void setEmailPartecipante(String emailPartecipante) {
		this.emailPartecipante = emailPartecipante;
	}

	public LocalDateTime getDataCreazione() {
		return dataCreazione;
	}

	public void setDataCreazione(LocalDateTime dataCreazione) {
		this.dataCreazione = dataCreazione;
	}

}
