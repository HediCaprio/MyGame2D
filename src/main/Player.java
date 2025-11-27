package main;

import main.objects.SuperObject;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

public class Player extends SuperObject {

    GamePanel gp;
    KeyHandler keyH;

    public int speed;

    boolean jumping = false;
    int jumpHeight = 0;      // Hauteur actuelle (visuelle)
    int verticalSpeed = 2;   // Vitesse de montée/descente
    int gravity = 1;         // Force qui nous attire vers le bas
    int jumpPower = 6;      // Force du saut (plus c'est haut, plus il saute haut)
    int jumpCooldown = 0; // 0 = prêt à sauter
    public boolean castleUnlocked = false; // Est-ce qu'on a découvert le château ?
    boolean enterPressed =false;


    public int level;
    public int strength;     // Force (Pour taper fort)
    public int dexterity;    // Vitesse/Adresse (Pour la défense)
    public int intelligence; // Magie
    public int attack;       // Total Attaque (Force + Arme)
    public int defense;      // Total Défense (Dexterité + Bouclier)
    public int exp;          // Expérience actuelle
    public int nextLevelExp; // Expérience pour le prochain niveau
    public int coin;         // Argent

    // COMBAT
    public SuperObject currentWeapon;
    public SuperObject currentShield;
    public boolean attacking = false;
    public boolean guarding = false;
    public int attackCounter = 0; // Pour la durée de l'animation

    // --- VIE (HP) ---
    public int maxLife;      // Vie maximum (ex: 6 coeurs)
    public int life;         // Vie actuelle (ex: 3 coeurs restants)


    // 1. NOUVELLES VARIABLES POUR L'ANIMATION ET L'IMAGE
    public BufferedImage[] upSprites = new BufferedImage[4];
    public BufferedImage[] downSprites = new BufferedImage[4];
    public BufferedImage[] leftSprites = new BufferedImage[4];
    public BufferedImage[] rightSprites = new BufferedImage[4];
    public BufferedImage[] jumpSprites = new BufferedImage[4];

    // Direction par défaut
    public String direction = "down";

    // Compteurs pour l'animation
    int spriteCounter = 0;
    int spriteNum = 0; // De 0 à 3 car tu as 4 frames par ligne

    public ArrayList<SuperObject> inventory = new ArrayList<>();
    public final int maxInventorySize = 5; // La taille du sac


    public Player(GamePanel gp, KeyHandler keyH) {
        this.gp = gp;
        this.keyH = keyH;

        // DÉFINITION DE LA HITBOX DU JOUEUR
        // On ne veut pas que la tête cogne, juste les pieds !
        // x=8, y=16 : On commence un peu décalé
        // width=32, height=32 : On fait un carré plus petit que le sprite (48)
        solidArea = new Rectangle(2, 5, 20, 20);

        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        setDefaultValues();
        // On charge les images au démarrage du joueur
        getPlayerImage();

        // ON EQUIPE UNE EPEE PAR DEFAUT POUR TESTER
        // (Plus tard tu feras un système pour l'équiper depuis l'inventaire)
        currentWeapon = new main.objects.OBJ_Sword_Normal();
        attack = getAttack(); // Recalcule l'attaque totale
    }

    public void setDefaultValues() {
        // Colonne 8 (Milieu)
        x = gp.tileSize * 8;

        // Ligne 10 (En bas, dans l'herbe)
        y = gp.tileSize * 8;

        speed = 4;
        direction = "down";


        // STATS DE DÉPART
        level = 1;
        maxLife = 6; // 1 coeur = 2 points de vie (donc 6 = 3 coeurs)
        life = maxLife;
        strength = 1;
        dexterity = 1;
        intelligence = 1;
        exp = 0;
        nextLevelExp = 5;
        coin = 0;

        // Calcul de l'attaque et défense (basique pour l'instant)
        attack = strength * 2;
        defense = dexterity * 2;
    }

