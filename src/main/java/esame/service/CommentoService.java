package esame.service;

import java.nio.file.AccessDeniedException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import esame.DTOmodel.CommentoDTO;
import esame.model.Commento;
import esame.model.Prodotto;
import esame.model.User;
import esame.repository.CommentoRepository;
import esame.repository.ProdottoRepository;
import esame.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

/**
 * SERVIZIO GESTIONE COMMENTI E RECENSIONI
 * 
 * Questa classe gestisce tutte le operazioni relative ai commenti dei prodotti:
 * - Creazione nuovi commenti
 * - Modifica commenti esistenti (solo dall'autore)
 * - Eliminazione commenti (con controlli di autorizzazione)
 * - Gestione sicurezza e validazioni
 * 
 * Implementa pattern di sicurezza per garantire che solo l'autore
 * possa modificare/eliminare i propri commenti.
 */
@Service
public class CommentoService {

	/**
	 * DEPENDENCY INJECTION: Repository per accesso dati prodotti
	 * Necessario per verificare esistenza prodotti quando si aggiungono commenti
	 */
	@Autowired
	private ProdottoRepository prodRepo;

	/**
	 * DEPENDENCY INJECTION: Repository per gestione commenti
	 * Gestisce tutte le operazioni CRUD sui commenti nel database
	 */
	@Autowired
	private CommentoRepository commentoRepo;

	/**
	 * DEPENDENCY INJECTION: Repository per gestione utenti
	 * Necessario per associare commenti agli utenti e controlli autorizzazione
	 */
	@Autowired
	private UserRepository utenteRepo;

