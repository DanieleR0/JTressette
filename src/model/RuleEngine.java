package model;

import java.util.List;

/**
 * Definisce il contratto per il motore delle regole di gioco.
 * Per gestire la validità delle mosse, la determinazione dei vincitori e
 *  il calcolo dei punti.
 */
public interface RuleEngine {

    /**
     * Verifica se la carta scelta dal giocatore può essere giocata legalmente.
     * Controlla l'obbligo di rispondere al seme (palo).
     *
     * @param player Il giocatore che tenta la mossa.
     * @param card La carta scelta.
     * @param requiredSuit Il seme della prima carta giocata in questa mano (null se è l'apertura).
     * @return true se la mossa è valida, false altrimenti.
     */
    boolean isValidPlay(Player player, Card card, CardSuit requiredSuit);

    /**
     * Analizza le carte sul tavolo al termine di unamano e decreta il vincitore.
     *
     * @param cardsOnTable Lista delle carte giocate in ordine cronologico.
     * @param players Lista dei partecipanti alla partita.
     * @param trickStartPlayerIndex Indice del giocatore che ha aperto la mano.
     * @param requiredSuit Il seme che comanda la mano.
     * @return Il {@link Player} che ha vinto la mano.
     */
    Player determineTrickWinner(List<Card> cardsOnTable, List<Player> players, int trickStartPlayerIndex, CardSuit requiredSuit);

    /**
     * Calcola la somma dei punti totalizzati dalle carte presenti sul tavolo.
     *
     * @param cardsOnTable Le carte da conteggiare.
     * @return Il totale dei punti (es. 1.0 per l'Asso, 0.33 per le figure).
     */
    double calculateTrickPoints(List<Card> cardsOnTable);

    /**
     * Verifica se sono state raggiunte le condizioni per terminare la partita.
     *
     * @param players La lista dei giocatori con i relativi punteggi aggiornati.
     * @return true se il gioco deve finire, false altrimenti.
     */
    boolean isGameOver(List<Player> players);
}