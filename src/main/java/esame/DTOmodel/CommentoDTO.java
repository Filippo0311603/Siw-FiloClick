package esame.DTOmodel;

import java.time.LocalDateTime;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DATA TRANSFER OBJECT - COMMENTO
 * 
 * Questa classe funge da DTO (Data Transfer Object) per trasferire
 * dati dei commenti tra:
 * - Controller e Service layer
 * - Form HTML e backend
 * - Validazione input utente
 * 
 * Implementa pattern DTO per:
 * - Separazione tra modello dati e trasferimento dati
 * - Validazione input centralizzata
 * - Protezione del modello domain da input esterni
 * - Facilitare serializzazione/deserializzazione
 */
public class CommentoDTO {

	/**
	 * IDENTIFICATIVO TEMPORANEO
	 * 
	 * Nota: Questo campo eredita annotazioni JPA ma non dovrebbe averle
	 * in un DTO puro. Probabilmente refactoring da entity esistente.
	 * In un DTO corretto, l'ID dovrebbe essere un semplice Long.
	 */
	@Id 
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	/**
	 * VALUTAZIONE NUMERICA (OPZIONALE)
	 * 
	 * Campo per valutazione stelline o numerica del prodotto.
	 * Attualmente non utilizzato nel sistema ma preparato per future implementazioni.
	 * Potrebbe essere valutazione da 1 a 5 stelle.
	 */
	private Integer valutazione;
	
	/**
	 * TIMESTAMP CREAZIONE
	 * 
	 * Data e ora di creazione del commento.
	 * Inizializzato automaticamente ma può essere sovrascritto.
	 * Utilizzato per ordinamento cronologico e audit trail.
	 */
	private LocalDateTime dataCreazione = LocalDateTime.now();
	
	/**
	 * CONTENUTO COMMENTO CON VALIDAZIONE
	 * 
	 * Campo principale contenente il testo del commento/recensione.
	 * 
	 * Validazioni applicate:
	 * - @NotBlank: Obbligatorio, non può essere null, vuoto o solo spazi
	 * - @Size(min=5, max=500): Lunghezza tra 5 e 500 caratteri
	 * 
	 * Messaggi personalizzati per UX migliore:
	 * - Messaggio vuoto: Chiaro sull'obbligatorietà
	 * - Messaggio lunghezza: Specifica i limiti esatti
	 */
	@NotBlank(message = "Il testo del commento non può essere vuoto")
	@Size(min = 5, max = 500, message = "Il commento deve essere tra 5 e 500 caratteri")
	private String testo;

	// =============================================================================
	// METODI GETTER E SETTER
	// =============================================================================
	
	/**
	 * Getter per ID commento
	 * @return Identificativo temporaneo del commento DTO
	 */
	public Long getId() {
		return id;
	}
	
	/**
	 * Setter per ID commento
	 * @param id Identificativo da assegnare al DTO
	 */
	public void setId(Long id) {
		this.id = id;
	}
	
	/**
	 * Getter per valutazione numerica
	 * @return Valutazione numerica del prodotto (1-5 stelle tipicamente)
	 */
	public Integer getValutazione() {
		return valutazione;
	}
	
	/**
	 * Setter per valutazione numerica
	 * @param valutazione Valore numerico da assegnare come valutazione
	 */
	public void setValutazione(Integer valutazione) {
		this.valutazione = valutazione;
	}
	
	/**
	 * Getter per data creazione
	 * @return Timestamp di creazione del commento
	 */
	public LocalDateTime getDataCreazione() {
		return dataCreazione;
	}
	
	/**
	 * Setter per data creazione
	 * @param dataCreazione Timestamp da assegnare come data creazione
	 */
	public void setDataCreazione(LocalDateTime dataCreazione) {
		this.dataCreazione = dataCreazione;
	}
	
	/**
	 * Getter per testo commento
	 * @return Contenuto testuale del commento con validazioni applicate
	 */
	public String getTesto() {
		return testo;
	}
	
	/**
	 * Setter per testo commento
	 * @param testo Contenuto testuale da assegnare (sarà validato)
	 */
	public void setTesto(String testo) {
		this.testo = testo;
	}
}
