package model;

/**
 * Rappresenta il profilo persistente dell'utente.
 * Memorizza le statistiche di gioco, il nickname, l'avatar e gestisce
 * la progressione del livello in base alle vittorie ottenute.
 */
public class UserProfile {
	
    private String nickname;
    private String avatarPath;
    private int gamesPlayed;
    private int gamesWon;
    private int gamesLost;
    private int level;
    private double lastScore;
	
    /**
     * Crea un nuovo profilo utente con valori di default.
     * @param nickname Il nome scelto dall'utente.
     */
    public UserProfile (String nickname) {
        this.nickname = nickname;
        this.level = 1;
        this.gamesPlayed = 0;
        this.gamesWon = 0;
        this.gamesLost = 0;
        this.lastScore = 0.0;
    }
	
    // --- METODI LOGICI (BUSINESS LOGIC) ---
	
    /**
     * Registra una vittoria, incrementa i match giocati e aggiorna il livello.
     */
    public void registerWin() {
        gamesPlayed++;
        gamesWon++;
        updateLevel();
    }
	
    /**
     * Registra una sconfitta e incrementa i match giocati.
     */
    public void registerLoss() {
        gamesPlayed++;
        gamesLost++;
        // Il livello viene ricalcolato per coerenza, anche se basato sulle vittorie
        updateLevel();
    }
	
    /**
     * Calcola il livello attuale dell'utente.
     * Il livello aumenta di 1 ogni 10 vittorie.
     */
    private void updateLevel() {
        // Formula: Livello base (1) + 1 livello extra ogni 10 vittorie
        this.level = 1 + (gamesWon / 10);
    }
	
    // --- GETTER E SETTER ---
	
    public String getNickname() { 
        return nickname; 
    }
    
    public String getAvatarPath() { 
        return avatarPath; 
    }
    
    public int getGamesPlayed() { 
        return gamesPlayed; 
    }
    
    public int getGamesWon() { 
        return gamesWon; 
    }
    
    public int getGamesLost() { 
        return gamesLost; 
    }
    
    public int getLevel() { 
        return level; 
    }
    
    public double getLastScore() { return lastScore; }
    public void setLastScore(double score) { this.lastScore = score; }
    
    public void setGamesWon(int g) { this.gamesWon = g; updateLevel(); }
    public void setGamesLost(int g) { this.gamesLost = g; }
    public void setLevel(int l) { this.level = l; }
    
    /**
     * Permette di cambiare il percorso dell'immagine dell'avatar.
     * @param avatarPath Il percorso relativo alla risorsa immagine.
     */
    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }
}
