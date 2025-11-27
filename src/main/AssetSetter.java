package main;

import main.objects.*;
//import main.objects.OBJ_Rock;
//import main.objects.OBJ_Tree;

public class AssetSetter {

    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {

        int map = 0;

        // --- ARBRE GÉANT ---
//        gp.obj[0] = new OBJ_Tree();
//        gp.obj[0].x = 200;
//        gp.obj[0].y = 100;
//        // NOUVEAU : On lui dit de faire 2 fois la taille d'une tuile (48 * 2 = 96px)
//        gp.obj[0].width = gp.tileSize * 2;
//        gp.obj[0].height = gp.tileSize * 2;
//
//
//        // --- ROCHER NORMAL ---
//        // Lui, on ne touche pas à sa width/height, il restera en 48x48 par défaut
//        gp.obj[1] = new OBJ_Rock();
//        gp.obj[1].x = 500;
//        gp.obj[1].y = 200;
//
//        gp.obj[1].width = gp.tileSize * 2;
//        gp.obj[1].height = gp.tileSize * 2;

        gp.obj[map][2] = new OBJ_Castle();
        gp.obj[map][2].x = gp.tileSize * 6;
        gp.obj[map][2].y = gp.tileSize * 3;

        // N'oublie pas de garder sa taille géante !
        gp.obj[map][2].width = gp.tileSize * 3;
        gp.obj[map][2].height = gp.tileSize * 3;

        gp.obj[map][12] = new OBJ_Key(); // Change l'index si 3 est pris
        gp.obj[map][12].x = gp.tileSize * 7;
        gp.obj[map][12].y = gp.tileSize * 2;

        gp.obj[map][12].width = gp.tileSize / 3;
        gp.obj[map][12].height = gp.tileSize / 3;

        gp.obj[map][13] = new OBJ_Rock();
        gp.obj[map][13].x = gp.tileSize * 7;
        gp.obj[map][13].y = gp.tileSize * 2;

        // 1. La forêt à GAUCHE
        // gp.tileSize = 48
        gp.obj[map][3] = new OBJ_BoiteCollision(0, 0, gp.tileSize * 4, gp.screenHeight);

        // 2. La forêt à DROITE
        // On commence à la colonne 12 (environ) jusqu'à la fin
        gp.obj[map][4] = new OBJ_BoiteCollision(gp.tileSize * 12, 0, gp.tileSize * 4, gp.screenHeight);

        // 3. La falaise en BAS
        // Tout en bas de l'écran
        gp.obj[map][5] = new OBJ_BoiteCollision(0, gp.tileSize * 10, gp.screenWidth, gp.tileSize * 2);

        // 4. Le coin en haut à gauche du château
        gp.obj[map][6] = new OBJ_BoiteCollision(0, 0, gp.screenWidth, gp.tileSize * 2);

        gp.obj[map][7] = new OBJ_BoiteCollision(0, 0, gp.tileSize * 5, gp.tileSize * 4);

        // 2. Le coin HAUT-DROITE
        // Commence à la tuile 11 (à droite du château) jusqu'au bord
        gp.obj[map][8] = new OBJ_BoiteCollision(gp.tileSize * 10, 0, gp.tileSize * 5, gp.tileSize * 5);

        // 3. Le coin BAS-GAUCHE
        // Commence en bas (ligne 8) jusqu'en bas de l'écran
        gp.obj[map][9] = new OBJ_BoiteCollision(0, gp.tileSize * 8, gp.tileSize * 5, gp.tileSize * 4);

        // 4. Le coin BAS-DROITE
        // Idem, coin opposé
        gp.obj[map][10] = new OBJ_BoiteCollision(gp.tileSize * 11, gp.tileSize * 8, gp.tileSize * 5, gp.tileSize * 4);

        // 5. Sécurité pour le haut (Derrière le château)
        // Une petite bande tout en haut pour pas passer derrière le toit trop loin
        gp.obj[map][11] = new OBJ_BoiteCollision(gp.tileSize * 5, 0, gp.tileSize * 6, gp.tileSize);


        map = 1;

        gp.obj[map][0] = new OBJ_Sword_Normal();
        gp.obj[map][0].x = gp.tileSize * 10;
        gp.obj[map][0].y = gp.tileSize * 7;



    }
}