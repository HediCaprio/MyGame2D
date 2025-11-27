package main;

import java.awt.*;
import java.awt.event.KeyEvent;

public class UI {

    GamePanel gp;
    Font arial_40;

    public int slotIndex = 0; // 0 = première case, 1 = deuxième...

    // Paramètres de l'inventaire
    final int slotCol = 0; // Colonne de départ
    final int slotRow = 0; // Ligne de départ
    public int slotSize = 48; // Taille d'une case (un peu plus petit ou égal aux tuiles)
    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0; // Pour compter le temps d'affichage
    Graphics2D g2;
    public int commandNum = 0; // 0:Continuer, 1:Paramètres, 2:Quitter
    public boolean enterPressed = false;

    public UI(GamePanel gp) {
        this.gp = gp;
        // On prépare une police d'écriture pour plus tard (ex: nombre d'objets)
        arial_40 = new Font("Arial", Font.PLAIN, 40);
    }

    public void draw(Graphics2D g2) {

        this.g2 = g2; // (Astuce : on sauvegarde g2 pour l'utiliser dans la méthode en bas)

        // 1. On dessine l'inventaire
        g2.setFont(arial_40); // On définit la police AVANT de dessiner


        if (gp.gameState == gp.playState) {
            drawPlayerLife();
            drawCoin();
            drawExperienceBar();
            drawInventory(g2);
            // 2. ON DESSINE LE MESSAGE (S'il est actif)
        if (messageOn == true) {

            // --- 1. TAILLE PLUS PETITE ---
            // On met 20F (au lieu de 30 ou 40) pour que ce soit discret
            g2.setFont(g2.getFont().deriveFont(20F));

            String text = message;
            int x = getXforCenteredText(text);

            // --- 2. POSITION Y (AU DESSUS DE L'INVENTAIRE) ---
            // gp.screenHeight = Tout en bas
            // gp.tileSize = La hauteur de l'inventaire (environ)
            // - 60 = On remonte de 60 pixels pour ne pas toucher les cases
            int y = gp.screenHeight - (gp.tileSize + 60);

            // A. L'OMBRE
            g2.setColor(Color.BLACK);
            g2.drawString(text, x + 2, y + 2);

            // B. LE TEXTE
            g2.setColor(Color.YELLOW);
            g2.drawString(text, x, y);

            // 3. GESTION DU TEMPS
            messageCounter++;
            if (messageCounter > 120) {
                messageCounter = 0;
                messageOn = false;
                }
            }
        }
        if (gp.gameState == gp.pauseState) {
            drawPauseScreen();
        }
        // ÉTAT PERSONNAGE (Menu C)
        if (gp.gameState == gp.characterState) {
            drawCharacterScreen();
            drawInventory(g2); // Optionnel : si tu veux voir ton sac en même temps
        }
        if (gp.gameState == gp.optionsState) { drawOptionsScreen(); }
    }

    public void drawInventory(Graphics2D g2) {

        // 1. CONFIGURATION
        int slotCount = 5; // Combien de cases dans l'inventaire ?
        int padding = 10;  // Espace entre les cases

        // Calcul mathématique pour centrer la barre
        int totalWidth = (slotSize * slotCount) + (padding * (slotCount - 1));
        int startX = (gp.screenWidth / 2) - (totalWidth / 2);
        int startY = gp.screenHeight - slotSize - 20; // 20px au-dessus du bas de l'écran

        // 2. DESSIN DES CASES
        for(int i = 0; i < slotCount; i++) {

            // Calcul de la position X de la case actuelle
            int x = startX + (slotSize + padding) * i;
            int y = startY;

            // DESSINER LE FOND (Semi-transparent)
            g2.setColor(new Color(0, 0, 0, 150)); // Noir avec transparence
            g2.fillRoundRect(x, y, slotSize, slotSize, 10, 10); // Coins arrondis

            // DESSINER LA BORDURE (Blanche)
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3)); // Épaisseur du trait
            g2.drawRoundRect(x, y, slotSize, slotSize, 10, 10);

