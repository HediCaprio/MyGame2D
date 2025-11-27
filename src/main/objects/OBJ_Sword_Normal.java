package main.objects;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Sword_Normal extends SuperObject {

    public OBJ_Sword_Normal() {
        name = "Epée Normale";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/res/objects/sword.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        attackValue = 4; // Elle ajoute 4 de dégâts !
        description = "[" + name + "]\nUne vieille épée.";
    }
}