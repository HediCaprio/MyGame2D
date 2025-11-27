package main.objects;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Key extends SuperObject {

    public OBJ_Key() {
        name = "Key";
        try {
            // Mets une image "key.png" dans res/objects/ ou utilise un carré couleur en attendant
            image = ImageIO.read(getClass().getResourceAsStream("/res/objects/key.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        // IMPORTANT : On veut pouvoir traverser la clé pour la ramasser ?
        // Si true : on bute contre. Si false : on marche dessus.
        // Pour cet exemple, on met TRUE pour bien voir la collision.
        collision = false;

        solidArea.x = 1;     // Décalage X : Pousse la hitbox de 8 pixels vers la droite
        solidArea.y = 1;     // Décalage Y : Pousse la hitbox de 8 pixels vers le bas
        solidArea.width = 16;  // La hitbox fait 32 pixels de large (taille de la clé)
        solidArea.height = 16; // La hitbox fait 32 pixels de haut

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }
}