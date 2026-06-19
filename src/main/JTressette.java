package main;

import controller.ScreenManager;
import controller.SoundManager;
import controller.GameController;
import model.AIPlayer;
import model.HumanPlayer;
import model.UserProfile;
import model.Player;
import view.GamePanel;
import view.LeaderboardPanel;
import view.MainMenuPanel;
import view.AIPanel;
import view.NicknamePanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe principale del gioco JTressette.
 * Funge da entry point dell'applicazione, gestisce l'inizializzazione della finestra,
 * il caricamento delle risorse audio e lo smistamento dei pannelli principali.
 */
public class JTressette {

    // Campi statici per permettere l'accesso globale ai componenti core durante l'avvio
    private static GameController controller;
    private static ScreenManager screenManager;
    private static JFrame frame;

    /**
     * Metodo main: avvia l'applicazione garantendo l'esecuzione nel thread di Swing.
     * @param args argomenti da riga di comando (non utilizzati).
     */
    public static void main(String[] args) {
        // SwingUtilities.invokeLater assicura che la GUI venga creata nel thread dedicato (EDT)
        SwingUtilities.invokeLater(() -> {
            // Inizializzazione del frame principale
            frame = new JFrame("JTressette - Il Gioco");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Calcolo dimensioni dinamiche: usa il 92% della larghezza e l'88% dell'altezza dello schermo
            // ma con un limite massimo (1600x900) 
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int width = (int) Math.min(screenSize.width * 0.92, 1600);
            int height = (int) Math.min(screenSize.height * 0.88, 900);
            
            frame.setSize(width, height);
            frame.setLocationRelativeTo(null); // Centra la finestra nello schermo

            // Inizializzazione dello ScreenManager (gestore dei cambi schermata)
            screenManager = new ScreenManager(frame);
            
            // Creazione dei pannelli della GUI
            MainMenuPanel mainMenu = new MainMenuPanel(screenManager);
            AIPanel aiPanel = new AIPanel(screenManager);
            NicknamePanel nickPanel = new NicknamePanel(screenManager);
            LeaderboardPanel leaderboardPanel = new LeaderboardPanel(screenManager);
            
            // Registrazione degli schermi nel manager
            screenManager.addScreen("MainMenu", mainMenu);
            screenManager.addScreen("AIPanel", aiPanel);
            screenManager.addScreen("Nickname", nickPanel);
            screenManager.addScreen("LeaderboardPanel", leaderboardPanel);

            // Mostra la schermata iniziale
            screenManager.show("MainMenu");
            
            // Caricamento risorse audio tramite SoundManager
            loadResources();

            // Rendi visibile la finestra
            frame.setVisible(true);
        });
    }

    /**
     * Metodo di supporto per il caricamento dei suoni.
     * Centralizza la gestione degli asset audio all'avvio.
     */
    private static void loadResources() {
        try {
            SoundManager.loadSound("bgm", "/mainmusic.wav");
            SoundManager.loadSound("click", "/click.wav");
            SoundManager.loadSound("playCard", "/SoundCard.wav");
            SoundManager.loadSound("win", "/YouWin.wav");
            SoundManager.loadSound("lose", "/YouLose.wav");
            
            // Avvia la musica di sottofondo in loop
            SoundManager.loop("bgm");
        } catch (Exception e) {
            System.err.println("Avviso: Alcuni file audio non sono stati trovati.");
        }
    }

    /**
     * Crea una nuova partita e inizializza il controller di gioco.
     * Viene chiamato quando l'utente conferma il nickname e il numero di avversari.
     * @param aiCount Numero di avversari controllati dalla CPU.
     * @param nickname Nome scelto dal giocatore umano.
     */
    public static void startGameWith(int aiCount, String nickname) {
        // 1. Creazione della lista giocatori (Umano + AI richieste)
        List<Player> players = new ArrayList<>();
        players.add(new HumanPlayer(new UserProfile(nickname)));
        for (int i = 1; i <= aiCount; i++) {
            players.add(new AIPlayer("AI " + i));
        }

        // 2. Inizializzazione del Controller con lo ScreenManager per permettere i cambi di scena
        controller = new GameController(players, screenManager);

        // 3. Creazione del Pannello di gioco e collegamento bidirezionale col controller
        GamePanel gamePanel = new GamePanel(controller);
        controller.setGamePanel(gamePanel);

        // 4. Aggiunta dinamica dello schermo di gioco e visualizzazione
        screenManager.addScreen("Game", gamePanel);
        screenManager.show("Game");

        // 5. Avvio della logica di gioco (distribuzione carte, ecc.)
        controller.startGame();
    }
}
