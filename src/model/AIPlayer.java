package model;

import java.util.Comparator;
import java.util.List;

/**
 * Rappresenta un giocatore controllato dall'Intelligenza Artificiale.
 * Implementa una logica decisionale automatizzata per la scelta delle carte da giocare.
 * Estende la classe astratta {@link Player}.
 */
public class AIPlayer extends Player {

    /**
     * Costruisce un nuovo giocatore AI.
     * @param nickname Il nome visualizzato per l'AI (es. "CPU 1").
     */
    public AIPlayer(String nickname) {
        super(nickname);
    }

    /**
     * Logica di scelta della carta da giocare. 
     * L'AI segue una strategia gearchica:
     * 1. Se esiste un seme richiesto (obbligo di risposta), gioca la carta di quel seme con il valore più basso.
     * 2. Se non ha il seme richiesto o se è il primo a giocare, gioca la carta più bassa in assoluto della sua mano.
     * * @param requiredSuit Il seme della prima carta giocata in questo turno (può essere null se l'AI apre).
     * @return La {@link Card} scelta per essere giocata.
     */
    @Override
    public Card chooseCardToPlay(CardSuit requiredSuit) {
        
        // 1. TENTATIVO DI RISPOSTA AL SEME (Seme richiesto presente)
        if (requiredSuit != null) {
            // Filtra la mano per trovare carte dello stesso seme
            List<Card> sameSuitCards = hand.stream()
                    .filter(c -> c.getSuit() == requiredSuit)
                    .toList();

            // Se possiede il seme, sceglie la carta più debole (valore minimo) per "risparmiare" le alte
            if (!sameSuitCards.isEmpty()) {
                return sameSuitCards.stream()
                        .min(Comparator.comparingInt(c -> c.getValue().getCardValue()))
                        .orElse(null);
            }
        }

        // 2. SCELTA DI APERTURA O MANCANZA DEL SEME RICHIESTO
        // Gioca la carta più bassa tra tutte quelle disponibili in mano
        return hand.stream()
                .min(Comparator.comparingInt(c -> c.getValue().getCardValue()))
                .orElse(null);
    }
}