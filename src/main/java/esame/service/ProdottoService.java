package esame.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import esame.DTOmodel.ProdottoDTO;
import esame.model.Commento;
import esame.model.Immagine;
import esame.model.Prodotto;
import esame.model.User;
import esame.repository.CommentoRepository;
import esame.repository.ImmagineRepository;
import esame.repository.ProdottoRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

/**
 * SERVIZIO PRINCIPALE PER LA GESTIONE DEI PRODOTTI
 * 
 * Questa classe contiene tutta la logica di business per:
 * - Operazioni CRUD sui prodotti
 * - Gestione delle immagini associate ai prodotti
 * - Sistema dei commenti/recensioni
 * - Ricerca e filtraggio prodotti
 * 
 * Utilizza il pattern Service per separare la logica di business
 * dai controller e garantire la riusabilità del codice.
 */
@Service
public class ProdottoService {

	/**
	 * DEPENDENCY INJECTION: Repository per accesso ai dati dei prodotti
	 * Gestisce tutte le operazioni CRUD sul database per l'entità Prodotto
	 */
	@Autowired
	ProdottoRepository prodottoRepository;

	/**
	 * DEPENDENCY INJECTION: Repository per gestione immagini
	 * Gestisce upload, storage e recupero delle immagini prodotto
	 */
	@Autowired
	ImmagineRepository immagineRepository;

	/**
	 * DEPENDENCY INJECTION: Repository per sistema commenti
	 * Gestisce i commenti/recensioni associati ai prodotti
	 */
	@Autowired
	private CommentoRepository commentoRepository;

	/**
	 * SALVATAGGIO PRODOTTO GENERICO
	 * 
	 * Metodo base per salvare o aggiornare un prodotto nel database.
	 * Utilizzato sia per nuovi prodotti che per modifiche a prodotti esistenti.
	 * 
	 * @param libro L'oggetto Prodotto da salvare (nome parametro legacy da refactoring)
	 */
	public void save(Prodotto libro) {
		prodottoRepository.save(libro);
	}

	/**
	 * RECUPERO PRODOTTO PER ID
	 * 
	 * Metodo per ottenere un singolo prodotto tramite il suo identificativo univoco.
	 * Utilizza Optional per gestire in modo sicuro i casi di prodotto non trovato.
	 * 
	 * @param id L'identificativo univoco del prodotto da recuperare
	 * @return Il prodotto trovato
	 * @throws Exception Se il prodotto con l'ID specificato non esiste
	 */
	public Prodotto get(Long id) throws Exception {
		Optional<Prodotto> result = prodottoRepository.findById(id);
		if (result.isPresent()) {
			return result.get();
		}
		// Eccezione personalizzata con messaggio informativo per debugging
		throw new Exception("Non troviamo nessun prodotto con ID : " + id);
	}

	/**
	 * CARICAMENTO PRODOTTO CON COMMENTI (EAGER LOADING)
	 * 
	 * Metodo specializzato per caricare un prodotto insieme a tutti i suoi commenti.
	 * Risolve il problema del lazy loading in Thymeleaf forzando il caricamento
	 * della collezione di commenti nel contesto di persistenza.
	 * 
	 * @param prodId ID del prodotto da caricare con i commenti
	 * @return Prodotto con collezione commenti inizializzata
	 * @throws EntityNotFoundException Se il prodotto non esiste
	 */
	public Prodotto caricaConCommenti(Long prodId) {
		// Recupera l'Optional dal repository
		Optional<Prodotto> optProd = prodottoRepository.findById(prodId);

		// Controllo esistenza con eccezione standard JPA
		if (!optProd.isPresent()) {
			throw new EntityNotFoundException("Prodotto non trovato");
		}

		// Estrae il prodotto e forza il caricamento dei commenti
		Prodotto prodotto = optProd.get();
		prodotto.getCommenti().size(); // Trucco per forzare fetch lazy collection
		return prodotto;
	}

	/**
	 * AGGIUNTA COMMENTO AL PRODOTTO
	 * 
	 * Metodo per creare e associare un nuovo commento a un prodotto.
	 * Gestisce automaticamente:
	 * - Verifica esistenza prodotto
	 * - Creazione entità commento
	 * - Associazione bidirezionale prodotto-commento-utente
	 * - Persistenza nel database
	 * 
	 * @param prodId ID del prodotto a cui aggiungere il commento
	 * @param utente Utente autore del commento (già autenticato)
	 * @param testo Contenuto testuale del commento
	 * @return L'oggetto Commento creato e salvato
	 */
	public Commento aggiungiCommento(Long prodId, User utente, String testo) {
		// Carica il prodotto con gestione eccezioni
		Prodotto prodotto = caricaConCommenti(prodId);
		
		// Crea nuovo commento con tutte le associazioni necessarie
		Commento c = new Commento();
		c.setProdotto(prodotto);  // Associazione al prodotto
		c.setUser(utente);        // Associazione all'autore
		c.setTesto(testo);        // Contenuto del commento
		// La data di creazione viene impostata automaticamente nel costruttore
		
		// Salva nel database e ritorna l'oggetto persistito
		return commentoRepository.save(c);
	}