    // 2. NOUVELLE MÉTHODE POUR CHARGER ET DÉCOUPER L'IMAGE
    public void getPlayerImage() {
        try {
            // Le "/" au début est crucial, il signifie "à la racine du dossier src"
            BufferedImage spriteSheet = ImageIO.read(getClass().getResourceAsStream("/res/player/debutPersonnages.png"));

            // Ton sprite sheet semble être fait de tuiles de 16x16 pixels.
            int originalTileSize = 16;

            // On découpe la feuille !
            // Dans la méthode getPlayerImage()

            for(int i = 0; i < 4; i++) { // On suppose qu'il y a 4 images d'animation par ligne

                // Ligne 1 (Index 0) : BAS
                downSprites[i] = spriteSheet.getSubimage(i * originalTileSize, 0, originalTileSize, originalTileSize);

                // Ligne 3 (Index 2) : GAUCHE
                // On multiplie la hauteur par 2 pour sauter la ligne diagonale
                leftSprites[i] = spriteSheet.getSubimage(i * originalTileSize, originalTileSize * 2, originalTileSize, originalTileSize);

                // Ligne 5 (Index 4) : HAUT
                // On multiplie la hauteur par 4
                upSprites[i] = spriteSheet.getSubimage(i * originalTileSize, originalTileSize * 4, originalTileSize, originalTileSize);

                // Ligne 7 (Index 6) : DROITE
                // On multiplie la hauteur par 6
                rightSprites[i] = spriteSheet.getSubimage(i * originalTileSize, originalTileSize * 6, originalTileSize, originalTileSize);

                jumpSprites[i] = spriteSheet.getSubimage(i * originalTileSize, originalTileSize * 7, originalTileSize, originalTileSize);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Erreur : Impossible de charger l'image du joueur ! Vérifie le chemin.");
        } catch (NullPointerException e) {
            e.printStackTrace();
            System.out.println("Erreur NULL : L'image n'a pas été trouvée. Vérifie le nom du fichier et son emplacement dans le dossier 'res'.");
        }
    }

    public void update() {

        // 1. GESTION DE L'ATTAQUE (Clic Gauche)
        // On attaque seulement si on ne le fait pas déjà
        if (gp.mouseH.mouseLeftPressed && !attacking) {
            attacking = true;
            // Son coup d'épée (si tu en as un)
            // gp.playSE(3);
        }

        // Si on attaque, on joue l'animation
        if (attacking) {
            attack();
        }

        // 2. GESTION DE LA DÉFENSE (Clic Droit)
        if (gp.mouseH.mouseRightPressed) {
            guarding = true;
        } else {
            guarding = false;
        }

        // 1. GESTION DU DÉLAI DE SAUT (Cooldown)
        if (jumpCooldown > 0) {
            jumpCooldown--;
        }

        // 2. LOGIQUE DE PHYSIQUE ET D'ATTERRISSAGE (AVANT le déclenchement)
        if (jumping == true) {
            jumpHeight += verticalSpeed;
            verticalSpeed -= gravity;

            // Si on touche le sol
            if (jumpHeight <= 0) {
                jumpHeight = 0;
                jumping = false;
                verticalSpeed = 0;
                jumpCooldown = 15; // Petit délai avant de pouvoir resauter
            }
        }

        // 3. DÉCLENCHEMENT DU SAUT
        // On vérifie : Touche Espace + Pas déjà en l'air + Pas de cooldown + Au sol
        if (keyH.spacePressed == true && jumping == false && jumpCooldown == 0 && jumpHeight == 0) {
            jumping = true;
            verticalSpeed = jumpPower;
        }

        // 4. DÉPLACEMENT (X et Y)
        boolean isMoving = false;

        // --- AXE Y (Haut / Bas) ---
        if (keyH.upPressed || keyH.downPressed) {

            if (keyH.upPressed) direction = "up";
            if (keyH.downPressed) direction = "down";

            // Check Collision
            collisionOn = false;
            int objIndex = gp.cChecker.checkObject(this, true, jumpHeight);
            pickUpObject(objIndex);

            // Mouvement (si pas de collision)
            if (collisionOn == false) {
                if (keyH.upPressed) y -= speed;
                if (keyH.downPressed) y += speed;
            }
            isMoving = true;
        }

        // --- AXE X (Gauche / Droite) ---
        if (keyH.leftPressed || keyH.rightPressed) {

            if (keyH.leftPressed) direction = "left";
            if (keyH.rightPressed) direction = "right";

            // Check Collision
            collisionOn = false;
            int objIndex = gp.cChecker.checkObject(this, true, jumpHeight);
            pickUpObject(objIndex);

            // Mouvement
            if (collisionOn == false) {
                if (keyH.leftPressed) x -= speed;
                if (keyH.rightPressed) x += speed;
            }
            isMoving = true;
        }

        // 5. ANIMATION
        if (isMoving == true || jumping == true) {
            spriteCounter++;
            if (spriteCounter > 10) {
                spriteNum++;
                if (spriteNum >= 4) {
                    spriteNum = 0;
                }
                spriteCounter = 0;
            }
        } else {
            spriteNum = 0;
        }

        // 6. GARDE-FOUS (Limites de l'écran)
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x > gp.screenWidth - gp.tileSize) x = gp.screenWidth - gp.tileSize;
        if (y > gp.screenHeight - gp.tileSize) y = gp.screenHeight - gp.tileSize;
    }

