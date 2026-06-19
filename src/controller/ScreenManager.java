package controller;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestore centralizzato della navigazione tra le schermate (schermi).
 * Utilizza un {@link CardLayout} per permettere lo scambio rapido di pannelli
 * all'interno del frame principale, mantenendo un registro di tutti gli schermi aggiunti.
 */
public class ScreenManager {

    /** Il layout che gestisce la sovrapposizione dei pannelli */
    private final CardLayout layout;
    
    /** Il contenitore principale che ospita tutti i pannelli del gioco */
    private final JPanel mainPanel;
    
    /** Mappa per associare un nome univoco a ogni istanza di JPanel */
    private final Map<String, JPanel> map = new HashMap<>();

    /**
     * Costruisce lo ScreenManager e lo imposta come pannello dei contenuti del frame.
     * @param frame Il {@link JFrame} principale dell'applicazione.
     */
    public ScreenManager(JFrame frame) {
        this.layout = new CardLayout();
        this.mainPanel = new JPanel(layout);
        
        // Imposta il mainPanel come area principale visibile della finestra
        frame.setContentPane(mainPanel);
    }

    /**
     * Registra un nuovo pannello (schermo) nel gestore.
     * @param name Nome univoco identificativo della schermata (es. "MainMenu", "Game").
     * @param panel L'istanza del pannello da aggiungere.
     */
    public void addScreen(String name, JPanel panel) {
        map.put(name, panel);
        mainPanel.add(panel, name);
    }

    /**
     * Cambia la visualizzazione corrente portando in primo piano lo schermo richiesto.
     * @param name Il nome identificativo dello schermo da mostrare.
     */
    public void show(String name) {
        // CardLayout si occupa di nascondere il pannello attuale e mostrare quello nuovo
        layout.show(mainPanel, name);
        
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Recupera un'istanza di un pannello tramite il suo nome.
     * Utile per accedere a metodi specifici di un pannello senza ricrearlo.
     * @param name Il nome dello schermo richiesto.
     * @return Il {@link JPanel} corrispondente, o null se non trovato.
     */
    public JPanel getPanelByName(String name) {
        return map.get(name);
    }

    /**
     * Restituisce il contenitore principale.
     * @return Il pannello che ospita il CardLayout.
     */
    public JPanel getMainPanel() {
        return mainPanel;
    }
}