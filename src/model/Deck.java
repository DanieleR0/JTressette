package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rappresenta il mazzo di 40 carte da Tressette.
 * Gestisce la creazione delle carte, il mescolamento e la distribuzione (pesca).
 */
public class Deck {
	
    /** Lista interna che contiene le istanze delle carte attualmente nel mazzo */
    private final List<Card> cards;
	
    /**
     * Costruttore: crea un nuovo mazzo e lo inizializza con le 40 carte standard.
     */
    public Deck() {
        this.cards = new ArrayList<>();
        initializeDeck();
    }

    /**
     * Genera le 40 carte combinando ogni seme con ogni valore disponibile.
     * Viene chiamato automaticamente alla creazione del mazzo.
     */
    private void initializeDeck() {
        // Svuota il mazzo se fosse già popolato
        cards.clear();
        
        // per ogni seme, crea tutte le carte a
        for (CardSuit suit : CardSuit.values()) {
            for (CardValue value : CardValue.values()) {
                cards.add(new Card(suit, value));
            }
        }
    }
	
    /**
     * Mescola casualmente le carte rimaste nel mazzo utilizzando l'algoritmo
     * fornito dalla classe {@link Collections}.
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Estrae la prima carta in cima al mazzo (posizione 0).
     * @return La {@link Card} estratta, oppure {@code null} se il mazzo è vuoto.
     */
    public Card drawCard() {
        if (cards.isEmpty()) {
            return null; 
        }
        // Rimuove la carta dalla lista per simulare la pesca fisica
        return cards.remove(0);
    }

    /** @return Il numero di carte attualmente presenti nel mazzo */
    public int size() {
        return cards.size();
    }
    
    /** @return true se il mazzo è terminato, false altrimenti */
    public boolean isEmpty() {
        return cards.isEmpty();
    }
}