    public void draw(Graphics2D g2, GamePanel gp) {

        // 1. CHOIX DE L'IMAGE DU JOUEUR
        BufferedImage playerImage = null;
        if (jumping) {
            playerImage = jumpSprites[spriteNum];
        } else {
            switch (direction) {
                case "up": playerImage = upSprites[spriteNum]; break;
                case "down": playerImage = downSprites[spriteNum]; break;
                case "left": playerImage = leftSprites[spriteNum]; break;
                case "right": playerImage = rightSprites[spriteNum]; break;
            }
        }

        // 2. PRÉPARATION DE L'OBJET EN MAIN (Inventaire)
        // Ceci sert juste à l'affichage passif (quand on n'attaque pas)
        int currentSlot = gp.ui.slotIndex;
        SuperObject heldItem = null;
        if (currentSlot < inventory.size()) {
            heldItem = inventory.get(currentSlot);
        }

        // 3. DESSIN DE L'OMBRE
        if (jumping) {
            g2.setColor(new Color(0, 0, 0, 100));
            g2.fillOval(x, y + 30, 28, 10);
        }

        // 4. CALCUL DE LA POSITION DU JOUEUR
        int screenY = y - jumpHeight;
        int drawSize = gp.tileSize / 2; // Taille du joueur (24px)

        // --- LOGIQUE DE DESSIN (Z-ORDERING) ---

        // CAS 1 : On regarde vers le HAUT (L'arme est derrière le dos)
        if (direction.equals("up")) {
            // A. Dessiner l'arme d'attaque (si on attaque)
            if (attacking && currentWeapon != null) {
                drawAttackingWeapon(g2, gp);
            }
            // B. Dessiner l'objet tenu (si on n'attaque pas)
            else if (heldItem != null) {
                drawHeldItem(g2, heldItem, x, screenY);
            }
        }

        // CAS 2 : DESSINER LE JOUEUR (Toujours au milieu)
        g2.drawImage(playerImage, x, screenY, drawSize, drawSize, null);

        // (Debug Hitbox Rouge)
        // g2.setColor(Color.RED);
        g2.drawRect(x + solidArea.x, y + solidArea.y, solidArea.width, solidArea.height);

        // CAS 3 : On regarde AILLEURS que le haut (L'arme est devant)
       if (!direction.equals("up")) {
            // A. Dessiner l'arme d'attaque (si on attaque)
            if (attacking && currentWeapon != null) {
                drawAttackingWeapon(g2, gp);
           }
            // B. Dessiner l'objet tenu (si on n'attaque pas)
            else if (heldItem != null) {
                drawHeldItem(g2, heldItem, x, screenY);
            }
        }

        // --- EFFET DE BOUCLIER ---
        if (guarding) {
            g2.setColor(new Color(255, 255, 255, 100));
            g2.drawOval(x, screenY, drawSize, drawSize);
        }
    }

