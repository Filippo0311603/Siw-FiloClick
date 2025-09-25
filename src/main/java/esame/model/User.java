package esame.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * ENTITÀ USER - MODELLO DATI UTENTE SISTEMA
 * 
 * Questa classe rappresenta l'entità User nel database e gestisce:
 * - Informazioni personali dell'utente (nome, cognome, email)
 * - Relazioni con commenti/recensioni scritti dall'utente
 * - Collegamento con credenziali di autenticazione
 * - Gestione automatica delle associazioni JPA
 * 
 * Implementa pattern JPA per persistenza dati e relazioni bidirezionali
 * per mantenere integrità referenziale del database.
 */
@Entity
@Table(name = "users") // Rinominato perché "user" è parola riservata in PostgreSQL
public class User {
	
	/**
	 * CHIAVE PRIMARIA: Identificativo univoco dell'utente nel sistema
	 * 
	 * Utilizza sequenza PostgreSQL per generazione automatica ID.
	 * La strategia SEQUENCE garantisce unicità anche in ambienti concorrenti.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
	@SequenceGenerator(name = "user_seq", sequenceName = "user_sequence", allocationSize = 1)
	private Long id;
	
	/**
	 * NOME UTENTE: Nome di battesimo dell'utente
	 * Campo obbligatorio per identificazione personale
	 */
	private String name;
	
	/**
	 * COGNOME UTENTE: Cognome dell'utente
	 * Utilizzato anche come identificativo unico in alcune operazioni
	 * (pattern business specifico dell'applicazione)
	 */
	private String surname;
	
	/**
	 * EMAIL UTENTE: Indirizzo email per comunicazioni
	 * Dovrebbe essere unico nel sistema (constraint database)
	 */
	private String email;

	/**
	 * RELAZIONE COMMENTI: Lista di tutti i commenti scritti dall'utente
	 * 
	 * Configurazione relazione:
	 * - OneToMany: Un utente può scrivere molti commenti
	 * - mappedBy: Indica che la relazione è gestita dal campo 'user' in Commento
	 * - cascade = ALL: Tutte le operazioni CRUD si propagano ai commenti
	 * - orphanRemoval = true: Elimina commenti se rimossi dalla collezione
	 */
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Commento> commenti = new ArrayList<>();

	/**
	 * RELAZIONE CREDENZIALI: Collegamento bidirezionale con credenziali login
	 * 
	 * Configurazione relazione:
	 * - OneToOne: Ogni utente ha un set di credenziali univoco
	 * - mappedBy: La relazione è gestita dal campo 'user' in Credentials
	 * - FetchType.LAZY: Caricamento differito per ottimizzazione performance
	 */
	@OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
	private Credentials credentials;

	// =============================================================================
	// METODI GETTER E SETTER
	// =============================================================================
	
	/**
	 * Getter per ID utente
	 * @return ID univoco dell'utente
	 */
	public Long getId() {
		return id;
	}

	/**
	 * Setter per ID utente
	 * @param id ID da assegnare all'utente
	 */
	public void setId(Long id) {
		this.id = id;
	}

	/**
	 * Getter per nome utente
	 * @return Nome di battesimo dell'utente
	 */
	public String getName() {
		return name;
	}

	/**
	 * Setter per nome utente
	 * @param name Nome da assegnare all'utente
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Getter per cognome utente
	 * @return Cognome dell'utente
	 */
	public String getSurname() {
		return surname;
	}

	/**
	 * Setter per cognome utente
	 * @param surname Cognome da assegnare all'utente
	 */
	public void setSurname(String surname) {
		this.surname = surname;
	}

	/**
	 * Getter per email utente
	 * @return Indirizzo email dell'utente
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * Setter per email utente
	 * @param email Indirizzo email da assegnare all'utente
	 */
	public void setEmail(String email) {
		this.email = email;
	}

	/**
	 * Getter per lista commenti
	 * @return Lista di tutti i commenti scritti dall'utente
	 */
	public List<Commento> getCommenti() {
		return commenti;
	}

	/**
	 * Setter per lista commenti
	 * @param commenti Lista commenti da assegnare all'utente
	 */
	public void setCommenti(List<Commento> commenti) {
		this.commenti = commenti;
	}

	/**
	 * Getter per credenziali
	 * @return Oggetto Credentials associato all'utente
	 */
	public Credentials getCredentials() {
		return credentials;
	}

	/**
	 * Setter per credenziali
	 * @param credentials Credenziali da associare all'utente
	 */
	public void setCredentials(Credentials credentials) {
		this.credentials = credentials;
	}

	// =============================================================================
	// METODI EQUALS E HASHCODE
	// =============================================================================
	
	/**
	 * HASHCODE PERSONALIZZATO
	 * 
	 * Implementa hashCode basato sui campi business-significativi:
	 * - name: Nome dell'utente
	 * - surname: Cognome dell'utente  
	 * - email: Email dell'utente
	 * 
	 * Non include l'ID per permettere confronti prima della persistenza.
	 * Utilizza algoritmo standard con numero primo per distribuzione uniforme.
	 * 
	 * @return Hash code calcolato sui campi significativi
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((name == null) ? 0 : name.hashCode());
		result = prime * result + ((surname == null) ? 0 : surname.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		return result;
	}

	/**
	 * EQUALS PERSONALIZZATO
	 * 
	 * Implementa confronto di uguaglianza basato sui campi business:
	 * Due utenti sono considerati uguali se hanno stesso nome, cognome ed email.
	 * 
	 * Gestisce correttamente:
	 * - Confronto con se stesso (this)
	 * - Confronto con null
	 * - Confronto con oggetti di classe diversa
	 * - Confronto con campi null
	 * 
	 * @param obj Oggetto da confrontare con questo utente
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
		User other = (User) obj;
		
		// Confronto nome: gestisce null
		if (name == null) {
			if (other.name != null)
				return false;
		} else if (!name.equals(other.name))
			return false;
		
		// Confronto cognome: gestisce null
		if (surname == null) {
			if (other.surname != null)
				return false;
		} else if (!surname.equals(other.surname))
			return false;
		
		// Confronto email: gestisce null
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		
		// Tutti i campi corrispondono
		return true;
	}
}