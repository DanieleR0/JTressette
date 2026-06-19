package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * La classe Game rappresenta lo stato e il flusso principale di una partita di Tressette.
 * Gestisce i giocatori, il mazzo, la sequenza dei turni e la notifica degli eventi
 * alla View tramite il pattern Observer.
 */
public class Game {

    private final List<Player> players;
    private final Deck deck;
    private int currentPlayerIndex;
    private CardSuit requiredSuit; // Il seme che "comanda" la mano (palo)
    private final List<Card> cardsOnTable;
    private final RuleEngine rules;
    private int trickStartPlayerIndex; // Chi ha aperto la mano corrente
    
    /** Flag per impedire azioni durante le animazioni della View */
    private boolean tableLocked = false;

    /** Lista degli osservatori (es. GamePanel) interessati agli eventi di gioco */
    private final List<GameObserver> observers;

    /**
     * Inizializza una nuova partita.
     * @param players Lista dei partecipanti (Umani e AI).
     */
    public Game(List<Player> players) {
        this.players = players;
        this.deck = new Deck();
        this.currentPlayerIndex = 0;
        this.requiredSuit = null;
        this.cardsOnTable = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.rules = new TressetteRuleEngine();
        this.trickStartPlayerIndex = 0;
    }

    // --- SISTEMA OBSERVER (NOTIFICHE) ---

    public void addObserver(GameObserver obs) {
        if (!observers.contains(obs)) observers.add(obs);
    }

    public void removeObserver(GameObserver obs) {
        observers.remove(obs);
    }

    /**
     * Invia un evento a tutti gli osservatori registrati.
     * @param event L'evento verificatosi (es. carta giocata, turno finito).
     */
    private void notifyObservers(GameEvent event) {
        for (GameObserver obs : observers) {
            obs.onGameEvent(event);
        }
    }

    // --- LOGICA DI GIOCO ---

    /**
     * Prepara il mazzo, distribuisce le carte iniziali e avvia il primo turno.
     */
    public void startGame() {
        deck.shuffle();
        dealCards();
        currentPlayerIndex = 0;
        trickStartPlayerIndex = 0;
        notifyObservers(new GameEvent(GameEvent.EventType.GAME_STARTED, null));
        notifyObservers(new GameEvent(GameEvent.EventType.NEW_TURN, getCurrentPlayer()));
    }

    /**
     * Distribuisce 10 carte a testa 
     */
    private void dealCards() {
        for (int i = 0; i < 10; i++) {
            for (Player p : players) {
                p.receiveCard(deck.drawCard());
            }
        }
    }

    /**
     * Gestisce la giocata di una carta da parte di un giocatore.
     * @param player Il giocatore che sta muovendo.
     * @param card La carta scelta.
     * @return true se la mossa è valida ed è stata eseguita, false altrimenti.
     */
    public boolean playCard(Player player, Card card) {
        // Validazione mossa
        if (player != getCurrentPlayer() || tableLocked) return false;
        if (!isValidPlay(player, card)) return false;

        // Esecuzione mossa nel modello
        player.playCard(card);
        cardsOnTable.add(card);
        
        // Se è la prima carta, definisce il seme richiesto per gli altri
        if (cardsOnTable.size() == 1) {
            requiredSuit = card.getSuit();
        }

        notifyObservers(new GameEvent(GameEvent.EventType.CARD_PLAYED, card));

        // Controllo fine della "passata" (trick)
        if (cardsOnTable.size() == players.size()) {
            handleTrickEnd();
        } else {
            nextPlayer();
            notifyObservers(new GameEvent(GameEvent.EventType.NEW_TURN, getCurrentPlayer()));
        }
        return true;
    }

    /**
     * Determina il vincitore della mano, assegna i punti e prepara il turno successivo.
     */
    private void handleTrickEnd() {
        Player winner = rules.determineTrickWinner(cardsOnTable, players, trickStartPlayerIndex, requiredSuit);
        winner.addPoints(rules.calculateTrickPoints(cardsOnTable));

        // Il vincitore della mano precedente aprirà la prossima
        currentPlayerIndex = players.indexOf(winner);
        trickStartPlayerIndex = currentPlayerIndex;
        requiredSuit = null;
        
        notifyObservers(new GameEvent(GameEvent.EventType.TRICK_COMPLETED, winner));

        // Fase di pesca (se prevista o se il mazzo non è vuoto)
        drawPhase(); 

        // Verifica condizione di fine partita
        if (rules.isGameOver(players)) {
            processGameEnd();
        } else {
            notifyObservers(new GameEvent(GameEvent.EventType.NEW_TURN, getCurrentPlayer()));
        }
    }
    
    /**
     * Gestisce la pesca delle carte dal mazzo seguendo l'ordine di presa.
     */
    private void drawPhase() {
        if (!deck.isEmpty()) {
            for (int i = 0; i < players.size(); i++) {
                int index = (currentPlayerIndex + i) % players.size();
                Player p = players.get(index);
                Card drawn = deck.drawCard();
                if (drawn != null) p.receiveCard(drawn);
            }
            notifyObservers(new GameEvent(GameEvent.EventType.CARD_DRAWN, null));
        }
    }

    /**
     * Calcola il vincitore finale e salva i punteggi nella classifica.
     */
    private void processGameEnd() {
        Player finalWinner = players.stream()
                .max(Comparator.comparingDouble(Player::getPoints))
                .orElse(players.get(0));
        
        for(Player p : players) {
            if(p instanceof HumanPlayer) {
                // Controlliamo se l'umano è il vincitore finale
                boolean won = (p == finalWinner);
                // Passiamo il flag 'won' al nuovo metodo dello ScoreManager
                ScoreManager.saveScore(p.getNickname(), p.getPoints(), won);
            }
        }
        notifyObservers(new GameEvent(GameEvent.EventType.GAME_ENDED, finalWinner));
    }
    
    // --- UTILS ---

    public void setTableLocked(boolean locked) { this.tableLocked = locked; }
    public boolean isTableLocked() { return tableLocked; }
    public void clearTable() { cardsOnTable.clear(); }
    private void nextPlayer() { currentPlayerIndex = (currentPlayerIndex + 1) % players.size(); }
    public boolean isValidPlay(Player player, Card cardToPlay) {
        return rules.isValidPlay(player, cardToPlay, requiredSuit);
    }

    // --- GETTERS ---
    public Player getCurrentPlayer() { return players.get(currentPlayerIndex); }
    public List<Card> getCardsOnTable() { return new ArrayList<>(cardsOnTable); }
    public List<Player> getPlayers() { return players; }
    public CardSuit getRequiredSuit() { return requiredSuit; }
}