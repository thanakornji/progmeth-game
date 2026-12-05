package pvz.view;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/** Loads and plays sounds from src/main/resources/sound/. Missing files are skipped, not fatal. */
public class SoundManager {
    private static final Map<String, AudioClip> clips = new HashMap<>();
    private static MediaPlayer bgm; // keep a reference or it gets garbage-collected

    public static void playEffect(String file, double volume) {
        playEffect(file, volume, 1.0);
    }

    /** rate: 1.0 normal, below 1.0 = lower and slower, above 1.0 = higher and faster. */
    public static void playEffect(String file, double volume, double rate) {
        AudioClip clip = clips.get(file);
        if (clip == null) {
            URL url = SoundManager.class.getResource("/sound/" + file);
            if (url == null) {
                System.err.println("Sound not found: " + file);
                return;
            }
            clip = new AudioClip(url.toExternalForm());
            clips.put(file, clip);
        }
        clip.play(volume, 0.0, rate, 0.0, 0);
    }

    public static void playBgm(String file, double volume) {
        stopBgm();
        URL url = SoundManager.class.getResource("/sound/" + file);
        if (url == null) {
            System.err.println("Sound not found: " + file);
            return;
        }
        bgm = new MediaPlayer(new Media(url.toExternalForm()));
        bgm.setCycleCount(MediaPlayer.INDEFINITE);
        bgm.setVolume(volume);
        bgm.play();
    }

    public static void stopBgm() {
        if (bgm != null) bgm.stop();
    }
}
