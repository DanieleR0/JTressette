package model;

/**
 * Interfaccia che definisce un osservatore del gioco.
 * Qualsiasi classe che desideri reagire ai cambiamenti dello stato del gioco 
 * (come la View per aggiornare la grafica) deve implementare questa interfaccia
 * e registrarsi presso l'oggetto {@link Game}.
 */
public interface GameObserver {
    
    /**
     * Metodo invocato dal Modello ogni volta che si verifica un evento rilevante.
     * @param event L'oggetto {@link GameEvent} che contiene il tipo di evento 
     * e i dati associati (payload).
     */
    void onGameEvent(GameEvent event);
}