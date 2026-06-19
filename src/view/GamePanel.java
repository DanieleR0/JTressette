package view;

import controller.GameController;
import controller.SoundManager;
import model.Card;
import model.Game;
import model.GameEvent;
import model.GameObserver;
import model.HumanPlayer;
import model.Player;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;

/**
 * Pannello principale della partita. 
 * Implementa {@link GameObserver} per aggiornare la UI in base agli eventi del gioco.
 * Coordina la visualizzazione del tavolo, della mano del giocatore e delle informazioni di turno.
 */
public class GamePanel extends JPanel implements GameObserver {
    private static final long serialVersionUID = 1L;
    private final GameController controller;
    private final TablePanel tablePanel;
    private final HandPanel handPanel;
    private final InfoPanel infoPanel;
    
    private Image winImage;
    private Image loseImage;
    private boolean gameEnded = false;
    private boolean isWinner = false;
    
    private Image background;
    private Image cardBack;

    /**
     * Costruttore del GamePanel. Configura il layout, carica le immagini e registra l'observer.
     * @param controller Il controller che gestisce il flusso di gioco.
     */
    public GamePanel(GameController controller) {
        this.controller = controller;
        loadAssets(); 

        setLayout(new BorderLayout());
        setOpaque(false); 

        infoPanel = new InfoPanel(controller);
        tablePanel = new TablePanel(controller);
        handPanel = new HandPanel(controller, tablePanel);

        infoPanel.setOpaque(false);
        handPanel.setOpaque(false);

        add(infoPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(handPanel, BorderLayout.SOUTH);

        // Registrazione al modello per ricevere notifiche sui cambiamenti di stato
        controller.getGameEngine().getGame().addObserver(this);

        // Timer di repaint globale per gestire le animazioni fluide
        Timer t = new Timer(30, e -> repaint());
        t.start();
    }

    /**
     * Carica le risorse grafiche (sfondo, retro carte, icone vittoria/sconfitta).
     */
    private void loadAssets() {
        background = ImageLoader.getImage("/images/background.png");
        cardBack = ImageLoader.getImage("/images/back_card.png");
        winImage = ImageLoader.getImage("/images/win.png");
        loseImage = ImageLoader.getImage("/images/lose.png");
    }

    /**
     * Gestisce il disegno dello sfondo, degli overlay di fine partita e del fade out nero.
     */
    @Override
    protected void paintComponent(Graphics g) {
        // 1. Disegna lo sfondo
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        }
        // 2. Chiama il super per disegnare i pannelli (TablePanel, HandPanel)
        super.paintComponent(g); 

        // 3. SE il gioco è finito, disegna l'overlay SOPRA tutto
        if (gameEnded) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(new Color(0, 0, 0, 100)); 		//scurisce 
            g2.fillRect(0, 0, getWidth(), getHeight());

            Image overlay = isWinner ? winImage : loseImage;
            if (overlay != null) {
                int imgW = 450; 
                int imgH = 250;
                g2.drawImage(overlay, (getWidth() - imgW) / 2, (getHeight() - imgH) / 2 - 50, imgW, imgH, null);
            }
        }
    }

    /**
     * Metodo richiamato dal Modello quando avviene un evento di gioco.
     * @param event L'evento che descrive cosa è successo nel modello.
     */
    @Override
    public void onGameEvent(GameEvent event) {
        SwingUtilities.invokeLater(() -> {
            refresh();

            switch (event.getType()) {
                case CARD_DRAWN:
                case CARD_PLAYED:
                    SoundManager.play("playCard");
                    break;

                case TRICK_COMPLETED:
                    // Blocca l'interazione per permettere di vedere le carte sul tavolo prima di pulirlo
                    controller.getGameEngine().getGame().setTableLocked(true);
                    Timer pause = new Timer(1500, e -> {
                        controller.getGameEngine().getGame().clearTable();
                        controller.getGameEngine().getGame().setTableLocked(false);
                        refresh(); 
                        controller.resumeGame(); 
                        ((Timer)e.getSource()).stop();
                    });
                    pause.setRepeats(false);
                    pause.start();
                    break;

                case GAME_ENDED:
                    handleEndGame(event.getPayload());
                    break;

                case NEW_TURN:
                    infoPanel.refresh();
                    break;
                    
                default:
                    break;
            }
        });
    }

    /**
     * Gestisce lo stato di chiusura della partita, attivando suoni e messaggi finali.
     * @param payload Il giocatore che ha vinto la partita.
     */
    private void handleEndGame(Object payload) {
        this.gameEnded = true;
        SoundManager.stop("bgm"); 
        if (payload instanceof model.HumanPlayer) {
            this.isWinner = true;
            SoundManager.play("win"); 
        } else {
            this.isWinner = false;
            SoundManager.play("lose"); 
        }

        // Aggiorna la UI per mostrare l'overlay di vittoria/sconfitta
        this.remove(handPanel);
        this.remove(infoPanel);
        this.revalidate();
        this.repaint(); 
        // Aspetta 4 secondi per far vedere il risultato, poi torna al menu
        Timer waitTimer = new Timer(4000, e -> {
            controller.getScreenManager().show("MainMenu");
            SoundManager.loop("bgm");
            ((Timer)e.getSource()).stop();
        });
        waitTimer.setRepeats(false);
        waitTimer.start();
    }

    /**
     * Aggiorna tutti i componenti della View per riflettere lo stato attuale del Modello.
     */
    public void refresh() {
        handPanel.refresh();
        tablePanel.repaint();
        infoPanel.refresh();
    }

    // ---------- CLASSI INTERNE ----------

    /**
     * Sotto-pannello per il rendering del tavolo. 
     * Gestisce la disposizione dinamica delle carte CPU e di quelle giocate.
     */
    public class TablePanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final GameController controller;
        public TablePanel(GameController controller) {
            this.controller = controller;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            // Se il gioco è finito, non disegnare le carte sul tavolo - evita sovrappos
            if (gameEnded) return; 

            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Game game = controller.getGameEngine().getGame();
            drawAIOpponents(g2, game.getPlayers());
            drawTableCards(g2, game.getCardsOnTable());
        }

        /** Disegna le mani coperte degli avversari in base al loro numero */
        private void drawAIOpponents(Graphics2D g2, List<Player> players) {
            if (cardBack == null) return;
            int panelW = getWidth(), panelH = getHeight();
            int cardW = 60, cardH = 85;
            int aiCount = 0;
            for (Player p : players) if (!(p instanceof HumanPlayer)) aiCount++;

            int aiIndex = 0;
            for (Player p : players) {
                if (p instanceof HumanPlayer) continue;
                int count = p.getHand().size();
                // Logica di posizionamento: Nord, Est, Ovest
                if (aiCount == 1) drawHandHorizontally(g2, count, (panelW/2)-(count*15/2), 20, cardW, cardH);
                else if (aiCount == 2) {
                    if (aiIndex == 0) drawHandVertically(g2, count, 20, (panelH/2)-(count*15/2), cardW, cardH, true);
                    else drawHandVertically(g2, count, panelW-cardW-20, (panelH/2)-(count*15/2), cardW, cardH, false);
                } else if (aiCount == 3) {
                    if (aiIndex == 0) drawHandVertically(g2, count, 20, (panelH/2)-(count*15/2), cardW, cardH, true);
                    else if (aiIndex == 1) drawHandHorizontally(g2, count, (panelW/2)-(count*15/2), 20, cardW, cardH);
                    else drawHandVertically(g2, count, panelW-cardW-20, (panelH/2)-(count*15/2), cardW, cardH, false);
                }
                aiIndex++;
            }
        }

        private void drawHandHorizontally(Graphics2D g2, int count, int x, int y, int w, int h) {
            for (int j = 0; j < count; j++) g2.drawImage(cardBack, x + (j * 15), y, w, h, null);
        }

        private void drawHandVertically(Graphics2D g2, int count, int x, int y, int w, int h, boolean left) {
            AffineTransform old = g2.getTransform();
            for (int j = 0; j < count; j++) {
                g2.translate(x, y + (j * 15));
                g2.rotate(Math.toRadians(left ? 90 : -90), w/2.0, h/2.0);
                g2.drawImage(cardBack, 0, 0, w, h, null);
                g2.setTransform(old);
            }
        }

        /** Disegna le carte scoperte attualmente al centro del tavolo */
        private void drawTableCards(Graphics2D g2, List<Card> tableCards) {
            int centerX = getWidth()/2 - 50, centerY = getHeight()/2 - 70;
            for (int i = 0; i < tableCards.size(); i++) {
            	Image img = ImageLoader.getImage(tableCards.get(i).getImagePath());
                if (img != null) g2.drawImage(img, centerX + (i * 40), centerY, 100, 145, null);
            }
        }
    }

    /**
     * Sotto-pannello per la mano del giocatore umano.
     * Trasforma le carte del modello in bottoni JButton interattivi.
     */
    public class HandPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final GameController controller;
        public HandPanel(GameController controller, TablePanel table) {
            this.controller = controller;
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
            refresh();
        }
        
        /** Rigenera i bottoni delle carte in base alla mano attuale del giocatore */
        public void refresh() {
            this.removeAll();
            Game game = controller.getGameEngine().getGame();
            Player p = game.getCurrentPlayer();
            if (p instanceof HumanPlayer) {
                for (Card c : p.getHand()) {
                    JButton btn = createCardButton(c);
                    btn.setEnabled(!game.isTableLocked());
                    this.add(btn);
                }
            }
            revalidate(); repaint();
        }
        
        private JButton createCardButton(Card c) {
        	// Recupera l'immagine tramite ImageLoader prima di scalarla
        	Image cardImg = ImageLoader.getImage(c.getImagePath());
        	ImageIcon icon = new ImageIcon(cardImg.getScaledInstance(90, 130, Image.SCALE_SMOOTH));
        	JButton btn = new JButton(icon);
            btn.setPreferredSize(new Dimension(90, 130));
            btn.setContentAreaFilled(false);
            btn.setBorder(BorderFactory.createEmptyBorder());
            btn.addActionListener(e -> controller.playHumanMove(c));
            return btn;
        }
    }

    /**
     * Sotto-pannello superiore per le informazioni testuali (punti, turno).
     */
    public class InfoPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JLabel label;
        private final GameController controller;

        public InfoPanel(GameController controller) {
            this.controller = controller;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));

            // 1. Label centrale per Turno e Punti
            label = new JLabel("In attesa...");
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Arial Black", Font.BOLD, 18));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            add(label, BorderLayout.CENTER);

            // 2. Bottone Esci con Immagine
            try {
                java.net.URL imgURL = getClass().getResource("/images/ExitButton.png");
                if (imgURL != null) {
                    ImageIcon icon = new ImageIcon(imgURL);
                    // ridimensionamento
                    Image scaled = icon.getImage().getScaledInstance(-1, 40, Image.SCALE_SMOOTH);
                    JButton exitBtn = new JButton(new ImageIcon(scaled));
                    
                    exitBtn.setContentAreaFilled(false);
                    exitBtn.setBorderPainted(false);
                    exitBtn.setFocusPainted(false);
                    exitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                    exitBtn.addActionListener(e -> {
                        int scelta = JOptionPane.showConfirmDialog(this, 
                            "Vuoi abbandonare la partita?", "Esci", 
                            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        
                        if (scelta == JOptionPane.YES_OPTION) {
                            SoundManager.stop("bgm");
                            controller.getScreenManager().show("MainMenu");
                            SoundManager.loop("bgm");
                        }
                    });
                    add(exitBtn, BorderLayout.EAST);
                }
            } catch (Exception e) {
                // Fallback testuale se l'immagine non carica
                JButton fallback = new JButton("EXIT");
                add(fallback, BorderLayout.EAST);
            }
        }

        public void refresh() {
            Player p = controller.getGameEngine().getGame().getCurrentPlayer();
            String formattedPoints = String.format("%.2f", p.getPoints());
            label.setText("Turno: " + p.getNickname() + " | Punti: " + formattedPoints);
        }
    }
}