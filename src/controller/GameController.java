package controller;

import model.*;
import view.GamePanel;
import javax.swing.Timer;
import java.util.List;

/**
 * Il GameController funge da intermediario (Mediator) tra il Modello (GameEngine)
 * e la Vista (GamePanel). Gestisce il flusso dei turni, l'input dell'utente
 * e la temporizzazione delle mosse dell'Intelligenza Artificiale.
 */
public class GameController {
    
    /** Il motore che gestisce le regole e lo stato della partita */
    private final GameEngine engine;
    
    /** Il gestore degli schermi per navigare tra i pannelli */
    private ScreenManager screenManager;

    /**
     * Costruttore del controller.
     * * @param players La lista dei partecipanti (Umani e AI).
     * @param screenManager Il riferimento al gestore della navigazione UI.
     */
    public GameController(List<Player> players, ScreenManager screenManager) {
        // Inizializza il motore di gioco con i giocatori forniti
        this.engine = new GameEngine(players);
        this.screenManager = screenManager;
    }

    /**
     * Avvia ufficialmente la partita nel modello e innesca il primo turno.
     */
    public void startGame() {
        // Notifica il modello di iniziare (es. mischiando e distribuendo)
        engine.getGame().startGame();
        
        // Verifica se il primo a muovere è un'AI
        handleAITurns();
    }

    /**
     * Gestisce il tentativo del giocatore umano di giocare una carta.
     * Viene invocato dalla View quando l'utente clicca su una carta nella sua mano.
     * * @param card La carta selezionata dall'utente.
     */
    public void playHumanMove(Card card) {
        Player p = engine.getCurrentPlayer();
        
        // Sicurezza: procedi solo se tocca effettivamente a un umano
        if (!(p instanceof HumanPlayer)) return;
        
        // Impedisce di giocare se il tavolo è "bloccato" 
        // (es. durante l'animazione di presa del punto)
        if (engine.getGame().isTableLocked()) {
            return; 
        }

        // Tenta di giocare la carta nel modello
        if (engine.getGame().playCard(p, card)) {
            // Se la mossa è valida, passa ai turni successivi
            afterPlay();
        }
    }

    /**
     * Azioni da eseguire dopo una mossa valida.
     */
    private void afterPlay() {
        handleAITurns();
    }

    /**
     * Riprende il flusso del gioco. 
     * Viene chiamato dal GamePanel dopo che l'animazione di "pulizia tavolo" è terminata.
     */
    public void resumeGame() {
        handleAITurns();
    }

    /**
     * Gestisce la logica dei turni per i giocatori automatizzati (AI).
     * Utilizza un javax.swing.Timer per non bloccare l'interfaccia grafica
     * e simulare un tempo di "riflessione" del bot.
     */
    private void handleAITurns() {
        Game game = engine.getGame();
        
        // Se il tavolo è pieno e stiamo aspettando la rimozione delle carte, ci fermiamo.
        if (game.isTableLocked()) return;

        // Se il giocatore corrente non è un'AI, il controller si mette in attesa di input UI
        if (!(engine.getCurrentPlayer() instanceof AIPlayer)) return;

        /* * Creiamo un Timer di 1 secondo per rendere il gioco fluido.
         * Senza questo, le AI giocherebbero istantaneamente rendendo il gioco illeggibile.
         */
        Timer t = new Timer(1000, e -> {
            // Verifica di sicurezza all'interno del thread del timer
            if (engine.getCurrentPlayer() instanceof AIPlayer && !game.isTableLocked()) {
                AIPlayer ai = (AIPlayer) engine.getCurrentPlayer();
                
                // L'AI sceglie la carta in base alle regole (es. rispettare il seme)
                Card c = ai.chooseCardToPlay(game.getRequiredSuit());
                
                // Esegue la mossa nel modello
                game.playCard(ai, c);
                
                // Ricorsione controllata: verifica se tocca a un'altra AI
                handleAITurns();
            }
            // Ferma il timer corrente per evitare loop infiniti
            ((Timer) e.getSource()).stop();
        });
        
        t.setRepeats(false); // Esegue il compito una sola volta
        t.start();
    }
    
    /**
     * Metodo placeholder per future implementazioni di riferimento alla View.
     * @param view Il pannello di gioco.
     */
    public void setGamePanel(GamePanel view) {
        // Attualmente il collegamento avviene tramite l'Observer pattern nel modello
    }
    
    /** @return Il riferimento allo ScreenManager */
    public ScreenManager getScreenManager() {
        return screenManager;
    }

    /** @return Il motore di gioco corrente */
    public GameEngine getGameEngine() { 
        return engine; 
    }
}