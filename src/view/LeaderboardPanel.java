package view;

import controller.ScreenManager;
import model.ScoreManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Pannello classifica: visualizza i profili.
 * Supporta l'aggiornamento dinamico tramite il metodo refreshData().
 */
public class LeaderboardPanel extends FallingCardsPanel {
            
    private static final long serialVersionUID = 1L;
    
    /** Pannello interno che funge da contenitore verticale per le righe della classifica */
    private JPanel listPanel;

    /**
     * Costruttore del pannello. Configura l'interfaccia grafica, crea lo scroll pane 
     * e aggiunge il pulsante di ritorno al menu principale.
     * * @param manager Il gestore degli schermi per permettere la navigazione tra i pannelli.
     */
    public LeaderboardPanel(ScreenManager manager) {
        super();
        setLayout(new BorderLayout());

        // 1. HEADER
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("CLASSIFICA");
        titleLabel.setFont(new Font("Arial Black", Font.BOLD, 36));
        titleLabel.setForeground(Color.YELLOW);
        header.add(titleLabel);
        add(header, BorderLayout.NORTH);

        // 2. AREA CENTRALE (Lista Scrollabile)
        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        // Wrapper per GridBagLayout (mantiene la lista centrata se ci sono pochi elementi)
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(listPanel);
        
        JScrollPane scroll = new JScrollPane(centerWrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        // Migliora la velocità dello scroll
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scroll, BorderLayout.CENTER);

        // Caricamento iniziale dei dati
        refreshData();

        // 3. FOOTER
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0)); 

        RetroButton back = new RetroButton("IndietroButton");
        Dimension btnDim = new Dimension(200, 80);
        back.setPreferredSize(btnDim);
        back.setOnClick(() -> manager.show("MainMenu"));

        footer.add(back);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Svuota la visualizzazione attuale e ricarica i dati aggiornati tramite {@link ScoreManager}.
     * Per ogni voce recuperata, viene generato un componente grafico personalizzato 
     * con formattazione HTML per migliorare la leggibilità delle statistiche.
     * * Da invocare tipicamente ogni volta che il pannello viene visualizzato per mostrare i dati più recenti.
     */
    public void refreshData() {
        listPanel.removeAll(); // Pulisce la vecchia visualizzazione

        List<String> scores = ScoreManager.getTopScores();
        
        if (scores.isEmpty()) {
            JLabel empty = new JLabel("Nessun record. Gioca la tua prima partita!");
            empty.setForeground(Color.WHITE);
            empty.setFont(new Font("Arial", Font.ITALIC, 20));
            empty.setAlignmentX(CENTER_ALIGNMENT);
            listPanel.add(empty);
        } else {
            for (String entry : scores) {
                if (entry == null || !entry.contains(";")) continue;

                String[] parts = entry.split(";");
                if (parts.length < 6) continue;

                // Creazione riga
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(700, 90));

                // A. AVATAR
                JLabel avatarIcon = new JLabel();
                try {
                    String path = parts[1];
                    java.net.URL imgURL = getClass().getResource(path);
                    if (imgURL != null) {
                        ImageIcon icon = new ImageIcon(imgURL);
                        Image img = icon.getImage().getScaledInstance(55, 55, Image.SCALE_SMOOTH);
                        avatarIcon.setIcon(new ImageIcon(img));
                    }
                } catch (Exception e) {
                    avatarIcon.setText("[?]"); 
                }

                // B. DATI (Nickname, Vinte/Perse, Livello, Punti)
                String name = parts[0];
                String vinte = parts[2];
                String perse = parts[3];
                String liv = parts[4];
                String pts = parts[5];

                String text = String.format(
                    "<html><body style='width: 450px;'>" +
                    "<font color='white' size='5'><b>%-12s</b></font> " +
                    "<font color='#FFD700'><b>Lv.%s</b></font><br/>" +
                    "<font color='#00FF00'>Vinte: %s</font> | " +
                    "<font color='#FF4444'>Perse: %s</font> | " +
                    "<font color='white'>Punti: <b>%.2f</b></font>" +
                    "</body></html>", name, liv, vinte, perse, Double.parseDouble(pts));

                JLabel dataLabel = new JLabel(text);
                dataLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));

                row.add(avatarIcon);
                row.add(dataLabel);
                
                row.setAlignmentX(CENTER_ALIGNMENT);
                listPanel.add(row);
                listPanel.add(Box.createVerticalStrut(15));
            }
        }

        // Forza il refresh grafico
        listPanel.revalidate();
        listPanel.repaint();
    }
}