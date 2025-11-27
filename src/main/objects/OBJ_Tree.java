package main.objects;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Tree extends SuperObject {

    public OBJ_Tree() {
        name = "Tree";
        try {
            // On charge l'image de l'arbre
            image = ImageIO.read(getClass().getResourceAsStream("/res/objects/tree1.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = true;

        // RÉGLAGE PRÉCIS DU TRONC
        // On veut une petite hitbox juste en bas de l'arbre
        solidArea.x = 25; // Un peu décalé à droite
        solidArea.y = 40; // Tout en bas de l'image
        solidArea.width = 40; // Pas très large
        solidArea.height = 45; // Pas très haut

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }
}