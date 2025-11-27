package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    GamePanel gp;

    public boolean upPressed, downPressed, leftPressed, rightPressed, spacePressed, enterPressed;
    // CODES TOUCHES PAR DÉFAUT
    public int upKey = KeyEvent.VK_Z;
    public int downKey = KeyEvent.VK_S;
    public int leftKey = KeyEvent.VK_Q;
    public int rightKey = KeyEvent.VK_D;
    public int enterKey = KeyEvent.VK_ENTER;


    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }


    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (gp.gameState == gp.playState) {

            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.pauseState; // On met en pause
            }

            if (code == upKey || code == KeyEvent.VK_UP) {
                upPressed = true;
            }
            if (code == downKey || code == KeyEvent.VK_DOWN) {
                downPressed = true;
            }
            if (code == leftKey || code == KeyEvent.VK_LEFT) {
                leftPressed = true;
            }
            if (code == rightKey || code == KeyEvent.VK_RIGHT) {
                rightPressed = true;
            }
            if (code == KeyEvent.VK_SPACE) spacePressed = true;

            if (code == enterKey) {
                enterPressed = true;
            }
            if (code == KeyEvent.VK_C) {
                gp.gameState = gp.characterState; // Ouvre le menu
            }

        }

        // Ajoute un NOUVEAU BLOC pour l'état CHARACTER
        else if (gp.gameState == gp.characterState) {
            if (code == KeyEvent.VK_C || code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.playState; // Ferme le menu
            }
        }

        else if (gp.gameState == gp.pauseState) {

            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.playState; // On revient au jeu
            }

            if (code == upKey || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if(gp.ui.commandNum < 0) gp.ui.commandNum = 2; // Boucle vers le bas
                gp.playSE(2); // Petit son
            }

            if (code == downKey || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if(gp.ui.commandNum > 2) gp.ui.commandNum = 0; // Boucle vers le haut
                gp.playSE(2);
            }

            if (code == enterKey) {
                // Action selon le bouton
                if(gp.ui.commandNum == 0) { // Continuer
                    gp.gameState = gp.playState;
                }
                if(gp.ui.commandNum == 1) { // Paramètres
                    // A faire plus tard
                    gp.gameState = gp.optionsState;
                }
                if(gp.ui.commandNum == 2) { // Quitter
                    System.exit(0); // Ferme le jeu
                }
            }
        }

        // --- ÉTAT OPTIONS ---
        if (gp.gameState == gp.optionsState) {

            // Si "enterPressed" est false, on navigue dans le menu
            if (enterPressed == false) {

                if (code == KeyEvent.VK_ESCAPE) {
                    gp.gameState = gp.pauseState;
                }

                // Navigation Haut/Bas
                if (code == KeyEvent.VK_Z || code == KeyEvent.VK_UP) {
                    gp.ui.commandNum--;
                    gp.playSE(2); // Son curseur
                    if (gp.ui.commandNum < 0) gp.ui.commandNum = 5; // Max 5 (Retour)
                }
                if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                    gp.ui.commandNum++;
                    gp.playSE(2);
                    if (gp.ui.commandNum > 5) gp.ui.commandNum = 0;
                }

                // Volume (Seulement sur la ligne 0)
                if (gp.ui.commandNum == 0) {
                    if (code == KeyEvent.VK_Q || code == KeyEvent.VK_LEFT) {
                        if (gp.music.volumeScale > 0) {
                            gp.music.volumeScale--;
                            gp.music.checkVolume();
                            gp.playSE(2);
                        }
                    }
                    if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                        if (gp.music.volumeScale < 5) {
                            gp.music.volumeScale++;
                            gp.music.checkVolume();
                            gp.playSE(2);
                        }
                    }
                }

                // Entrer en mode modification (Sur les lignes touches ou retour)
                if (code == KeyEvent.VK_ENTER) {
                    enterPressed = true;
                }
            }
            // Si "enterPressed" est true, on est en train de changer une touche !
            else {
                // On ne veut pas assigner la touche Echap
                if (code == KeyEvent.VK_ESCAPE) {
                    enterPressed = false;
                }
                else {
                    // On assigne la touche selon la ligne sélectionnée
                    switch (gp.ui.commandNum) {
                        case 1: upKey = code; break;    // Ligne Haut
                        case 2: downKey = code; break;  // Ligne Bas
                        case 3: leftKey = code; break;  // Ligne Gauche
                        case 4: rightKey = code; break; // Ligne Droite
                    }
                    // On sort du mode modification
                    enterPressed = false;
                }
            }
        }

        // --- SÉLECTION INVENTAIRE ---
        if (code == KeyEvent.VK_1 || code == KeyEvent.VK_AMPERSAND) {
            gp.ui.slotIndex = 0; // Première case (&)
        }
        if (code == KeyEvent.VK_2) {
            gp.ui.slotIndex = 1; // Deuxième case (é)
        }
        if (code == KeyEvent.VK_3 || code == KeyEvent.VK_QUOTEDBL) {
            gp.ui.slotIndex = 2; // Troisième case (")
        }
        if (code == KeyEvent.VK_4 || code == KeyEvent.VK_QUOTE) {
            gp.ui.slotIndex = 3; // Quatrième case (')
        }
        if (code == KeyEvent.VK_5 || code == KeyEvent.VK_LEFT_PARENTHESIS) {
            gp.ui.slotIndex = 4; // Cinquième case (()
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == upKey || code == KeyEvent.VK_UP) {
            upPressed = false;
        }
        if (code == downKey || code == KeyEvent.VK_DOWN) {
            downPressed = false;
        }
        if (code == leftKey || code == KeyEvent.VK_LEFT) {
            leftPressed = false;
        }
        if (code == rightKey || code == KeyEvent.VK_RIGHT) {
            rightPressed = false;
        }
        if (code == KeyEvent.VK_SPACE) spacePressed = false;

        if (code == enterKey) {
            enterPressed = false;
        }
    }
}