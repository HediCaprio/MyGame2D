package main.objects;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Castle extends SuperObject {

    public OBJ_Castle() {
        name = "castle";
        try {
            // On charge l'image de l'arbre
            image = ImageIO.read(getClass().getResourceAsStream("/res/objects/castle.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        collision = true;
        isJumpable = false; // Ne permet pas de sauter au-dessus.


        solidArea.x = 20; // Un peu décalé à droite
        solidArea.y = 30; // Tout en bas de l'image
        solidArea.width = 105; // Pas très large
        solidArea.height = 96; // Pas très haut

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }
}