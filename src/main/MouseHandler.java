package main;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class MouseHandler implements MouseListener {

    GamePanel gp;

    public boolean mouseLeftPressed, mouseRightPressed;

    public MouseHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) { // Clic Gauche
            mouseLeftPressed = true;
        }
        if (e.getButton() == MouseEvent.BUTTON3) { // Clic Droit
            mouseRightPressed = true;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            mouseLeftPressed = false;
        }
        if (e.getButton() == MouseEvent.BUTTON3) {
            mouseRightPressed = false;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        // Si c'est un CLIC DROIT (Button 3)
        if (e.getButton() == MouseEvent.BUTTON3) {

            // On récupère la position de la souris (X, Y)
            int mouseX = e.getX();
            int mouseY = e.getY();

            // On vérifie si on a cliqué sur le Château (qui est l'objet numéro 2)
            // Attention : Assure-toi que le château est bien à l'index 2 dans AssetSetter !
            if (gp.obj[2] != null) {

                // Calcul simple de distance : Est-ce que la souris est proche du château ?
                // On vérifie si le clic est dans la zone du château
                if (mouseX >= gp.obj[gp.currentMap][2].x && mouseX <= gp.obj[gp.currentMap][2].x + gp.obj[gp.currentMap][2].width &&
                        mouseY >= gp.obj[gp.currentMap][2].y && mouseY <= gp.obj[gp.currentMap][2].y + gp.obj[gp.currentMap][2].height) {

                    // On vérifie si le joueur est assez proche (facultatif, mais plus réaliste)
                    // Ici, on débloque directement
                    if(gp.player.castleUnlocked == false) {
                        gp.player.castleUnlocked = true;
                        gp.ui.showMessage("Téléportation débloquée ! (Touche T)");
                        gp.playSE(1); // Petit son de victoire
                    }
                }
            }
        }
    }

    // Méthodes obligatoires mais vides
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}