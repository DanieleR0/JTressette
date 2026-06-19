package model;

/**
 * Rappresenta un evento generato dal motore di gioco per notificare i cambiamenti di stato.
 * Segue il pattern Observer: viene creato dal {@link Game} e inviato ai {@link GameObserver}.
 */
public class GameEvent {

    /**
     * Tipi di eventi che possono verificarsi durante una partita.
     */
    public enum EventType {
        /** Una carta è stata posata sul tavolo  */
        CARD_PLAYED,
        
        /** La mano (passasta) è terminata, qualcuno ha preso le carte  */
        TRICK_COMPLETED,
        
        /** È iniziato il turno di un nuovo giocatore  */
        NEW_TURN,
        
        /** La partita è stata inizializzata e le carte distribuite  */
        GAME_STARTED,
        
        /** La partita è finita, viene decretato il vincitore finale  */
        GAME_ENDED, 
        
        /** I giocatori hanno pescato nuove carte dal mazzo  */
        CARD_DRAWN
    }

    /** Il tipo specifico di evento verificatosi */
    private final EventType type;
    
    /** I dati associati all'evento (può essere una Card, un Player o null) */
    private final Object payload;

    /**
     * Costruisce un nuovo evento di gioco.
     * @param type Il tipo di evento (dall'enum EventType).
     * @param payload L'oggetto contenente i dati dell'evento.
     */
    public GameEvent(EventType type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    /** @return Il tipo dell'evento per permettere alla View di decidere cosa fare. */
    public EventType getType() {
        return type;
    }

    /** * Restituisc e i dati dell'evento. 
     * La View dovrà effettuare il cast 
     * @return L'oggetto associato all'evento.
     */
    public Object getPayload() {
        return payload;
    }
}