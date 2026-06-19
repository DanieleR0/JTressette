package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe astratta che definisce la struttura e il comportamento comune a ogni giocatore.
 * Gestisce il nickname, il punteggio accumulato e la mano di carte corrente.
 * Viene estesa da {@link HumanPlayer} e {@link AIPlayer}.
 */
public abstract class Player {
    
    /** Nome identificativo del giocatore */
    private final String nickname;
    
    /** * La mano di carte del giocatore. 
     * Usiamo protected per permettere alle sottoclassi (come AIPlayer) 
     * di analizzare le proprie carte per scegliere la mossa migliore.
     */
    protected final List<Card> hand;
    
    /** Punteggio totale accumulato durante la partita */
    private double points;

    /**
     * Inizializza un nuovo giocatore.
     * @param nickname Il nome del giocatore.
     */
    public Player(String nickname) {
        this.nickname = nickname;
        this.hand = new ArrayList<>();
        this.points = 0.0;
    }

    /**
     * Aggiunge una carta alla mano del giocatored
     * @param c La {@link Card} da ricevere.
     */
    public void receiveCard(Card c) {
        if (c != null) {
            hand.add(c);
        }
    }

    /**
     * Rimuove una carta dalla mano quando viene giocata sul tavolo.
     * @param card La {@link Card} da rimuovere.
     */
    public void playCard(Card card) {
        this.hand.remove(card); 
    }

    /**
     * Metodo astratto che deve essere implementato dalle sottoclassi per decidere 
     * quale carta giocare in base alla situazione del tavolo.
     * @param requiredSuit Il seme richiesto per la mano corrente (palo).
     * @return La {@link Card} scelta.
     */
    public abstract Card chooseCardToPlay(CardSuit requiredSuit);

    /**
     * Aggiorna il punteggio del giocatore .
     * @param p Punti da aggiungere 
     */
    public void addPoints(double p) {
        this.points += p;
    }

    // --- GETTERS ---

    public String getNickname() {
        return nickname;
    }

    /**
     * Restituisce una copia della mano di carte.
     * Restituiamo una nuova lista (Defensive Copy) per evitare che 
     * classi esterne possano modificare la mano interna senza passare da playCard().
     * @return Una {@link List} contenente le carte attuali.
     */
    public List<Card> getHand() {
        return new ArrayList<>(hand);
    }

    public double getPoints() {
        return points;
    }
}