package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import main.objects.SuperObject;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements Runnable {

    // --- PARAMÈTRES CONSTANTS (Taille interne du jeu) ---
    final int originalTileSize = 16;
    final int scale = 3;
    public final int tileSize = originalTileSize * scale; // 48x48
    final int maxScreenCol = 16;
    final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol; // 768 px
    public final int screenHeight = tileSize * maxScreenRow; // 576 px
    Sound music = new Sound(); // Pour la musique de fond
    Sound se = new Sound();    // Pour les effets sonores (Sound Effect)
    int currentMap = 0;

    public final int characterState = 4;

    public MouseHandler mouseH = new MouseHandler(this);
    public final int maxMap = 10; // On prévoit jusqu'à 10 cartes différentes

    public final int optionsState = 3; // Nouvel état

    // ÉTATS DU JEU
    public int gameState;
    public final int playState = 1;
    public final int pauseState = 2;


    // Ajoute ça avec les autres variables
    public CollisionChecker cChecker = new CollisionChecker(this);

    BufferedImage backgroundImage;
    BufferedImage interiorMap;

    // SYSTÈME
    int FPS = 60;
    KeyHandler keyH = new KeyHandler(this);
    Thread gameThread;
    public AssetSetter aSetter = new AssetSetter(this);

    // L'interface
    public UI ui = new UI(this);

    // ENTITÉS
    public Player player = new Player(this, keyH);
    public SuperObject obj[][] = new SuperObject[maxMap][50];
    ArrayList<SuperObject> entityList = new ArrayList<>();


    // ÉCRAN VIRTUEL ---
    // On va dessiner le jeu sur cette image avant de l'envoyer à l'écran
    BufferedImage tempScreen;
    Graphics2D g2;

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(new Color(34, 139, 34)); // Couleur de fond (sécurité)
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.addMouseListener(mouseH);
        this.setFocusable(true);

        // --- CHARGEMENT DU FOND ---
        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream("/res/maps/backgroundGrass.png"));

            interiorMap = ImageIO.read(getClass().getResourceAsStream("/res/maps/castleBackground.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void setupGame() {
        aSetter.setObject();

        gameState = playState; // Le jeu commence en mode "Jeu"
        playMusic(0); // On joue le son à l'index 0 (ta musique)

        // On initialise notre écran virtuel avec la taille fixe du jeu
        tempScreen = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        // On récupère le "pinceau" (Graphics2D) attaché à cette image
        g2 = (Graphics2D)tempScreen.getGraphics();
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                // NOUVEAU : On appelle repaint() qui va déclencher paintComponent
                drawToTempScreen(); // On dessine d'abord sur l'image virtuelle
                repaint();          // Puis on affiche l'image sur l'écran réel
                delta--;
            }
        }
    }

    public void update() {
        // SI LE JEU EST EN PAUSE, ON N'UPDATE RIEN (Le monde se fige)
        if (gameState == playState) {
            player.update();
        }
    }

    // --- NOUVELLE MÉTHODE DE DESSIN ---
    // Tout ce qui était dans paintComponent va ici !
    // On dessine sur "tempScreen" au lieu de l'écran directement.
    public void drawToTempScreen() {


        if (currentMap == 0) {
            if (backgroundImage != null) {
                g2.drawImage(backgroundImage, 0, 0, screenWidth, screenHeight, null);
            }else {
                // Sécurité : Si l'image ne charge pas, on met du vert quand même
                g2.setColor(Color.green);
                g2.fillRect(0, 0, screenWidth, screenHeight);
            }
        }
        else if (currentMap == 1) {
            // Si tu as une image d'intérieur chargée
            if (interiorMap != null) {
                g2.drawImage(interiorMap, 0, 0, screenWidth, screenHeight, null);
            }
            // Sinon, on met un fond noir ou gris pierre
            else {
                g2.setColor(Color.DARK_GRAY); // Gris foncé pour faire "donjon"
                g2.fillRect(0, 0, screenWidth, screenHeight);
            }
        }

        // 2. AJOUTER TOUT LE MONDE DANS LA LISTE

        // Ajouter les objets de la MAP ACTUELLE seulement
        for(int i = 0; i < obj[1].length; i++) { // .length est la taille max (20)
            // On regarde dans la liste de la carte actuelle (currentMap)
            if(obj[currentMap][i] != null) {
                entityList.add(obj[currentMap][i]);
            }
        }

        // Ajouter le joueur
        entityList.add(player);

        // 3. TRIER LA LISTE (C'est la magie !)
        // On trie par position Y : celui qui est le plus haut (Y petit) est dessiné en premier (derrière)
        Collections.sort(entityList, new Comparator<SuperObject>() {
            @Override
            public int compare(SuperObject e1, SuperObject e2) {

                int e1BottomY = e1.y + e1.height;
                int e2BottomY = e2.y + e2.height;

                // CORRECTION ICI : On utilise "tileSize" directement (sans gp.)
                if(e1 instanceof Player) e1BottomY = e1.y + tileSize;

                return Integer.compare(e1BottomY, e2BottomY);
            }
        });

        // 4. DESSINER LA LISTE TRIÉE
        for(SuperObject entity : entityList) {
            entity.draw(g2, this);
        }

        // 5. VIDER LA LISTE (Pour la prochaine image)
        entityList.clear();

        ui.draw(g2);
    }
    // --- AFFICHAGE FINAL ---
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // C'est ici qu'on gère le "Grand Écran" !
        // On dessine l'image virtuelle (tempScreen) en l'étirant à la taille du panel (this.getWidth/Height)
        g.drawImage(tempScreen, 0, 0, this.getWidth(), this.getHeight(), null);
    }

    public void playMusic(int i) {
        music.setFile(i);
        music.play();
        music.loop(); // C'est ça qui fait tourner le son en boucle à l'infini !
    }

    public void stopMusic() {
        music.stop();
    }

    // Méthode pour jouer un bruitage
    public void playSE(int i) {
        se.setFile(i);
        se.play();
    }
}