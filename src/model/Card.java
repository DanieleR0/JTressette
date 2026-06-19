package model;


/**
 * Rappresenta una singola carta da gioco nel mazzo di Tressette.
 * Ogni carta è definita da un seme ({@link CardSuit}) e un valore ({@link CardValue}).
 * Include la logica per il caricamento automatico della propria immagine grafica.
 */
public class Card {

    /** Il seme della carta (Denara, Coppe, Spade, Bastoni) */
    private final CardSuit suit;
    
    /** Il valore nominale e gerarchico della carta  */
    private final CardValue value;
    
    /** Path dell'immagine che ci interessa */
    private final String imagePath;

    /**
     * Costruisce una carta e carica la relativa immagine dal classpath.
     * @param suit Il seme della carta.
     * @param value Il valore della carta.
     */
    public Card(CardSuit suit, CardValue value) {
        this.suit = suit;
        this.value = value;
        this.imagePath = "/cards/" + suit.getSuitName() + "_" + value.getCardName() + ".png";
    }

    
    // ------- GETTERS ------- //
    
    /**
     * Restituisce il valore in punti della carta per il calcolo del punteggio finale.
     * @return Il punteggio (es. 1.0 per l'Asso, 0.33 per le figure).
     */
    public double getPointValue() {
        return value.getPointValue();
    }


    /** @return Il seme della carta */
    public CardSuit getSuit() {
        return suit;
    }

    /** @return Il valore della carta */
    public CardValue getValue() {
        return value;
    }
    
    /** @return il path dell'image */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Rappresentazione testuale della carta utile per il debugging.
     * @return Stringa nel formato "Valore di Seme".
     */
    @Override
    public String toString() {
        return value.getCardName() + " di " + suit.getSuitName();
    }
}