	/**
	 * AGGIUNTA SINGOLA IMMAGINE AL PRODOTTO
	 * 
	 * Metodo per uploadare e associare un'immagine a un prodotto esistente.
	 * Gestisce il processo completo di upload:
	 * - Validazione esistenza prodotto
	 * - Creazione entità Immagine con metadati
	 * - Conversione file in byte array per storage
	 * - Associazione bidirezionale prodotto-immagine
	 * 
	 * @param prodId ID del prodotto a cui aggiungere l'immagine
	 * @param file File multipart uploadato dal client
	 * @throws IOException Se ci sono errori nella lettura del file
	 * @throws EntityNotFoundException Se il prodotto non esiste
	 */
	@Transactional // Garantisce coerenza in caso di errori
	public void aggiungiImmagine(Long prodId, MultipartFile file) throws IOException {

		// Recupera il prodotto con gestione eccezioni
		Prodotto prodotto = prodottoRepository.findById(prodId)
				.orElseThrow(() -> new EntityNotFoundException("Prodotto non trovato"));

		// Crea nuova entità immagine con metadati del file
		Immagine img = new Immagine();
		img.setNomeFile(file.getOriginalFilename());     // Nome originale file
		img.setTipoContenuto(file.getContentType());     // MIME type (image/jpeg, etc.)
		img.setDati(file.getBytes());                    // Contenuto binario del file

		// Stabilisce associazione bidirezionale
		prodotto.addImmagine(img);
		
		// Salva il prodotto: grazie a CascadeType.ALL salva automaticamente anche l'immagine
		prodottoRepository.save(prodotto);
	}

	/**
	 * METODO ALTERNATIVO PER AGGIUNTA IMMAGINE
	 * 
	 * Implementazione alternativa che lavora direttamente con il repository delle immagini.
	 * Meno accoppiata rispetto al metodo precedente.
	 * 
	 * @param prodId ID del prodotto
	 * @param file File da uploadare
	 * @return L'oggetto Immagine creato e salvato
	 * @throws IOException Se ci sono errori nel file
	 */
	@Transactional
	public Immagine addImage(Long prodId, MultipartFile file) throws IOException {
		// Recupera prodotto con gestione eccezioni
		Prodotto prod = prodottoRepository.findById(prodId)
				.orElseThrow(() -> new EntityNotFoundException("Prodotto non trovato"));
		
		// Crea e configura l'immagine
		Immagine img = new Immagine();
		img.setNomeFile(file.getOriginalFilename());
		img.setDati(file.getBytes());
		img.setProdotto(prod);  // Associazione inversa
		
		// Salva direttamente tramite repository immagini
		return immagineRepository.save(img);
	}

	/**
	 * CREAZIONE PRODOTTO CON MULTIPLE IMMAGINI
	 * 
	 * Metodo completo per creare un nuovo prodotto con più immagini in una singola operazione.
	 * Utilizzato tipicamente nei form di creazione prodotto con upload multiplo.
	 * 
	 * @param dto Data Transfer Object contenente i dati del prodotto e i file
	 * @throws IOException Se ci sono errori nei file uploadati
	 */
	@Transactional // Operazione atomica: tutto o niente
	public void creaProdottoConImmagini(ProdottoDTO dto) throws IOException {
		// Crea nuovo prodotto con dati base
		Prodotto prodotto = new Prodotto();
		prodotto.setNome(dto.getNome());
		prodotto.setPrezzo(dto.getPrezzo());

		// Elabora tutti i file immagine se presenti
		if (dto.getFiles() != null) {
			for (MultipartFile file : dto.getFiles()) {
				// Salta file vuoti per evitare errori
				if (!file.isEmpty()) {
					// Crea immagine con tutti i metadati necessari
					Immagine img = new Immagine();
					img.setNomeFile(file.getOriginalFilename());
					img.setTipoContenuto(file.getContentType());
					img.setDati(file.getBytes()); // Conversione in byte array
					img.setProdotto(prodotto);    // Associazione al prodotto
					
					// Aggiunge alla collezione del prodotto
					prodotto.getImmagini().add(img);
				}
			}
		}

		// Salva il prodotto: CascadeType.ALL salva automaticamente tutte le immagini
		prodottoRepository.save(prodotto);
	}

	/**
	 * CARICAMENTO PRODOTTO CON RELAZIONI COMPLETE
	 * 
	 * Metodo avanzato che utilizza query personalizzate per caricare un prodotto
	 * con tutte le sue relazioni (commenti, autori, etc.) in una singola query.
	 * Evita il problema N+1 query e ottimizza le performance.
	 * 
	 * @param id ID del prodotto da caricare
	 * @return Prodotto con tutte le relazioni inizializzate
	 * @throws EntityNotFoundException Se il prodotto non esiste
	 */
	@Transactional
	public Prodotto findByIdWithCommentiAndAutori(Long id) {
		return prodottoRepository.findByIdWithCommentiAndAutori(id)
				.orElseThrow(() -> new EntityNotFoundException("Prodotto non trovato con id " + id));
	}
	
	/**
	 * RICERCA PRODOTTI PER PAROLA CHIAVE
	 * 
	 * Implementa la funzionalità di ricerca testuale sui prodotti.
	 * Cerca nella denominazione del prodotto ignorando maiuscole/minuscole.
	 * 
	 * @param keyword Termine di ricerca inserito dall'utente
	 * @return Lista di prodotti che contengono la keyword nel nome
	 */
	public List<Prodotto> findByTitolo(String keyword){
		// Utilizza query method Spring Data JPA per ricerca case-insensitive
		return prodottoRepository.findByNomeContainingIgnoreCase(keyword);
	}

	/**
	 * RECUPERO TUTTI I PRODOTTI
	 * 
	 * Metodo semplice per ottenere l'elenco completo di tutti i prodotti.
	 * Utilizzato per pagine di catalogo e amministrazione.
	 * 
	 * @return Lista completa di tutti i prodotti nel sistema
	 */
	public List<Prodotto> findAll(){
		return prodottoRepository.findAll();
	}
}
