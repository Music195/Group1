import java.io.File;
import javafx.scene.media.AudioClip;

class SoundEffect {
    private static AudioClip step = load("sound/se_step2.mp3");
    private static AudioClip bump = load("sound/se_bump2.mp3");
    private static AudioClip get = load("sound/se_get.mp3");
    private static AudioClip open = load("sound/se_open2.mp3");
    private static AudioClip clear = load("sound/se_clear.mp3");

    private static AudioClip load(String path) {
        try {
            return new AudioClip(new File(path).toURI().toString());
        } catch (Exception e) {
            System.err.println("SE load failed: " + path);
            return null;
        }
    }

    public static void playStep() { if (step != null) step.play(); }
    public static void playBump() { if (bump != null) bump.play(); } 
    public static void playGet() { if (get != null) get.play(); }
    public static void playOpen() { if (open != null) open.play();}
    public static void playClear() { if (clear != null) clear.play();}
}