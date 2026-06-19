package view;

import controller.SoundManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


/**
 * Un componente pulsante personalizzato che utilizza immagini per gli stati "normale" e "premuto".
 * Estende {@link JComponent} per garantire la massima personalizzazione grafica in stile retro/pixel.
 */
public class RetroButton extends JComponent {

    private static final long serialVersionUID = 1L;
    
    /** Immagine visualizzata normalee */
    private Image normal;
    
    /** Immagine visualizzata quando il mouse è premuto sul componente */
    private Image pressed;

    /** Flag che indica se l'utente sta premendo il tasto del mouse */
    private boolean isPressed = false;
    
    /** Azione da eseguire al rilascio del click */
    private Runnable onClick;

    /**
     * Costruttore del RetroButton.
     * Carica le immagini basate sul nome fornito e configura i listener per l'interazione.
     * @param imageName Il nome base dell'immagine .
     */
    public RetroButton(String imageName) {
        loadImages(imageName);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Gestione degli eventi del mouse per simulare il comportamento del pulsante
        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint(); // Forza il disegno dell'immagine 'pressed'
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint(); // Torna al disegno dell'immagine 'normal'

                // Riproduce il suono del click e avvia l'azione se configurata
                SoundManager.play("click");
                
                if (onClick != null)
                    onClick.run();
            }
        });
    }

    /**
     * Carica le risorse grafiche tramite l'utility centralizzata ImageLoader.
     * Non serve più il blocco try-catch qui perché è gestito all'interno del loader.
     * @param baseName Nome del file (es. "PlayButton").
     */
    private void loadImages(String baseName) {
        // Recuperiamo le immagini dalla cache centralizzata
        normal = ImageLoader.getImage("/images/" + baseName + ".png");
        pressed = ImageLoader.getImage("/images/" + baseName + "_Pressed.png");

        // Fallback: se l'immagine premuta non esiste, usa quella normale
        if (pressed == null) {
            pressed = normal;
        }
    }

    /**
     * Imposta il comportamento da eseguire quando il pulsante viene cliccato.
     * @param r Il {@link Runnable} contenente l'azione.
     */
    public void setOnClick(Runnable r) {
        this.onClick = r;
    }

    /**
     * Calcola la dimensione ideale del componente.
     * Se è stata impostata una dimensione fissa esternamente, viene rispettata,
     * altrimenti si adatta alle dimensioni dell'immagine caricata.
     * @return La dimensione del componente.
     */
    @Override
    public Dimension getPreferredSize() {
        if (super.isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        return (normal != null) ? new Dimension(normal.getWidth(null), normal.getHeight(null)) : new Dimension(100, 50);
    }

    /**
     * Disegna l'immagine corrispondente allo stato attuale (premuto o normale).
     */
    @Override
    protected void paintComponent(Graphics g) {
        if (normal == null) return;
        
        Image img = isPressed ? pressed : normal;
        g.drawImage(img, 0, 0, getWidth(), getHeight(), null);
    }
}