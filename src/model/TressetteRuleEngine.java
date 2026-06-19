package model;

import java.util.List;

/**
 * Implementazione specifica delle regole del gioco del Tressette.
 * Gestisce la validità delle mosse (obbligo di rispondere al seme),
 * la gerarchia delle prese e il calcolo dei punteggi.
 */
public class TressetteRuleEngine implements RuleEngine {

    /**
     * Verifica se la giocata è permessa.
     * Nel Tressette vige l'obbligo di rispondere al seme :
     * se il giocatore ha una carta dello stesso seme della prima giocata, deve usarla.
     */
    @Override
    public boolean isValidPlay(Player player, Card card, CardSuit requiredSuit) {
        // Se è la prima carta della mano, qualsiasi carta è valida
        if (requiredSuit == null) return true;
        
        // Se la carta giocata segue il seme richiesto, è valida
        if (card.getSuit() == requiredSuit) return true;
        
        /* * Se il giocatore NON segue il seme, la mossa è valida SOLO se 
         * non possiede effettivamente nessuna carta di quel seme in mano.
         */
        return player.getHand().stream().noneMatch(c -> c.getSuit() == requiredSuit);
    }

    /**
     * Determina chi vince la presa sul tavolo.
     * Vince chi ha giocato la carta con il valore gerarchico più alto del seme di apertura.
     */
    @Override
    public Player determineTrickWinner(List<Card> cardsOnTable, List<Player> players, int trickStartPlayerIndex, CardSuit requiredSuit) {
        // Assumiamo che la prima carta sia la migliore momentanea
        Card bestCard = cardsOnTable.get(0);
        int winnerLocalIndex = 0;

        // Confrontiamo con le altre carte giocate
        for (int i = 1; i < cardsOnTable.size(); i++) {
            Card current = cardsOnTable.get(i);
            
            // Una carta vince solo se è dello stesso seme di apertura ed è più forte
            if (current.getSuit() == requiredSuit && 
                current.getValue().getCardValue() > bestCard.getValue().getCardValue()) {
                bestCard = current;
                winnerLocalIndex = i;
            }
        }
        
        // Calcolo dell'indice globale del giocatore basato su chi ha iniziato il turno
        int globalIndex = (trickStartPlayerIndex + winnerLocalIndex) % players.size();
        return players.get(globalIndex);
    }

    /**
     * Somma il valore in punti di tutte le carte giocate nella passata.
     */
    @Override
    public double calculateTrickPoints(List<Card> cardsOnTable) {
        return cardsOnTable.stream()
                .mapToDouble(Card::getPointValue)
                .sum();
    }

    /**
     * Verifica se la partita è terminata.
     * Il gioco finisce quando i giocatori esauriscono le carte.
     */
    @Override
    public boolean isGameOver(List<Player> players) {
        // 
        for (Player p : players) {
            if (!p.getHand().isEmpty()) return false;
        }
        return true; 
    }
}