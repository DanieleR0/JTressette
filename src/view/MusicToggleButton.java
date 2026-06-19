package view;

import controller.SoundManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;

/**
 * Un componente {@link JButton} personalizzato per gestire l'attivazione e la disattivazione dell'audio.
 * Il bottone cambia dinamicamente la propria icona (SoundOn/SoundOff) in base allo stato
 * globale definito nel {@link SoundManager}.
 * * Utilizza un {@link java.awt.event.HierarchyListener} per assicurarsi che l'icona sia corretta
 * ogni volta che il componente viene visualizzato a schermo, garantendo la coerenza tra diversi pannelli.
 */
public class MusicToggleButton extends JButton {

    private static final long serialVersionUID = 1L;
    /** Icona visualizzata quando l'audio è attivo */
    private ImageIcon iconOn;
    /** Icona visualizzata quando l'audio è silenziato (Mute) */
    private ImageIcon iconOff;

    /**
     * Costruttore del bottone. 
     * Configura lo stile visivo, carica le risorse grafiche e registra i
     *  listener per le azioni e i cambiamenti di gerarchia.
     */
    public MusicToggleButton() {
        super();
        
        // 1. STILE
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        
        // 2. (Verifica che i nomi siano esatti: SoundOn.png e SoundOff.png)
        loadIcons();
        
        // 3.  Aggiorna l'icona ogni volta che il bottone viene mostrato
        this.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                updateIcon();
            }
        });

        // 4. AZIONE
        addActionListener(e -> {
            SoundManager.toggleMute();
            if (!SoundManager.isMuted()) {
                SoundManager.play("click");
            }
            updateIcon();
        });

        // Primo check
        updateIcon();
    }

    /**
     * Carica le immagini dal pacchetto risorse '/images/'.
     * Se le immagini sono presenti, le ridimensiona a 45x45 pixel.
     * In caso di mancato caricamento, il bottone utilizzerà un'etichetta testuale come fallback.
     */
    private void loadIcons() {
        try {
            // NOTA: Controlla se i file si chiamano SoundOn.png o sound_on.png nel tuo disco!
            java.net.URL urlOn = getClass().getResource("/images/SoundOn.png");
            java.net.URL urlOff = getClass().getResource("/images/SoundOff.png");

            if (urlOn != null && urlOff != null) {
                iconOn = new ImageIcon(new ImageIcon(urlOn).getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH));
                iconOff = new ImageIcon(new ImageIcon(urlOff).getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH));
                setText(""); 
            } else {
                // Se non trova le immagini, usa il testo per non lasciarlo invisibile
                setText(SoundManager.isMuted() ? "OFF" : "ON");
                setForeground(Color.WHITE);
            }
        } catch (Exception e) {
            setText("??");
        }
    }

    /**
     * Sincronizza l'icona o il testo del bottone con lo stato attuale del {@link SoundManager}.
     * Determina quale icona mostrare (Audio On o Audio Off) e forza il ridisegno del componente.
     */
    public void updateIcon() {
        if (iconOn != null && iconOff != null) {
            setIcon(SoundManager.isMuted() ? iconOff : iconOn);
        } else {
            setText(SoundManager.isMuted() ? "OFF" : "ON");
        }
        repaint();
    }
}