            // DESSINER LE CURSEUR DE SÉLECTION ---
            // Si c'est la case sélectionnée, on dessine un gros carré blanc/jaune autour
            if (i == slotIndex) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(5)); // Bordure épaisse
                g2.drawRoundRect(x, y, slotSize, slotSize, 10, 10);
            } else {
                // Bordure normale pour les autres
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3)); // Bordure fine
                g2.drawRoundRect(x, y, slotSize, slotSize, 10, 10);
            }

            // C. DESSINER L'OBJET
            if(i < gp.player.inventory.size()) {
                // On vérifie qu'il y a un objet à cet index dans le sac
                if(gp.player.inventory.get(i) != null) {
                    // On récupère l'image de l'objet
                    // On la dessine un peu plus petite (x+8, y+8) pour qu'elle rentre bien
                    g2.drawImage(gp.player.inventory.get(i).image, x + 8, y + 8, slotSize - 16, slotSize - 16, null);
                }
            }
        }
        g2.setStroke(new BasicStroke(1));
    }

    public void showMessage(String text) {
        message = text;
        messageOn = true;
    }
    public int getXforCenteredText(String text) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = (gp.screenWidth / 2) - (length / 2);
        return x;
    }

    public void drawPauseScreen() {

        // 1. FOND SEMI-TRANSPARENT
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        // 2. TITRE "PAUSE"
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 80F));
        String text = "PAUSE";
        int x = getXforCenteredText(text);
        int y = gp.screenHeight / 2 - 100;

        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);

        // 3. LES BOUTONS
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 40F));

        // Bouton CONTINUER
        text = "Continuer";
        x = getXforCenteredText(text);
        y += 120; // On descend
        g2.drawString(text, x, y);
        if(commandNum == 0) {
            g2.drawString(">", x - 40, y); // Curseur
        }

        // Bouton PARAMÈTRES
        text = "Paramètres";
        x = getXforCenteredText(text);
        y += 70;
        g2.drawString(text, x, y);
        if(commandNum == 1) {
            g2.drawString(">", x - 40, y);
        }

        // Bouton QUITTER
        text = "Quitter";
        x = getXforCenteredText(text);
        y += 70;
        g2.drawString(text, x, y);
        if(commandNum == 2) {
            g2.drawString(">", x - 40, y);
        }
    }
    public void drawOptionsScreen() {

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(32F));

        // Position de base
        int frameX = gp.tileSize * 4;
        int frameY = gp.tileSize;
        int lineHeight = 40;

        // TITRE
        String text = "PARAMÈTRES";
        int x = getXforCenteredText(text); // N'oublie pas le g2 si tu l'as ajouté
        int y = frameY + lineHeight;
        g2.drawString(text, x, y);

        frameY += lineHeight * 2;

        // 1. VOLUME (Index 0)
        g2.drawString("Musique", frameX, frameY);
        int volumeX = frameX + 200;
        g2.drawRect(volumeX, frameY - 20, 120, 24);
        int volumeWidth = 24 * gp.music.volumeScale;
        g2.fillRect(volumeX, frameY - 20, volumeWidth, 24);
        if(commandNum == 0) g2.drawString(">", frameX - 25, frameY);

        frameY += lineHeight;

        // 2. HAUT (Index 1)
        g2.drawString("Haut", frameX, frameY);
        if(commandNum == 1) g2.drawString(">", frameX - 25, frameY);
        if(commandNum == 1 && gp.keyH.enterPressed) {
            g2.setColor(Color.YELLOW); // En mode modification
        }
        g2.drawString(KeyEvent.getKeyText(gp.keyH.upKey), volumeX, frameY);
        g2.setColor(Color.WHITE); // IMPORTANT : ON REMET EN BLANC !

        frameY += lineHeight;

        // 3. BAS (Index 2)
        g2.drawString("Bas", frameX, frameY);
        if(commandNum == 2) g2.drawString(">", frameX - 25, frameY);
        if(commandNum == 2 && gp.keyH.enterPressed) {
            g2.setColor(Color.YELLOW);
        }
        g2.drawString(KeyEvent.getKeyText(gp.keyH.downKey), volumeX, frameY);
        g2.setColor(Color.WHITE);

        frameY += lineHeight;

        // 4. GAUCHE (Index 3)
        g2.drawString("Gauche", frameX, frameY);
        if(commandNum == 3) g2.drawString(">", frameX - 25, frameY);
        if(commandNum == 3 && gp.keyH.enterPressed) {
            g2.setColor(Color.YELLOW);
        }
        g2.drawString(KeyEvent.getKeyText(gp.keyH.leftKey), volumeX, frameY);
        g2.setColor(Color.WHITE);

        frameY += lineHeight;

        // 5. DROITE (Index 4)
        g2.drawString("Droite", frameX, frameY);
        if(commandNum == 4) g2.drawString(">", frameX - 25, frameY);
        if(commandNum == 4 && gp.keyH.enterPressed) {
            g2.setColor(Color.YELLOW);
        }
        g2.drawString(KeyEvent.getKeyText(gp.keyH.rightKey), volumeX, frameY);
        g2.setColor(Color.WHITE);

        frameY += lineHeight * 2;

        // 6. RETOUR (Index 5)
        g2.drawString("Retour", frameX, frameY);
        if(commandNum == 5) {
            g2.drawString(">", frameX - 25, frameY);
            if(gp.keyH.enterPressed) {
                gp.gameState = gp.pauseState;
                commandNum = 0;
                gp.keyH.enterPressed = false; // Reset de la touche entrée
            }
        }
    }

    public void drawPlayerLife() {

        int x = gp.tileSize / 2;
        int y = gp.tileSize / 2;
        int width = gp.tileSize * 5; // Longueur de la barre
        int height = 20;

        // 1. DESSINER LE FOND (Barre vide en gris foncé)
        g2.setColor(new Color(35, 35, 35));
        g2.fillRect(x, y, width, height);

        // 2. DESSINER LA VIE ACTUELLE (Barre rouge)
        g2.setColor(new Color(255, 0, 30));
        // Calcul savant : Longueur = (Vie Actuelle / Vie Max) * Longueur Totale
        int currentLifeWidth = (int)(((double)gp.player.life / (double)gp.player.maxLife) * width);
        g2.fillRect(x, y, currentLifeWidth, height);

        // 3. BORDURE (Blanche)
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(x, y, width, height);

        // 4. TEXTE (ex: "6/6")
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 15F));
        g2.drawString(gp.player.life + "/" + gp.player.maxLife, x + width + 10, y + 17);
    }

    public void drawCharacterScreen() {

        // 1. CRÉER LE CADRE (Fenêtre)
        int frameX = gp.tileSize * 2;
        int frameY = gp.tileSize;
        int frameWidth = gp.tileSize * 5;
        int frameHeight = gp.tileSize * 10;

        drawSubWindow(frameX, frameY, frameWidth, frameHeight);

        // 2. TEXTE (Les stats)
        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(32F));

        int textX = frameX + 20;
        int textY = frameY + gp.tileSize;
        int lineHeight = 35;

        // Noms des stats
        g2.drawString("Niveau", textX, textY); textY += lineHeight;
        g2.drawString("Vie", textX, textY); textY += lineHeight;
        g2.drawString("Force", textX, textY); textY += lineHeight;
        g2.drawString("Intel.", textX, textY); textY += lineHeight; // Intelligence
        g2.drawString("Attaque", textX, textY); textY += lineHeight;
        g2.drawString("Défense", textX, textY); textY += lineHeight;
        g2.drawString("Exp", textX, textY); textY += lineHeight;
        g2.drawString("Or", textX, textY);

        // Valeurs des stats (Alignées à droite)
        int tailX = (frameX + frameWidth) - 30;
        textY = frameY + gp.tileSize; // Reset Y

        String value;

        value = String.valueOf(gp.player.level);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = gp.player.life + "/" + gp.player.maxLife;
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = String.valueOf(gp.player.strength);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = String.valueOf(gp.player.intelligence);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = String.valueOf(gp.player.attack);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = String.valueOf(gp.player.defense);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = String.valueOf(gp.player.exp);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY); textY += lineHeight;

        value = String.valueOf(gp.player.coin);
        textX = getXforAlignRightText(value, tailX);
        g2.drawString(value, textX, textY);
    }

    // Petite méthode pour dessiner une fenêtre jolie (réutilisable !)
    public void drawSubWindow(int x, int y, int width, int height) {
        Color c = new Color(0, 0, 0, 210); // Noir transparent
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35);

        c = new Color(255, 255, 255); // Bordure blanche
        g2.setColor(c);
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x + 5, y + 5, width - 10, height - 10, 25, 25);
    }

    // Petite méthode pour aligner les chiffres à droite
    public int getXforAlignRightText(String text, int tailX) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = tailX - length;
        return x;
    }
    public void drawCoin() {

        int x = gp.tileSize / 2;
        int y = (gp.tileSize / 2) + 20 + 15; // 20 (Hauteur barre vie) + 15 (Espace)

        g2.setFont(arial_40.deriveFont(Font.BOLD, 20F));
        g2.setColor(Color.WHITE);

        // On affiche "Or : 15" (ou juste le chiffre avec une couleur jaune si tu préfères)
        g2.drawString("Or : " + gp.player.coin, x, y + 20);
    }

    public void drawExperienceBar() {

        int width = gp.tileSize * 5;
        int height = 20;
        int x = gp.screenWidth - width - (gp.tileSize / 2); // Tout à droite
        int y = gp.tileSize / 2; // Même hauteur que la barre de vie

        // 1. FOND (Gris foncé)
        g2.setColor(new Color(35, 35, 35));
        g2.fillRect(x, y, width, height);

        // 2. BARRE D'EXPÉRIENCE (Violet)
        g2.setColor(new Color(138, 43, 226)); // Violet (BlueViolet)

        // Calcul de la longueur (règle de trois)
        // Attention à ne pas diviser par 0 si nextLevelExp est 0
        if(gp.player.nextLevelExp > 0) {
            int currentExpWidth = (int)(((double)gp.player.exp / (double)gp.player.nextLevelExp) * width);
            g2.fillRect(x, y, currentExpWidth, height);
        }

        // 3. BORDURE (Blanche)
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(x, y, width, height);

        // 4. TEXTE "0/100 exp" (Juste à gauche de la barre)
        String text = gp.player.exp + "/" + gp.player.nextLevelExp + " exp";

        g2.setFont(arial_40.deriveFont(Font.BOLD, 15F));
        int textLength = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();

        // On dessine le texte à gauche de la barre (x - textLength - 10 pixels d'espace)
        g2.drawString(text, x - textLength - 10, y + 16);
    }


}