package main;

import main.objects.SuperObject;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public int checkObject(Player p, boolean player, int jumpHeight) {

        int index = 999;

        for (int i = 0; i < gp.obj[1].length; i++) {

            if (gp.obj[gp.currentMap][i] != null) {

                // 1. Récupérer la position de la hitbox du JOUEUR
                p.solidArea.x = p.x + p.solidArea.x;
                p.solidArea.y = p.y + p.solidArea.y;

                // 2. Récupérer la position de la hitbox de l'OBJET
                gp.obj[gp.currentMap][i].solidArea.x = gp.obj[gp.currentMap][i].x + gp.obj[gp.currentMap][i].solidArea.x;
                gp.obj[gp.currentMap][i].solidArea.y = gp.obj[gp.currentMap][i].y + gp.obj[gp.currentMap][i].solidArea.y;

                // 3. Prédire le mouvement du joueur
                switch (p.direction) {
                    case "up":
                    case "down":
                    case "left":
                    case "right":
                        // On prédit la position (la direction dépend de la valeur de p.direction)
                        if (p.direction.equals("up")) p.solidArea.y -= p.speed;
                        if (p.direction.equals("down")) p.solidArea.y += p.speed;
                        if (p.direction.equals("left")) p.solidArea.x -= p.speed;
                        if (p.direction.equals("right")) p.solidArea.x += p.speed;

                        // Vérification de l'intersection
                        if (p.solidArea.intersects(gp.obj[gp.currentMap][i].solidArea)) {

                            // Si l'objet est solide (mur, rocher, etc.)
                            if(gp.obj[gp.currentMap][i].collision == true) {

                                // NOUVELLE LOGIQUE : Bloquer seulement si l'objet n'est pas sautable OU si le joueur est au sol.
                                // Si c'est le château (isJumpable=false), on bloque.
                                // Si c'est le rocher (isJumpable=true) et qu'on saute, la collision est ignorée ici.
                                if (gp.obj[gp.currentMap][i].isJumpable == false || p.jumping == false) {
                                    p.collisionOn = true;
                                }
                            }
                        }
                        break;
                }

                // 4. Interaction (Ramassage de clé) - Doit se faire même si c'est un mur (si p.collisionOn est désactivé)
                if (p.solidArea.intersects(gp.obj[gp.currentMap][i].solidArea)) {
                    if(player == true) {
                        index = i;
                    }
                }

                // 5. RESET des positions des hitbox (très important !)
                p.solidArea.x = p.solidAreaDefaultX;
                p.solidArea.y = p.solidAreaDefaultY;
                gp.obj[gp.currentMap][i].solidArea.x = gp.obj[gp.currentMap][i].solidAreaDefaultX;
                gp.obj[gp.currentMap][i].solidArea.y = gp.obj[gp.currentMap][i].solidAreaDefaultY;
            }
        }
        return index; // On renvoie le numéro de l'objet (ou 999)
    }
}