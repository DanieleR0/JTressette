package controller;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestore centralizzato dell'audio del gioco.
 * Carica i file audio in memoria come {@link Clip} per garantire una riproduzione 
 * immediata e senza latenza. Supporta la riproduzione singola, in loop e il sistema mute.
 */
public class SoundManager {
    
    /** Mappa che associa un identificativo testuale alla risorsa audio caricata */
    private static final Map<String, Clip> sounds = new HashMap<>();
    
    /** Stato globale del muto (influisce principalmente sulla musica di sottofondo) */
    private static boolean isMuted = false;
    
    /** Nome convenzionale per la musica di sottofondo principale */
    private static final String BGM_NAME = "bgm";

    /**
     * Carica un file audio dalle risorse del progetto.
     * @param name Nome univoco da assegnare al suono (es. "click").
     * @param path Percorso relativo nel classpath (es. "/sounds/win.wav").
     */
    public static void loadSound(String name, String path) {
        try {
            // Otteniamo lo stream dal file system/jar
            InputStream is = SoundManager.class.getResourceAsStream(path);
            if (is == null) throw new Exception("File non trovato: " + path);

            // Avvolgiamo in BufferedInputStream per supportare il mark/reset richiesto da AudioSystem
            InputStream bufferedIn = new BufferedInputStream(is);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(bufferedIn);
            
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            
            sounds.put(name, clip);
        } catch (Exception e) {
            System.err.println("Errore SoundManager [" + name + "]: " + e.getMessage());
        }
    }

    /**
     * Riproduce un suono una sola volta. 
     * Se il suono è già in esecuzione, viene riavviato dall'inizio.
     * @param name Il nome del suono da riprodurre.
     */
    public static void play(String name) {
        if (isMuted && !name.equals(BGM_NAME)) {
            
        }
        
        Clip clip = sounds.get(name);
        if (clip != null) {
            // Se la clip sta suonando (magari un click veloce), la fermiamo per resettarla
            if (clip.isRunning()) clip.stop(); 
            clip.setFramePosition(0); 
            clip.start();
        }
    }

    /**
     * Riproduce un suono in loop continuo. Usato per la musica di sottofondo.
     * @param name Il nome del suono da avviare in loop.
     */
    public static void loop(String name) {
        Clip clip = sounds.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            if (!isMuted) {
                clip.start();
            }
        }
    }

    /**
     * Interrompe immediatamente la riproduzione di un suono.
     * @param name Il nome del suono da fermare.
     */
    public static void stop(String name) {
        Clip clip = sounds.get(name);
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }
    
    /**
     * Attiva o disattiva l'audio globale del gioco.
     * Gestisce la pausa e la ripresa della musica di sottofondo (BGM).
     */
    public static void toggleMute() {
        isMuted = !isMuted;
        Clip bgm = sounds.get(BGM_NAME);
        
        if (bgm != null) {
            if (isMuted) {
                bgm.stop();
            } else {
                bgm.loop(Clip.LOOP_CONTINUOUSLY);
                bgm.start();
            }
        }
    }

    /**
     * Verifica se l'audio è attualmente disattivato.
     * @return true se silenziato, false altrimenti.
     */
    public static boolean isMuted() {
        return isMuted;
    }

    /**
     * Metodo di utilità per regolare il volume di una clip specifica.
     * @param name Nome del suono.
     * @param volume Valore tra 0.0 (silenzio) e 1.0 (massimo).
     */
    public static void setVolume(String name, float volume) {
        Clip clip = sounds.get(name);
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // Trasforma il volume lineare in decibel (scala logaritmica usata da Java)
            float dB = (float) (Math.log(volume == 0 ? 0.0001 : volume) / Math.log(10.0) * 20.0);
            gainControl.setValue(dB);
        }
    }
}