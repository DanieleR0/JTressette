package model;

/**
 * Definisce i valori nominali, la gerarchia di presa e il punteggio delle carte.
 * Nel Tressette, la gerarchia di presa non segue l'ordine numerico classico.
 */
public enum CardValue {
    
    /** Il Tre: carta più forte per la presa (10), vale 1/3 di punto */
    TRE(10, "Tre", 0.33),
    
    /** Il Due: seconda carta più forte (9), vale 1/3 di punto */
    DUE(9, "Due", 0.33),
    
    /** L'Asso: terza carta per la presa (8), vale 1 punto intero */
    ASSO(8, "Asso", 1.0),
    
    /** Il Re (Figura): forza 7, vale 1/3 di punto */
    RE(7, "Re", 0.33),
    
    /** Il Cavallo (Figura): forza 6, vale 1/3 di punto */
    CAVALLO(6, "Cavallo", 0.33),
    
    /** Il Fante (Figura): forza 5, vale 1/3 di punto */
    FANTE(5, "Fante", 0.33),
    
    /** Sette, Sei, Cinque, Quattro: carte "scartine", non danno punti e hanno forza decrescente */
    SETTE(4, "Sette", 0.0),
    SEI(3, "Sei", 0.0), 
    CINQUE(2, "Cinque", 0.0), 
    QUATTRO(1, "Quattro", 0.0);
    
    /** Valore numerico per determinare chi vince la mano */
    private final int power;
    
    /** Nome della carta usato per caricare i file immagine */
    private final String cardName;
    
    /** Valore in punti per il calcolo del punteggio finale della squadra */
    private final double pointValue;

    /**
     * Costruttore dell'Enum per definire le proprietà di ogni valore di carta.
     * @param power Valore gerarchico (1-10).
     * @param cardName Nome testuale.
     * @param pointValue Punteggio assegnato.
     */
    CardValue(int power, String cardName, double pointValue) {
        this.power = power;
        this.cardName = cardName;
        this.pointValue = pointValue;
    }
    
    //------- GETTER -------\\
    
    /** * Restituisce il potere di presa.
     * @return un intero dove il valore più alto vince la mano.
     */
    public int getCardValue() {
        return power;
    }

    /** @return Il nome della carta in formato stringa. */
    public String getCardName() {
        return cardName;
    }

    /** @return Il valore della carta ai fini del conteggio punti */
    public double getPointValue() {
        return pointValue;
    }
}