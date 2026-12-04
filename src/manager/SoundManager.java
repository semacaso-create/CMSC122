package manager;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;

public class SoundManager {

    private static Clip bgmClip = null;

    // Play single shot sfx (e.g., SoundManager.playSFX("hover.wav");)
    public static void playSFX(String soundFileName) {
        new Thread(() -> {
            try {
                String soundPath = normalizePath(soundFileName);
                AudioInputStream audioIn = getAudioStream(soundPath);

                if (audioIn != null) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(audioIn);
                    clip.addLineListener(event -> {
                        if (event.getType() == LineEvent.Type.STOP) {
                            clip.close(); // Frees memory after sound finishes
                        }
                    });
                    clip.start();
                } else {
                    System.err.println("[SFX Error] Sound file not found: " + soundPath);
                }
            } catch (Exception e) {
                System.err.println("[SFX Error] Could not play sound: " + soundFileName);
                e.printStackTrace();
            }
        }).start();
    }

    // Start looping background music
    public static void playBGM(String soundFileName) {
        new Thread(() -> {
            try {
                stopBGM();

                String soundPath = normalizePath(soundFileName);
                AudioInputStream audioIn = getAudioStream(soundPath);

                if (audioIn != null) {
                    bgmClip = AudioSystem.getClip();
                    bgmClip.open(audioIn);
                    bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                    bgmClip.start();
                } else {
                    System.err.println("[BGM Error] Music file not found: " + soundPath);
                }
            } catch (Exception e) {
                System.err.println("[BGM Error] Could not play BGM: " + soundFileName);
                e.printStackTrace();
            }
        }).start();
    }

    public static void stopBGM() {
        if (bgmClip != null) {
            if (bgmClip.isRunning()) {
                bgmClip.stop();
            }
            bgmClip.close();
            bgmClip = null;
        }
    }

    private static String normalizePath(String fileName) {
        if (!fileName.startsWith("assets/sounds/") && !fileName.contains("/") && !fileName.contains("\\")) {
            return "assets/sounds/" + fileName;
        } else if (fileName.startsWith("assets/") && !fileName.startsWith("assets/sounds/")) {
            return fileName.replace("assets/", "assets/sounds/");
        }
        return fileName;
    }

    private static AudioInputStream getAudioStream(String soundPath) throws UnsupportedAudioFileException, IOException {
        File file = new File(soundPath);
        if (file.exists()) {
            return AudioSystem.getAudioInputStream(file);
        } else {
            URL resource = SoundManager.class.getClassLoader().getResource(soundPath);
            if (resource != null) {
                return AudioSystem.getAudioInputStream(resource);
            }
        }
        return null;
    }
}
