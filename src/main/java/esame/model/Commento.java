package esame.model;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * ENTITÀ COMMENTO - SISTEMA RECENSIONI E COMMENTI PRODOTTI
 * 
 * Questa classe rappresenta un commento/recensione scritto da un utente su un prodotto.
 * Gestisce:
 * - Contenuto testuale del commento con limite caratteri
 * - Timestamp automatico di creazione
 * - Relazioni con Utente autore e Prodotto commentato
 * - Validazione lunghezza contenuto
 * 
 * Pattern di design utilizzati:
 * - Entity JPA per persistenza automatica
 * - Relazioni Many-to-One per integrità referenziale
 * - Timestamp automatico per auditing
 */
@Entity
@Table(name = "commento")
public class Commento {
	
	/**
	 * CHIAVE PRIMARIA: Identificativo univoco del commento
	 * 
	 * Utilizza GenerationType.AUTO per permettere a JPA di scegliere
	 * la strategia più appropriata per il database in uso.
	 * Garantisce unicità globale del commento nel sistema.
	 */
	@Id 
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	/**
	 * TIMESTAMP CREAZIONE: Data e ora di creazione del commento
	 * 
	 * Inizializzato automaticamente al momento dell'istanziazione con l'ora corrente.
	 * Fornisce audit trail per tracking temporale dei commenti.
	 * Utilizza LocalDateTime per compatibilità Java 8+ e precisione maggiore.
	 */
	private LocalDateTime dataCreazione = LocalDateTime.now();
	
	/**
	 * CONTENUTO COMMENTO: Testo del commento/recensione
	 * 
	 * Configurazione campo:
	 * - @Column(length = 2000): Limita lunghezza a 2000 caratteri nel DB
	 * - Permette commenti dettagliati ma previene abusi di spazio
	 * - Dovrebbe essere validato anche lato applicazione per UX migliore
	 */
	@Column(length = 2000)
	private String testo;
	
	/**
	 * RELAZIONE AUTORE: Collegamento all'utente che ha scritto il commento
	 * 
	 * Configurazione relazione:
	 * - @ManyToOne: Molti commenti possono appartenere a un utente
	 * - @JoinColumn: Specifica nome colonna FK nel database
	 * - Lazy loading di default per ottimizzazione performance
	 * - Permette navigazione bidirezionale User -> Commenti
	 */
	@ManyToOne
	@JoinColumn(name ="user_id")
	private User user;
	
	/**
	 * RELAZIONE PRODOTTO: Collegamento al prodotto commentato
	 * 
	 * Configurazione relazione:
	 * - @ManyToOne: Molti commenti possono riferirsi a un prodotto
	 * - @JoinColumn: Nome colonna FK (recensione_id è nome legacy)
	 * - Permette navigazione Prodotto -> Commenti
	 * - Essenziale per visualizzare commenti per prodotto
	 */
	@ManyToOne
	@JoinColumn(name = "recensione_id") // Nome legacy mantenuto per compatibilità
	private Prodotto prodotto;
	
	// =============================================================================
	// METODI GETTER E SETTER
	// =============================================================================
	
	/**
	 * Getter per ID commento
	 * @return Identificativo univoco del commento
	 */
	public Long getId() {
		return id;
	}
	
	/**
	 * Setter per ID commento
	 * @param id Identificativo da assegnare al commento
	 */
	public void setId(Long id) {
		this.id = id;
	}
	
	/**
	 * Getter per testo commento
	 * @return Contenuto testuale del commento
	 */
	public String getTesto() {
		return testo;
	}
	
	/**
	 * Setter per testo commento
	 * @param testo Contenuto testuale da assegnare al commento
	 */
	public void setTesto(String testo) {
		this.testo = testo;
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
	 * Getter per utente autore
	 * @return Oggetto User che ha scritto il commento
	 */
	public User getUser() {
		return user;
	}
	
	/**
	 * Setter per utente autore
	 * @param user Utente da associare come autore del commento
	 */
	public void setUser(User user) {
		this.user = user;
	}
	
	/**
	 * Getter per prodotto commentato
	 * @return Oggetto Prodotto a cui si riferisce il commento
	 */
	public Prodotto getProdotto() {
		return prodotto;
	}
	
	/**
	 * Setter per prodotto commentato
	 * @param prod Prodotto da associare al commento
	 */
	public void setProdotto(Prodotto prod) {
		this.prodotto = prod;
	} 
	
	// =============================================================================
	// METODI EQUALS E HASHCODE
	// =============================================================================
	
	/**
	 * HASHCODE PERSONALIZZATO
	 * 
	 * Implementa hashCode basato su:
	 * - id: Identificativo univoco del commento
	 * - testo: Contenuto del commento
	 * 
	 * Utilizza Objects.hash() per implementazione robusta e null-safe.
	 * Include sia ID che testo per distinguere commenti con stesso contenuto
	 * ma diversi ID (caso di commenti duplicati).
	 * 
	 * @return Hash code calcolato sui campi significativi
	 */
	@Override
	public int hashCode() {
		return Objects.hash(id, testo);
	}
	
	/**
	 * EQUALS PERSONALIZZATO
	 * 
	 * Implementa confronto di uguaglianza basato su ID e testo del commento.
	 * Due commenti sono considerati uguali se hanno stesso ID e stesso contenuto.
	 * 
	 * Gestisce correttamente:
	 * - Confronto con se stesso (this)
	 * - Confronto con null
	 * - Confronto con oggetti di classe diversa
	 * - Confronto null-safe dei campi
	 * 
	 * Utilizza Objects.equals() per gestione null sicura.
	 * 
	 * @param obj Oggetto da confrontare con questo commento
	 * @return true se gli oggetti sono considerati uguali, false altrimenti
	 */
	@Override
	public boolean equals(Object obj) {
		// Confronto identità: stesso oggetto in memoria
		if (this == obj)
			return true;
		
		// Confronto con null
		if (obj == null)
			return false;
		
		// Confronto classe: devono essere dello stesso tipo
		if (getClass() != obj.getClass())
			return false;
		
		// Cast sicuro dopo controllo classe
		Commento other = (Commento) obj;
		
		// Confronto null-safe utilizzando Objects.equals()
		// Compara sia ID che testo per unicità completa
		return Objects.equals(id, other.id) && Objects.equals(testo, other.testo);
	}
}
