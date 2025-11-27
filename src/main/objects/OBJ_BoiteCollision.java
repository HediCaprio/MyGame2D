package main.objects;

import main.GamePanel;
import java.awt.*;

public class OBJ_BoiteCollision extends SuperObject {

    public OBJ_BoiteCollision(int x, int y, int width, int height) {
        this.name = "Mur";
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        this.collision = true; // C'est un mur solide !
        isJumpable = false; // Ne permet pas de sauter au-dessus.


        // On configure la hitbox pour qu'elle fasse exactement la taille de l'objet
        solidArea.x = 0;
        solidArea.y = 0;
        solidArea.width = width;
        solidArea.height = height;

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }

    // On surcharge la méthode draw pour ne rien dessiner (invisible)
    // OU pour dessiner un carré rouge (mode debug) pour t'aider à les placer
    @Override
    public void draw(Graphics2D g2, GamePanel gp) {

//        // --- MODE DEBUG (Laisse ça pour placer tes murs, enlève-le après) ---
//        g2.setColor(new Color(255, 0, 0, 100)); // Rouge transparent
//        g2.fillRect(x, y, width, height);
//        // --------------------------------------------------------------------
    }
}