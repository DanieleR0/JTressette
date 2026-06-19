package view;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Image;

/**
 * Rappresenta una singola carta animata che cade sullo sfondo dei menu.
 * Gestisce autonomamente la propria posizione e il livello di trasparenza (fade-out).
 */
public class AnimatedCard {
    private final Image img;
    private float x;
    private float y;
    private final float speedY;
    private float alpha;

    /**
     * Inizializza una carta in una posizione casuale sopra lo schermo.
     * @param img L'immagine della carta da disegnare.
     * @param startX Coordinata X iniziale.
     */
    public AnimatedCard(Image img, float startX) {
        this.img = img;
        this.x = startX;
        this.y = -200; // Inizia ben sopra l'area visibile per un ingresso fluido
        // Velocità variabile per dare un senso di profondità e caos naturale
        this.speedY = 1.5f + (float)(Math.random() * 2.5); 
        this.alpha = 1.0f;
    }

    /**
     * Aggiorna lo stato della carta per il frame successivo.
     * Sposta la carta verso il basso e ne riduce gradualmente l'opacità.
     */
    public void update() {
        y += speedY;
        alpha -= 0.004f; 

        if (alpha < 0) {
            alpha = 0;
        }
    }
    /**
     * Verifica se la carta è diventata completamente trasparente.
     * Usato dal pannello per rimuovere la carta dalla lista ed evitare spreco di memoria.
     * @return true se la carta non è più visibile.
     */
    public boolean isInvisible() {
        return alpha <= 0;
    }

    /**
     * Disegna la carta applicando l'effetto di trasparenza corrente.
     * @param g2 Il contesto grafico 2D.
     */
    public void draw(Graphics2D g2) {
        // Salviamo il composite originale per non influenzare altri elementi del pannello
        Composite old = g2.getComposite();
        
        // Applichiamo la trasparenza (Alpha)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        
        // Disegno effettivo
        g2.drawImage(img, (int)x, (int)y, null);
        // Ripristiniamo il contesto originale
        g2.setComposite(old);
    }
}
