package view;

import java.awt.Image;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Utility per il caricamento centralizzato delle immagini.
 * Implementa una cache per evitare di ricaricare lo stesso file più volte.
 */
public class ImageLoader {
    private static final Map<String, Image> cache = new HashMap<>();

    /**
     * Carica un'immagine dal percorso specificato.
     * @param path Il percorso della risorsa (es. "/cards/spade_1.png")
     * @return L'oggetto Image o null se non trovata.
     */
    public static Image getImage(String path) {
        if (cache.containsKey(path)) {
            return cache.get(path);
        }

        try {
            URL url = ImageLoader.class.getResource(path);
            if (url == null) {
                System.err.println("Immagine non trovata: " + path);
                return null;
            }
            Image img = ImageIO.read(url);
            cache.put(path, img);
            return img;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}