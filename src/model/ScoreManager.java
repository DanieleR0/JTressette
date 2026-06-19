package model;

import java.io.*;
import java.util.*;

/**
 * Gestisce la persistenza e il caricamento dei punteggi e dei profili utente.
 * La classe utilizza un file di testo come database locale e una cache in memoria 
 * per ottimizzare le prestazioni durante le sessioni di gioco.
 */
public class ScoreManager {
    
    /** Percorso del file utilizzato per memorizzare la classifica */
    private static final String FILE_PATH = "leaderboard.txt";
    
    /** * Cache interna per mappare i nickname agli oggetti {@link UserProfile}.
     * Evita letture ridondanti dal disco durante la partita.
     */
    private static final Map<String, UserProfile> cache = new HashMap<>();

    /**
     * Blocco statico di inizializzazione.
     * Viene eseguito al caricamento dela classe per popolare la cache dal file.
     */
    static {
        loadFromFile();
    }

    /**
     * Carica i dati dal file di testo e popola la cache.
     * Se il file non esiste, il metodo termina silenziosamente.
     * I dati sono attesi nel formato: nickname;avatar;vinte;perse;livello;ultimoPunteggio
     */
    private static void loadFromFile() {
        File f = new File(FILE_PATH);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(";");
                if (p.length < 6) continue;
                
                UserProfile up = new UserProfile(p[0]);
                up.setAvatarPath(p[1]);
                up.setGamesWon(Integer.parseInt(p[2]));
                up.setGamesLost(Integer.parseInt(p[3]));
                up.setLevel(Integer.parseInt(p[4]));
                up.setLastScore(Double.parseDouble(p[5]));
                
                cache.put(p[0].toLowerCase().trim(), up);
            }
        } catch (Exception e) {
            System.err.println("Errore caricamento file: " + e.getMessage());
        }
    }

    /**
     * Recupera un profilo dalla cache o ne crea uno nuovo se non esistente.
     * * @param nick Il nickname del giocatore.
     * @return L'oggetto {@link UserProfile} associato al nickname.
     */
    public static UserProfile getOrCreateProfile(String nick) {
        String key = nick.toLowerCase().trim();
        return cache.computeIfAbsent(key, k -> new UserProfile(nick));
    }

    /**
     * Aggiorna le statistiche di un profilo e sincronizza l'intero database su file.
     * Incrementa il numero di vittorie/sconfitte e aggiorna l'ultimo punteggio ottenuto.
     * * @param nick   Il nickname del giocatore da aggiornare.
     * @param points Il punteggio ottenuto nell'ultima partita.
     * @param won    True se il giocatore ha vinto la partita, false altrimenti.
     */
    public static void saveScore(String nick, double points, boolean won) {
        UserProfile playerProfile = getOrCreateProfile(nick);
        
        if (won) playerProfile.registerWin();
        else playerProfile.registerLoss();
        
        playerProfile.setLastScore(points); 

        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH, false))) {
            for (UserProfile up : cache.values()) {
                out.println(up.getNickname() + ";" + 
                            up.getAvatarPath() + ";" + 
                            up.getGamesWon() + ";" + 
                            up.getGamesLost() + ";" + 
                            up.getLevel() + ";" + 
                            up.getLastScore());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Restituisce la classifica dei giocatori ordinata per punteggio decrescente.
     * Legge i dati dal file e applica un ordinamento basato sull'ultima colonna del CSV.
     * * @return Una lista di stringhe, dove ogni stringa rappresenta una riga della classifica.
     */
    public static List<String> getTopScores() {
        List<String> lines = new ArrayList<>();
        File f = new File(FILE_PATH);
        if (!f.exists()) return lines;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String l;
            while ((l = br.readLine()) != null) {
                if (!l.trim().isEmpty()) lines.add(l);
            }
        } catch (Exception e) { e.printStackTrace(); }
        
        // Ordiniamo la classifica per punteggio (colonna 5) decrescente
        lines.sort((a, b) -> {
            try {
                double p1 = Double.parseDouble(a.split(";")[5]);
                double p2 = Double.parseDouble(b.split(";")[5]);
                return Double.compare(p2, p1);
            } catch (Exception e) { return 0; }
        });
        return lines;
    }
}