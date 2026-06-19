package model;

/**
 * Rappresenta il giocatore umano all'interno del gioco.
 * A differenza dell'AIPlayer, le decisioni di questo giocatore non sono automatizzate
 * ma derivano dall'input diretto dell'utente tramite l'interfaccia grafica.
 */
public class HumanPlayer extends Player {
    
    /** Il profilo utente contenente dati persistenti come il nickname e statistiche */
    private UserProfile profile;

    /**
     * Costruisce un nuovo giocatore umano.
     * @param profile Il profilo {@link UserProfile} associato all'utente.
     */
    public HumanPlayer(UserProfile profile) {
        // Passa il nickname al costruttore della classe base Player
        super(profile.getNickname());
        this.profile = profile;
    }

    /**
     * Recupera il profilo completo dell'utente.
     * @return L'oggetto {@link UserProfile}.
     */
    public UserProfile getProfile() {
        return profile;
    }

    /**
     * Nel caso del giocatore umano, questo metodo restituisce null poiché la scelta
     * della carta è gestita esternamente dal Controller attraverso gli eventi del mouse.
     * * @param s Il seme richiesto (non utilizzato qui).
     * @return Sempre null
     */
    @Override
    public Card chooseCardToPlay(CardSuit s) {
        
        return null; 
    }
}