package view;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Pannello di base per l'interfaccia grafica che fornisce uno sfondo animato.
 * Implementa un effetto di "pioggia di carte" e un'entrata in dissolvenza (fade-in).
 * Viene utilizzato come classe madre per tutti i menu del gioco.
 */
public class FallingCardsPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    
    /** Immagine di sfondo del pannello */
    private Image background;
    
    /** Lista delle carte in fase di animazione */
    private final List<AnimatedCard> cards = new ArrayList<>();
    /** Pool di immagini caricate dalla cartella resources per le carte animate */
    private final List<Image> cardImages = new ArrayList<>();
    
    /** Timer dedicato all'aggiornamento della posizione delle carte */
    private Timer cardTimer; 
    /** Timer dedicato alla generazione periodica di nuove carte */
    private Timer spawnTimer;
    
    /** Livello di opacità del pannello (da 0.0f a 1.0f) per l'effetto fade-in */
    private float opacity = 0f;

    /**
     * Costruttore del pannello. Inizializza il layout, carica le risorse 
     * e avvia i thread di animazione e l'effetto di dissolvenza iniziale.
     */
    public FallingCardsPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        loadBackground();
        loadCardImages();
        startAnimationTimers();
        
        // Timer per l'effetto fade-in all'apertura del pannello
        Timer fadeTimer = new Timer(20, e -> {
            opacity += 0.03f;
            if (opacity >= 1f) {
                opacity = 1f;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        fadeTimer.start();
    }

    /**
     * Carica l'immagine di sfondo dai file di risorsa interni.
     */
    private void loadBackground() {
        try (InputStream is = getClass().getResourceAsStream("/images/background.png")) {
            if (is != null) background = ImageIO.read(is);
        } catch (Exception e) { 
            System.err.println("Errore: Impossibile caricare background.png"); 
        }
    }

    /**
     * Scansiona la cartella delle risorse e carica tutte le immagini PNG 
     * che verranno utilizzate per l'animazione delle carte cadenti.
     */
    protected void loadCardImages() {
        try {
            File folder = new File("resources/cards");
            File[] files = folder.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().toLowerCase().endsWith(".png")) {
                        cardImages.add(new ImageIcon(f.getAbsolutePath()).getImage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Inizializza e avvia i {@link Timer} di Swing per la gestione dell'animazione.
     * Il primo timer gestisce il refresh fisico (30 FPS), il secondo gestisce il tempo di spawn.
     */
    protected void startAnimationTimers() {
        // Ciclo di aggiornamento delle posizioni delle carte
        cardTimer = new Timer(33, e -> {
            Iterator<AnimatedCard> it = cards.iterator();
            while (it.hasNext()) {
                AnimatedCard c = it.next();
                c.update();
                // Rimuove la carta dalla memoria se non è più visibile
                if (c.isInvisible()) it.remove();
            }
            repaint();
        });
        cardTimer.start();

        // Genera una nuova carta ogni 500 millisecondi
        spawnTimer = new Timer(500, e -> spawnRandomCard());
        spawnTimer.start();
    }

    /**
     * Crea una nuova istanza di {@link AnimatedCard} in una posizione X casuale 
     * e la aggiunge alla lista di rendering.
     */
    private void spawnRandomCard() {
        if (cardImages.isEmpty()) return;
        Image img = cardImages.get((int)(Math.random() * cardImages.size()));
        float x = (float)(Math.random() * (getWidth() - 100)); 
        cards.add(new AnimatedCard(img, x));
    }

    /**
     * Esegue il rendering del pannello. Disegna prima lo sfondo scalato 
     * per coprire l'intera area, poi le carte animate sopra di esso.
     * * @param g Il contesto grafico {@link Graphics} fornito dal sistema.
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // Applica l'opacità per il fade-in globale
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));

        // 1) Disegno dello sfondo con logica di scaling "Aspect Fill"
        if (background != null) {
            int w = getWidth(), h = getHeight();
            double bw = background.getWidth(null);
            double bh = background.getHeight(null);
            double scale = Math.max((double)w / bw, (double)h / bh);

            int drawW = (int)(bw * scale);
            int drawH = (int)(bh * scale);
            int x = (w - drawW) / 2;
            int y = (h - drawH) / 2;

            g2.drawImage(background, x, y, drawW, drawH, null);
        }
        // 2) Disegno delle carte animate
        for (AnimatedCard c : cards) {
            c.draw(g2);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