    // --- NOUVELLE MÉTHODE POUR DESSINER L'ARME QUI ATTAQUE ---
    private void drawAttackingWeapon(Graphics2D g2, GamePanel gp) {

        // Position de base (centre du joueur)
        int weaponX = x;
        int weaponY = y - jumpHeight;
        int weaponSize = gp.tileSize; // Taille de l'arme (48px)

        // Ajustements précis pour que l'arme sorte du corps
        switch(direction) {
            case "up":    weaponX += 0;  weaponY -= 20; break;
            case "down":  weaponX += 5;  weaponY += 20; break;
            case "left":  weaponX -= 20; weaponY += 5;  break;
            case "right": weaponX += 20; weaponY += 5;  break;
        }

        // Préparation de la rotation
        Graphics2D g2_weapon = (Graphics2D) g2.create();
        int centerX = weaponX + (weaponSize / 2);
        int centerY = weaponY + (weaponSize / 2);

        // Appliquer la rotation selon la direction
        switch(direction) {
            case "up":    g2_weapon.rotate(Math.toRadians(0), centerX, centerY); break; // Pointe vers le haut (si l'image est droite)
            case "down":  g2_weapon.rotate(Math.toRadians(180), centerX, centerY); break;
            case "left":  g2_weapon.rotate(Math.toRadians(-90), centerX, centerY); break;
            case "right": g2_weapon.rotate(Math.toRadians(90), centerX, centerY); break;
        }

        // Dessiner l'arme
        // (On suppose que l'image de l'épée pointe vers le HAUT par défaut)
        g2_weapon.drawImage(currentWeapon.image, weaponX, weaponY, 24, 24, null);

        g2_weapon.dispose();
    }

    private void drawHeldItem(Graphics2D g2, SuperObject item, int playerX, int playerY) {

        int itemX = playerX;
        int itemY = playerY;

        // Tes ajustements de position
        switch(direction) {
            case "down": itemX += 12; itemY += 20; break;
            case "up":   itemX += 30; itemY += 20; break;
            case "left": itemX -= 5;  itemY += 20; break;
            case "right":itemX += 30; itemY += 20; break;
        }

        Graphics2D g2_item = (Graphics2D) g2.create();
        int itemSize = 16;
        int centerX = itemX + (itemSize / 2);
        int centerY = itemY + (itemSize / 2);

        switch (direction) {
            case "up":
                g2_item.rotate(Math.toRadians(180), centerX-10, centerY-10);
                break;
            case "down":
                break;
            case "left":
                g2_item.rotate(Math.toRadians(90), centerX, centerY-10);
                g2_item.translate(0, - (itemSize / 4));
                break;
            case "right":
                g2_item.rotate(Math.toRadians(-90), centerX-10, centerY-1);
                g2_item.translate(0, - (itemSize / 4));
                break;
        }

        g2_item.drawImage(item.image, itemX, itemY, itemSize, itemSize, null);
        g2_item.dispose();
    }

