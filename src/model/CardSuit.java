package model;

/**
 * Definisce i quattro semi classici del mazzo di carte napoletane 
 * utilizzati nel gioco del Tressette.
 * Ogni costante è associata a una stringa che corrisponde al nome del seme
 * utilizzato per il caricamento degli asset grafici.
 */
public enum CardSuit {
    
    /** Seme dei Bastoni */
    BASTONI("Bastoni"),
    
    /** Seme delle Coppe */
    COPPE("Coppe"),
    
    /** Seme dei Denari  */
    DENARI("Denari"),
    
    /** Seme delle Spade */
    SPADE("Spade");

    /** Il nome del seme in formato stringa */
    private final String name;
    
    /**
     * Costruttore privato dell'Enum.
     * @param name Nome leggibile del seme.
     */
    CardSuit(String name) {
        this.name = name;
    }
    
    /**
     * Restituisce il nome del seme. 
     * Viene utilizzato principalmente per comporre il percorso del file immagine.
     * @return Stringa contenente il nome del seme.
     */
    public String getSuitName() { 
        return name; 
    }

    /**
     * Override per una visualizzazione testuale.
     * @return Il nome del seme
     */
    @Override
    public String toString() {
        return name;
    }
}