package main;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl; // NOUVEAU
import java.net.URL;

public class Sound {

    Clip clip;
    URL soundURL[] = new URL[30]; // On prévoit de la place pour 30 sons
    FloatControl fc; // NOUVEAU : C'est le bouton de volume
    public int volumeScale = 3; // NOUVEAU : Niveau par défaut (de 0 à 5)
    float volume;

    public Sound() {
        // On charge les fichiers ici
        // Index 0 : Musique de fond (pour plus tard)
        soundURL[0] = getClass().getResource("/res/sound/StarsInHerSkies.wav");
        // Index 1 : Bruitage de la clé / pièce
        soundURL[1] = getClass().getResource("/res/sound/keyGet.wav");

        soundURL[2] = getClass().getResource("/res/sound/selectButton.wav");
    }

    public void setFile(int i) {
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
            clip = AudioSystem.getClip();
            clip.open(ais);

            // NOUVEAU : On récupère le contrôle du volume sur ce clip
            fc = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
            checkVolume(); // On applique le volume actuel

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void play() {
        clip.start();
    }

    public void loop() {
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop() {
        clip.stop();
    }

    // --- NOUVELLES MÉTHODES POUR LE VOLUME ---

    public void checkVolume() {
        // Conversion simple d'une échelle 0-5 vers des décibels (-80f à 6f)
        switch(volumeScale) {
            case 0: volume = -80f; break; // Muet
            case 1: volume = -20f; break;
            case 2: volume = -12f; break;
            case 3: volume = -5f; break;
            case 4: volume = 1f; break;
            case 5: volume = 6f; break; // Max
        }
        fc.setValue(volume);
    }
}