	/**
	 * AGGIUNTA NUOVO COMMENTO A PRODOTTO
	 * 
	 * Metodo completo per creare un nuovo commento:
	 * - Valida esistenza del prodotto
	 * - Valida esistenza dell'utente tramite surname
	 * - Crea associazioni bidirezionali
	 * - Imposta automaticamente timestamp di creazione
	 * 
	 * @param prodId ID del prodotto a cui aggiungere il commento
	 * @param dto Data Transfer Object con i dati del commento
	 * @param surname Cognome dell'utente (usato come identificativo unico)
	 * @throws EntityNotFoundException Se prodotto o utente non esistono
	 */
	@Transactional // Garantisce atomicità dell'operazione
	public void aggiungiCommento(Long prodId, CommentoDTO dto, String surname) {
		// 1) Carica il prodotto o solleva eccezione se non trovato
		Prodotto prodotto = prodRepo.findById(prodId)
				.orElseThrow(() -> new EntityNotFoundException("Prodotto non trovato: " + prodId));

		// 2) Carica l'utente tramite cognome (business logic specifica)
		User utente = utenteRepo.findBySurname(surname)
				.orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + surname));

		// 3) Costruisce il nuovo commento con tutte le associazioni
		Commento c = new Commento();
		c.setTesto(dto.getTesto());           // Contenuto del commento
		// dataCreazione viene impostata automaticamente nel costruttore Commento
		c.setProdotto(prodotto);              // Associazione al prodotto
		c.setUser(utente);                    // Associazione all'autore

		// 4) Persiste nel database
		commentoRepo.save(c);
	}

	/**
	 * ELIMINAZIONE COMMENTO PER PRODOTTO E UTENTE
	 * 
	 * Metodo che utilizza query custom per eliminare commenti
	 * basandosi su combinazione prodotto-utente.
	 * 
	 * @param prodId ID del prodotto
	 * @param utenteId ID dell'utente
	 */
	@Transactional
	public void deleteCommento(Long prodId, Long utenteId) {
		// Utilizza query custom nel repository per eliminazione mirata
		commentoRepo.deleteByProdottoAndUtente(prodId, utenteId);
	}

	/**
	 * ELIMINAZIONE COMMENTO PER ID
	 * 
	 * Metodo semplice per eliminare un commento tramite il suo ID univoco.
	 * Include validazione esistenza per evitare errori.
	 * 
	 * @param commentoId ID univoco del commento da eliminare
	 * @throws EntityNotFoundException Se il commento non esiste
	 */
	public void deleteCommento(Long commentoId) {
        Commento c = commentoRepo.findById(commentoId)
            .orElseThrow(() -> new EntityNotFoundException("Commento non trovato"));
        commentoRepo.delete(c);
    }

	/**
	 * RIMOZIONE COMMENTI TRAMITE MANIPOLAZIONE COLLEZIONE
	 * 
	 * Approccio alternativo che sfrutta la gestione automatica delle collezioni JPA.
	 * Rimuove dalla collezione del prodotto, JPA gestisce automaticamente
	 * l'eliminazione grazie a orphanRemoval=true.
	 * 
	 * @param prodId ID del prodotto
	 * @param utenteId ID dell'utente autore dei commenti da rimuovere
	 */
	@Transactional
	public void removeCommentiByUtente(Long prodId, Long utenteId) {
		// Carica il prodotto con gestione eccezioni
		Prodotto prodotto = prodRepo.findById(prodId)
				.orElseThrow(() -> new EntityNotFoundException("Prodotto non trovato: " + prodId));

		// Rimuove tutti i commenti dell'utente dalla collezione
		// JPA automaticamente elimina dal database grazie a orphanRemoval
		prodotto.getCommenti().removeIf(r -> r.getUser().getId().equals(utenteId));

		// Il save non è strettamente necessario se si è nel Persistence Context,
		// ma lo manteniamo per chiarezza del codice
		// prodRepo.save(prodotto);
	}

	/**
	 * ELIMINAZIONE DIRETTA PER ID
	 * 
	 * Metodo wrapper per eliminazione diretta tramite repository.
	 * Non include validazioni aggiuntive.
	 * 
	 * @param commentoId ID del commento da eliminare
	 */
	@Transactional
	public void deleteById(Long commentoId) {
		commentoRepo.deleteById(commentoId);
	}

	/**
	 * ELIMINAZIONE SICURA CON CONTROLLO PROPRIETÀ
	 * 
	 * Metodo principale per eliminazione commenti con controlli di sicurezza.
	 * Verifica che solo l'autore originale possa eliminare il proprio commento.
	 * Previene attacchi di privilege escalation.
	 *
	 * @param commentoId ID del commento da eliminare
	 * @param userSurname Cognome dell'utente che richiede l'eliminazione
	 * @throws EntityNotFoundException Se il commento non esiste
	 * @throws AccessDeniedException Se l'utente non è l'autore del commento
	 */
	@Transactional
	public void deleteCommentoIfOwner(Long commentoId, String userSurname) throws AccessDeniedException {
		// Carica il commento o solleva eccezione
		Commento c = commentoRepo.findById(commentoId)
				.orElseThrow(() -> new EntityNotFoundException("Commento non trovato: " + commentoId));

		// CONTROLLO SICUREZZA: verifica che l'utente sia effettivamente l'autore
		if (!c.getUser().getSurname().equals(userSurname)) {
			throw new AccessDeniedException("Non sei autorizzato a cancellare questo commento");
		}

		// Se i controlli passano, procede con l'eliminazione
		commentoRepo.delete(c);
	}
	
	/**
	 * RECUPERO COMMENTO PER ID
	 * 
	 * Metodo utility per trovare un commento specifico.
	 * Utilizzato da altri metodi per validazioni e operazioni.
	 * 
	 * @param commentoId ID del commento da recuperare
	 * @return L'oggetto Commento trovato
	 * @throws EntityNotFoundException Se il commento non esiste
	 */
	public Commento trovaCommento(Long commentoId) {
		return commentoRepo.findById(commentoId)
				.orElseThrow(() -> new EntityNotFoundException("Commento non trovato: " + commentoId));
	}
	
	/**
	 * MODIFICA COMMENTO CON CONTROLLO PROPRIETÀ
	 * 
	 * Metodo principale per la modifica dei commenti esistenti.
	 * Implementa gli stessi controlli di sicurezza dell'eliminazione
	 * per garantire che solo l'autore possa modificare i propri commenti.
	 * 
	 * @param commentoId ID del commento da modificare
	 * @param nuovoTesto Nuovo contenuto testuale del commento
	 * @param userSurname Cognome dell'utente che richiede la modifica
	 * @throws EntityNotFoundException Se il commento non esiste
	 * @throws AccessDeniedException Se l'utente non è l'autore del commento
	 */
	@Transactional
	public void modificaCommentoIfOwner(Long commentoId, String nuovoTesto, String userSurname) throws AccessDeniedException {
		// Carica il commento con gestione eccezioni
		Commento c = commentoRepo.findById(commentoId)
				.orElseThrow(() -> new EntityNotFoundException("Commento non trovato: " + commentoId));

		// CONTROLLO SICUREZZA: verifica proprietà del commento
		if (!c.getUser().getSurname().equals(userSurname)) {
			throw new AccessDeniedException("Non sei autorizzato a modificare questo commento");
		}

		// Se autorizzato, aggiorna il contenuto e salva
		c.setTesto(nuovoTesto);
		commentoRepo.save(c);
		// Nota: la data di modifica potrebbe essere aggiunta come campo separato
	}
}
