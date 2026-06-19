package view;

import controller.ScreenManager;
import javax.swing.*;
import java.awt.*;

/**
 * Rappresenta l'interfaccia del Menu Principale dell'applicazione.
 * Estende {@link FallingCardsPanel} per fornire uno sfondo animato con carte in caduta.
 */
public class MainMenuPanel extends FallingCardsPanel {

    private static final long serialVersionUID = 1L;

    /**
    * Costruttore del Menu Principale.
    * Configura il layout BorderLayout inserendo i componenti nelle diverse zone:
    * - NORTH: Barra superiore (musica) e titolo del gioco.
    * - CENTER: Box verticale contenente i bottoni di navigazione.
    * * @param manager Il gestore degli schermi ({@link ScreenManager}) utilizzato per il cambio di pannelli.
    */
    public MainMenuPanel(ScreenManager manager) {
        super();
        setLayout(new BorderLayout());

        // --- 1. AREA SUPERIORE ---
        JPanel northPanel = new JPanel();
        northPanel.setOpaque(false);
        northPanel.setLayout(new BorderLayout()); 

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 10));
        topBar.add(new MusicToggleButton());
        northPanel.add(topBar, BorderLayout.NORTH);

        JPanel titleContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleContainer.setOpaque(false);
        titleContainer.setBorder(BorderFactory.createEmptyBorder(100, 0, 0, 0)); 
        titleContainer.add(new RetroTitle());
        northPanel.add(titleContainer, BorderLayout.CENTER);

        add(northPanel, BorderLayout.NORTH);

        // --- 2. AREA BOTTONI ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        JPanel buttonBox = new JPanel();
        buttonBox.setOpaque(false);
        buttonBox.setLayout(new BoxLayout(buttonBox, BoxLayout.Y_AXIS));
        
        Dimension btnDim = new Dimension(260, 90);

        // Bottone Play
        RetroButton play = new RetroButton("PlayButton");
        setupButton(play, btnDim);
        play.setOnClick(() -> manager.show("AIPanel"));

        // Bottone Classifica (CON REFRESH)
        RetroButton leaderboard = new RetroButton("ClassificaButton");
        setupButton(leaderboard, btnDim);
        leaderboard.setOnClick(() -> {
            // Recupero il pannello dal manager e chiamo il refresh dei dati
            JPanel lb = manager.getPanelByName("LeaderboardPanel");
            if (lb instanceof LeaderboardPanel) {
                ((LeaderboardPanel) lb).refreshData();
            }
            manager.show("LeaderboardPanel");
        });

        // Bottone Esci
        RetroButton exit = new RetroButton("ExitButton");
        setupButton(exit, btnDim);
        exit.setOnClick(() -> System.exit(0));

        buttonBox.add(play);
        buttonBox.add(Box.createVerticalStrut(20));
        buttonBox.add(leaderboard);
        buttonBox.add(Box.createVerticalStrut(20));
        buttonBox.add(exit);

        centerPanel.add(buttonBox);
        add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * Metodo di utility per standardizzare l'allineamento e le dimensioni dei bottoni del menu.
     * * @param btn Il componente {@link RetroButton} da configurare.
     * @param d   La dimensione desiderata ({@link Dimension}) del bottone.
     */
    private void setupButton(RetroButton btn, Dimension d) {
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setPreferredSize(d);
        btn.setMinimumSize(d);
        btn.setMaximumSize(d);
    }
}