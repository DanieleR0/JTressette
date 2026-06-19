package view;

import controller.ScreenManager;
import javax.swing.*;
import java.awt.*;
import java.util.Enumeration;

/**
 * Pannello di configurazione per la selezione del numero di avversari controllati dalla CPU.
 * Estende {@link FallingCardsPanel} per mantenere l'animazione di sfondo.
 */
public class AIPanel extends FallingCardsPanel {
    private static final long serialVersionUID = 1L;
    
    /** Gruppo di bottoni per garantire la selezione singola del numero di AI */
    private final ButtonGroup group = new ButtonGroup();

    /**
     * Costruisce il pannello di selezione AI.
     * @param manager Il controller per la navigazione tra le schermate.
     */
    public AIPanel(ScreenManager manager) {
        super();
        setLayout(new BorderLayout());

        // --- BARRA SUPERIORE ---
        // Contiene il toggle per la musica, allineato a destra
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 10));
        topBar.add(new MusicToggleButton());
        add(topBar, BorderLayout.NORTH);

        // --- CORPO CENTRALE ---
        // Usa GridBagLayout per centrare perfettamente il box delle opzioni
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        // Titolo della sezione
        JLabel label = new JLabel("Seleziona il numero di avversari AI");
        label.setFont(new Font("Arial Black", Font.BOLD, 22));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Pannello per i Buttons (1, 2 o 3 avversari)
        JPanel radios = new JPanel();
        radios.setOpaque(false);
        String[] options = {"1", "2", "3"};
        for (String s : options) {
            JRadioButton rb = new JRadioButton(s);
            rb.setOpaque(false);
            rb.setForeground(Color.WHITE);
            rb.setFont(new Font("Arial", Font.BOLD, 20));
            if (s.equals("1")) rb.setSelected(true); // Default: 2 avversari
            group.add(rb);
            radios.add(rb);
        }

        // --- BOTTONI DI NAVIGAZIONE ---
        Dimension btnDim = new Dimension(260, 90);

        // Bottone Avanti: porta alla schermata di inserimento Nickname
        RetroButton next = new RetroButton("AvantiButton");
        setupButton(next, btnDim);
        next.setOnClick(() -> manager.show("Nickname"));

        // Bottone Indietro: torna al Menu Principale
        RetroButton back = new RetroButton("IndietroButton");
        setupButton(back, btnDim);
        back.setOnClick(() -> manager.show("MainMenu"));

        // Assemblaggio del layout verticale
        box.add(label);
        box.add(Box.createVerticalStrut(20));
        box.add(radios);
        box.add(Box.createVerticalStrut(30));
        box.add(next);
        box.add(Box.createVerticalStrut(15));
        box.add(back);

        centerWrapper.add(box);
        add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Configura le dimensioni fisse e l'allineamento di un RetroButton.
     * Necessario per evitare che il LayoutManager deformi i bottoni grafici.
     */
    private void setupButton(RetroButton btn, Dimension d) {
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setPreferredSize(d);
        btn.setMinimumSize(d);
        btn.setMaximumSize(d);
    }

    /**
     * Recupera il numero di AI selezionato dall'utente.
     * @return Un intero compreso tra 1 e 3.
     */
    public int getSelectedAI() {
        for (Enumeration<AbstractButton> e = group.getElements(); e.hasMoreElements(); ) {
            AbstractButton b = e.nextElement();
            if (b.isSelected()) return Integer.parseInt(b.getText());
        }
        return 1; // Valore di fallback
    }
}