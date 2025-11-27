package main.objects;

import main.GamePanel;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SuperObject {

    public BufferedImage image;
    public String name;
    public boolean collision = false;
    public int x, y;

    public int attackValue = 0;
    public int defenseValue = 0;
    public String description = ""; // Pour l'afficher dans l'inventaire plus tard

    public boolean collisionOn = false; // Est-ce qu'on touche un mur ?
    public boolean isJumpable = false;

    // NOUVEAU : La zone solide (Hitbox)
    // Par défaut, la hitbox fait toute la taille (0,0,48,48).
    // On la changera pour chaque objet spécifique.
    public Rectangle solidArea = new Rectangle(0, 0, 48, 48);
    public int solidAreaDefaultX = 0;
    public int solidAreaDefaultY = 0;

    // NOUVEAU : On ajoute la taille personnalisée
    public int width;
    public int height;

    public void draw(Graphics2D g2, GamePanel gp) {
        // NOUVEAU : On utilise width et height au lieu de gp.tileSize
        // Si la taille n'a pas été définie (0), on utilise la taille par défaut
        int drawWidth = (width > 0) ? width : gp.tileSize;
        int drawHeight = (height > 0) ? height : gp.tileSize;

        // --- DEBUG : AFFICHER LA HITBOX ---
        // Décommente ces lignes pour voir le carré rouge !

       g2.setColor(Color.RED);
//        // On dessine un rectangle vide autour de la zone solide
       g2.drawRect(x + solidArea.x, y + solidArea.y, solidArea.width, solidArea.height);

        g2.drawImage(image, x, y, drawWidth, drawHeight, null);
    }
}