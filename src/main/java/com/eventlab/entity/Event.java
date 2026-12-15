package com.eventlab.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "eventi")
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Il titolo dell'evento è obbligatorio")
	@Size(max = 100, message = "Il titolo non può superare i 100 caratteri")
	@Column(name = "titolo", nullable = false, length = 100)
	private String titolo;

	@Column(name = "descrizione", columnDefinition = "TEXT")
	private String descrizione;

	@NotNull(message = "La data dell'evento è obbligatoria")
	@Future(message = "La data dell'evento deve essere futura")
	@Column(name = "data_evento", nullable = false)
	private LocalDateTime dataEvento;

	@NotBlank(message = "Il luogo dell'evento è obbligatorio")
	@Column(name = "luogo", nullable = false, length = 255)
	private String luogo;

	@Min(value = 1, message = "La capienza deve essere maggiore di zero")
	@Column(name = "capienza_massima", nullable = false)
	private int capienzaMassima;

	public Event() {

	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitolo() {
		return titolo;
	}

	public void setTitolo(String titolo) {
		this.titolo = titolo;
	}

	public String getDescrizione() {
		return descrizione;
	}

	public void setDescrizione(String descrizione) {
		this.descrizione = descrizione;
	}

	public LocalDateTime getDataEvento() {
		return dataEvento;
	}

	public void setDataEvento(LocalDateTime dataEvento) {
		this.dataEvento = dataEvento;
	}

	public String getLuogo() {
		return luogo;
	}

	public void setLuogo(String luogo) {
		this.luogo = luogo;
	}

	public int getCapienzaMassima() {
		return capienzaMassima;
	}

	public void setCapienzaMassima(int capienzaMassima) {
		this.capienzaMassima = capienzaMassima;
	}

}
