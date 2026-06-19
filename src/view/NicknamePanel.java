package view;

import controller.ScreenManager;
import main.JTressette;
import model.ScoreManager;
import model.UserProfile;
import javax.swing.*;
import java.awt.*;

/**
 * Pannwllo che permette l'inserimento di un nickname e la selezione di un avatar tra quattro disponibili.
 * Estende {@link FallingCardsPanel} per mantenere la coerenza grafica con il resto dei paneli
 * 
 */
public class NicknamePanel extends FallingCardsPanel {

    private static final long serialVersionUID = 1L;
    /** Percorso relativo dell'immagine avatar attualmente selezionata. Default: av1.png */
    private String selectedAvatarPath = "/images/av1.png"; 

    /**
     * Costruttore del pannello Nickname.
     * Inizializza l'interfaccia utente, i campi di testo e la griglia di selezione degli avatar.
     * Gestisce la logica di passaggio dal setup alla creazione del game engine.
     * * @param manager Il gestore degli schermi per la navigazione tra i pannelli.
     */
    public NicknamePanel(ScreenManager manager) {
        super();
        setLayout(new BorderLayout());

        // --- 1. BARRA SUPERIORE ---
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 10));
        topBar.add(new MusicToggleButton());
        add(topBar, BorderLayout.NORTH);

        // --- 2. AREA CENTRALE ---
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        // Titolo
        JLabel label = new JLabel("Crea il tuo Profilo");
        label.setFont(new Font("Arial Black", Font.BOLD, 22));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Campo Nickname
        JTextField nickField = new JTextField(15);
        nickField.setFont(new Font("Arial", Font.PLAIN, 20));
        nickField.setMaximumSize(new Dimension(300, 45));
        nickField.setAlignmentX(Component.CENTER_ALIGNMENT);
        nickField.setHorizontalAlignment(JTextField.CENTER);

        // --- SEZIONE AVATAR (av1, av2, av3, av4) ---
        JLabel avLabel = new JLabel("Scegli il tuo Avatar:");
        avLabel.setForeground(Color.YELLOW);
        avLabel.setFont(new Font("Arial", Font.BOLD, 16));
        avLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        avatarRow.setOpaque(false);

        // Ciclo per 4 file: av1.png, av2.png, av3.png, av4.png
        for (int i = 1; i <= 4; i++) {
            String path = "/images/av" + i + ".png";
            avatarRow.add(createAvatarButton(path));
        }

        // --- BOTTONI ---
        Dimension btnDim = new Dimension(260, 90);

        RetroButton play = new RetroButton("AvantiButton");
        setupButton(play, btnDim);
        play.setOnClick(() -> {
            String nick = nickField.getText().trim();
            if (nick.isEmpty()) nick = "Giocatore";
            
            // Recupera il profilo dalla cache o crealo (metodo statico)
            UserProfile user = ScoreManager.getOrCreateProfile(nick);
            
            // Imposta l'avatar scelto nell'oggetto in memoria
            user.setAvatarPath(selectedAvatarPath);
            // L'oggetto 'user' è lo stesso che ScoreManager userà alla fine del match.
            
            AIPanel aiPanel = (AIPanel) manager.getPanelByName("AIPanel");
            int aiCount = (aiPanel != null) ? aiPanel.getSelectedAI() : 2;
            
            JTressette.startGameWith(aiCount, user.getNickname());
        });

        RetroButton back = new RetroButton("IndietroButton");
        setupButton(back, btnDim);
        back.setOnClick(() -> manager.show("AIPanel"));

        // Assemblaggio
        box.add(label);
        box.add(Box.createVerticalStrut(15));
        box.add(nickField);
        box.add(Box.createVerticalStrut(25));
        box.add(avLabel);
        box.add(avatarRow);
        box.add(Box.createVerticalStrut(30));
        box.add(play);
        box.add(Box.createVerticalStrut(15));
        box.add(back);

        centerWrapper.add(box);
        add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Crea un pulsante grafico per la selezione dell'avatar.
     * Gestisce il caricamento dell'immagine e il ridimensionamento e la
     *  selezione (bordo colorato) tramite {@link BorderFactory}.
     * * @param path Il percorso relativo della risorsa immagine.
     * @return Un {@link JButton} configurato per la selezione dell'avatar.
     */
    private JButton createAvatarButton(String path) {
        try {
            java.net.URL imgURL = getClass().getResource(path);
            if (imgURL == null) {
                return new JButton("?"); // Fallback se il file non esiste
            }
            
            ImageIcon icon = new ImageIcon(imgURL);
            Image scaled = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            JButton btn = new JButton(new ImageIcon(scaled));
            
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            
            // Imposta il bordo: Giallo per il primo selezionato, bianco per gli altri
            btn.setBorder(BorderFactory.createLineBorder(path.equals(selectedAvatarPath) ? Color.YELLOW : Color.WHITE, 2));
            
            btn.addActionListener(e -> {
                selectedAvatarPath = path;
                // Reset bordi di tutti i fratelli
                for (Component c : btn.getParent().getComponents()) {
                    if (c instanceof JButton) {
                        ((JButton) c).setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
                    }
                }
                // Evidenzia selezione
                btn.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
            });
            return btn;
        } catch (Exception e) {
            return new JButton("Error");
        }
    }

    /**
     * Metodo di utility per applicare uno stile uniforme ai bottoni di navigazione.
     * * @param btn Il componente {@link RetroButton} da configurare.
     * @param d   Le dimensioni fisse da applicare al bottone.
     */
    private void setupButton(RetroButton btn, Dimension d) {
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setPreferredSize(d);
        btn.setMinimumSize(d);
        btn.setMaximumSize(d);
    }
}