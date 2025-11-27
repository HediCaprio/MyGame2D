package main.objects;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Rock extends SuperObject {

    public OBJ_Rock() {
        name = "Rock";
        try {
            // On charge l'image de l'arbre
            image = ImageIO.read(getClass().getResourceAsStream("/res/objects/rocks.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        collision = true;
        isJumpable = true;

        // RÉGLAGE PRÉCIS DU TRONC
        // On veut une petite hitbox juste en bas de l'arbre
        solidArea.x = 10; // Un peu décalé à droite
        solidArea.y = 10; // Tout en bas de l'image
        solidArea.width = 28; // Pas très large
        solidArea.height = 28; // Pas très haut

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }
}