    public void pickUpObject(int i) {

        // Si i n'est pas 999, c'est qu'on a touché un objet !
        if(i != 999) {

            String objectName = gp.obj[gp.currentMap][i].name;

            switch(objectName) {

                case "Key":
                    // 1. On ajoute l'objet dans l'inventaire (la liste)
                    if(inventory.size() < maxInventorySize) {
                        inventory.add(gp.obj[gp.currentMap][i]);

                        // 2. On supprime l'objet de la carte (il n'existe plus par terre)
                        gp.obj[gp.currentMap][i] = null;
                        gp.playSE(1); // On joue le son à l'index 1 (coin.wav)
                        gp.ui.showMessage("Clé ramassée !");
                    } else {
                        gp.ui.showMessage("Inventaire plein !");
                        gp.obj[gp.currentMap][i] = null;
                    }
                    break;

                case "Epée Normale": // Vérifie le nom exact dans OBJ_Sword_Normal.java !
                    if(inventory.size() < maxInventorySize) {
                        inventory.add(gp.obj[gp.currentMap][i]); // Ajouter au sac
                        gp.playSE(1); // Ding !
                        gp.ui.showMessage("Vous avez trouvé une épée !");
                        gp.obj[gp.currentMap][i] = null; // Disparaît de la carte
                    } else {
                        gp.ui.showMessage("Inventaire plein !");
                    }
                    break;

                case "castle": // Vérifie bien la majuscule/minuscule de ton objet

                    // 1. Si c'est déjà ouvert, on s'en fiche
                    if(castleUnlocked == true) {
                        gp.ui.showMessage("La porte est déjà ouverte !");
                        break;
                    }

                    // 2. VÉRIFICATION DE LA POSITION (C'est ici la magie !)

                    // On calcule le centre horizontal du château
                    int castleCenterX = gp.obj[gp.currentMap][i].x + (gp.obj[gp.currentMap][i].width / 2);
                    // On calcule le centre horizontal du joueur
                    int playerCenterX = x + (gp.tileSize / 2);

                    // On calcule la distance entre les deux (Math.abs donne la valeur positive)
                    int distanceX = Math.abs(playerCenterX - castleCenterX);

                    // Si on ne regarde pas en haut OU si on est trop loin du centre (plus de 30 pixels)
                    if (!direction.equals("up") || distanceX > 30) {
                        gp.ui.showMessage("Il faut être devant la porte !");
                    }
                    // Si on est bien placé, on lance la logique de la clé
                    else {
                        // --- TON CODE EXISTANT DE LA CLÉ ---
                        int currentSlot = gp.ui.slotIndex;
                        boolean hasKeyInHand = false;

                        if(currentSlot < inventory.size()) {
                            if(inventory.get(currentSlot).name.equals("Key")) {
                                hasKeyInHand = true;
                            }
                        }

                        if(hasKeyInHand == true) {
                            gp.ui.showMessage("Appuyez sur ENTRÉE pour ouvrir");
                            if(keyH.enterPressed == true) {
                                gp.playSE(1);
                                gp.ui.showMessage("Bienvenue au château !");

                                // --- LA TÉLÉPORTATION ---

                                // 1. Changer de map
                                gp.currentMap = 1;

                                // 2. Changer la position du joueur (pour arriver en bas de l'écran dedans)
                                x = gp.tileSize * 8; // Milieu
                                y = gp.tileSize * 10; // Bas

                                // 3. Charger les objets de la nouvelle map
                                gp.aSetter.setObject();

                                // 4. Enlever la clé de la main
                                inventory.remove(currentSlot);

                                // Optionnel : Réinitialiser l'état d'ouverture pour ne pas reboucler
                                enterPressed = false;
                            }
                        } else {
                            gp.ui.showMessage("C'est fermé à clé !");
                        }
                        // -----------------------------------
                    }
                    break;
            }
        }
    }

    public int getAttack() {
        int weaponAttack = 0;

        // On récupère l'objet tenu
        int currentSlot = gp.ui.slotIndex;
        if(currentSlot < inventory.size()) {
            SuperObject currentItem = inventory.get(currentSlot);

            // Si l'objet a une valeur d'attaque (c'est une arme)
            if(currentItem.attackValue > 0) {
                weaponAttack = currentItem.attackValue;
            }
        }

        return strength + weaponAttack;
    }

    public void attack() {
        attackCounter++;

        // L'attaque dure 25 frames (un peu moins d'une demi-seconde)
        if (attackCounter <= 25) {
            // Ici, on pourrait vérifier si on touche un monstre
            // (On le fera quand tu auras des monstres !)
        }
        else {
            // Attaque finie
            attackCounter = 0;
            attacking = false;
        }
    }

}