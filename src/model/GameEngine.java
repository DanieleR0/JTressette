package model;

import java.util.List;

/**
 * Funge da punto di accesso principale (Facade) per la logica di business del gioco.
 * Il GameEngine incapsula l'istanza corrente del gioco e fornisce metodi di utilità 
 * per il Controller, facilitando la comunicazione tra i vari strati dell'architettura.
 */
public class GameEngine {
    
    /** L'istanza della partita in corso gestita dall'engine */
    private final Game game;

    /**
     * Costruisce un nuovo motore di gioco.
     * Crea internamente l'oggetto {@link Game} partendo dalla lista di partecipanti.
     * @param players La lista di {@link Player} che prenderanno parte alla partita.
     */
    public GameEngine(List<Player> players) {
        // L'engine si occupa di istanziare la logica reale del gioco
        this.game = new Game(players);
    }

    /**
     * Restituisce l'oggetto Game per permettere l'accesso diretto allo stato della partita.
     * @return L'istanza di {@link Game} corrente.
     */
    public Game getGame() {
        return game;
    }

    /**
     * Metodo di utilità per ottenere rapidamente il giocatore di turno.
     * Delega la chiamata all'oggetto Game interno.
     * @return Il {@link Player} che deve effettuare la prossima mossa.
     */
    public Player getCurrentPlayer() {
        return game.getCurrentPlayer();
    }
}