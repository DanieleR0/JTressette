package view;

import javax.swing.*;
import java.awt.*;

/**
 * Componente grafico per il titolo del gioco con animazione pulsante .
 * Carica un'immagine e ne varia ciclicamente le dimensioni per creare un effetto dinamico.
 */
public class RetroTitle extends JComponent {

    private static final long serialVersionUID = 1L;
    
    /** L'immagine del titolo del gioco */
    private Image img;
    
    /** Fattore di scala attuale (1.0f = dimensione originale) */
    private float pulse = 1f;
    
    /** Direzione dell'animazione: true per ingrandire, false per rimpicciolire */
    private boolean grow = true;

    /**
     * Inizializza il componente, carica l'asset e avvia il Timer per l'animazione.
     */
    public RetroTitle() {
        loadImage();

        // Timer per l'animazione di "respiro" (circa 20 aggiornamenti al secondo)
        Timer t = new Timer(50, e -> {
            // Modifica il fattore di scala
            if (grow) pulse += 0.01f;
            else      pulse -= 0.01f;

            // Inverte la direzione ai limiti stabiliti
            if (pulse > 1.07f) grow = false;
            if (pulse < 0.91f) grow = true;

            // Richiede il ridisegno del componente con la nuova scala
            repaint();
        });
        t.start();
    }

    /**
     * Recupera l'immagine del titolo tramite il caricatore centralizzato.
     */
    private void loadImage() {
        // Semplice, pulito e gestito dalla cache
        this.img = ImageLoader.getImage("/images/Titolo.png");
    }
    
    /**
     * Definisce la dimensione ideale del componente in base all'immagine caricata.
     */
    @Override
    public Dimension getPreferredSize() {
        if (img == null) return new Dimension(200, 100);
        return new Dimension(img.getWidth(null), img.getHeight(null));
    }

    /**
     * Gestisce il rendering dell'immagine centrata e scalata in base al valore di pulse.
     */
    @Override
    protected void paintComponent(Graphics g) {
        if (img == null) return;

        Graphics2D g2 = (Graphics2D) g;
        
        // per rendere più fluido l'effetto
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Calcola le dimensioni scalate
        int w = (int)(img.getWidth(null)  * pulse);
        int h = (int)(img.getHeight(null) * pulse);
        
        // Calcola le coordinate per centrare l'immagine nel componente
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;

        g2.drawImage(img, x, y, w, h, null);
    }
}